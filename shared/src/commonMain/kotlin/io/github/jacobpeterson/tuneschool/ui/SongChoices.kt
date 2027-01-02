package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.model.Difficulty
import io.github.jacobpeterson.tuneschool.model.Genre
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.difficulty
import io.github.jacobpeterson.tuneschool.model.effort

internal enum class SongOrder(
    val label: String,
) {
    Grouped("In groups"),
    EasiestFirst("Easiest first"),
    HardestFirst("Hardest first"),
    ByTitle("A to Z"),
    ShortestFirst("Shortest first"),
}

internal enum class SongKind(
    val label: String,
) {
    Favorite("Favorites"),
    Popular("Popular"),
    Custom("My Songs"),
    Lesson("Lessons"),
    Classical("Classical"),
    Hymn("Hymns"),
    Christmas("Christmas"),
    Traditional("Traditional"),
}

/** The songs that belong to each kind. A song can belong to more than one. */
internal class SongKinds(
    private val favorites: Collection<String>,
    private val popular: Collection<String>,
) {
    fun of(song: Song): Set<SongKind> =
        buildSet {
            if (song.title in favorites) add(SongKind.Favorite)
            if (song.title in popular) add(SongKind.Popular)
            when {
                song.isCustom -> add(SongKind.Custom)
                song.genre == Genre.Lesson -> add(SongKind.Lesson)
                song.genre == Genre.Classical -> add(SongKind.Classical)
                song.genre == Genre.Hymn -> add(SongKind.Hymn)
                song.genre == Genre.Christmas -> add(SongKind.Christmas)
                SongKind.Popular !in this -> add(SongKind.Traditional)
            }
        }
}

/** Which songs to list and in what order. An empty set lets every song through. */
internal data class SongChoices(
    val order: SongOrder = SongOrder.Grouped,
    val difficulties: Set<Difficulty> = emptySet(),
    val kinds: Set<SongKind> = emptySet(),
    val mostBells: Int? = null,
) {
    val isDefault: Boolean get() = this == SongChoices()

    fun choose(
        songs: List<Song>,
        songKinds: SongKinds,
    ): List<Song> =
        songs
            .filter { difficulties.isEmpty() || it.difficulty in difficulties }
            .filter { kinds.isEmpty() || songKinds.of(it).any(kinds::contains) }
            .filter { mostBells == null || it.bells.size <= mostBells }
            .inOrder()

    private fun List<Song>.inOrder(): List<Song> =
        when (order) {
            SongOrder.Grouped -> this
            SongOrder.EasiestFirst -> sortedBy { it.effort }
            SongOrder.HardestFirst -> sortedByDescending { it.effort }
            SongOrder.ByTitle -> sortedBy { it.title.lowercase() }
            SongOrder.ShortestFirst -> sortedBy { it.duration }
        }
}

/** Adds [item] to the set, or takes it out if it is there. */
internal fun <T> Set<T>.toggle(item: T): Set<T> = if (item in this) this - item else this + item
