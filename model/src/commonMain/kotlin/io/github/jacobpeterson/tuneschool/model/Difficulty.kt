package io.github.jacobpeterson.tuneschool.model

import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit

/** How hard a song is to play at full speed, from easiest to hardest. */
enum class Difficulty {
    VeryEasy,
    Easy,
    Medium,
    Hard,
    VeryHard,
    ;

    val level: Int get() = ordinal + 1
}

private const val EFFORT_OF_REPEATING = 0.6
private const val EFFORT_PER_BELL_REACHED = 0.25
private const val EFFORT_PER_BELL_USED = 0.4
private const val SHARE_IN_HARDEST_PART = 4
private val shortestGap = 120.milliseconds

/** Songs with less effort than each limit get the matching difficulty, and songs above them all are very hard. */
private val limits = listOf(5.0, 6.0, 7.0, 8.0)

/** Harder with faster strikes, longer reaches and more bells. The hardest quarter of the song counts extra. */
val Song.difficulty: Difficulty
    get() = Difficulty.entries[limits.count { effort >= it }]

private val Song.effort: Double
    get() {
        val strikes = notes.zipWithNext(::effortBetween).sortedDescending()
        val hardestPart = strikes.take((strikes.size / SHARE_IN_HARDEST_PART).coerceAtLeast(1))
        return EFFORT_PER_BELL_USED * bells.size + (strikes.averageOrZero() + hardestPart.averageOrZero()) / 2
    }

private fun effortBetween(
    previous: Note,
    next: Note,
): Double {
    val reach = abs(next.bell.ordinal - previous.bell.ordinal)
    val effort = if (reach == 0) EFFORT_OF_REPEATING else 1 + reach * EFFORT_PER_BELL_REACHED
    return effort / (next.start - previous.start).coerceAtLeast(shortestGap).toDouble(DurationUnit.SECONDS)
}

private fun List<Double>.averageOrZero(): Double = if (isEmpty()) 0.0 else average()
