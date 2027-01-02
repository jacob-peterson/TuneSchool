package io.github.jacobpeterson.tuneschool.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class BackingTest {
    private fun song(
        melody: String,
        meter: Meter,
        chords: String,
        pickup: Double = 0.0,
    ) = parseSong("Test", beatsPerMinute = 60, melody, meter, pickup, chords)

    @Test
    fun playsBassThenStrumsInEachMeasure() {
        val song = song("C4", Meter.TwoFour, "C G7")

        val c = BackingSound(listOf(55, 60, 64, 67), Drum.Brush)
        val g7 = BackingSound(listOf(55, 59, 65, 67), Drum.Brush)
        val expected =
            listOf(BackingSound(listOf(48), Drum.Kick), c, BackingSound(listOf(43), Drum.Kick), g7)
        val tune = song.backing.filter { it.start >= Duration.ZERO }
        assertEquals(expected, tune.map { it.sound })
        assertEquals(List(4) { it.seconds }, tune.map { it.start })
    }

    @Test
    fun aDotSplitsAMeasureBetweenTwoChords() {
        val split = song("C4", Meter.FourFour, "C.F").backing.groupBy { it.start < 2.seconds }

        assertEquals(song("C4", Meter.FourFour, "C").backing.filter { it.start < 2.seconds }, split[true])
        assertEquals(song("C4", Meter.FourFour, "F").backing.filter { it.start >= 2.seconds }, split[false])
    }

    @Test
    fun playsTheFirstChordThroughTheLeadInAndThePickup() {
        val song = song("C C3", Meter.ThreeFour, "F G", pickup = 1.0)

        val (bass, strum) = song("C3", Meter.ThreeFour, "F").backing.filter { it.start >= Duration.ZERO }
        val intro = listOf(strum, strum, bass, strum, strum).map { it.sound }
        assertEquals(List(8) { (it - 4).seconds }, song.backing.map { it.start })
        assertEquals(intro, song.backing.take(5).map { it.sound })
    }

    @Test
    fun theIntroNeverOpensOnABeatThatHurriesIntoTheNext() {
        for (song in Songs.lessons + Songs.all) {
            val (first, second, third) = song.backing.map { it.start }
            assertTrue(second - first >= third - second - 1.milliseconds, song.title)
        }
    }

    @Test
    fun aVerySlowSongHasNoRoomForAnIntro() {
        val song = parseSong("Test", beatsPerMinute = 10, "C4", Meter.FourFour, chords = "C")

        assertEquals(Duration.ZERO, song.backing.first().start)
    }

    @Test
    fun aPlusSignHoldsAMeasureForExtraBeats() {
        val song = song("C8", Meter.TwoFour, "C+0.5 G7+1 C")

        val starts = song.backing.map { it.start }.filter { it >= Duration.ZERO }
        assertEquals(listOf(0.0, 1.0, 2.5, 3.5, 5.5, 6.5).map { it.seconds }, starts)
    }

    @Test
    fun rejectsChordsItCannotRead() {
        for (chords in listOf("H", "Cx", "C..G", "C+", "")) {
            assertFailsWith<IllegalArgumentException>("\"$chords\"") { song("C", Meter.TwoFour, chords) }
        }
    }

    @Test
    fun everySongHasABackingTrackFromTheLeadInToItsFinalMeasure() {
        for (song in Songs.lessons + Songs.all) {
            assertTrue(song.backing.first().start in -LeadIn..-LeadIn + 1.seconds, song.title)
            assertTrue(song.backing.last().start >= song.duration - 4.seconds, song.title)
        }
    }
}
