package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

internal const val SAMPLE_RATE = 44_100

private const val TONE_SECONDS = 1.6
private const val ATTACK_SECONDS = 0.002
private const val RELEASE_SECONDS = 0.05
private const val PEAK = 0.8

/** One of the pure tones that make up a bell's ring. Higher ones are quieter and die away sooner. */
private class Partial(
    val ratio: Double,
    val level: Double,
    val decayPerSecond: Double,
)

private val partials =
    listOf(
        Partial(ratio = 1.0, level = 1.0, decayPerSecond = 2.6),
        Partial(ratio = 2.0, level = 0.35, decayPerSecond = 4.5),
        Partial(ratio = 3.01, level = 0.22, decayPerSecond = 7.0),
        Partial(ratio = 5.43, level = 0.1, decayPerSecond = 14.0),
    )

internal val Bell.frequency: Double get() = 440.0 * 2.0.pow((midiPitch - 69) / 12.0)

/** The sound of this bell as mono 16-bit samples, made here so the app carries no recordings. */
internal fun Bell.tone(): ShortArray {
    val loudest = partials.sumOf { it.level }
    return ShortArray((SAMPLE_RATE * TONE_SECONDS).toInt()) { index ->
        val time = index.toDouble() / SAMPLE_RATE
        val ring =
            partials.sumOf { partial ->
                partial.level * exp(-partial.decayPerSecond * time) * sin(2 * PI * frequency * partial.ratio * time)
            }
        val fade = min(1.0, min(time / ATTACK_SECONDS, (TONE_SECONDS - time) / RELEASE_SECONDS))
        (ring / loudest * fade * PEAK * Short.MAX_VALUE).toInt().toShort()
    }
}
