package io.github.jacobpeterson.tuneschool.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import io.github.jacobpeterson.tuneschool.model.Bell

/** Anything brighter than this needs dark lettering. */
private const val BRIGHT = 0.33f

private val DarkLetter = Color(0xFF14172E)

/** The colors that desk bells come in. */
internal enum class BellPaint(
    val label: String,
    val color: Color,
) {
    Red("Red", Color(0xFFE53935)),
    Orange("Orange", Color(0xFFFB8C00)),
    Yellow("Yellow", Color(0xFFFDD835)),
    LightGreen("Light green", Color(0xFF7CB342)),
    DarkGreen("Dark green", Color(0xFF2E7D32)),
    Teal("Teal", Color(0xFF00897B)),
    LightBlue("Light blue", Color(0xFF4FC3F7)),
    Blue("Blue", Color(0xFF1E88E5)),
    DarkBlue("Dark blue", Color(0xFF3949AB)),
    Purple("Purple", Color(0xFF7E57C2)),
    Pink("Pink", Color(0xFFEC5FA0)),
    Brown("Brown", Color(0xFF8D6E63)),
    Gold("Gold", Color(0xFFC9A227)),
    White("White", Color(0xFFF5F5F5)),
    Silver("Silver", Color(0xFF9E9E9E)),
    Black("Black", Color(0xFF50525F)),
    ;

    /** The color for lettering on top of this one. */
    val letterColor: Color get() = if (color.luminance() > BRIGHT) DarkLetter else Color.White
}

private val usualPaints =
    mapOf(
        Bell.LowC to BellPaint.Red,
        Bell.D to BellPaint.Orange,
        Bell.E to BellPaint.Yellow,
        Bell.F to BellPaint.LightGreen,
        Bell.G to BellPaint.Teal,
        Bell.A to BellPaint.Purple,
        Bell.B to BellPaint.Pink,
        Bell.HighC to BellPaint.Red,
    )

/** The color of each bell, so that children can match the screen to the bells on the table. */
internal data class BellColors(
    val paints: Map<Bell, BellPaint> = usualPaints,
) {
    operator fun get(bell: Bell): Color = paints.getValue(bell).color

    fun letterOn(bell: Bell): Color = paints.getValue(bell).letterColor

    fun with(
        bell: Bell,
        paint: BellPaint,
    ) = BellColors(paints + (bell to paint))
}

internal val LocalBellColors = staticCompositionLocalOf { BellColors() }
