package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.ui.theme.BellColors
import io.github.jacobpeterson.tuneschool.ui.theme.LocalBellColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val PIECES = 120
private const val MILLIS = 3000
private const val SECONDS = MILLIS / 1000f
private const val FADE_SECONDS = 0.8f
private const val GRAVITY = 1.1f
private const val SLOWEST = 0.2
private const val FASTEST = 1.0
private const val SPREAD = 0.6
private const val FASTEST_SPIN = 400.0
private const val SLOWEST_FLUTTER = 4.0
private const val FASTEST_FLUTTER = 12.0
private const val SMALLEST = 0.5f
private val PieceSize = Size(8f, 14f)

/** A piece of confetti. Its [velocity] is in heights of the screen a second. */
private class Piece(
    val color: Color,
    val velocity: Offset,
    val spin: Float,
    val flutter: Float,
)

private fun confetti(colors: BellColors): List<Piece> =
    List(PIECES) { i ->
        val angle = Random.nextDouble(PI, 2 * PI)
        val speed = Random.nextDouble(SLOWEST, FASTEST)
        Piece(
            color = colors[Bell.entries[i % Bell.entries.size]],
            velocity = Offset((cos(angle) * speed * SPREAD).toFloat(), (sin(angle) * speed).toFloat()),
            spin = Random.nextDouble(-FASTEST_SPIN, FASTEST_SPIN).toFloat(),
            flutter = Random.nextDouble(SLOWEST_FLUTTER, FASTEST_FLUTTER).toFloat(),
        )
    }

/** Throws confetti in the colors of the bells up from the middle, once. */
@Composable
internal fun Confetti(modifier: Modifier = Modifier) {
    val colors = LocalBellColors.current
    val pieces = remember { confetti(colors) }
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) { time.animateTo(SECONDS, tween(MILLIS, easing = LinearEasing)) }
    Canvas(modifier) { if (time.value < SECONDS) pieces.forEach { drawPiece(it, time.value) } }
}

private fun DrawScope.drawPiece(
    piece: Piece,
    time: Float,
) {
    val fall = Offset(0f, GRAVITY * time * time / 2)
    val middle = center + (piece.velocity * time + fall) * size.height
    val turned = SMALLEST + (1 - SMALLEST) * cos(piece.flutter * time)
    val shape = Size(PieceSize.width.dp.toPx(), PieceSize.height.dp.toPx() * turned)
    rotate(piece.spin * time, middle) {
        drawRect(
            piece.color,
            topLeft = middle - Offset(shape.width / 2, shape.height / 2),
            size = shape,
            alpha = ((SECONDS - time) / FADE_SECONDS).coerceIn(0f, 1f),
        )
    }
}

/** Bounces in from small to full size. */
@Composable
internal fun Modifier.popIn(): Modifier {
    val scale = remember { Animatable(SMALLEST) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
    }
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}
