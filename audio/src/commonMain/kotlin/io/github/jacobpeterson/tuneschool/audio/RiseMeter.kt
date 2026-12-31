package io.github.jacobpeterson.tuneschool.audio

import kotlin.math.exp
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

private const val WINDOWS_PER_SECOND = 10
private const val HOPS_PER_WINDOW = 8
private const val HOPS_PER_MOMENT = 2
private const val RING_FADE_PER_SECOND = 0.5

/** A ring fades, so its rise peaks this long before a whole window has passed. */
private const val HOPS_TO_FULL_WINDOW = 2

/**
 * What got louder between one window of sound and the next, which leaves out bells that are still ringing.
 *
 * A strike makes the biggest rise once a whole window has passed, so [at] is close to the start of the later window.
 */
internal class Rise(
    val at: Duration,
    val before: FloatArray,
    val after: FloatArray,
    /** Quick measures from just before the rise to its end, each too short to tell close pitches apart. */
    val moments: List<FloatArray>,
) {
    val spectrum = FloatArray(after.size) { (after[it] - before[it]).coerceAtLeast(0f) }

    /** Pitches that were already loud count for less, as a bell that rings on wavers but a strike starts anew. */
    val news = FloatArray(after.size) { if (spectrum[it] > 0) spectrum[it] * spectrum[it] / after[it] else 0f }
    val level: Float = spectrum.magnitude

    /** How much of this can still be ringing at a later [time]. */
    fun shareLeftAt(time: Duration): Float =
        exp(-RING_FADE_PER_SECOND * (time - at).toDouble(DurationUnit.SECONDS)).toFloat()
}

/** Turns sound, in pieces of any length, into a steady run of [Rise]s. */
internal class RiseMeter(
    private val sampleRate: Int,
) {
    /** Lasts just under a tenth of a second, long enough to tell neighboring bells apart. */
    private val windowSize = (sampleRate / WINDOWS_PER_SECOND).takeHighestOneBit()
    private val hop = windowSize / HOPS_PER_WINDOW
    private val momentSize = hop * HOPS_PER_MOMENT
    private val meter = SpectrumMeter(sampleRate, windowSize)
    private val momentMeter = SpectrumMeter(sampleRate, momentSize)
    private val sound = FloatArray(windowSize)
    private val spectra = ArrayDeque<FloatArray>()
    private val moments = ArrayDeque<FloatArray>()
    private var heard = 0L

    fun hear(
        samples: FloatArray,
        onRise: (Rise) -> Unit,
    ) {
        for (sample in samples) {
            sound[(heard++ % sound.size).toInt()] = sample
            if (heard >= sound.size && heard % hop == 0L) measureRise()?.let(onRise)
        }
    }

    private fun measureRise(): Rise? {
        val later = meter.measure(sound, start = (heard % sound.size).toInt())
        spectra.addLast(later)
        moments.addLast(momentMeter.measure(sound, start = ((heard - momentSize) % sound.size).toInt()))
        if (moments.size > HOPS_PER_WINDOW + HOPS_PER_MOMENT) moments.removeFirst()
        if (spectra.size <= HOPS_PER_WINDOW) return null
        val earlier = spectra.removeFirst()
        val start = ((heard - sound.size + HOPS_TO_FULL_WINDOW * hop).toDouble() / sampleRate).seconds
        return Rise(start, before = earlier, after = later, moments.toList())
    }
}
