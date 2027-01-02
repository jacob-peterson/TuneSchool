package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.NoteValue
import io.github.jacobpeterson.tuneschool.model.NoteView
import io.github.jacobpeterson.tuneschool.ui.theme.BellColors
import io.github.jacobpeterson.tuneschool.ui.theme.LocalBellColors

/** How far down the picture each bell has come, from 0 to 1. */
private val fallingBells = listOf(Bell.LowC to 0.72f, Bell.E to 0.28f, Bell.G to 0.6f, Bell.B to 0.36f)
private val staffBells = listOf(Bell.E, Bell.G, Bell.A)

private const val LANE_ALPHA = 0.3f
private const val LANE_WIDTH = 0.02f
private const val BELL_SIZE = 0.34f

private const val STAFF_LINES = 5
private const val GAPS_DOWN = 8.5f
private const val CLEF_X = 1.8f
private const val FIRST_NOTE_X = 5f
private const val LAST_NOTE_MARGIN = 1.5f

/** A small picture of what playing a song in this [view] looks like. */
@Composable
internal fun NoteViewPicture(
    view: NoteView,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBellColors.current
    val ink = LocalContentColor.current
    val background = MaterialTheme.colorScheme.background
    val letters = rememberTextMeasurer()
    Canvas(modifier.clipToBounds()) {
        when (view) {
            NoteView.FallingBells -> drawFallingBells(colors)
            NoteView.Staff -> drawShortStaff(colors, ink, background, letters)
        }
    }
}

private fun DrawScope.drawFallingBells(colors: BellColors) {
    val lane = size.width / fallingBells.size
    fallingBells.forEachIndexed { i, (bell, fallen) ->
        val x = lane * (i + 0.5f)
        val color = colors[bell]
        drawLine(color.copy(alpha = LANE_ALPHA), Offset(x, 0f), Offset(x, size.height), size.height * LANE_WIDTH)
        drawBell(Offset(x, size.height * fallen), size.height * BELL_SIZE, color)
    }
}

private fun DrawScope.drawShortStaff(
    colors: BellColors,
    ink: Color,
    background: Color,
    letters: TextMeasurer,
) {
    val gap = size.height / GAPS_DOWN
    val bottomLine = center.y + gap * 2
    repeat(STAFF_LINES) { i ->
        val y = bottomLine - gap * i
        drawLine(ink.copy(alpha = LINE_ALPHA), Offset(0f, y), Offset(size.width, y), gap * LINE_WIDTH)
    }
    StaffPen(this, gap, ink).clef(Offset(gap * CLEF_X, bottomLine - Bell.G.gapsAboveBottomLine * gap))
    val firstNote = gap * FIRST_NOTE_X
    val between = (size.width - gap * LAST_NOTE_MARGIN - firstNote) / (staffBells.size - 1)
    staffBells.forEachIndexed { i, bell ->
        val note = Offset(firstNote + between * i, bottomLine - bell.gapsAboveBottomLine * gap)
        StaffPen(this, gap, colors[bell]).note(note, NoteValue.Quarter, isStemUp = true, background)
        drawNoteLetter(bell, note, gap, letters, colors.letterOn(bell))
    }
}
