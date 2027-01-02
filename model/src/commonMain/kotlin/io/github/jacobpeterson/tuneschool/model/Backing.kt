package io.github.jacobpeterson.tuneschool.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** How long the first bells fall before a song begins. A backing track plays from the start of it. */
val LeadIn: Duration = 4.seconds

enum class Drum { Kick, Brush }

/** Strings and a drum that always sound together. The [pitches] are MIDI numbers, in the order they are strummed. */
data class BackingSound(
    val pitches: List<Int>,
    val drum: Drum,
)

/**
 * A [sound] behind the tune, [start] after the song begins, or before it when negative. Its [volume] goes up to 1.
 */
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

/**
 * Plays [chords] in the pattern of [meter], with the first measure starting after [pickup] beats.
 *
 * There is one chord for each measure, or two joined by a dot for a chord in each half, such as `C F.C G7`. A
 * measure followed by a plus sign and a number of beats, such as `C7+0.5`, is held that much longer before the next.
 *
 * The first chord also plays through the [LeadIn] and the pickup, in step with the measures that follow.
 */
internal fun backingFor(
    chords: String,
    meter: Meter,
    pickup: Double,
    timeOf: (beats: Double) -> Duration,
): List<BackingHit> {
    val measures =
        chords.trim().split(WHITESPACE).zip(measureStarts(chords, meter, pickup)) { measure, start ->
            Measure(start, measure.substringBefore('+').split('.').map(Chord::named))
        }
    return introTo(measures.first(), meter, timeOf) + measures.flatMap { it.hits(meter, timeOf) }
}

/** The beat each measure of [chords] starts on. */
internal fun measureStarts(
    chords: String,
    meter: Meter,
    pickup: Double,
): List<Double> =
    chords
        .trim()
        .split(WHITESPACE)
        .runningFold(pickup) { start, measure -> start + meter.measure + measure.substringAfter('+', "0").toDouble() }
        .dropLast(1)

private class Measure(
    val start: Double,
    val chords: List<Chord>,
) {
    fun hits(
        meter: Meter,
        timeOf: (beats: Double) -> Duration,
    ) = meter.pattern.map { beat ->
        val chord = chords[(beat.at / meter.measure * chords.size).toInt()]
        beat.hit(chord, start, timeOf)
    }
}

private fun Beat.hit(
    chord: Chord,
    measureStart: Double,
    timeOf: (beats: Double) -> Duration,
) = BackingHit(soundOf(chord), timeOf(measureStart + at), volume)

/**
 * Repeats the pattern of [meter] up to the [first] measure.
 *
 * It never opens on a beat that hurries into the next, as that sounds like a stumble before the pattern is known.
 */
private fun introTo(
    first: Measure,
    meter: Meter,
    timeOf: (beats: Double) -> Duration,
): List<BackingHit> {
    val chord = first.chords.first()
    val longestGap = (meter.pattern.map { it.at } + meter.measure).zipWithNext { a, b -> b - a }.max()
    val beats =
        generateSequence(first.start - meter.measure) { it - meter.measure }
            .flatMap { start -> meter.pattern.reversed().map { start to it } }
            .takeWhile { (start, beat) -> timeOf(start + beat.at) >= -LeadIn }
            .toList()
            .asReversed()
    val places = beats.map { (start, beat) -> start + beat.at } + first.start
    val hurried = places.zipWithNext().takeWhile { (place, next) -> next - place < longestGap }.size
    return beats.drop(hurried).map { (start, beat) -> beat.hit(chord, start, timeOf) }
}
