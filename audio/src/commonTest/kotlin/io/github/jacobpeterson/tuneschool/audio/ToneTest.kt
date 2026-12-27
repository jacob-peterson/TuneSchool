package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ToneTest {
    private val strings = listOf(listOf(48), listOf(55, 60, 64)).map(::pluckTone)

    private fun List<Short>.loudest() = maxOf { abs(it.toInt()) }

    @Test
    fun pitchesAreTunedToConcertPitch() {
        assertEquals(440.0, frequencyOf(Bell.A.midiPitch))
        assertEquals(261.63, frequencyOf(Bell.LowC.midiPitch), absoluteTolerance = 0.01)
        assertEquals(130.81, frequencyOf(48), absoluteTolerance = 0.01)
    }

    @Test
    fun everyToneFadesWithoutClicking() {
        val tones = Bell.entries.map { it.tone() } + strings
        for (tone in tones) {
            assertTrue(tone.takeLast(tone.size / 10).loudest() < tone.take(tone.size / 10).loudest() / 10)
            assertTrue(abs(tone.first().toInt()) < 50 && abs(tone.last().toInt()) < 50)
        }
    }

    @Test
    fun bellsStandOutAboveTheStrings() {
        val quietestBell = Bell.entries.minOf { it.tone().toList().loudest() }
        val loudestString = strings.maxOf { it.toList().loudest() }

        assertTrue(quietestBell > loudestString * 3 / 2)
    }
}
