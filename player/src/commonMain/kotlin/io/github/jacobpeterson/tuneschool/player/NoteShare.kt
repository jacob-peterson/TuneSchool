package io.github.jacobpeterson.tuneschool.player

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

/** The song with only [share] of its notes, spread evenly through it and always starting with the first. */
fun Song.keeping(share: NoteShare): Song =
    copy(
        notes =
            notes.filterIndexed { i, _ ->
                i * share.percent % 100 <
                    share.percent
            },
    )
