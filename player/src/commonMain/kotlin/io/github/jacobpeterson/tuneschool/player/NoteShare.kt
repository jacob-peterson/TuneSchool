package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Note
import io.github.jacobpeterson.tuneschool.model.Song

/** How many of a song's notes to ask for, so beginners can start with a few. */
enum class NoteShare(
    val percent: Int,
) {
    Quarter(25),
    Half(50),
    ThreeQuarters(75),
    All(100),
}

/**
 * The notes to ask for: only [share] of them, spread evenly through the song and always starting with the first, and
 * none for the [hiddenBells].
 */
fun Song.notesToShow(
    share: NoteShare,
    hiddenBells: Set<Bell> = emptySet(),
): List<Note> =
    notes
        .filterIndexed { i, _ -> i * share.percent % 100 < share.percent }
        .filterNot { it.bell in hiddenBells }
