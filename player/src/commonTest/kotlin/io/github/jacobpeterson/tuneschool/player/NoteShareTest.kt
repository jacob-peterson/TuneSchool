package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.parseSong
import kotlin.test.Test
import kotlin.test.assertEquals

class NoteShareTest {
    private val song = parseSong("Test", beatsPerMinute = 60, melody = "C D E F G A B c")

    private fun kept(share: NoteShare) = song.notesToShow(share).map { song.notes.indexOf(it) }

    @Test
    fun spreadsTheNotesEvenly() {
        assertEquals(listOf(0, 4), kept(NoteShare.Quarter))
        assertEquals(listOf(0, 2, 4, 6), kept(NoteShare.Half))
        assertEquals(listOf(0, 2, 3, 4, 6, 7), kept(NoteShare.ThreeQuarters))
        assertEquals(song.notes, song.notesToShow(NoteShare.All))
    }

    @Test
    fun keepsTheFirstNoteOfTheShortestSong() {
        val oneNote = parseSong("Test", beatsPerMinute = 60, melody = "C")

        assertEquals(oneNote.notes, oneNote.notesToShow(NoteShare.Quarter))
    }

    @Test
    fun leavesOutHiddenBells() {
        val shown = song.notesToShow(NoteShare.Half, hiddenBells = setOf(Bell.E, Bell.HighC))

        assertEquals(listOf(Bell.LowC, Bell.G, Bell.B), shown.map { it.bell })
        assertEquals(emptyList(), song.notesToShow(NoteShare.All, Bell.entries.toSet()))
    }
}
