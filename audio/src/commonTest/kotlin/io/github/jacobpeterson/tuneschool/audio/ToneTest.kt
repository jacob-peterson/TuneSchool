package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Songs
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ToneTest {
    private val backing =
        Songs.all
            .flatMap { song -> song.backing.map { it.sound } }
            .distinct()
            .map { it.tone() }

    private fun List<Short>.loudest() = maxOf { abs(it.toInt()) }

    @Test
    fun pitchesAreTunedToConcertPitch() {
        assertEquals(440.0, frequencyOf(Bell.A.midiPitch))
        assertEquals(261.63, frequencyOf(Bell.LowC.midiPitch), absoluteTolerance = 0.01)
        assertEquals(130.81, frequencyOf(48), absoluteTolerance = 0.01)
    }

    @Test
    fun everyToneFadesWithoutClicking() {
        val tones = Bell.entries.map { it.tone() } + backing
        for (tone in tones) {
            assertTrue(tone.takeLast(tone.size / 10).loudest() < tone.take(tone.size / 10).loudest() / 10)
            assertTrue(abs(tone.first().toInt()) < 50 && abs(tone.last().toInt()) < 50)
        }
    }

    @Test
    fun bellsStandOutAboveTheBacking() {
        assertTrue(Bell.entries.minOf { it.tone().loudness() } > 2 * backing.maxOf { it.loudness() })
    }

    @Test
    fun aBellAndTheBackingTogetherDoNotDistort() {
        val bell = Bell.entries.maxOf { it.tone().toList().loudest() }
        val behind = backing.maxOf { it.toList().loudest() }

        assertTrue(bell + behind < Short.MAX_VALUE, "$bell + $behind")
    }

    /** The average level of the first moments, which is closer to what an ear hears than the peak is. */
    private fun ShortArray.loudness() = sqrt(take(SAMPLE_RATE / 3).map { it.toDouble().pow(2) }.average())
}
