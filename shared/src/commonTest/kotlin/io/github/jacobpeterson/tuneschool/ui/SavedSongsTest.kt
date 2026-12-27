package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.MapSettings
import io.github.jacobpeterson.tuneschool.model.Songs
import kotlin.test.Test
import kotlin.test.assertEquals

class SavedSongsTest {
    private val storage = MapSettings()
    private val saved = SavedSongs(storage)

    @Test
    fun startsEmpty() = assertEquals(SavedTitles(emptyList(), emptyList()), saved.titles.value)

    @Test
    fun putsTheNewestRecentFirstWithoutRepeats() {
        listOf(Songs.odeToJoy, Songs.jingleBells, Songs.odeToJoy).forEach(saved::addRecent)

        assertEquals(listOf("Ode to Joy", "Jingle Bells"), saved.titles.value.recents)
    }

    @Test
    fun keepsOnlyTheLastTenRecents() {
        val opened = Songs.all.take(12)
        opened.forEach(saved::addRecent)

        assertEquals(opened.takeLast(10).reversed().map { it.title }, saved.titles.value.recents)
    }

    @Test
    fun togglesAFavorite() {
        saved.toggleFavorite(Songs.odeToJoy)
        saved.toggleFavorite(Songs.jingleBells)
        assertEquals(listOf("Jingle Bells", "Ode to Joy"), saved.titles.value.favorites)

        saved.toggleFavorite(Songs.jingleBells)
        assertEquals(listOf("Ode to Joy"), saved.titles.value.favorites)
    }

    @Test
    fun remembersAfterARestart() {
        saved.addRecent(Songs.odeToJoy)
        saved.toggleFavorite(Songs.jingleBells)

        assertEquals(saved.titles.value, SavedSongs(storage).titles.value)
    }

    @Test
    fun renamesAndForgetsASongEverywhere() {
        listOf(Songs.odeToJoy, Songs.jingleBells).forEach(saved::addRecent)
        saved.toggleFavorite(Songs.jingleBells)

        saved.rename("Jingle Bells", "Sleigh Song")
        assertEquals(SavedTitles(listOf("Sleigh Song", "Ode to Joy"), listOf("Sleigh Song")), saved.titles.value)

        saved.forget(Songs.jingleBells.copy(title = "Sleigh Song"))
        assertEquals(SavedTitles(listOf("Ode to Joy"), emptyList()), saved.titles.value)
        assertEquals(saved.titles.value, SavedSongs(storage).titles.value)
    }
}
