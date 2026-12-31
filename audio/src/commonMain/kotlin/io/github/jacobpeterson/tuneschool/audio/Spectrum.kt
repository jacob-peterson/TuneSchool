package io.github.jacobpeterson.tuneschool.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

private const val LOWEST_FREQUENCY = 200
private const val HIGHEST_FREQUENCY = 6_000
private const val WINDOWS_PER_SECOND = 10

/** Measures how loud each pitch in a window of sound is, for the pitches a small bell can make. */
internal class SpectrumMeter(
    sampleRate: Int,
) {
    /** A power of two that lasts just under a tenth of a second, long enough to tell neighboring bells apart. */
    val windowSize = (sampleRate / WINDOWS_PER_SECOND).takeHighestOneBit()
    val radiansPerBin = 2 * PI / windowSize
    val lowestBin = LOWEST_FREQUENCY * windowSize / sampleRate
    private val highestBin = (HIGHEST_FREQUENCY * windowSize / sampleRate).coerceAtMost(windowSize / 2 - 1)
    private val fade = FloatArray(windowSize) { ((1 - cos(2 * PI * it / windowSize)) / 2).toFloat() }
    private val cosines = FloatArray(windowSize / 2) { cos(2 * PI * it / windowSize).toFloat() }
    private val sines = FloatArray(windowSize / 2) { sin(2 * PI * it / windowSize).toFloat() }
    private val bitReversed =
        IntArray(windowSize).also { for (i in 1 until windowSize) it[i] = it[i / 2] / 2 + i % 2 * windowSize / 2 }
    private val real = FloatArray(windowSize)
    private val imaginary = FloatArray(windowSize)

    /** A pure tone measures its own amplitude at its pitch. The window starts at [start] in the circular [sound]. */
    fun measure(
        sound: FloatArray,
        start: Int,
    ): FloatArray {
        for (i in 0 until windowSize) {
            val place = bitReversed[i]
            real[place] = sound[(start + i) % sound.size] * fade[i]
            imaginary[place] = 0f
        }
        transform()
        val scale = 2 / fade.sum()
        return FloatArray(highestBin - lowestBin + 1) {
            scale * hypot(real[lowestBin + it], imaginary[lowestBin + it])
        }
    }

    /** A fast Fourier transform of samples already in bit-reversed order. */
    private fun transform() {
        var half = 1
        while (half < windowSize) {
            for (block in 0 until windowSize step half * 2) {
                for (i in 0 until half) combine(block + i, block + i + half, turn = i * (windowSize / 2 / half))
            }
            half *= 2
        }
    }

    private fun combine(
        a: Int,
        b: Int,
        turn: Int,
    ) {
        val turnedReal = real[b] * cosines[turn] + imaginary[b] * sines[turn]
        val turnedImaginary = imaginary[b] * cosines[turn] - real[b] * sines[turn]
        real[b] = real[a] - turnedReal
        imaginary[b] = imaginary[a] - turnedImaginary
        real[a] += turnedReal
        imaginary[a] += turnedImaginary
    }
}

internal infix fun FloatArray.dot(other: FloatArray): Float {
    var sum = 0f
    for (i in indices) sum += this[i] * other[i]
    return sum
}

internal val FloatArray.magnitude: Float get() = sqrt(this dot this)
