package io.github.jacobpeterson.tuneschool.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class SongNotationTest {
    @Test
    fun placesNotesOneAfterAnother() {
        val song = parseSong("Test", beatsPerMinute = 60, melody = "C G2 c0.5")

        val expected =
            listOf(
                Note(Bell.LowC, start = 0.seconds, length = 1.seconds),
                Note(Bell.G, start = 1.seconds, length = 2.seconds),
                Note(Bell.HighC, start = 3.seconds, length = 500.milliseconds),
            )
        assertEquals(expected, song.notes)
        assertEquals(3500.milliseconds, song.duration)
    }

    @Test
    fun restsTakeTimeButRingNothing() {
        val song = parseSong("Test", beatsPerMinute = 120, melody = "C -2 D")

        assertEquals(listOf(Bell.LowC, Bell.D), song.notes.map { it.bell })
        assertEquals(1500.milliseconds, song.notes.last().start)
    }

    @Test
    fun listsEachBellOnceFromLowToHigh() {
        val song = parseSong("Test", beatsPerMinute = 60, melody = "c G C G")

        assertEquals(listOf(Bell.LowC, Bell.G, Bell.HighC), song.bells)
    }

    @Test
    fun rejectsMelodiesItCannotRead() {
        for (melody in listOf("", "H", "Cx", "C0", "C-1", "-4")) {
            assertFailsWith<IllegalArgumentException>("\"$melody\"") { parseSong("Test", 60, melody) }
        }
    }
}
