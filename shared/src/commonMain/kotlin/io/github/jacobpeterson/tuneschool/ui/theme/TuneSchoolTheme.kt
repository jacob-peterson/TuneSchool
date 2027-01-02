package io.github.jacobpeterson.tuneschool.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val Night = Color(0xFF14172E)
private val Dusk = Color(0xFF252A4D)
private val Moonlight = Color(0xFFF4F1E6)
private val Lamplight = Color(0xFFFFD166)

// Always dark, so the bell colors stand out the same on a phone and on a TV.
private val Colors =
    darkColorScheme(
        primary = Lamplight,
        onPrimary = Night,
        background = Night,
        onBackground = Moonlight,
        surface = Night,
        onSurface = Moonlight,
        surfaceContainerHighest = Dusk,
        onSurfaceVariant = Moonlight,
    )

@Composable
internal fun TuneSchoolTheme(
    bellColors: BellColors,
    content: @Composable () -> Unit,
) = CompositionLocalProvider(LocalBellColors provides bellColors) {
    MaterialTheme(colorScheme = Colors, content = content)
}
