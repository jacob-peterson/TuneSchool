package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.audio.LOUDEST_BESIDE_BELLS
import io.github.jacobpeterson.tuneschool.model.NoteView
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.Speed

/** Choices that carry over from song to song. The volumes go from 0, which is off, to 1. */
internal data class LessonSettings(
    val speed: Speed = Speed.Full,
    val noteShare: NoteShare = NoteShare.All,
    val bellVolume: Float = 1f,
    val backingVolume: Float = 0.5f,
    val noteView: NoteView = NoteView.FallingBells,
    val loudestBacking: Float = LOUDEST_BESIDE_BELLS,
) {
    /** How loud to play the backing. */
    val backingGain: Float get() = backingVolume * loudestBacking

    /** A lesson is always shown the way it teaches. */
    fun viewOf(song: Song): NoteView = song.view ?: noteView
}
