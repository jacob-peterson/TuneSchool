package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp

internal enum class HomeTab(
    val icon: ImageVector,
) {
    Songs(Icons.MusicNote),
    Lessons(Icons.School),
}

/** The [content] of the [selected] tab, which goes on behind a bar at the bottom of the height it is given. */
@Composable
internal fun HomeTabs(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    barOpacity: () -> Float,
    content: @Composable (HomeTab, barHeight: Dp) -> Unit,
) = Scaffold(
    bottomBar = { HomeTabBar(selected, onSelect, barOpacity) },
    contentWindowInsets = WindowInsets(0),
) { padding -> content(selected, padding.calculateBottomPadding()) }
