package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer

/** Keeps what this draws in [layer] too, if [toolbarBackdrop] needs it on this platform. */
internal expect fun Modifier.shownBehindToolbar(layer: GraphicsLayer): Modifier

/**
 * Fills this area less the bottom [hidden] pixels in the style of the platform, tinted with [color].
 *
 * The [behind] layer has what scrolls under the toolbar, and both must start at the same corner of the screen.
 */
internal expect fun Modifier.toolbarBackdrop(
    behind: GraphicsLayer,
    color: Color,
    hidden: () -> Int,
): Modifier
