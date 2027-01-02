package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.BackingSound
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Drum
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

internal const val SAMPLE_RATE = 44_100

/** The loudest that the backing or a recording can play and still let the bells of the app stand out. */
const val LOUDEST_BESIDE_BELLS = 0.225f

private const val ATTACK_SECONDS = 0.002
private const val RELEASE_SECONDS = 0.05
private const val BELL_SECONDS = 1.6
private const val BELL_PEAK = 0.7
private const val BACKING_SECONDS = 1.2
private const val FANFARE_SECONDS = 2.2
private const val FANFARE_GAP = 0.11
private const val FANFARE_PEAK = 1.1
private const val STRINGS_PEAK = 0.4
private const val STRUM_SECONDS = 0.012
private const val KICK_PEAK = 0.22
private const val KICK_FREQUENCY = 60.0
private const val KICK_DROP = 1.5
private const val KICK_DROP_RATE = 40.0
private const val KICK_DECAY = 14.0
private const val BRUSH_PEAK = 0.12
private const val BRUSH_DECAY = 28.0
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
internal fun Bell.tone(): ShortArray =
    render(BELL_SECONDS) { time -> BELL_PEAK * ring(bellPartials, frequencyOf(midiPitch), time) }

/** Bells that run up a chord and then ring it all together, for a job well done. */
internal fun fanfare(): ShortArray {
    val chord = listOf(Bell.LowC, Bell.E, Bell.G, Bell.HighC).map { frequencyOf(it.midiPitch) }
    val run = chord.mapIndexed { i, frequency -> frequency to i * FANFARE_GAP }
    val finish = chord.map { it to (chord.size + 1) * FANFARE_GAP }
    return render(FANFARE_SECONDS) { time ->
        val rings = (run + finish).sumOf { (frequency, start) -> ring(bellPartials, frequency, time - start) }
        FANFARE_PEAK * rings / chord.size
    }
}

/** Strings strummed one just after another over a soft drum, mixed so that they always start together. */
internal fun BackingSound.tone(): ShortArray {
    val frequencies = pitches.map(::frequencyOf)
    val noise = Random(seed = 1)
    return render(BACKING_SECONDS) { time ->
        val strings =
            frequencies.withIndex().sumOf { (string, frequency) ->
                ring(stringPartials, frequency, time - string * STRUM_SECONDS)
            }
        val beat =
            when (drum) {
                Drum.Kick -> KICK_PEAK * kick(time)
                Drum.Brush -> BRUSH_PEAK * exp(-BRUSH_DECAY * time) * noise.nextDouble(-1.0, 1.0)
            }
        STRINGS_PEAK * strings / sqrt(frequencies.size.toDouble()) + beat
    }
}

/** A struck bell or string, silent until it is struck at time 0. */
private fun ring(
    partials: List<Partial>,
    frequency: Double,
    time: Double,
): Double {
    if (time < 0) return 0.0
    val sound =
        partials.sumOf { it.level * exp(-it.decayPerSecond * time) * sin(2 * PI * frequency * it.ratio * time) }
    return sound / partials.sumOf { it.level }
}

/** A drum skin that starts tight and drops in pitch as it settles. */
private fun kick(time: Double): Double {
    val cycles = KICK_FREQUENCY * time + KICK_DROP * (1 - exp(-KICK_DROP_RATE * time))
    return exp(-KICK_DECAY * time) * sin(2 * PI * cycles)
}

/** Mono 16-bit samples of [wave], made here so the app carries no recordings. */
private fun render(
    seconds: Double,
    wave: (time: Double) -> Double,
): ShortArray =
    ShortArray((SAMPLE_RATE * seconds).toInt()) { index ->
        val time = index.toDouble() / SAMPLE_RATE
        val fade = min(1.0, min(time / ATTACK_SECONDS, (seconds - time) / RELEASE_SECONDS))
        (wave(time) * fade * Short.MAX_VALUE).toInt().toShort()
    }
