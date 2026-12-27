package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Note
import io.github.jacobpeterson.tuneschool.player.FallTime
import io.github.jacobpeterson.tuneschool.player.inTheAir
import io.github.jacobpeterson.tuneschool.player.progressAt
import kotlin.math.abs
import kotlin.math.min
import kotlin.time.Duration

/** How much of its lane a bell fills. */
private const val LANE_FILL = 0.86f

/** How far from the middle of a falling bell a touch still counts, in bells. Fingers are small and bells move. */
private const val TOUCH_REACH = 0.75f

/**
 * Where things go on a stage of the given [size], in pixels, with a lane for each of [bells].
 *
 * The lanes sit side by side in the middle, only as wide as the bells need.
 */
internal class StageLayout(
    private val size: Size,
    private val bells: List<Bell>,
) {
    val bellSize = min(size.width / bells.size * LANE_FILL, size.minDimension * 0.25f)
    val laneWidth = bellSize / LANE_FILL
    val lanesWidth = laneWidth * bells.size
    val targetY = size.height - bellSize * 0.75f

    /** How much of the bottom of the stage the waiting bells take up. */
    val targetHeight = bellSize * 1.25f

    /** Shorter where the stage is only a few bells tall, so that quick notes stay apart. */
    val fallTime: Duration = FallTime * (size.height / (bellSize * 7)).coerceIn(0.5f, 1f).toDouble()

    fun laneCenter(bell: Bell): Float = (size.width - lanesWidth) / 2 + laneWidth * (bells.indexOf(bell) + 0.5f)

    /** Notes start just out of sight above the stage. */
    fun fallingY(progress: Float): Float = -bellSize / 2 + (targetY + bellSize / 2) * progress

    /** Which of [notes] is falling under a [touch] at [position], or null for none. */
    fun fallingNoteAt(
        touch: Offset,
        notes: List<Note>,
        position: Duration,
    ): Note? {
        val distance = { note: Note -> abs(fallingY(note.progressAt(position, fallTime)) - touch.y) }
        return notes
            .inTheAir(position, fallTime)
            .filter { abs(laneCenter(it.bell) - touch.x) <= laneWidth / 2 }
            .minByOrNull(distance)
            ?.takeIf { distance(it) <= bellSize * TOUCH_REACH }
    }
}
