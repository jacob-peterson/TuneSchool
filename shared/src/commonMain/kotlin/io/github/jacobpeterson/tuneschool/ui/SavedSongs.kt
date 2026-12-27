package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import io.github.jacobpeterson.tuneschool.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val MAX_RECENTS = 10

/** Song titles, with the newest first. */
internal data class SavedTitles(
    val recents: List<String>,
    val favorites: List<String>,
)

/** Remembers the songs opened lately and the favorites, even after the app is closed. */
internal class SavedSongs(
    private val storage: Settings,
) {
    private val mutableTitles = MutableStateFlow(SavedTitles(read("recents"), read("favorites")))
    val titles: StateFlow<SavedTitles> = mutableTitles.asStateFlow()

    fun addRecent(song: Song) {
        val recents = (listOf(song.title) + (titles.value.recents - song.title)).take(MAX_RECENTS)
        write("recents", recents)
        mutableTitles.value = titles.value.copy(recents = recents)
    }

    fun toggleFavorite(song: Song) {
        val current = titles.value.favorites
        val favorites = if (song.title in current) current - song.title else listOf(song.title) + current
        write("favorites", favorites)
        mutableTitles.value = titles.value.copy(favorites = favorites)
    }

    fun rename(
        title: String,
        newTitle: String,
    ) = changeEverywhere { titles -> titles.map { if (it == title) newTitle else it } }

    fun forget(song: Song) = changeEverywhere { it - song.title }

    private fun changeEverywhere(change: (List<String>) -> List<String>) {
        val changed = SavedTitles(change(titles.value.recents), change(titles.value.favorites))
        write("recents", changed.recents)
        write("favorites", changed.favorites)
        mutableTitles.value = changed
    }

    private fun read(key: String): List<String> = storage.getString(key, "").lines().filter { it.isNotEmpty() }

    private fun write(
        key: String,
        titles: List<String>,
    ) {
        storage[key] = titles.joinToString("\n")
    }
}
