package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction

internal const val SEARCH_HINT = "Search songs"

/** Edits the [search] in the style of the platform. */
@Composable
internal expect fun SearchField(
    search: TextFieldState,
    modifier: Modifier,
)

@Composable
internal fun PlainSearchField(
    search: TextFieldState,
    modifier: Modifier,
) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        search,
        modifier,
        placeholder = { Text(SEARCH_HINT) },
        trailingIcon = {
            if (search.text.isNotEmpty()) TextButton(onClick = search::clearText) { Text("Clear") }
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
        onKeyboardAction = { focus.clearFocus() },
        shape = CircleShape,
    )
}
