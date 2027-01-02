package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import io.github.jacobpeterson.tuneschool.model.NoteValue

private const val HEAD_TILT = -18f

// Sizes are in gaps between staff lines.
private const val STEM_LENGTH = 3.4f
private const val STEM_REACH = 0.6f
private const val THIN = 0.14f
private const val MEDIUM = 0.2f
private const val THICK = 0.26f
private const val DOT_RADIUS = 0.17f
private const val HOOK_RADIUS = 0.22f
private const val CLEF_END_RADIUS = 0.32f
private const val BETWEEN_FLAGS = 0.8f
private const val TIE_START = 0.8f
private const val TIE_DEPTH = 1.9f
private val dotOffset = Offset(1.05f, -0.25f)
private val clefEnd = Offset(-0.55f, 2f)
private val hookEnd = Offset(-0.4f, -0.4f)
private val nextHook = Offset(-0.25f, BETWEEN_FLAGS)
private val restBlock = Size(1.2f, 0.5f)

// Each shape is drawn with the staff lines one unit apart.
private val clef =
    pathOf(
        "M0.05 0.5 C-0.75 0.25 -0.6 -0.8 0.25 -0.8 C1.3 -0.8 1.35 1 0.1 1 C-1.15 1 -1.75 -0.15 -1.25 -1.1 " +
            "C-0.8 -2 0.65 -2.5 0.62 -3.7 C0.6 -4.35 0.25 -4.6 0 -4.2 C-0.3 -3.7 -0.2 -3.1 -0.1 -2.5 " +
            "L0.5 1.6 C0.6 2.45 -0.5 2.75 -0.75 2.1",
    )
private val quarterRest =
    pathOf("M-0.25 -1.4 L0.3 -0.55 C-0.15 -0.15 -0.1 0.2 0.4 0.8 C-0.2 0.55 -0.5 0.9 0 1.45")
private val shortRest = pathOf("M-0.4 -0.3 C-0.1 -0.1 0.2 -0.2 0.4 -0.5 L-0.1 1.1")
private val flag = pathOf("M0 0 C0.1 0.8 1.1 0.9 0.7 2")

private fun pathOf(data: String): Path = PathParser().parsePathString(data).toPath()

/** Draws music in one [color], on a staff with its lines one [gap] apart. */
internal class StaffPen(
    private val scope: DrawScope,
    private val gap: Float,
    private val color: Color,
) {
    /** Draws a treble clef around [center], which is on the line where G is. */
    fun clef(center: Offset) {
        shape(clef, center, THICK)
        scope.drawCircle(color, gap * CLEF_END_RADIUS, center + clefEnd * gap)
    }

    /** Draws a note around [center]. One that is hollow is filled with the color of the [background]. */
    fun note(
        center: Offset,
        value: NoteValue,
        isStemUp: Boolean,
        background: Color,
    ) {
        if (value != NoteValue.Whole) stem(center, value.flags, direction = if (isStemUp) 1f else -1f)
        val head = Size(gap * NOTE_WIDTH, gap)
        val corner = center - Offset(head.width / 2, head.height / 2)
        scope.rotate(HEAD_TILT, center) {
            drawOval(if (value.isHollow) background else color, corner, head)
            if (value.isHollow) drawOval(color, corner, head, style = Stroke(gap * MEDIUM))
        }
        if (value.isDotted) scope.drawCircle(color, gap * DOT_RADIUS, center + dotOffset * gap)
    }

    private fun stem(
        center: Offset,
        flags: Int,
        direction: Float,
    ) {
        val start = center + Offset(direction * gap * STEM_REACH, 0f)
        val end = start - Offset(0f, direction * gap * STEM_LENGTH)
        scope.drawLine(color, start, end, strokeWidth = gap * THIN)
        repeat(flags) { i ->
            shape(flag, end + Offset(0f, direction * i * gap * BETWEEN_FLAGS), MEDIUM, direction)
        }
    }

    /** Draws a rest around [center], which is on the middle line. */
    fun rest(
        center: Offset,
        value: NoteValue,
    ) {
        val block = restBlock * gap
        when {
            value == NoteValue.Whole -> {
                scope.drawRect(color, center - Offset(block.width / 2, gap), block)
            }

            value == NoteValue.Half -> {
                scope.drawRect(color, center - Offset(block.width / 2, block.height), block)
            }

            value.flags == 0 -> {
                shape(quarterRest, center, THICK)
            }

            else -> {
                repeat(value.flags) { i ->
                    val hook = center + nextHook * (gap * i)
                    shape(shortRest, hook, THIN)
                    scope.drawCircle(color, gap * HOOK_RADIUS, hook + hookEnd * gap)
                }
            }
        }
    }

    /** Draws the arc that ties a note at [from] to the same one at [to]. */
    fun tie(
        from: Offset,
        to: Offset,
        isBelow: Boolean,
    ) {
        val side = if (isBelow) gap else -gap
        val arc =
            Path().apply {
                moveTo(from.x, from.y + side * TIE_START)
                quadraticTo((from.x + to.x) / 2, from.y + side * TIE_DEPTH, to.x, to.y + side * TIE_START)
            }
        scope.drawPath(arc, color, style = Stroke(gap * THIN, cap = StrokeCap.Round))
    }

    private fun shape(
        shape: Path,
        at: Offset,
        thickness: Float,
        direction: Float = 1f,
    ) = scope.withTransform({
        translate(at.x, at.y)
        scale(gap, direction * gap, pivot = Offset.Zero)
    }) { drawPath(shape, color, style = Stroke(thickness, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
}

internal val NoteValue.isHollow: Boolean get() = beats >= NoteValue.Half.beats

private val NoteValue.flags: Int
    get() =
        when (this) {
            NoteValue.Eighth, NoteValue.DottedEighth -> 1
            NoteValue.Sixteenth -> 2
            else -> 0
        }
