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
        assertTrue(best.add(Songs.odeToJoy, Level.Hard, score(5000, 2)))
        assertFalse(best.add(Songs.odeToJoy, Level.Hard, score(4000, 1)))
        assertEquals(BestScore(5000, 2), best.byTitle.value["Ode to Joy"]?.get(Level.Hard))

        assertTrue(best.add(Songs.odeToJoy, Level.Hard, score(9000, 3)))
        assertEquals(BestScore(9000, 3), best.byTitle.value["Ode to Joy"]?.get(Level.Hard))
    }

    @Test
    fun silenceIsNotABest() {
        assertFalse(best.add(Songs.odeToJoy, Level.Hard, score(0, 0)))
        assertTrue(best.byTitle.value.isEmpty())
    }

    @Test
    fun remembersAfterARestart() {
        best.add(Songs.odeToJoy, Level.Hard, score(5000, 2))
        best.add(Songs.jingleBells, Level.Easy, score(7000, 3))

        assertEquals(best.byTitle.value, BestScores(storage).byTitle.value)
    }

    @Test
    fun followsARenamedSongAndForgetsADeletedOne() {
        best.add(Songs.odeToJoy, Level.Hard, score(5000, 2))

        best.rename("Ode to Joy", "My Ode")
        assertEquals(mapOf("My Ode" to mapOf(Level.Hard to BestScore(5000, 2))), best.byTitle.value)

        best.forget(Songs.odeToJoy.copy(title = "My Ode"))
        assertTrue(BestScores(storage).byTitle.value.isEmpty())
    }

    @Test
    fun keepsABestForEachLevel() {
        assertTrue(best.add(Songs.odeToJoy, Level.Hard, score(5000, 2)))
        assertTrue(best.add(Songs.odeToJoy, Level.Easy, score(4000, 1)))

        assertEquals(
            mapOf(Level.Hard to BestScore(5000, 2), Level.Easy to BestScore(4000, 1)),
            BestScores(storage).byTitle.value["Ode to Joy"],
        )
    }

    @Test
    fun scoresFromBeforeThereWereLevelsAreHard() {
        storage.putString("bestScores", "9270 3 Ode to Joy")

        assertEquals(mapOf(Level.Hard to BestScore(9270, 3)), BestScores(storage).byTitle.value["Ode to Joy"])
    }

    @Test
    fun showsTheMostStarsAndThenTheHardestLevel() {
        fun top(vararg stars: Pair<Level, Int>) = stars.toMap().mapValues { BestScore(0, it.value) }.topStars

        assertEquals(EarnedStars(2, Level.Easy), top(Level.Easy to 2, Level.Medium to 1))
        assertEquals(EarnedStars(2, Level.Medium), top(Level.Easy to 2, Level.Medium to 2, Level.Hard to 1))
        assertEquals(EarnedStars(3, Level.Hard), top(Level.Easy to 3, Level.Medium to 3, Level.Hard to 3))
        assertEquals(null, top())
    }
}
