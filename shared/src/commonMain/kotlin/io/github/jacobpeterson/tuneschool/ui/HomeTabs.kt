package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

internal enum class HomeTab(
    val icon: ImageVector,
) {
    Songs(Icons.MusicNote),
    Lessons(Icons.School),
}

/** The [content] of the [selected] tab, above a bar to switch between them. */
@Composable
internal fun HomeTabs(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    content: @Composable (HomeTab) -> Unit,
) = Scaffold(
    bottomBar = {
        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest) {
            HomeTab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = tab == selected,
                    onClick = { onSelect(tab) },
                    icon = { Icon(tab.icon, contentDescription = null) },
                    label = { Text(tab.name) },
                    colors =
                        NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                        ),
                )
            }
        }
    },
    contentWindowInsets = WindowInsets(0),
) { padding ->
    Box(Modifier.padding(padding).consumeWindowInsets(padding)) { content(selected) }
}
