package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

internal const val SAMPLE_RATE = 44_100

private const val ATTACK_SECONDS = 0.002
private const val RELEASE_SECONDS = 0.05
private const val BELL_SECONDS = 1.6
private const val BELL_PEAK = 0.7
private const val STRING_SECONDS = 1.0
private const val STRING_PEAK = 0.38
private const val CONCERT_A = 69
private const val CONCERT_A_FREQUENCY = 440.0
private const val SEMITONES_PER_OCTAVE = 12.0

/** One of the pure tones that make up a sound. Higher ones are quieter and die away sooner. */
private class Partial(
    val ratio: Double,
    val level: Double,
    val decayPerSecond: Double,
)

private val bellPartials =
    listOf(
        Partial(ratio = 1.0, level = 1.0, decayPerSecond = 2.6),
        Partial(ratio = 2.0, level = 0.35, decayPerSecond = 4.5),
        Partial(ratio = 3.01, level = 0.22, decayPerSecond = 7.0),
        Partial(ratio = 5.43, level = 0.1, decayPerSecond = 14.0),
    )

private val stringPartials =
    listOf(
        Partial(ratio = 1.0, level = 1.0, decayPerSecond = 4.0),
        Partial(ratio = 2.0, level = 0.6, decayPerSecond = 6.0),
        Partial(ratio = 3.0, level = 0.3, decayPerSecond = 9.0),
        Partial(ratio = 4.0, level = 0.15, decayPerSecond = 13.0),
    )

internal fun frequencyOf(midiPitch: Int): Double =
    CONCERT_A_FREQUENCY * 2.0.pow((midiPitch - CONCERT_A) / SEMITONES_PER_OCTAVE)

/** The ring of this bell. */
internal fun Bell.tone(): ShortArray = tone(bellPartials, listOf(midiPitch), BELL_SECONDS, BELL_PEAK)

/** Soft strings plucked together, mixed into one sound so that they start as one. */
internal fun pluckTone(midiPitches: List<Int>): ShortArray =
    tone(stringPartials, midiPitches, STRING_SECONDS, STRING_PEAK)

/** Mono 16-bit samples, made here so the app carries no recordings. */
private fun tone(
    partials: List<Partial>,
    midiPitches: List<Int>,
    seconds: Double,
    peak: Double,
): ShortArray {
    val frequencies = midiPitches.map(::frequencyOf)
    val loudest = partials.sumOf { it.level } * frequencies.size
    return ShortArray((SAMPLE_RATE * seconds).toInt()) { index ->
        val time = index.toDouble() / SAMPLE_RATE
        val ring =
            partials.sumOf { partial ->
                val swing = frequencies.sumOf { sin(2 * PI * it * partial.ratio * time) }
                partial.level * exp(-partial.decayPerSecond * time) * swing
            }
        val fade = min(1.0, min(time / ATTACK_SECONDS, (seconds - time) / RELEASE_SECONDS))
        (ring / loudest * fade * peak * Short.MAX_VALUE).toInt().toShort()
    }
}
