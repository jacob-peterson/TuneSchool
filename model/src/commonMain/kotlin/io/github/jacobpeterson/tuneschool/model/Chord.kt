package io.github.jacobpeterson.tuneschool.model

private const val OCTAVE = 12
private const val LOWEST_BASS = 43
private const val LOWEST_CHORD_TONE = 55

private val ROOTS = mapOf('C' to 0, 'D' to 2, 'E' to 4, 'F' to 5, 'G' to 7, 'A' to 9, 'B' to 11)

/** A chord for the backing track. Its pitches are MIDI numbers, kept low so the bells stand out above them. */
internal class Chord private constructor(
    root: Int,
    quality: Quality,
) {
    val bass = pitchAbove(LOWEST_BASS, root)
    val fifth = pitchAbove(LOWEST_BASS, root + PERFECT_FIFTH)

    /** Four strings, low to high: the three notes of the chord with the lowest doubled on top. */
    val tones =
        quality.tones
            .map { pitchAbove(LOWEST_CHORD_TONE, root + it) }
            .sorted()
            .let { it + (it.first() + OCTAVE) }

    private enum class Quality(
        val suffix: String,
        val tones: List<Int>,
    ) {
        Major("", listOf(0, 4, 7)),
        Minor("m", listOf(0, 3, 7)),
        Seventh("7", listOf(0, 4, 10)),
    }

    companion object {
        private const val PERFECT_FIFTH = 7

        /** Reads a chord name such as `C`, `Bb`, `Am` or `G7`. */
        fun named(name: String): Chord {
            val natural = requireNotNull(ROOTS[name.firstOrNull()]) { "\"$name\" is not a chord" }
            val isFlat = name.drop(1).startsWith('b')
            val suffix = name.drop(if (isFlat) 2 else 1)
            val quality = requireNotNull(Quality.entries.find { it.suffix == suffix }) { "\"$name\" is not a chord" }
            return Chord(if (isFlat) natural - 1 else natural, quality)
        }

        private fun pitchAbove(
            lowest: Int,
            pitchClass: Int,
        ) = lowest + (pitchClass - lowest).mod(OCTAVE)
    }
}
