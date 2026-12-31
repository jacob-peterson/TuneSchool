package io.github.jacobpeterson.tuneschool.ui.theme

import androidx.compose.ui.graphics.Color
import io.github.jacobpeterson.tuneschool.ui.Level

/** The color of the stars earned at this level. */
internal val Level.color: Color
    get() =
        when (this) {
            Level.Easy -> Color(0xFF7ED957)
            Level.Medium -> Color(0xFFFFD166)
            Level.Hard -> Color(0xFFFF5A52)
        }
