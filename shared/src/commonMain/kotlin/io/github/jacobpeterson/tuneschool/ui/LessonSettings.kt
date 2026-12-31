package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.Speed

/** Stops short of 1 so that the bells always stand out. */
private const val LOUDEST_BESIDE_BELLS = 0.5f

/** Choices that carry over from song to song. The volumes go from 0, which is off, to 1. */
internal data class LessonSettings(
    val speed: Speed = Speed.Full,
    val noteShare: NoteShare = NoteShare.All,
    val bellVolume: Float = 1f,
    val backingVolume: Float = 0.5f,
    val loudestBacking: Float = LOUDEST_BESIDE_BELLS,
) {
    /** How loud to play the backing. */
    val backingGain: Float get() = backingVolume * loudestBacking
}
