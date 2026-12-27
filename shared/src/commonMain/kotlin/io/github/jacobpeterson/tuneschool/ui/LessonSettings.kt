package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.player.NoteShare

/** Choices that carry over from song to song. */
internal data class LessonSettings(
    val noteShare: NoteShare = NoteShare.All,
    val hasBackingTrack: Boolean = true,
)
