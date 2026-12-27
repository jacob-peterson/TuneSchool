package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.parseSong
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration

class FallingNotesTest {
    private val song = parseSong("Test", beatsPerMinute = 60, melody = "C D C G4 A")

    @Test
    fun notesFallFromTheTopToTheLine() {
        assertEquals(listOf(FallingNote(Bell.LowC, 0f)), song.fallingNotes(-FallTime))
        assertEquals(listOf(FallingNote(Bell.LowC, 0.5f)), song.fallingNotes(-FallTime / 2).take(1))
    }

    @Test
    fun aNoteLeavesTheAirWhenItIsStruck() {
        assertEquals(listOf(Bell.D, Bell.LowC, Bell.G), song.fallingNotes(Duration.ZERO).map { it.bell })
    }

    @Test
    fun onlyTheStruckBellGlowsAndItFades() {
        assertEquals(0f, song.glow(Bell.LowC, -FallTime))
        assertEquals(1f, song.glow(Bell.LowC, Duration.ZERO))
        assertEquals(0.5f, song.glow(Bell.LowC, GlowTime / 2))
        assertEquals(0f, song.glow(Bell.LowC, GlowTime * 2))
        assertEquals(0f, song.glow(Bell.D, Duration.ZERO))
    }
}
