package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.MapSettings
import io.github.jacobpeterson.tuneschool.model.Songs
import io.github.jacobpeterson.tuneschool.player.Score
import io.github.jacobpeterson.tuneschool.player.Speed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProfilesTest {
    private val storage = MapSettings()
    private val threeStars = Score(points = 9000, stars = 3, streak = 0, longestStreak = 0, timings = emptyList())

    private fun Profiles.addAndChoose(name: String) {
        add(name, Animal.Fox)
        choose(all.value.last())
    }

    private fun Profiles.earnStars() = data.value.scores.add(Songs.odeToJoy, Level.Hard, threeStars)

    @Test
    fun theFirstProfileKeepsWhatWasSavedBeforeThereWereProfiles() {
        SavedSongs(storage).toggleFavorite(Songs.odeToJoy)
        BestScores(storage).add(Songs.odeToJoy, Level.Hard, threeStars)

        val data = Profiles(storage).data.value

        assertEquals(listOf("Ode to Joy"), data.songs.titles.value.favorites)
        assertEquals(setOf("Ode to Joy"), data.scores.byTitle.value.keys)
    }

    @Test
    fun eachProfileHasItsOwnStarsSongsAndSettings() {
        val profiles = Profiles(storage)
        val first = profiles.current.value
        profiles.earnStars()
        profiles.data.value.songs
            .addRecent(Songs.odeToJoy)
        profiles.data.value.settings
            .update { it.copy(speed = Speed(50)) }

        profiles.addAndChoose("Kid")

        val data = profiles.data.value
        assertTrue(
            data.scores.byTitle.value
                .isEmpty(),
        )
        assertEquals(SavedTitles(emptyList(), emptyList()), data.songs.titles.value)
        assertEquals(LessonSettings(), data.settings.current.value)

        profiles.choose(first)
        assertEquals(setOf("Ode to Joy"), profiles.data.value.scores.byTitle.value.keys)
    }

    @Test
    fun remembersEveryoneAndWhoPlayedLast() {
        val profiles = Profiles(storage)
        profiles.addAndChoose("Mary Ann")
        profiles.earnStars()
        profiles.change(profiles.current.value.copy(animal = Animal.Dragon))

        val restarted = Profiles(storage)

        assertEquals(profiles.all.value, restarted.all.value)
        assertEquals(Profile(2, "Mary Ann", Animal.Dragon), restarted.current.value)
        assertEquals(setOf("Ode to Joy"), restarted.data.value.scores.byTitle.value.keys)
    }

    @Test
    fun deletingAProfileErasesOnlyWhatItSaved() {
        val profiles = Profiles(storage)
        val first = profiles.current.value
        profiles.earnStars()
        profiles.addAndChoose("Kid")
        profiles.earnStars()
        val kid = profiles.current.value

        profiles.delete(kid)
        assertEquals(first, profiles.current.value)
        assertEquals(setOf("Ode to Joy"), profiles.data.value.scores.byTitle.value.keys)

        profiles.addAndChoose("New kid")
        assertTrue(
            profiles.data.value.scores.byTitle.value
                .isEmpty(),
        )

        profiles.delete(first)
        assertTrue(BestScores(storage).byTitle.value.isEmpty())
    }

    @Test
    fun theOnlyProfileStays() {
        val profiles = Profiles(storage)

        profiles.delete(profiles.current.value)

        assertEquals(1, profiles.all.value.size)
    }

    @Test
    fun aRenamedOrDeletedSongIsFollowedInEveryProfile() {
        val profiles = Profiles(storage)
        val first = profiles.current.value
        profiles.earnStars()
        profiles.addAndChoose("Kid")

        profiles.renameSong("Ode to Joy", "My Ode")
        profiles.choose(first)
        assertEquals(setOf("My Ode"), profiles.data.value.scores.byTitle.value.keys)

        profiles.forgetSong(Songs.odeToJoy.copy(title = "My Ode"))
        assertTrue(
            profiles.data.value.scores.byTitle.value
                .isEmpty(),
        )
    }
}
