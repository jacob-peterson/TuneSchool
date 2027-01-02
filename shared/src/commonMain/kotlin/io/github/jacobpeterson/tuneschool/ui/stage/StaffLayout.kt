package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.ui.geometry.Size
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Note
import io.github.jacobpeterson.tuneschool.player.FallTime
import kotlin.math.min
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

/** The width of a note, in gaps between staff lines. */
internal const val NOTE_WIDTH = 1.3f

/** How far apart the quickest notes of a song are, in gaps. */
private const val CLOSEST_NOTES = 1.5f
private const val GAPS_ACROSS = 17
private const val GAPS_DOWN = 13
private const val GAPS_BEFORE_NOW = 5.5f
private const val GAPS_BEFORE_CLEF = 2f

/** E is on the bottom line, and each bell is half a gap above the one before it. */
internal val Bell.gapsAboveBottomLine: Float get() = (ordinal - Bell.E.ordinal) / 2f

/** The least warning a player gets of the notes to come, however quick they are. */
private val shortestView = 2.seconds

/**
 * Where things go on a staff that fills a stage of the given [size], in pixels.
 *
 * Notes move from right to left and are due at [nowX]. Songs with quick [notes] move faster to keep those apart.
 */
internal class StaffLayout(
    private val size: Size,
    notes: List<Note>,
) {
    val gap = min(size.width / GAPS_ACROSS, size.height / GAPS_DOWN)
    val nowX = gap * GAPS_BEFORE_NOW

    val clefX = gap * GAPS_BEFORE_CLEF

    /** From the top line to the bottom one. */
    val lines: List<Float> = (-2..2).map { size.height / 2 + it * gap }

    private val pixelsPerSecond: Float =
        run {
            val room = size.width - nowX
            val quickest = notes.zipWithNext { a, b -> b.start - a.start }.filter { it.isPositive() }.minOrNull()
            val slowest = room / FallTime.inSeconds
            val needed = quickest?.let { gap * CLOSEST_NOTES / it.inSeconds } ?: slowest
            needed.coerceIn(slowest, room / shortestView.inSeconds)
        }

    fun noteY(bell: Bell): Float = lines.last() - bell.gapsAboveBottomLine * gap

    fun xAt(
        time: Duration,
        position: Duration,
    ): Float = nowX + (time - position).inSeconds * pixelsPerSecond

    /** Notes fade out once they are due, and are gone before they touch the clef. */
    fun visibilityAt(x: Float): Float = (1 - (nowX - x) / gap).coerceIn(0f, 1f)
}

private val Duration.inSeconds: Float get() = toDouble(DurationUnit.SECONDS).toFloat()
