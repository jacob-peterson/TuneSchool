package io.github.jacobpeterson.tuneschool.ui.theme

import androidx.compose.ui.graphics.Color
import io.github.jacobpeterson.tuneschool.model.Bell

/** The usual desk bell colors, so children can match the screen to the bells on the table. */
internal val Bell.color: Color
    get() =
        when (this) {
            Bell.LowC, Bell.HighC -> Color(0xFFE53935)
            Bell.D -> Color(0xFFFB8C00)
            Bell.E -> Color(0xFFFDD835)
            Bell.F -> Color(0xFF7CB342)
            Bell.G -> Color(0xFF00897B)
            Bell.A -> Color(0xFF7E57C2)
            Bell.B -> Color(0xFFEC5FA0)
        }

/** The color for lettering on top of [color]. */
internal val Bell.letterColor: Color
    get() = if (this == Bell.E || this == Bell.D || this == Bell.F) Color(0xFF14172E) else Color.White
