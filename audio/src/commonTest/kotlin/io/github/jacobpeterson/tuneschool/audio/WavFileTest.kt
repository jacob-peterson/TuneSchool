package io.github.jacobpeterson.tuneschool.audio

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class WavFileTest {
    @Test
    fun writesAHeaderThenLittleEndianSamples() {
        val file = wavFile(shortArrayOf(1, -2))

        assertEquals(44 + 4, file.size)
        assertEquals("RIFF", file.decodeToString(0, 4))
        assertEquals("WAVEfmt ", file.decodeToString(8, 16))
        assertEquals("data", file.decodeToString(36, 40))
        assertContentEquals(byteArrayOf(4, 0, 0, 0), file.copyOfRange(40, 44))
        assertContentEquals(byteArrayOf(1, 0, -2, -1), file.copyOfRange(44, 48))
    }

    @Test
    fun samplesComeBackFromTheFile() {
        val samples = shortArrayOf(0, 1, -1, 255, -256, Short.MAX_VALUE, Short.MIN_VALUE)

        assertContentEquals(samples, samplesIn(wavFile(samples)))
    }
}
