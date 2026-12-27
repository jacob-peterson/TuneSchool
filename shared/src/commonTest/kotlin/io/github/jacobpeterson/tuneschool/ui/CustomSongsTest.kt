package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.MapSettings
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.model.customSong
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class CustomSongsTest {
    @Test
    fun remembersAfterARestartWithTheNewestFirst() {
        val storage = MapSettings()
        val custom = CustomSongs(storage)
        val first = customSong("First", listOf(Strike(Bell.LowC, 0.seconds), Strike(Bell.HighC, 1.seconds)))
        val second = customSong("Second", listOf(Strike(Bell.G, 0.seconds)))

        custom.add(first)
        custom.add(second)

        assertEquals(listOf(second, first), custom.songs.value)
        assertEquals(listOf(second, first), CustomSongs(storage).songs.value)
    }

    @Test
    fun startsEmpty() = assertEquals(emptyList(), CustomSongs(MapSettings()).songs.value)
}
