package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Note
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.model.difficulty
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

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

private val perfectReach = 120.milliseconds
private val goodReach = 280.milliseconds

/** Speakers, a microphone or a TV can delay every strike by up to about this much. */
private val longestDelay = 250.milliseconds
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
    /** How late strikes tend to be, which is more likely to come from the equipment than from the player. */
    private val delay: Duration =
        if (lateness.size < STRIKES_TO_KNOW_DELAY) {
            Duration.ZERO
        } else {
            lateness.values.sorted()[lateness.size / 2].coerceIn(Duration.ZERO, longestDelay)
        }

    /** Counts a [strike] for the nearest note of its bell, if there is one close enough that was not played yet. */
    fun strike(strike: Strike): Performance {
        val heard = copy(strikes = strikes + strike)
        val struckAt = strike.at - delay * speed.factor
        val nearest =
            notes.indices
                .filter { notes[it].bell == strike.bell && it !in lateness }
                .minByOrNull { (struckAt - notes[it].start).absoluteValue }
                ?.takeIf { (struckAt - notes[it].start).absoluteValue <= goodReach * speed.factor }
        return when {
            nearest != null -> {
                val late = (strike.at - notes[nearest].start) / speed.factor
                heard.copy(lateness = lateness + (nearest to late))
            }

            isDuringNotes(struckAt) -> {
                heard.copy(strays = strays + strike.copy(at = struckAt))
            }

            else -> {
                heard
            }
        }
    }

    private fun isDuringNotes(time: Duration) =
        notes.isNotEmpty() && time in notes.first().start - goodReach..notes.last().start + goodReach

    private fun timingOf(note: Int): Timing {
        val late = lateness[note] ?: return Timing.Missed
        return if ((late - delay).absoluteValue <= perfectReach) Timing.Perfect else Timing.Good
    }

    /** The score for every note that was played or is past by [position]. */
    fun scoreAt(position: Duration): Score {
        val tooLate = position - (goodReach + timeToHear) * speed.factor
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
        val share = earned / song.notes.indices.sumOf(::withBonus) * (1 + speed.factor) / 2
        return Score(
            points = (share * POINTS * (1 + song.difficulty.ordinal * EXTRA_PER_LEVEL)).roundedPoints(),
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
}

object Stars {
    const val MOST = 3
    private const val THREE_FROM = 0.8
    private const val TWO_FROM = 0.5

    /** Stars for a [share] of the most that the whole song can earn at full speed. Any note at all earns one. */
    internal fun forShare(share: Double): Int =
        when {
            share >= THREE_FROM -> 3
            share >= TWO_FROM -> 2
            share > 0 -> 1
            else -> 0
        }
}
