package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal actual fun SearchField(
    search: TextFieldState,
    modifier: Modifier,
) = PlainSearchField(search, modifier)
