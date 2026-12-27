package io.github.jacobpeterson.tuneschool.model

import io.github.jacobpeterson.tuneschool.model.Bell.A
import io.github.jacobpeterson.tuneschool.model.Bell.B
import io.github.jacobpeterson.tuneschool.model.Bell.D
import io.github.jacobpeterson.tuneschool.model.Bell.E
import io.github.jacobpeterson.tuneschool.model.Bell.F
import io.github.jacobpeterson.tuneschool.model.Bell.G
import io.github.jacobpeterson.tuneschool.model.Bell.HighC
import io.github.jacobpeterson.tuneschool.model.Bell.LowC
import kotlin.math.min

private const val LONGEST_WEIGHT = 2.0
private const val DOWNBEAT_WEIGHT = 0.5

/** A chord that goes with some of the bells. The [appeal] settles which to use when several go equally well. */
private enum class Harmony(
    val chord: String,
    val appeal: Double,
    vararg val bells: Bell,
) {
    Home("C", 0.3, LowC, E, G, HighC),
    Away("F", 0.2, F, A, LowC, HighC),
    Tension("G7", 0.1, G, B, D, F),
    Wistful("Am", 0.05, A, LowC, HighC, E),
    Gentle("Dm", 0.0, D, F, A),
}

/** Every sound the backing of a [customSong] can use. */
val customBackingSounds: Set<BackingSound> =
    Harmony.entries
        .flatMap { harmony ->
            val chord = Chord.named(harmony.chord)
            Meter.FourFour.pattern.map { it.soundOf(chord) }
        }.toSet()

/** Picks a chord for each measure of four beats that suits the [bells] struck in it, each at its place in [beats]. */
internal fun chordsFor(
    bells: List<Bell>,
    beats: List<Double>,
): String {
    val measure = Meter.FourFour.measure
    val weights =
        beats.mapIndexed { i, beat ->
            val length = (beats.getOrNull(i + 1) ?: (beat + 1)) - beat
            min(length, LONGEST_WEIGHT) + if (beat % measure == 0.0) DOWNBEAT_WEIGHT else 0.0
        }
    val struck = bells.indices.groupBy { (beats[it] / measure).toInt() }
    return (0..struck.keys.max())
        .runningFold(Harmony.Home) { previous, index ->
            val inMeasure = struck[index] ?: return@runningFold previous
            Harmony.entries.maxBy { harmony ->
                harmony.appeal + inMeasure.filter { bells[it] in harmony.bells }.sumOf { weights[it] }
            }
        }.drop(1)
        .joinToString(" ") { it.chord }
}
