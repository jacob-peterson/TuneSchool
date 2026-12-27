package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseCustomSong
import io.github.jacobpeterson.tuneschool.model.toCustomText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val CUSTOM_SONGS = "customSongs"
private const val SEPARATOR = "\n\n"

/** Remembers the songs made in the app, newest first, even after it is closed. */
internal class CustomSongs(
    private val storage: Settings,
) {
    private val mutableSongs =
        MutableStateFlow(
            storage
                .getString(CUSTOM_SONGS, "")
                .split(SEPARATOR)
                .filter { it.isNotEmpty() }
                .map(::parseCustomSong),
        )
    val songs: StateFlow<List<Song>> = mutableSongs.asStateFlow()

    fun add(song: Song) = save(listOf(song) + songs.value)

    fun replace(
        song: Song,
        replacement: Song,
    ) = save(songs.value.map { if (it == song) replacement else it })

    fun delete(song: Song) = save(songs.value - song)

    private fun save(all: List<Song>) {
        storage[CUSTOM_SONGS] = all.joinToString(SEPARATOR) { it.toCustomText() }
        mutableSongs.value = all
    }
}
