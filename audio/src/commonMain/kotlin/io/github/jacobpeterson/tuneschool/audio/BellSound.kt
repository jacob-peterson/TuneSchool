package io.github.jacobpeterson.tuneschool.audio

private const val FAINTEST_PITCH = 0.05f

/** How far apart moments have to be to share no sound. */
private const val MOMENTS_APART = 2

/** What one real bell sounds like, to know it by when it rings again. */
class BellSound internal constructor(
    rise: Rise,
) {
    /** The most that this bell has swelled by itself while it rang on, as [regrowth] measures it. */
    internal var waver = 0f
        private set

    private val spectrum = FloatArray(rise.spectrum.size) { rise.spectrum[it] / rise.level }
    private val moment = rise.moments.last()

    /**
     * How much of [rise] came in a single moment, up to 1 for all of it.
     *
     * A strike is as good as instant, but a bell that wavers takes a while to swell.
     */
    internal fun suddenness(rise: Rise): Float {
        val levels = rise.moments.map { moment dot it }
        val leap = levels.zip(levels.drop(MOMENTS_APART)) { before, after -> after - before }.max()
        return leap / (levels.max() - levels.min())
    }

    /** Follows the bell as it rings on from [strike] through [rise]. */
    internal fun ringOn(
        strike: Rise,
        rise: Rise,
    ) {
        waver = maxOf(waver, regrowth(rise, strike))
    }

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

    /**
     * How much of what is left of [earlier] at the pitches of this bell [rise] adds again. A strike as hard is about 1.
     *
     * A strike brings every pitch back at once. As a bell rings on, they waver one by one.
     */
    internal fun regrowth(
        rise: Rise,
        earlier: Rise,
    ): Float {
        val earlierLevel = spectrum dot earlier.spectrum
        val faintest = spectrum.max() * FAINTEST_PITCH
        var before = 0f
        var again = 0f
        for (i in spectrum.indices) {
            if (spectrum[i] < faintest) continue
            val added = spectrum[i] * earlierLevel
            before += added
            again += minOf(added, rise.spectrum[i])
        }
        return again / (before * earlier.shareLeftAt(rise.at))
    }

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
