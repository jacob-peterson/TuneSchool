package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.Speed

internal enum class PlayMode {
    /** The app plays the bells, at any speed and with as many notes as the player likes. */
    Practice,

    /** The app listens to real bells and scores them, always on the whole song at full speed. */
    Perform,
}

internal fun LessonSettings.during(mode: PlayMode): LessonSettings =
    when (mode) {
        PlayMode.Practice -> this
        PlayMode.Perform -> copy(speed = Speed.Full, noteShare = NoteShare.All, bellVolume = 0f)
    }
