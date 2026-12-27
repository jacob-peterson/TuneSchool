package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.parseSong
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration

class FallingNotesTest {
    private val notes = parseSong("Test", beatsPerMinute = 60, melody = "C D C G4 A").notes

    @Test
    fun notesFallFromTheTopToTheLine() {
        assertEquals(listOf(FallingNote(Bell.LowC, 0f)), notes.fallingNotes(-FallTime))
        assertEquals(listOf(FallingNote(Bell.LowC, 0.5f)), notes.fallingNotes(-FallTime / 2).take(1))
    }

    @Test
    fun aShorterFallStartsLaterAndStillEndsOnTime() {
        assertEquals(emptyList(), notes.fallingNotes(-FallTime, fallTime = FallTime / 2))
        assertEquals(listOf(FallingNote(Bell.LowC, 0f)), notes.fallingNotes(-FallTime / 2, fallTime = FallTime / 2))
        assertEquals(0.5f, notes.fallingNotes(-FallTime / 4, fallTime = FallTime / 2).first().progress)
    }

    @Test
    fun aNoteLeavesTheAirWhenItIsStruck() {
        assertEquals(listOf(Bell.D, Bell.LowC, Bell.G), notes.fallingNotes(Duration.ZERO).map { it.bell })
    }

    @Test
    fun onlyTheStruckBellGlowsAndItFades() {
        assertEquals(0f, notes.glow(Bell.LowC, -FallTime))
        assertEquals(1f, notes.glow(Bell.LowC, Duration.ZERO))
        assertEquals(0.5f, notes.glow(Bell.LowC, GlowTime / 2))
        assertEquals(0f, notes.glow(Bell.LowC, GlowTime * 2))
        assertEquals(0f, notes.glow(Bell.D, Duration.ZERO))
    }
}
