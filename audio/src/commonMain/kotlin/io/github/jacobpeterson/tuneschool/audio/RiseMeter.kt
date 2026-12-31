package io.github.jacobpeterson.tuneschool.audio

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val HOPS_PER_WINDOW = 8
private const val HOPS_PER_SNIPPET = 2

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
    val latest: Snippet,
    val lowestBin: Int,
    val radiansPerBin: Double,
) {
    val spectrum = FloatArray(after.size) { (after[it] - before[it]).coerceAtLeast(0f) }

    /** Pitches that were already loud count for less, as a bell that rings on wavers but a strike starts anew. */
    val news = FloatArray(after.size) { if (spectrum[it] > 0) spectrum[it] * spectrum[it] / after[it] else 0f }
    val level: Float = spectrum.magnitude
}

/** The newest [samples], too few to tell close pitches apart but enough to follow known ones. */
internal class Snippet(
    val samples: FloatArray,
    val start: Long,
)

/** Turns sound, in pieces of any length, into a steady run of [Rise]s. */
internal class RiseMeter(
    private val sampleRate: Int,
) {
    private val meter = SpectrumMeter(sampleRate)
    private val hop = meter.windowSize / HOPS_PER_WINDOW
    private val sound = FloatArray(meter.windowSize)
    private val spectra = ArrayDeque<FloatArray>()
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
        if (spectra.size <= HOPS_PER_WINDOW) return null
        val earlier = spectra.removeFirst()
        val start = ((heard - sound.size + HOPS_TO_FULL_WINDOW * hop).toDouble() / sampleRate).seconds
        return Rise(start, before = earlier, after = later, latestSnippet(), meter.lowestBin, meter.radiansPerBin)
    }

    private fun latestSnippet(): Snippet {
        val start = heard - HOPS_PER_SNIPPET * hop
        return Snippet(FloatArray(HOPS_PER_SNIPPET * hop) { sound[((start + it) % sound.size).toInt()] }, start)
    }
}
