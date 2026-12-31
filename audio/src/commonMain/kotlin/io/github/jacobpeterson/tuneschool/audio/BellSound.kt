package io.github.jacobpeterson.tuneschool.audio

private const val FAINTEST_PITCH = 0.05f

/** What one real bell sounds like, to know it by when it rings again. */
class BellSound internal constructor(
    rise: Rise,
) {
    private val spectrum = FloatArray(rise.spectrum.size) { rise.spectrum[it] / rise.level }

    /** How much of all that sounds at the end of [rise] is at the pitches of this bell, whichever faded first. */
    internal fun shareAfter(rise: Rise): Float {
        val faintest = spectrum.max() * FAINTEST_PITCH
        val atItsPitches = FloatArray(spectrum.size) { if (spectrum[it] >= faintest) rise.after[it] else 0f }
        return (atItsPitches dot atItsPitches) / (rise.after dot rise.after)
    }

    /** How loud a new strike of this bell could be in [rise]. */
    internal fun levelIn(rise: Rise): Float = spectrum dot rise.news

    /** How loudly this bell could have been ringing before [rise]. */
    internal fun levelBefore(rise: Rise): Float = spectrum dot rise.before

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
