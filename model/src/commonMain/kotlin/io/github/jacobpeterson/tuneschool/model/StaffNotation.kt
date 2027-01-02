package io.github.jacobpeterson.tuneschool.model

import kotlin.math.min
import kotlin.time.Duration

/** Forgives the rounding of times to whole nanoseconds, in beats. */
private const val TOLERANCE = 0.01

/** How a song is counted: a [beat] is as long as a quarter note, and a bar line goes before each of the [measures]. */
data class Rhythm(
    val beat: Duration,
    val measures: List<Duration>,
)

/** The lengths that notes and rests are written with, longest first. */
enum class NoteValue(
    val beats: Double,
    val isDotted: Boolean = false,
) {
    Whole(4.0),
    DottedHalf(3.0, isDotted = true),
    Half(2.0),
    DottedQuarter(1.5, isDotted = true),
    Quarter(1.0),
    DottedEighth(0.75, isDotted = true),
    Eighth(0.5),
    Sixteenth(0.25),
}

/** Something written on a staff, in line with the moment it [start]s. */
sealed interface StaffSymbol {
    val start: Duration
    val value: NoteValue
}

/** A note that is struck, or held on from the one [tiedFrom] an earlier moment. */
data class StaffNote(
    val bell: Bell,
    override val start: Duration,
    override val value: NoteValue,
    val tiedFrom: Duration? = null,
) : StaffSymbol

data class StaffRest(
    override val start: Duration,
    override val value: NoteValue,
) : StaffSymbol

/** The song as it is written on a staff. Without a [Song.rhythm], every note looks like a quarter note. */
fun Song.onStaff(): List<StaffSymbol> {
    val rhythm = rhythm ?: return notes.map { StaffNote(it.bell, it.start, NoteValue.Quarter) }
    val nextStarts = notes.drop(1).map { it.start } + duration
    return notes.zip(nextStarts).flatMap { (note, next) ->
        val end = minOf(note.end, next)
        rhythm.noteSymbols(note.bell, note.start, end) + rhythm.restSymbols(end, next)
    }
}

private fun Rhythm.noteSymbols(
    bell: Bell,
    start: Duration,
    end: Duration,
): List<StaffNote> {
    val pieces = piecesOf(start, end, NoteValue.entries)
    val startsBefore = listOf(null) + pieces.map { it.first }
    return pieces.zip(startsBefore) { (at, value), before -> StaffNote(bell, at, value, tiedFrom = before) }
}

private fun Rhythm.restSymbols(
    start: Duration,
    end: Duration,
): List<StaffRest> =
    piecesOf(start, end, NoteValue.entries.filterNot { it.isDotted }).map { (at, value) -> StaffRest(at, value) }

/** Fills the time from [start] to [end] with the longest [values] that fit and do not cross a bar line. */
private fun Rhythm.piecesOf(
    start: Duration,
    end: Duration,
    values: List<NoteValue>,
): List<Pair<Duration, NoteValue>> {
    val bars = measures.map { it / beat }
    val last = end / beat
    var at = start / beat
    return buildList {
        while (true) {
            val limit = min(last, bars.firstOrNull { it > at + TOLERANCE } ?: last)
            val value = values.firstOrNull { at + it.beats <= limit + TOLERANCE } ?: break
            add(beat * at to value)
            at += value.beats
        }
    }
}
