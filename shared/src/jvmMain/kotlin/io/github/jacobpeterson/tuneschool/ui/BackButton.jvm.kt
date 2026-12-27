package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal actual fun BackButton(
    destination: String,
    onClick: () -> Unit,
    modifier: Modifier,
) = ArrowBackButton(destination, onClick, modifier)
