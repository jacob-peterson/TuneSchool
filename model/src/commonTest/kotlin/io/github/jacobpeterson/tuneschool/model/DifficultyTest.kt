package io.github.jacobpeterson.tuneschool.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DifficultyTest {
    @Test
    fun aFirstSongIsVeryEasy() {
        assertEquals(Difficulty.VeryEasy, Songs.twinkleTwinkle.difficulty)
        assertEquals(1, Songs.twinkleTwinkle.difficulty.level)
    }

    @Test
    fun aSongWithOneNoteIsVeryEasy() {
        assertEquals(Difficulty.VeryEasy, parseSong("Ding", beatsPerMinute = 100, melody = "C").difficulty)
    }

    @Test
    fun playingFasterIsHarder() {
        val levels = listOf(60, 120, 240).map { parseSong("Climb", it, "C D E F G A B c").difficulty }

        assertEquals(levels.distinct().sorted(), levels)
    }

    @Test
    fun repeatingABellIsEasierThanReachingForAnother() {
        val repeated = parseSong("Repeated", beatsPerMinute = 150, melody = "C C C C c c c c")
        val reaching = parseSong("Reaching", beatsPerMinute = 150, melody = "C c C c C c C c")

        assertTrue(repeated.difficulty < reaching.difficulty)
    }

    @Test
    fun everyDifficultyHasSeveralSongs() {
        val counts = Songs.all.groupingBy { it.difficulty }.eachCount()

        assertTrue(Difficulty.entries.all { counts.getOrElse(it) { 0 } >= 5 }, "$counts")
    }
}
