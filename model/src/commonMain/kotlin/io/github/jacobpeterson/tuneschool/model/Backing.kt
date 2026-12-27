package io.github.jacobpeterson.tuneschool.model

import kotlin.time.Duration

/** Strings plucked together behind the tune, [start] after the song begins. Its [pitches] are MIDI numbers. */
data class Pluck(
    val pitches: List<Int>,
    val start: Duration,
)

/** A time signature, and the pattern a backing track repeats in every measure. Lengths are in quarter notes. */
enum class Meter(
    internal val measure: Double,
    internal val pattern: List<Pair<Double, (Chord) -> List<Int>>>,
) {
    TwoFour(2.0, listOf(0.0 to ::bass, 1.0 to Chord::tones)),
    ThreeFour(3.0, listOf(0.0 to ::bass, 1.0 to Chord::tones, 2.0 to Chord::tones)),
    FourFour(4.0, listOf(0.0 to ::bass, 1.0 to Chord::tones, 2.0 to ::fifth, 3.0 to Chord::tones)),
    ThreeEight(1.5, listOf(0.0 to ::bass, 0.5 to Chord::tones, 1.0 to Chord::tones)),
    SixEight(3.0, listOf(0.0 to ::bass, 1.0 to Chord::tones, 1.5 to ::fifth, 2.5 to Chord::tones)),
}

private fun bass(chord: Chord) = listOf(chord.bass)

private fun fifth(chord: Chord) = listOf(chord.fifth)

/**
 * Turns [chords] into plucks, with the first measure starting after [pickup] beats.
 *
 * There is one chord for each measure, or two joined by a dot for a chord in each half, such as `C F.C G7`.
 */
internal fun backingFor(
    chords: String,
    meter: Meter,
    pickup: Double,
    timeOf: (beats: Double) -> Duration,
): List<Pluck> =
    chords.trim().split(Regex("\\s+")).flatMapIndexed { index, measure ->
        val halves = measure.split('.').map(Chord::named)
        meter.pattern.map { (beat, pitches) ->
            val chord = halves[(beat / meter.measure * halves.size).toInt()]
            Pluck(pitches(chord), timeOf(pickup + index * meter.measure + beat))
        }
    }
