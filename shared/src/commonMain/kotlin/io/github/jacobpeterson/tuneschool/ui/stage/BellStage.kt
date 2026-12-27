package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.fallingNotes
import io.github.jacobpeterson.tuneschool.player.glow
import io.github.jacobpeterson.tuneschool.player.notesToShow
import io.github.jacobpeterson.tuneschool.ui.theme.color
import io.github.jacobpeterson.tuneschool.ui.theme.letterColor
import kotlin.math.min
import kotlin.time.Duration

/** Every bell's letter, both falling and waiting at the bottom. */
private val LetterStyles = 2 * Bell.entries.size

/** The song's bells fall down one lane each and are due when they land on the row of bells at the bottom. */
@Composable
internal fun BellStage(
    state: PlayerState,
    noteShare: NoteShare,
    hiddenBells: Set<Bell>,
    modifier: Modifier = Modifier,
) {
    val position = playbackPosition(state)
    val shown = remember(state.song, noteShare, hiddenBells) { state.song.notesToShow(noteShare, hiddenBells) }
    val letters = rememberTextMeasurer(cacheSize = LetterStyles)
    Canvas(
        modifier.clipToBounds().semantics { contentDescription = "Bells falling in time with ${state.song.title}" },
    ) {
        val layout = StageLayout(size, state.song.bells)
        // Read here, not in composition, so each frame only redraws.
        val now = position.value
        state.song.bells.forEach { drawLane(it, layout, isHidden = it in hiddenBells) }
        state.song.bells.forEach { bell ->
            if (bell in hiddenBells) {
                drawHiddenTarget(bell, layout, letters)
            } else {
                drawTarget(bell, layout, glow = shown.glow(bell, now), letters)
            }
        }
        shown.fallingNotes(now).asReversed().forEach { note ->
            val center = Offset(layout.laneCenter(note.bell), layout.fallingY(note.progress))
            drawBell(center, layout.bellSize, note.bell.color)
            drawLetter(note.bell, center, layout, letters, note.bell.letterColor)
        }
    }
}

@Composable
private fun playbackPosition(state: PlayerState): State<Duration> =
    produceState(state.position(), state) {
        value = state.position()
        while (state.isPlaying) {
            withFrameNanos { value = state.position() }
        }
    }

/** Where things go on a stage of the given [size], in pixels, with a lane for each of [bells]. */
private class StageLayout(
    private val size: Size,
    private val bells: List<Bell>,
) {
    val laneWidth = size.width / bells.size
    val bellSize = min(laneWidth * 0.86f, size.height * 0.15f)
    val targetY = size.height - bellSize * 0.75f

    fun laneCenter(bell: Bell): Float = laneWidth * (bells.indexOf(bell) + 0.5f)

    /** Notes start just out of sight above the stage. */
    fun fallingY(progress: Float): Float = -bellSize / 2 + (targetY + bellSize / 2) * progress
}

private fun DrawScope.drawLane(
    bell: Bell,
    layout: StageLayout,
    isHidden: Boolean,
) = drawLine(
    color = bell.color.copy(alpha = if (isHidden) 0.08f else 0.3f),
    start = Offset(layout.laneCenter(bell), 0f),
    end = Offset(layout.laneCenter(bell), layout.targetY - layout.bellSize / 2),
    strokeWidth = layout.laneWidth * 0.04f,
)

private fun DrawScope.drawTarget(
    bell: Bell,
    layout: StageLayout,
    glow: Float,
    letters: TextMeasurer,
) {
    val center = Offset(layout.laneCenter(bell), layout.targetY)
    if (glow > 0f) {
        drawCircle(bell.color.copy(alpha = glow * 0.5f), radius = layout.bellSize * (1f - glow * 0.3f), center)
    }
    drawBell(center, layout.bellSize, lerp(bell.color.copy(alpha = 0.35f), bell.color, glow))
    drawLetter(bell, center, layout, letters, Color.White)
}

private fun DrawScope.drawHiddenTarget(
    bell: Bell,
    layout: StageLayout,
    letters: TextMeasurer,
) {
    val center = Offset(layout.laneCenter(bell), layout.targetY)
    drawBell(center, layout.bellSize, bell.color.copy(alpha = 0.1f))
    drawLetter(bell, center, layout, letters, Color.White.copy(alpha = 0.3f))
}

private fun DrawScope.drawLetter(
    bell: Bell,
    center: Offset,
    layout: StageLayout,
    letters: TextMeasurer,
    color: Color,
) {
    val style = TextStyle(color, fontSize = (layout.bellSize * 0.4f).toSp(), fontWeight = FontWeight.Bold)
    val text = letters.measure(bell.letter, style)
    drawText(text, topLeft = center - Offset(text.size.width / 2f, text.size.height / 2f))
}
