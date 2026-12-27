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
}
