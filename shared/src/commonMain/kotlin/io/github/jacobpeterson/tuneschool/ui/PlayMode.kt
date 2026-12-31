package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.Speed

/** How hard a performance is, from easiest to hardest. */
internal enum class Level(
    val speed: Speed,
) {
    Easy(Speed(60)),
    Medium(Speed(80)),
    Hard(Speed.Full),
}

internal sealed interface PlayMode {
    /** The app plays the bells, at any speed and with as many notes as the player likes. */
    data object Practice : PlayMode

    /** The app listens to real bells and scores them, always on the whole song at the speed of the [level]. */
    data class Perform(
        val level: Level,
    ) : PlayMode
}

/** An iPhone plays more quietly while it listens, and there are no bells to drown out, so a performance is louder. */
internal fun LessonSettings.during(mode: PlayMode): LessonSettings =
    when (mode) {
        PlayMode.Practice -> {
            this
        }

        is PlayMode.Perform -> {
            copy(speed = mode.level.speed, noteShare = NoteShare.All, bellVolume = 0f, loudestBacking = 1f)
        }
    }
