package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.MapSettings
import io.github.jacobpeterson.tuneschool.model.Songs
import io.github.jacobpeterson.tuneschool.player.Score
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BestScoresTest {
    private val storage = MapSettings()
    private val best = BestScores(storage)

    private fun score(
        points: Int,
        stars: Int,
    ) = Score(points, stars, streak = 0, longestStreak = 0, timings = emptyList())

    @Test
    fun keepsOnlyABetterScore() {
        assertTrue(best.add(Songs.odeToJoy, score(5000, 2)))
        assertFalse(best.add(Songs.odeToJoy, score(4000, 1)))
        assertEquals(BestScore(5000, 2), best.byTitle.value["Ode to Joy"])

        assertTrue(best.add(Songs.odeToJoy, score(9000, 3)))
        assertEquals(BestScore(9000, 3), best.byTitle.value["Ode to Joy"])
    }

    @Test
    fun silenceIsNotABest() {
        assertFalse(best.add(Songs.odeToJoy, score(0, 0)))
        assertTrue(best.byTitle.value.isEmpty())
    }

    @Test
    fun remembersAfterARestart() {
        best.add(Songs.odeToJoy, score(5000, 2))
        best.add(Songs.jingleBells, score(7000, 3))

        assertEquals(best.byTitle.value, BestScores(storage).byTitle.value)
    }

    @Test
    fun followsARenamedSongAndForgetsADeletedOne() {
        best.add(Songs.odeToJoy, score(5000, 2))

        best.rename("Ode to Joy", "My Ode")
        assertEquals(mapOf("My Ode" to BestScore(5000, 2)), best.byTitle.value)

        best.forget(Songs.odeToJoy.copy(title = "My Ode"))
        assertTrue(BestScores(storage).byTitle.value.isEmpty())
    }
}
