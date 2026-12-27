package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseRecordedSong
import io.github.jacobpeterson.tuneschool.shared.resources.Res
import org.jetbrains.compose.resources.MissingResourceException

/** Songs for personal use, which exist only in builds made where the files are. The repository never holds them. */
internal object PrivateSongs {
    private const val FOLDER = "files/private"

    suspend fun load(): List<Song> =
        linesOf("songs.txt")
            .mapNotNull { textOf(it) }
            .map(::parseRecordedSong)

    suspend fun popularTitles(): List<String> = linesOf("popular.txt")

    suspend fun recordingFile(song: Song): ByteArray? = song.recording?.let { bytesOf(it) }

    private suspend fun linesOf(name: String) = textOf(name).orEmpty().lines().filter { it.isNotBlank() }

    private suspend fun textOf(name: String) = bytesOf(name)?.decodeToString()

    private suspend fun bytesOf(name: String): ByteArray? =
        try {
            Res.readBytes("$FOLDER/$name")
        } catch (_: MissingResourceException) {
            null
        }
}
