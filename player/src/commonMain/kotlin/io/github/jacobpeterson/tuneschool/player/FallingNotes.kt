package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.LeadIn
import io.github.jacobpeterson.tuneschool.model.Note
import io.github.jacobpeterson.tuneschool.model.Strike
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** A note on its way down: [progress] is 0 at the top of the stage and 1 where the bell is due. */
data class FallingNote(
    val bell: Bell,
    val progress: Float,
)

/** How long a note takes to fall on a tall stage, in song time. */
val FallTime: Duration = LeadIn

/** How long a bell keeps glowing after it is struck, in song time. */
val GlowTime: Duration = 350.milliseconds

/** The notes in the air at [position] when each takes [fallTime] to fall, soonest first. */
fun List<Note>.fallingNotes(
    position: Duration,
    fallTime: Duration = FallTime,
): List<FallingNote> = inTheAir(position, fallTime).map { FallingNote(it.bell, it.progressAt(position, fallTime)) }

/** The notes that are falling at [position] when each takes [fallTime] to fall. */
fun List<Note>.inTheAir(
    position: Duration,
    fallTime: Duration,
): List<Note> = filter { it.start > position && it.start <= position + fallTime }

/** How far this note has fallen at [position], as in [FallingNote.progress]. */
fun Note.progressAt(
    position: Duration,
    fallTime: Duration,
): Float = (1 - (start - position) / fallTime).toFloat()

/** The bells struck by hand that are still in the air at [position]. Each sets off as it is struck. */
fun List<Strike>.droppedBells(
    position: Duration,
    fallTime: Duration = FallTime,
): List<FallingNote> =
    filter { it.at <= position && position < it.at + fallTime }
        .map { FallingNote(it.bell, progress = ((position - it.at) / fallTime).toFloat()) }

/** How brightly [bell] glows at [position], from 1 as it is struck down to 0. */
fun List<Note>.glow(
    bell: Bell,
    position: Duration,
): Float = glowAfter(lastOrNull { it.bell == bell && it.start <= position }?.start, position)

/** How brightly [bell] glows at [position] after being struck by hand, from 1 as it is struck down to 0. */
fun List<Strike>.strikeGlow(
    bell: Bell,
    position: Duration,
): Float = glowAfter(lastOrNull { it.bell == bell && it.at <= position }?.at, position)

private fun glowAfter(
    struck: Duration?,
    position: Duration,
): Float = if (struck == null) 0f else (1 - (position - struck) / GlowTime).toFloat().coerceAtLeast(0f)
