package io.github.jacobpeterson.tuneschool.model

import kotlin.time.Duration.Companion.minutes

private const val REST = '-'
internal val WHITESPACE = Regex("\\s+")

/**
 * Reads a melody written as notes separated by spaces, such as `C G A2 -1 c0.5`.
 *
 * Each note is a bell letter and a length in beats, which is 1 when left out. A lowercase `c` is the high C bell and
 * `-` is a rest.
 *
 * [chords] has one chord for each measure of [meter], after [pickup] beats that come before the first full measure. Two
 * chords joined by a dot share a measure, as in `C F.C G7`. Each plus sign holds a measure for half a
 * beat more, as in `C7+`.
 */
fun parseSong(
    title: String,
    beatsPerMinute: Int,
    melody: String,
    meter: Meter = Meter.FourFour,
    pickup: Double = 0.0,
    chords: String? = null,
): Song {
    require(beatsPerMinute > 0) { "The tempo must be positive, not $beatsPerMinute" }
    require(melody.isNotBlank()) { "$title has no notes" }

    // Multiplying first keeps note times exact when a beat is not a whole number of nanoseconds.
    fun timeOf(beats: Double) = 1.minutes * beats / beatsPerMinute

    var elapsedBeats = 0.0
    val notes = mutableListOf<Note>()
    for (token in melody.trim().split(WHITESPACE)) {
        val beats = beatsIn(token)
        if (token.first() != REST) {
            notes += Note(bellFor(token), start = timeOf(elapsedBeats), length = timeOf(beats))
        }
        elapsedBeats += beats
    }
    val end = timeOf(elapsedBeats)
    val backing = chords?.let { backingFor(it, meter, pickup, ::timeOf) }.orEmpty()
    return Song(title, notes, backing.filter { it.start < end })
}

private fun beatsIn(token: String): Double {
    val length = token.drop(1)
    val beats = if (length.isEmpty()) 1.0 else length.toDoubleOrNull()
    require(beats != null && beats > 0) { "\"$token\" needs a length in beats after its letter" }
    return beats
}

internal fun bellFor(token: String): Bell =
    when (token.first()) {
        'C' -> Bell.LowC
        'D' -> Bell.D
        'E' -> Bell.E
        'F' -> Bell.F
        'G' -> Bell.G
        'A' -> Bell.A
        'B' -> Bell.B
        'c' -> Bell.HighC
        else -> throw IllegalArgumentException("\"$token\" does not start with a bell letter")
    }
