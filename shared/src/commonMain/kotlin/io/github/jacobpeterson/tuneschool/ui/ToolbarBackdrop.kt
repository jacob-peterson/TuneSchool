package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset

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

/** Keeps a toolbar clear of the edges of the screen, moved up by [collapsedBy] pixels, over what is [behind] it. */
@Composable
internal fun Modifier.toolbar(
    behind: GraphicsLayer,
    collapsedBy: () -> Int = { 0 },
): Modifier =
    toolbarBackdrop(behind, MaterialTheme.colorScheme.background, collapsedBy)
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        .offset { IntOffset(0, -collapsedBy()) }
        .keepTouches()

/** Stops touches between the buttons from reaching what is behind them. */
private fun Modifier.keepTouches() = pointerInput(Unit) {}
