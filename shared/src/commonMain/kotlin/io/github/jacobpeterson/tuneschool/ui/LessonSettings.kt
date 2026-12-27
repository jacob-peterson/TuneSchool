package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.Speed

private const val LOUDEST_BACKING = 0.5f

/** Choices that carry over from song to song. The volumes go from 0, which is off, to 1. */
internal data class LessonSettings(
    val speed: Speed = Speed.Full,
    val noteShare: NoteShare = NoteShare.All,
    val bellVolume: Float = 1f,
    val backingVolume: Float = 0.5f,
) {
    /** How loud to play the backing. It stops short of 1 so that the bells always stand out. */
    val backingGain: Float get() = backingVolume * LOUDEST_BACKING
}
