package io.github.jacobpeterson.tuneschool.model

import kotlin.time.Duration

enum class Drum { Kick, Brush }

/** Strings and a drum that always sound together. The [pitches] are MIDI numbers, in the order they are strummed. */
data class BackingSound(
    val pitches: List<Int>,
    val drum: Drum,
)

/** A [sound] behind the tune, [start] after the song begins. Its [volume] goes up to 1. */
data class BackingHit(
    val sound: BackingSound,
    val start: Duration,
    val volume: Float,
)

/** A time signature, and the pattern a backing track repeats in every measure. Lengths are in quarter notes. */
enum class Meter(
    internal val measure: Double,
    internal vararg val pattern: Beat,
) {
    TwoFour(2.0, bass(0.0), strum(1.0)),
    ThreeFour(3.0, bass(0.0), strum(1.0), strum(2.0)),
    FourFour(4.0, bass(0.0), strum(1.0), fifth(2.0), strum(3.0)),
    ThreeEight(1.5, bass(0.0), strum(0.5), strum(1.0)),
    SixEight(3.0, bass(0.0), strum(1.0), fifth(1.5), strum(2.5)),
}

internal class Beat(
    val at: Double,
    val volume: Float,
    val soundOf: (Chord) -> BackingSound,
)

private fun bass(at: Double) = Beat(at, volume = 1f) { BackingSound(listOf(it.bass), Drum.Kick) }

private fun fifth(at: Double) = Beat(at, volume = 0.85f) { BackingSound(listOf(it.fifth), Drum.Kick) }

private fun strum(at: Double) = Beat(at, volume = 1f) { BackingSound(it.tones, Drum.Brush) }

private const val HOLD = '+'
private const val HOLD_BEATS = 0.5

/**
 * Plays [chords] in the pattern of [meter], with the first measure starting after [pickup] beats.
 *
 * There is one chord for each measure, or two joined by a dot for a chord in each half, such as `C F.C G7`. Each
 * plus sign after a measure, as in `C7+`, holds it for half a beat more before the next.
 */
internal fun backingFor(
    chords: String,
    meter: Meter,
    pickup: Double,
    timeOf: (beats: Double) -> Duration,
): List<BackingHit> {
    var measureStart = pickup
    return chords.trim().split(WHITESPACE).flatMap { measure ->
        val start = measureStart
        val names = measure.trimEnd(HOLD)
        measureStart += meter.measure + (measure.length - names.length) * HOLD_BEATS
        val halves = names.split('.').map(Chord::named)
        meter.pattern.map { beat ->
            val chord = halves[(beat.at / meter.measure * halves.size).toInt()]
            BackingHit(beat.soundOf(chord), timeOf(start + beat.at), beat.volume)
        }
    }
}
