package io.github.jacobpeterson.tuneschool.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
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

        val expected =
            List(25) { Genre.Lesson } + List(11) { Genre.Classical } + List(16) { Genre.Hymn } +
                List(5) { Genre.Christmas }

        assertEquals(expected, genres.takeWhile { it != null })
        assertEquals(expected.size, genres.count { it != null })
    }

    @Test
    fun lessonsStayInOrderAndEachHasAGoal() {
        val lessons = Songs.all.filter { it.genre == Genre.Lesson }

        assertEquals((1..25).toList(), lessons.map { it.title.substringBefore('.').toInt() })
        assertTrue(lessons.none { it.goal.isNullOrBlank() })
    }

    @Test
    fun lessonsAddOneBellAtATimeUntilAllAreKnown() {
        val lessons = Songs.all.filter { it.genre == Genre.Lesson }
        val known = lessons.runningFold(emptySet<Bell>()) { bells, lesson -> bells + lesson.bells }

        assertTrue(known.zipWithNext().all { (before, after) -> after.size - before.size <= 1 })
        assertEquals(Bell.entries.toSet(), known.last())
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
