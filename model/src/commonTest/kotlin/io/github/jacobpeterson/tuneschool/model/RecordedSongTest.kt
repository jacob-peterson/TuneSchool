package io.github.jacobpeterson.tuneschool.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.seconds

class RecordedSongTest {
    private val headers = "title: Two Notes\nrecording: two.wav\nlength: 3.5\n"

    @Test
    fun ringsEachNoteUntilTheNext() {
        val song = parseRecordedSong(headers + "0.5 G  1.25 c\n")

        assertEquals("Two Notes", song.title)
        assertEquals("two.wav", song.recording)
        assertEquals(
            listOf(Note(Bell.G, 0.5.seconds, 0.75.seconds), Note(Bell.HighC, 1.25.seconds, 2.25.seconds)),
            song.notes,
        )
        assertEquals(3.5.seconds, song.duration)
    }

    @Test
    fun rejectsWhatItCannotRead() {
        for (text in listOf("title: No Recording\n0.5 G", headers + "0.5", headers + "soon G", headers + "0.5 H")) {
            assertFailsWith<IllegalArgumentException>(text) { parseRecordedSong(text) }
        }
    }
}
