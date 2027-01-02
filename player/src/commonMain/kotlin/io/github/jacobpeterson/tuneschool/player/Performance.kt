package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Note
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.model.difficulty
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** How well a note was played, and how much of its points that earns. */
enum class Timing(
    val worth: Double,
) {
    Perfect(1.0),
    Good(0.7),
    Missed(0.0),
}

private const val FULL_STREAK = 10
private const val STREAK_BONUS = 0.25
private const val POINTS = 10_000
private const val EXTRA_PER_LEVEL = 0.25
private const val POINTS_ROUNDED_TO = 10

/** How long before and after a note a strike can come. There is more room before, since many people ring early. */
private val perfectReach = (-220).milliseconds..150.milliseconds
private val goodReach = (-400).milliseconds..280.milliseconds

/** For strikes that may only be a bell ringing on. */
private val unsureReach = (-150).milliseconds..150.milliseconds

/** Speakers, a microphone or a TV can delay every strike by up to about this much. */
private val longestDelay = 250.milliseconds

/** Many people ring a little before the time, and steadily so. */
private val longestHeadStart = 250.milliseconds

/** A bell that is heard again this soon, without a note for it, is most likely still ringing. */
private val timeToRingOn = 1.seconds
private const val STRIKES_TO_KNOW_DELAY = 3

/** A strike shows up a while after it happened, so a note only counts as missed this long after its time. */
private val timeToHear = 400.milliseconds

/** One go at playing [notes], which can be only some of those in [song], on real bells. Reaches are in real time. */
data class Performance(
    val song: Song,
    val notes: List<Note>,
    val speed: Speed,
    val strikes: List<Strike> = emptyList(),
    private val lateness: Map<Int, Duration> = emptyMap(),
    private val strays: List<Strike> = emptyList(),
) {
    /** How late strikes tend to be, which is forgiven when it is steady. */
    private val delay: Duration =
        if (lateness.size < STRIKES_TO_KNOW_DELAY) {
            Duration.ZERO
        } else {
            lateness.values.sorted()[lateness.size / 2].coerceIn(-longestHeadStart, longestDelay)
        }

    /**
     * Counts a [strike] for the nearest note of its bell, if there is one close enough.
     *
     * A closer strike takes over a note from one before. One that is not sure only counts right on time.
     */
    fun strike(
        strike: Strike,
        isSure: Boolean = true,
    ): Performance {
        val struckAt = strike.at - delay * speed.factor
        val reach = if (isSure) goodReach else unsureReach
        val note =
            notes.indices
                .filter { notes[it].bell == strike.bell && lateBy(it, struckAt) in reach }
                .filter { lateness[it]?.let { late -> distance(it, struckAt) < (late - delay).absoluteValue } ?: true }
                .minByOrNull { distance(it, struckAt) }
        val heard = copy(strikes = strikes + strike)
        return when {
            note != null -> {
                heard.copy(lateness = lateness + (note to (strike.at - notes[note].start) / speed.factor))
            }

            !isSure -> {
                this
            }

            isDuringNotes(struckAt) && !isRingingOn(strike) -> {
                heard.copy(strays = strays + strike.copy(at = struckAt))
            }

            else -> {
                heard
            }
        }
    }

    /** The real time from a note to [time] in the song, which is negative before the note. */
    private fun lateBy(
        note: Int,
        time: Duration,
    ) = (time - notes[note].start) / speed.factor

    private fun distance(
        note: Int,
        time: Duration,
    ) = lateBy(note, time).absoluteValue

    private fun isRingingOn(strike: Strike) =
        strikes.any { it.bell == strike.bell && strike.at - it.at < timeToRingOn * speed.factor }

    private fun isDuringNotes(time: Duration) =
        notes.isNotEmpty() && time in notes.first().start + goodReach.start..notes.last().start + goodReach.endInclusive

    private fun timingOf(note: Int): Timing {
        val late = lateness[note] ?: return Timing.Missed
        return if (late - delay in perfectReach) Timing.Perfect else Timing.Good
    }

    /** The score for every note that was played or is past by [position]. */
    fun scoreAt(position: Duration): Score {
        val tooLate = position - (goodReach.endInclusive + timeToHear) * speed.factor
        val judged = notes.indices.filter { it in lateness || notes[it].start < tooLate }
        return score(judged.map { notes[it].start to timingOf(it) })
    }

    fun finalScore(): Score = scoreAt(Duration.INFINITE)

    /** A miss or the wrong bell ends a streak. */
    private fun score(judged: List<Pair<Duration, Timing>>): Score {
        val streaks = mutableListOf(0)
        var earned = 0.0
        var previous = -Duration.INFINITE
        for ((start, timing) in judged) {
            val hadStray = strays.any { it.at > previous && it.at <= start }
            val streak = if (hadStray) 0 else streaks.last()
            earned += timing.worth * withBonus(streak)
            streaks += if (timing == Timing.Missed) 0 else streak + 1
            previous = start
        }
        val share = earned / song.notes.indices.sumOf(::withBonus)
        return Score(
            points =
                (share * POINTS * (1 + speed.factor) / 2 * (1 + song.difficulty.ordinal * EXTRA_PER_LEVEL))
                    .roundedPoints(),
            stars = Stars.forShare(share),
            streak = if (strays.any { it.at > previous }) 0 else streaks.last(),
            longestStreak = streaks.max(),
            timings = judged.map { (_, timing) -> timing },
        )
    }

    private fun withBonus(streak: Int) = 1 + STREAK_BONUS * streak.coerceAtMost(FULL_STREAK) / FULL_STREAK
}

private fun Double.roundedPoints() = (this / POINTS_ROUNDED_TO).roundToInt() * POINTS_ROUNDED_TO

/** How a performance went, with the [timings] in the order of the notes. */
data class Score(
    val points: Int,
    val stars: Int,
    val streak: Int,
    val longestStreak: Int,
    val timings: List<Timing>,
) {
    fun count(timing: Timing): Int = timings.count { it == timing }

    /** The share of notes played in time. It rounds down, so that just missing a goal never looks like reaching it. */
    val percentHit: Int get() = if (timings.isEmpty()) 0 else (timings.size - count(Timing.Missed)) * 100 / timings.size
}

object Stars {
    const val MOST = 3
    private const val THREE_FROM = 0.8
    private const val TWO_FROM = 0.5

    /** Stars for a [share] of the most that the whole song can earn at its speed. Any note at all earns one. */
    internal fun forShare(share: Double): Int =
        when {
            share >= THREE_FROM -> 3
            share >= TWO_FROM -> 2
            share > 0 -> 1
            else -> 0
        }
}
