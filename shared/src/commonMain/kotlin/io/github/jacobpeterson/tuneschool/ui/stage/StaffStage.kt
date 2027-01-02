package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.NoteView
import io.github.jacobpeterson.tuneschool.model.StaffNote
import io.github.jacobpeterson.tuneschool.model.StaffRest
import io.github.jacobpeterson.tuneschool.model.StaffSymbol
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.model.onStaff
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.glow
import io.github.jacobpeterson.tuneschool.player.notesToShow
import io.github.jacobpeterson.tuneschool.player.strikeGlow
import io.github.jacobpeterson.tuneschool.ui.theme.BellColors
import io.github.jacobpeterson.tuneschool.ui.theme.LocalBellColors
import kotlin.time.Duration

private const val LINE_ALPHA = 0.45f
private const val GLOW_ALPHA = 0.6f

// Sizes are in gaps between staff lines.
private const val LINE_WIDTH = 0.08f
private const val NOW_WIDTH = 0.2f
private const val LETTER_HEIGHT = 0.72f

/** The colors a staff is drawn in, and whether its notes have the help of their bell's color and letter. */
private class StaffStyle(
    val ink: Color,
    val background: Color,
    val now: Color,
    private val bells: BellColors,
    view: NoteView,
) {
    val hasLetters = view == NoteView.LetteredStaff
    private val hasColors = view != NoteView.PlainStaff

    fun colorOf(bell: Bell): Color = if (hasColors) bells[bell] else ink

    fun letterOn(bell: Bell): Color = bells.letterOn(bell)
}

/**
 * The song's notes move from right to left along a staff and are due when they reach the line near the clef.
 *
 * The place of each bell lights up there as it is due, or as it is struck if there are [strikes] to follow.
 */
@Composable
internal fun StaffStage(
    state: PlayerState,
    noteShare: NoteShare,
    view: NoteView,
    modifier: Modifier = Modifier,
    strikes: List<Strike>? = null,
) {
    val position by playbackPosition(state)
    val song = state.song
    val shown = remember(song, noteShare) { song.notesToShow(noteShare, emptySet()) }
    val symbols =
        remember(song, shown) {
            val starts = shown.map { it.start to it.bell }.toSet()
            val hidden = song.notes.filter { (it.start to it.bell) !in starts }
            song.onStaff().filterNot { symbol ->
                symbol is StaffNote && hidden.any { symbol.start in it.start..<it.end }
            }
        }
    val bars =
        remember(song) { song.rhythm?.let { it.measures.filter(Duration::isPositive) + song.duration }.orEmpty() }
    val colors = MaterialTheme.colorScheme
    val bellColors = LocalBellColors.current
    val style =
        remember(view, colors, bellColors) {
            StaffStyle(colors.onSurface, colors.surface, colors.primary, bellColors, view)
        }
    val letters = rememberTextMeasurer(cacheSize = 2 * Bell.entries.size)
    Canvas(modifier.clipToBounds().semantics { contentDescription = "Notes on a staff in time with ${song.title}" }) {
        val layout = StaffLayout(size, song.notes)
        val now = position
        drawStaff(layout, style)
        bars.forEach { drawBarLine(layout.xAt(it, now) - layout.gap * NOTE_WIDTH, layout, style) }
        Bell.entries.forEach { bell ->
            val glow = strikes?.strikeGlow(bell, now) ?: shown.glow(bell, now)
            val center = Offset(layout.nowX, layout.noteY(bell))
            val color = style.colorOf(bell).copy(alpha = glow * GLOW_ALPHA)
            if (glow > 0f) drawCircle(color, layout.gap * (2f - glow), center)
        }
        symbols.forEach { drawSymbol(it, now, layout, style, letters) }
    }
}

private fun DrawScope.drawStaff(
    layout: StaffLayout,
    style: StaffStyle,
) {
    val gap = layout.gap
    val thickness = gap * LINE_WIDTH
    layout.lines.forEach { y ->
        drawLine(style.ink.copy(alpha = LINE_ALPHA), Offset(0f, y), Offset(size.width, y), thickness)
    }
    StaffPen(this, gap, style.ink).clef(Offset(gap * 2, layout.noteY(Bell.G)))
    drawLine(
        style.now.copy(alpha = GLOW_ALPHA),
        Offset(layout.nowX, layout.lines.first() - gap * 2),
        Offset(layout.nowX, layout.lines.last() + gap * 2),
        strokeWidth = gap * NOW_WIDTH,
    )
}

private fun DrawScope.drawBarLine(
    x: Float,
    layout: StaffLayout,
    style: StaffStyle,
) {
    val alpha = LINE_ALPHA * layout.visibilityAt(x)
    val top = Offset(x, layout.lines.first())
    if (alpha >
        0f
    ) {
        drawLine(style.ink.copy(alpha = alpha), top, Offset(x, layout.lines.last()), layout.gap * LINE_WIDTH)
    }
}

private fun DrawScope.drawSymbol(
    symbol: StaffSymbol,
    now: Duration,
    layout: StaffLayout,
    style: StaffStyle,
    letters: TextMeasurer,
) {
    val gap = layout.gap
    val x = layout.xAt(symbol.start, now)
    val alpha = layout.visibilityAt(x)
    if (alpha == 0f || x > size.width + gap * 2) return
    when (symbol) {
        is StaffRest -> {
            StaffPen(this, gap, style.ink.copy(alpha = alpha)).rest(Offset(x, layout.noteY(Bell.B)), symbol.value)
        }

        is StaffNote -> {
            val center = Offset(x, layout.noteY(symbol.bell))
            val pen = StaffPen(this, gap, style.colorOf(symbol.bell).copy(alpha = alpha))
            if (symbol.bell == Bell.LowC) {
                val reach = Offset(gap, 0f)
                drawLine(style.ink.copy(alpha = alpha), center - reach, center + reach, gap * LINE_WIDTH)
            }
            val isStemUp = symbol.bell < Bell.B
            pen.note(center, symbol.value, isStemUp, style.background)
            symbol.tiedFrom?.let {
                pen.tie(Offset(layout.xAt(it, now), center.y), center, isBelow = isStemUp)
            }
            if (style.hasLetters && symbol.tiedFrom == null) {
                val ink = if (symbol.value.isHollow) style.ink else style.letterOn(symbol.bell)
                drawNoteLetter(symbol.bell, center, gap, letters, ink.copy(alpha = alpha))
            }
        }
    }
}

private fun DrawScope.drawNoteLetter(
    bell: Bell,
    center: Offset,
    gap: Float,
    letters: TextMeasurer,
    color: Color,
) {
    val style = TextStyle(fontSize = (gap * LETTER_HEIGHT).toSp(), fontWeight = FontWeight.Bold)
    val text = letters.measure(bell.letter, style)
    drawText(text, color, topLeft = center - Offset(text.size.width / 2f, text.size.height / 2f))
}

/** Notes fade out between the line where they are due and the clef. */
private fun StaffLayout.visibilityAt(x: Float): Float = (1 - (nowX - x) / (gap * 2)).coerceIn(0f, 1f)
