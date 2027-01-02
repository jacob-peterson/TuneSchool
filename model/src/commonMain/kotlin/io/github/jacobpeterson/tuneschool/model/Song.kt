package io.github.jacobpeterson.tuneschool.model

import kotlin.time.Duration

/** One strike of a [bell], [start] after the song begins. */
data class Note(
    val bell: Bell,
    val start: Duration,
    val length: Duration,
) {
    val end: Duration get() = start + length
}

/** Songs that belong together whatever scale they are in. */
enum class Genre { Classical, Hymn, Christmas }

/**
 * A melody for the bells, with [backing] to play along behind it. Both are in the order they are played.
 *
 * A song can have the file name of a [recording] to play behind it instead. Only a lesson has a [goal],
 * and a [view] to learn it with.
 */
data class Song(
    val title: String,
    val notes: List<Note>,
    val backing: List<BackingHit> = emptyList(),
    val recording: String? = null,
    val genre: Genre? = null,
    val isCustom: Boolean = false,
    val goal: String? = null,
    val view: NoteView? = null,
    val rhythm: Rhythm? = null,
) {
    init {
        require(notes.isNotEmpty()) { "$title has no notes" }
        require(notes.zipWithNext().all { (a, b) -> a.start <= b.start }) { "$title has notes out of order" }
    }

    val isLesson: Boolean get() = goal != null

    val duration: Duration = notes.maxOf { it.end }

    /** The bells to put on the table for this song, low to high. */
    val bells: List<Bell> = notes.map { it.bell }.distinct().sorted()
}
