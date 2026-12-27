package io.github.jacobpeterson.tuneschool.player

import kotlin.time.Duration
import kotlin.time.TimeMark

/**
 * Where a song is, worked out from when it started rather than counted frame by frame.
 *
 * Every screen that shows the song reads the same clock, so a phone and a TV stay together without talking.
 */
internal class PlaybackClock(
    private val from: Duration,
    private val runningSince: TimeMark?,
    private val speed: Double,
) {
    val isRunning: Boolean get() = runningSince != null

    fun position(): Duration = from + (runningSince?.elapsedNow() ?: Duration.ZERO) * speed

    /** The real time left until the song reaches [target], which is negative once it has passed. */
    fun timeUntil(target: Duration): Duration = (target - position()) / speed
}
