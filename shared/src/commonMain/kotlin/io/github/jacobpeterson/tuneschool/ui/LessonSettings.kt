package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.player.NoteShare

/** Choices that carry over from song to song. The volume goes from 0, which is off, to 1. */
internal data class LessonSettings(
    val noteShare: NoteShare = NoteShare.All,
    val backingVolume: Float = 0.5f,
)
