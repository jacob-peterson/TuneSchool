package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer

internal actual fun Modifier.shownBehindToolbar(layer: GraphicsLayer): Modifier = this

internal actual fun Modifier.toolbarBackdrop(
    behind: GraphicsLayer,
    color: Color,
    hidden: () -> Int,
): Modifier = drawBehind { drawRect(color, size = size.copy(height = size.height - hidden())) }
