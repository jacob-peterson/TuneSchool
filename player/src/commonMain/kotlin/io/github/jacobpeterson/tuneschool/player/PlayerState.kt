package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Song
import kotlin.time.Duration

/** How fast to play, as a [percent] of the song's own tempo. */
data class Speed(
    val percent: Int,
) {
    val factor: Double get() = percent / 100.0

    companion object {
        val Full = Speed(100)

        /** The speeds to choose from, slowest first. */
        val choices = (50..100 step 10).map(::Speed)
    }
}

class PlayerState internal constructor(
    val song: Song,
    val speed: Speed,
    /** Where the count-in begins, which is negative if the first note comes too soon to see it fall. */
    val start: Duration,
    internal val clock: PlaybackClock,
) {
    val isPlaying: Boolean get() = clock.isRunning

    /** Whether the song played to its end. */
    val isOver: Boolean get() = !isPlaying && position() >= song.duration

    /** How far into the song playback is right now. Negative during the count-in, before the first note. */
    fun position(): Duration = clock.position()
}
