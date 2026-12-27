package io.github.jacobpeterson.tuneschool.model

import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.round
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val TYPICAL_BEAT = 600.milliseconds
private val LONGEST_TELLING_GAP = 2.seconds
private const val FASTEST_BEAT_MILLIS = 400
private const val SLOWEST_BEAT_MILLIS = 1000
private const val BEAT_STEP_MILLIS = 5

/** How much an unusual tempo counts against a beat that fits the strikes well. */
private const val TEMPO_BIAS = 0.03

/**
 * The beat felt in strikes made by hand, which are never quite even.
 *
 * Each strike is on the beat, or half way between two, at the same place in [beats]. Between strikes the beat stretches
 * to reach the next one on time. Before the first strike it is steady.
 */
internal class Pulse private constructor(
    private val times: List<Duration>,
    val beats: List<Double>,
    private val beatLength: Duration,
) {
    fun timeOf(beat: Double): Duration {
        if (beat < 0) return beatLength * beat
        val next = beats.indexOfFirst { it > beat }
        if (next == -1) return times[beats.indexOf(beats.last())] + beatLength * (beat - beats.last())
        val from = beats.indexOf(beats[next - 1])
        val share = (beat - beats[from]) / (beats[next] - beats[from])
        return times[from] + (times[next] - times[from]) * share
    }

    companion object {
        /** Finds the beat of strikes at [times], the first of them at zero. */
        fun of(times: List<Duration>): Pulse {
            val gaps = times.zipWithNext { a, b -> b - a }
            val beatLength = beatLengthOf(gaps.filter { it <= LONGEST_TELLING_GAP })
            val beats = beatsOf(times, beatLength)
            return Pulse(times, beats, if (beats.last() > 0) times.last() / beats.last() else beatLength)
        }

        /** Counts from the last strike that moved the beat on, so that very quick ones still add up. */
        private fun beatsOf(
            times: List<Duration>,
            beatLength: Duration,
        ): List<Double> {
            var countedTo = Duration.ZERO
            var beat = 0.0
            return times.map { time ->
                val passed = toHalfBeat((time - countedTo) / beatLength)
                if (passed > 0) {
                    countedTo = time
                    beat += passed
                }
                beat
            }
        }

        private fun beatLengthOf(gaps: List<Duration>): Duration =
            (FASTEST_BEAT_MILLIS..SLOWEST_BEAT_MILLIS step BEAT_STEP_MILLIS)
                .map { it.milliseconds }
                .minBy { beat ->
                    val miss = if (gaps.isEmpty()) 0.0 else gaps.map { missOf(it / beat) }.average()
                    miss + TEMPO_BIAS * log2(beat / TYPICAL_BEAT).pow(2)
                }

        private fun missOf(beats: Double) = abs(beats - toHalfBeat(beats)).pow(2)

        private fun toHalfBeat(beats: Double) = round(beats * 2) / 2
    }
}
