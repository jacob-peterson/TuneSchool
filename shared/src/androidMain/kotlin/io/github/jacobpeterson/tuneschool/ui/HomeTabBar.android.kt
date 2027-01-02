package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.runtime.Composable

@Composable
internal actual fun HomeTabBar(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    opacity: () -> Float,
) = PlainHomeTabBar(selected, onSelect)
