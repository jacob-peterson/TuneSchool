package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BellToneTest {
    @Test
    fun bellsAreTunedToConcertPitch() {
        assertEquals(440.0, Bell.A.frequency)
        assertEquals(261.63, Bell.LowC.frequency, absoluteTolerance = 0.01)
        assertEquals(Bell.LowC.frequency * 2, Bell.HighC.frequency, absoluteTolerance = 0.001)
    }

    @Test
    fun everyBellIsLoudAtFirstAndSilentAtBothEnds() {
        for (bell in Bell.entries) {
            val tone = bell.tone()
            val firstTenth = tone.take(tone.size / 10).maxOf { abs(it.toInt()) }
            val lastTenth = tone.takeLast(tone.size / 10).maxOf { abs(it.toInt()) }

            assertTrue(firstTenth > Short.MAX_VALUE / 4, "$bell is too quiet")
            assertTrue(lastTenth < firstTenth / 10, "$bell does not fade")
            assertTrue(abs(tone.first().toInt()) < 50 && abs(tone.last().toInt()) < 50, "$bell clicks")
        }
    }
}
