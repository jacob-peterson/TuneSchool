package io.github.jacobpeterson.tuneschool.model

import kotlin.math.floor
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** A bell struck by hand at a moment in time. */
data class Strike(
    val bell: Bell,
    val at: Duration,
)

/**
 * The song made by [strikes], which are in the order they happened. It starts with the first of them.
 *
 * The bells keep the timing they were struck with, and the backing speeds up and slows down to stay with them.
 */
fun customSong(
    title: String,
    strikes: List<Strike>,
): Song {
    require(strikes.isNotEmpty()) { "$title has no notes" }
    val fromStart = strikes.map { it.copy(at = it.at - strikes.first().at) }
    val pulse = Pulse.of(fromStart.map { it.at })
    val measure = Meter.FourFour.measure
    val measures = floor(pulse.beats.last() / measure).toInt() + 1
    val end = pulse.timeOf(measures * measure)
    val ends = fromStart.drop(1).map { it.at } + end
    return Song(
        title,
        notes = fromStart.zip(ends) { strike, next -> Note(strike.bell, strike.at, length = next - strike.at) },
        backing = backingFor(chordsFor(fromStart.map { it.bell }, pulse.beats), Meter.FourFour, 0.0, pulse::timeOf),
        isCustom = true,
    )
}

/** Writes a custom song as its title and then its strikes, in milliseconds, such as `0 C 500 G`. */
fun Song.toCustomText(): String =
    title + "\n" + notes.joinToString(" ") { "${it.start.inWholeMilliseconds} ${it.bell.notation}" }

/** Reads what [toCustomText] writes. */
fun parseCustomSong(text: String): Song {
    val (title, strikes) = text.lines()
    return customSong(
        title,
        strikes.split(' ').chunked(2).map { (at, bell) -> Strike(bellFor(bell), at.toLong().milliseconds) },
    )
}
