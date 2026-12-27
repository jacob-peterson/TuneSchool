package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Note
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** A note on its way down: [progress] is 0 at the top of the stage and 1 where the bell is due. */
data class FallingNote(
    val bell: Bell,
    val progress: Float,
)

/** How long a note takes to fall on a tall stage, in song time. */
val FallTime: Duration = 4.seconds

/** How long a bell keeps glowing after it is struck, in song time. */
val GlowTime: Duration = 350.milliseconds

/** The notes in the air at [position] when each takes [fallTime] to fall, soonest first. */
fun List<Note>.fallingNotes(
    position: Duration,
    fallTime: Duration = FallTime,
): List<FallingNote> =
    filter { it.start > position && it.start <= position + fallTime }
        .map { FallingNote(it.bell, progress = (1 - (it.start - position) / fallTime).toFloat()) }

/** How brightly [bell] glows at [position], from 1 as it is struck down to 0. */
fun List<Note>.glow(
    bell: Bell,
    position: Duration,
): Float {
    val struck = lastOrNull { it.bell == bell && it.start <= position } ?: return 0f
    return (1 - (position - struck.start) / GlowTime).toFloat().coerceAtLeast(0f)
}
