package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform

/**
 * A desk bell drawn in a square one unit wide: button, dome and base.
 *
 * Every part winds clockwise, because parts that overlap in opposite directions would cut holes in each other.
 */
private val unitBell =
    Path().apply {
        addRoundRect(RoundRect(Rect(0.42f, 0.08f, 0.58f, 0.24f), CornerRadius(0.06f)), Path.Direction.Clockwise)
        moveTo(0.06f, 0.76f)
        cubicTo(0.06f, 0.36f, 0.26f, 0.2f, 0.5f, 0.2f)
        cubicTo(0.74f, 0.2f, 0.94f, 0.36f, 0.94f, 0.76f)
        close()
        addRoundRect(RoundRect(Rect(0f, 0.8f, 1f, 0.92f), CornerRadius(0.05f)), Path.Direction.Clockwise)
    }

/** Draws a bell [size] pixels wide around [center]. */
internal fun DrawScope.drawBell(
    center: Offset,
    size: Float,
    color: Color,
) = withBellTransform(center, size) { drawPath(unitBell, color) }

/** Draws a bell with an edge of [edgeColor] around it, which keeps it apart from bells it overlaps. */
internal fun DrawScope.drawEdgedBell(
    center: Offset,
    size: Float,
    color: Color,
    edgeColor: Color,
) {
    withBellTransform(center, size) { drawPath(unitBell, edgeColor, style = Stroke(width = 0.08f)) }
    drawBell(center, size, color)
}

private fun DrawScope.withBellTransform(
    center: Offset,
    size: Float,
    draw: DrawScope.() -> Unit,
) = withTransform({
    translate(center.x - size / 2, center.y - size / 2)
    scale(size, size, pivot = Offset.Zero)
}, draw)
