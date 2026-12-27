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
                .filterNot { it.isClassical }
                .map { it.scale }
                .distinct(),
        )
    }

    @Test
    fun classicalPiecesComeTogetherAtTheStart() {
        val classical = Songs.all.takeWhile { it.isClassical }

        assertEquals(11, classical.size)
        assertEquals(classical, Songs.all.filter { it.isClassical })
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
