package io.github.jacobpeterson.tuneschool.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class SongsTest {
    @Test
    fun twinkleTwinkleHasSixLinesOfSevenNotes() {
        val song = Songs.twinkleTwinkle

        assertEquals(6 * 7, song.notes.size)
        assertEquals(36.seconds, song.duration)
        assertEquals(song.notes.take(14).map { it.bell }, song.notes.takeLast(14).map { it.bell })
    }

    @Test
    fun songsBelongToTheSmallestScaleTheyFit() {
        assertEquals(Scale.CFiveNote, Songs.odeToJoy.scale)
        assertEquals(Scale.CMajor, Songs.twinkleTwinkle.scale)
        assertEquals(Scale.FPentatonic, Songs.oldMacDonald.scale)
    }

    @Test
    fun everyScaleHasSongs() {
        assertEquals(
            Scale.entries,
            Songs.all
                .filter { it.genre == null }
                .map { it.scale }
                .distinct(),
        )
    }

    @Test
    fun songsWithAGenreComeFirst() {
        val genres = Songs.all.map { it.genre }

        val expected = List(11) { Genre.Classical } + List(16) { Genre.Hymn } + List(5) { Genre.Christmas }

        assertEquals(expected, genres.takeWhile { it != null })
        assertEquals(expected.size, genres.count { it != null })
    }

    @Test
    fun noTwoSongsShareATitle() {
        assertEquals(Songs.all.size, Songs.all.distinctBy { it.title }.size)
    }

    @Test
    fun aSongThatEndsAwayFromHomeIsInCMajor() {
        assertEquals(Scale.CMajor, parseSong("Unfinished", beatsPerMinute = 100, melody = "C D E").scale)
    }
}
