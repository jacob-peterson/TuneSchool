package io.github.jacobpeterson.tuneschool.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class StaffNotationTest {
    private fun staff(
        melody: String,
        chords: String,
        meter: Meter = Meter.FourFour,
        pickup: Double = 0.0,
    ) = parseSong("Test", beatsPerMinute = 60, melody, meter, pickup, chords).onStaff()

    @Test
    fun everyLengthHasItsOwnShape() {
        val values = staff("C4 D3 E F2 G1.5 A0.5 B0.75 c0.25 C", "C C C C").map { it.value }

        assertEquals(
            listOf(
                NoteValue.Whole,
                NoteValue.DottedHalf,
                NoteValue.Quarter,
                NoteValue.Half,
                NoteValue.DottedQuarter,
                NoteValue.Eighth,
                NoteValue.DottedEighth,
                NoteValue.Sixteenth,
                NoteValue.Quarter,
            ),
            values,
        )
    }

    @Test
    fun aNoteHeldOverABarLineIsTied() =
        assertEquals(
            listOf(
                StaffNote(Bell.LowC, 0.seconds, NoteValue.DottedHalf),
                StaffNote(Bell.LowC, 3.seconds, NoteValue.DottedHalf, tiedFrom = 0.seconds),
            ),
            staff("C6", "C C", Meter.ThreeFour),
        )

    @Test
    fun silenceIsWrittenAsRests() =
        assertEquals(
            listOf(
                StaffNote(Bell.LowC, 0.seconds, NoteValue.Quarter),
                StaffRest(1.seconds, NoteValue.Half),
                StaffRest(3.seconds, NoteValue.Quarter),
                StaffNote(Bell.G, 4.seconds, NoteValue.Whole),
            ),
            staff("C -3 G4", "C C"),
        )

    @Test
    fun barLinesComeAfterThePickupAndAnyHeldMeasure() {
        val song = parseSong("Test", 60, "C D4 E4.5 F4", Meter.FourFour, pickup = 1.0, chords = "C C+0.5 C")

        assertEquals(listOf(1000, 5000, 9500).map { it.milliseconds }, song.rhythm?.measures)
    }

    @Test
    fun everyNoteOfEverySongIsOnTheStaffWhenItIsDue() {
        for (song in Lessons.all + Songs.all) {
            val struck = song.onStaff().filterIsInstance<StaffNote>().filter { it.tiedFrom == null }

            assertEquals(song.notes.map { it.bell }, struck.map { it.bell }, song.title)
            assertTrue(
                song.notes.zip(struck).all { (note, symbol) ->
                    (note.start - symbol.start).absoluteValue <
                        1.milliseconds
                },
                song.title,
            )
        }
    }

    @Test
    fun aSongWithoutARhythmStillHasItsNotes() {
        val song = customSong("Mine", listOf(Strike(Bell.LowC, 0.seconds), Strike(Bell.G, 0.7.seconds)))

        assertEquals(listOf(Bell.LowC, Bell.G), song.onStaff().map { (it as StaffNote).bell })
    }
}
