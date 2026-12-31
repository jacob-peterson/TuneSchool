package io.github.jacobpeterson.tuneschool.audio

import kotlin.math.roundToInt

private const val SEPARATOR = ";"
private const val SAVED_PRECISION = 10_000f
private const val FAINTEST_PITCH = 0.05f
private const val MAIN_PITCHES = 4
private const val FAINTEST_MAIN_PITCH = 0.15f

/** What one real bell sounds like, to know it by when it rings again. */
class BellSound internal constructor(
    private val spectrum: FloatArray,
    internal val mainPitches: List<Pitch>,
    /** Sound with any other sample rate can't be compared with this. */
    val sampleRate: Int,
) {
    internal constructor(rise: Rise, sampleRate: Int) : this(
        FloatArray(rise.spectrum.size) { rise.spectrum[it] / rise.level },
        rise.mainPitches(),
        sampleRate,
    )

    /** Everything about this sound on one line, for [parseBellSound] to read. */
    fun toText(): String =
        listOf(
            sampleRate,
            mainPitches.joinToString(" ") { "${it.radiansPerSample} ${it.level}" },
            spectrum.joinToString(" ") { "${(it * SAVED_PRECISION).roundToInt()}" },
        ).joinToString(SEPARATOR)

    /** How much of all that sounds at the end of [rise] is at the pitches of this bell, whichever faded first. */
    internal fun shareAfter(rise: Rise): Float = shareOf(rise.after)

    /** How much of [sounding] is at the pitches of this bell, whatever their balance. */
    internal fun shareOf(sounding: FloatArray): Float {
        val faintest = spectrum.max() * FAINTEST_PITCH
        val atItsPitches = FloatArray(spectrum.size) { if (spectrum[it] >= faintest) sounding[it] else 0f }
        return (atItsPitches dot atItsPitches) / (sounding dot sounding)
    }

    /** How loud a new strike of this bell could be in [rise]. */
    internal fun levelIn(rise: Rise): Float = spectrum dot rise.news

    /** How loud this bell still is at the end of [rise]. */
    internal fun levelAfter(rise: Rise): Float = spectrum dot rise.after

    /**
     * How alike this bell and the whole [rise] are, up to 1 for the same sound at any volume.
     *
     * Striking a bell that still rings adds little to its loudest pitches, so less is expected of those.
     */
    internal fun likenessTo(rise: Rise): Float {
        val level = spectrum dot rise.spectrum
        if (level <= 0) return 0f
        val expected =
            FloatArray(spectrum.size) {
                val struck = level * spectrum[it]
                if (struck > 0) struck * struck / (struck + rise.before[it]) else 0f
            }
        return (expected dot rise.spectrum) / (expected.magnitude * rise.level)
    }
}

/** Reads what [BellSound.toText] writes. */
fun parseBellSound(text: String): BellSound {
    val (sampleRate, pitches, spectrum) = text.split(SEPARATOR)
    return BellSound(
        spectrum.split(' ').map { it.toInt() / SAVED_PRECISION }.toFloatArray(),
        pitches.split(' ').chunked(2).map { (radians, level) -> Pitch(radians.toDouble(), level.toFloat()) },
        sampleRate.toInt(),
    )
}

/** One pitch that turns through [radiansPerSample] and is this loud when the whole bell is 1. */
internal class Pitch(
    val radiansPerSample: Double,
    val level: Float,
)

private fun Rise.mainPitches(): List<Pitch> {
    val faintest = spectrum.max() * FAINTEST_MAIN_PITCH
    return (1 until spectrum.lastIndex)
        .filter { spectrum[it] >= maxOf(faintest, spectrum[it - 1]) && spectrum[it] > spectrum[it + 1] }
        .sortedByDescending { spectrum[it] }
        .take(MAIN_PITCHES)
        .map { Pitch(radiansPerSample = (lowestBin + spectrum.topNear(it)) * radiansPerBin, spectrum[it] / level) }
}

/** Where a peak at [i] really tops out, which can be between two places. */
private fun FloatArray.topNear(i: Int): Double {
    val lower = this[i - 1]
    val higher = this[i + 1]
    return i + (higher - lower) / (2.0 * (2 * this[i] - higher - lower))
}
