package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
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
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.player.FallTime
import io.github.jacobpeterson.tuneschool.player.FallingNote
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.droppedBells
import io.github.jacobpeterson.tuneschool.player.fallingNotes
import io.github.jacobpeterson.tuneschool.player.glow
import io.github.jacobpeterson.tuneschool.player.notesToShow
import io.github.jacobpeterson.tuneschool.player.strikeGlow
import io.github.jacobpeterson.tuneschool.ui.theme.BellColors
import io.github.jacobpeterson.tuneschool.ui.theme.LocalBellColors
import kotlin.time.Duration

/** Every bell's letter, both falling and waiting at the bottom. */
private val LetterStyles = 2 * Bell.entries.size

/** What moves on a stage at one moment: the [falling] bells, soonest first, and the [glow] of each waiting bell. */
private class Scene(
    val falling: List<FallingNote>,
    val glow: (Bell) -> Float,
)

/**
 * The song's bells fall down one lane each and are due when they land on the row of bells at the bottom.
 *
 * Those glow as they are due, or as they are struck if there are [strikes] to follow.
 */
@Composable
internal fun BellStage(
    state: PlayerState,
    noteShare: NoteShare,
    hiddenBells: Set<Bell>,
    modifier: Modifier = Modifier,
    bells: List<Bell> = state.song.bells,
    strikes: List<Strike>? = null,
) {
    val position = playbackPosition(state)
    val shown = remember(state.song, noteShare, hiddenBells) { state.song.notesToShow(noteShare, hiddenBells) }
    Stage(bells, hiddenBells, "Bells falling in time with ${state.song.title}", modifier) { fallTime ->
        val now = position.value
        Scene(shown.fallingNotes(now, fallTime), glow = { strikes?.strikeGlow(it, now) ?: shown.glow(it, now) })
    }
}

/** Every bell, with one falling down its lane for each of the [strikes] made by hand. */
@Composable
internal fun StrikeStage(
    strikes: List<Strike>,
    now: () -> Duration,
    modifier: Modifier = Modifier,
) {
    val position =
        produceState(now(), strikes) {
            value = now()
            val lastLanding = strikes.lastOrNull()?.let { it.at + FallTime } ?: return@produceState
            while (value < lastLanding) {
                withFrameNanos { value = now() }
            }
        }
    Stage(Bell.entries, emptySet(), "Bells falling as you tap them", modifier) { fallTime ->
        val moment = position.value
        Scene(strikes.droppedBells(moment, fallTime).asReversed(), glow = { strikes.strikeGlow(it, moment) })
    }
}

/** Reads the scene while drawing, not in composition, so each frame only redraws. */
@Composable
private fun Stage(
    bells: List<Bell>,
    hiddenBells: Set<Bell>,
    description: String,
    modifier: Modifier,
    sceneFor: (fallTime: Duration) -> Scene,
) {
    val background = MaterialTheme.colorScheme.surface
    val colors = LocalBellColors.current
    val letters = rememberTextMeasurer(cacheSize = LetterStyles)
    Canvas(modifier.clipToBounds().semantics { contentDescription = description }) {
        val layout = StageLayout(size, bells)
        val scene = sceneFor(layout.fallTime)
        bells.forEach { drawLane(it, colors[it], layout, isHidden = it in hiddenBells) }
        bells.forEach { bell ->
            if (bell in hiddenBells) {
                drawHiddenTarget(bell, colors[bell], layout, letters)
            } else {
                drawTarget(bell, colors, layout, glow = scene.glow(bell), letters)
            }
        }
        scene.falling.asReversed().forEach { note ->
            val center = Offset(layout.laneCenter(note.bell), layout.fallingY(note.progress))
            drawEdgedBell(center, layout.bellSize, colors[note.bell], edgeColor = background)
            drawLetter(note.bell, center, layout, letters, colors.letterOn(note.bell))
        }
    }
}

/** Where the song is right now, kept up to date on every frame while it plays. */
@Composable
internal fun playbackPosition(state: PlayerState): State<Duration> =
    produceState(state.position(), state) {
        value = state.position()
        while (state.isPlaying) {
            withFrameNanos { value = state.position() }
        }
    }

private fun DrawScope.drawLane(
    bell: Bell,
    color: Color,
    layout: StageLayout,
    isHidden: Boolean,
) = drawLine(
    color = color.copy(alpha = if (isHidden) 0.08f else 0.3f),
    start = Offset(layout.laneCenter(bell), 0f),
    end = Offset(layout.laneCenter(bell), layout.targetY - layout.bellSize / 2),
    strokeWidth = layout.laneWidth * 0.04f,
)

private fun DrawScope.drawTarget(
    bell: Bell,
    colors: BellColors,
    layout: StageLayout,
    glow: Float,
    letters: TextMeasurer,
) {
    val center = Offset(layout.laneCenter(bell), layout.targetY)
    if (glow > 0f) {
        drawCircle(colors[bell].copy(alpha = glow * 0.5f), radius = layout.bellSize * (1f - glow * 0.3f), center)
    }
    drawBell(center, layout.bellSize, lerp(colors[bell].copy(alpha = 0.35f), colors[bell], glow))
    drawLetter(bell, center, layout, letters, lerp(Color.White, colors.letterOn(bell), glow))
}

private fun DrawScope.drawHiddenTarget(
    bell: Bell,
    color: Color,
    layout: StageLayout,
    letters: TextMeasurer,
) {
    val center = Offset(layout.laneCenter(bell), layout.targetY)
    drawBell(center, layout.bellSize, color.copy(alpha = 0.1f))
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
