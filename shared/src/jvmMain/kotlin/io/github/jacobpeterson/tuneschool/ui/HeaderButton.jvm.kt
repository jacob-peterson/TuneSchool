package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal actual fun HeaderButton(
    action: HeaderAction,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier,
) = PlainHeaderButton(action, label, onClick, modifier)
