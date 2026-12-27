package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.model.Difficulty
import io.github.jacobpeterson.tuneschool.model.Songs
import io.github.jacobpeterson.tuneschool.model.difficulty
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SongChoicesTest {
    private val twinkle = Songs.twinkleTwinkle
    private val kinds = SongKinds(favorites = listOf(twinkle.title), popular = emptyList())

    private fun choose(choices: SongChoices) = choices.choose(Songs.all, kinds)

    @Test
    fun everySongIsListedInItsUsualOrderAtFirst() {
        assertTrue(SongChoices().isDefault)
        assertEquals(Songs.all, choose(SongChoices()))
    }

    @Test
    fun onlyChosenDifficultiesAreListed() {
        val chosen = setOf(Difficulty.VeryEasy, Difficulty.VeryHard)

        assertEquals(chosen, choose(SongChoices(difficulties = chosen)).map { it.difficulty }.toSet())
    }

    @Test
    fun aSongIsListedWhenItIsOfAnyChosenKind() {
        val hymns = choose(SongChoices(kinds = setOf(SongKind.Hymn)))

        assertEquals(
            hymns.toSet() + twinkle,
            choose(SongChoices(kinds = setOf(SongKind.Hymn, SongKind.Favorite))).toSet(),
        )
    }

    @Test
    fun differentFiltersMustAllMatch() {
        val songs = choose(SongChoices(kinds = setOf(SongKind.Classical), mostBells = 5))

        assertTrue(songs.isNotEmpty())
        assertTrue(songs.all { SongKind.Classical in kinds.of(it) && it.bells.size <= 5 })
    }

    @Test
    fun difficultyClimbsWhenEasiestComeFirst() {
        val levels = choose(SongChoices(SongOrder.EasiestFirst)).map { it.difficulty }

        assertEquals(levels.sorted(), levels)
        assertEquals(levels.reversed(), choose(SongChoices(SongOrder.HardestFirst)).map { it.difficulty })
    }

    @Test
    fun aPopularSongIsNotAlsoTraditional() {
        val popular = SongKinds(favorites = emptyList(), popular = listOf(twinkle.title))

        assertEquals(setOf(SongKind.Popular), popular.of(twinkle))
        assertEquals(setOf(SongKind.Favorite, SongKind.Traditional), kinds.of(twinkle))
    }
}
