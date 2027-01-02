package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/** Switches tabs in the style of the platform. The [opacity] hides a bar that would cover other screens. */
@Composable
internal expect fun HomeTabBar(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    opacity: () -> Float,
)

@Composable
internal fun PlainHomeTabBar(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
) = NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest) {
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
