package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.parseSong
import kotlin.test.Test
import kotlin.test.assertEquals

class NoteShareTest {
    private val song = parseSong("Test", beatsPerMinute = 60, melody = "C D E F G A B c")

    private fun kept(share: NoteShare) = song.keeping(share).notes.map { song.notes.indexOf(it) }

    @Test
    fun spreadsTheNotesEvenly() {
        assertEquals(listOf(0, 4), kept(NoteShare.Quarter))
        assertEquals(listOf(0, 2, 4, 6), kept(NoteShare.Half))
        assertEquals(listOf(0, 2, 3, 4, 6, 7), kept(NoteShare.ThreeQuarters))
        assertEquals(song, song.keeping(NoteShare.All))
    }

    @Test
    fun keepsTheFirstNoteOfTheShortestSong() {
        val oneNote = parseSong("Test", beatsPerMinute = 60, melody = "C")

        assertEquals(oneNote, oneNote.keeping(NoteShare.Quarter))
    }
}
