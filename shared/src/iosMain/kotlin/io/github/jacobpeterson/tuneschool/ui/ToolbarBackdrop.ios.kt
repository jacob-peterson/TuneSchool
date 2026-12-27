package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private const val TINT = 0.6f
private val BlurRadius = 12.dp
private val SoftEdge = 16.dp

internal actual fun Modifier.shownBehindToolbar(layer: GraphicsLayer): Modifier =
    drawWithContent {
        layer.record { this@drawWithContent.drawContent() }
        drawLayer(layer)
    }

/** Blurs what scrolls under the toolbar, and fades out below it. */
internal actual fun Modifier.toolbarBackdrop(
    behind: GraphicsLayer,
    color: Color,
    hidden: () -> Int,
): Modifier =
    drawWithCache {
        val blurred = obtainGraphicsLayer()
        val faded = obtainGraphicsLayer()
        blurred.renderEffect = BlurEffect(BlurRadius.toPx(), BlurRadius.toPx())
        faded.compositingStrategy = CompositingStrategy.Offscreen
        onDrawBehind {
            val edge = size.height - hidden()
            val bottom = edge + SoftEdge.toPx()
            val area = IntSize(size.width.roundToInt(), bottom.roundToInt())
            blurred.record(size = area) {
                drawRect(color)
                drawLayer(behind)
            }
            faded.record(size = area) {
                drawLayer(blurred)
                drawRect(color, alpha = TINT)
                drawRect(
                    Brush.verticalGradient(listOf(Color.Black, Color.Transparent), edge, bottom),
                    blendMode = BlendMode.DstIn,
                )
            }
            drawLayer(faded)
        }
    }
