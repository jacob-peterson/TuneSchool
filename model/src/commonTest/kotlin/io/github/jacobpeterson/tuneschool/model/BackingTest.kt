package io.github.jacobpeterson.tuneschool.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class BackingTest {
    private fun song(
        melody: String,
        meter: Meter,
        chords: String,
        pickup: Double = 0.0,
    ) = parseSong("Test", beatsPerMinute = 60, melody, meter, pickup, chords)

    @Test
    fun playsBassThenChordInEachMeasure() {
        val song = song("C4", Meter.TwoFour, "C G7")

        val expected =
            listOf(
                Pluck(listOf(48), 0.seconds),
                Pluck(listOf(60, 64, 55), 1.seconds),
                Pluck(listOf(43), 2.seconds),
                Pluck(listOf(55, 59, 65), 3.seconds),
            )
        assertEquals(expected, song.backing)
    }

    @Test
    fun aDotSplitsAMeasureBetweenTwoChords() {
        val split = song("C4", Meter.FourFour, "C.F").backing
        val whole = song("C4", Meter.FourFour, "F").backing

        assertEquals(whole.drop(2), split.drop(2))
        assertEquals(listOf(48), split.first().pitches)
    }

    @Test
    fun waitsForThePickupAndStopsWithTheTune() {
        val song = song("C C3", Meter.ThreeFour, "F F", pickup = 1.0)

        assertEquals(listOf(1.seconds, 2.seconds, 3.seconds), song.backing.map { it.start })
    }

    @Test
    fun rejectsChordsItCannotRead() {
        for (chords in listOf("H", "Cx", "C..G", "")) {
            assertFailsWith<IllegalArgumentException>("\"$chords\"") { song("C", Meter.TwoFour, chords) }
        }
    }

    @Test
    fun everySongHasABackingTrackThatLastsToItsFinalMeasure() {
        for (song in Songs.all) {
            assertTrue(song.backing.isNotEmpty(), song.title)
            assertTrue(song.backing.last().start >= song.duration - 4.seconds, song.title)
        }
    }
}
