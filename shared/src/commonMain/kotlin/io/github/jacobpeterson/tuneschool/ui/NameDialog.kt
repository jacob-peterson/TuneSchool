package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization

/** Asks for a song name that no other song has. */
@Composable
internal fun NameDialog(
    heading: String,
    currentName: String,
    isTitleTaken: (String) -> Boolean,
    onSave: (String) -> Unit,
    onCancel: () -> Unit,
) {
    val name = rememberTextFieldState(currentName)
    val title = name.text.trim().toString()
    val isTaken = !title.equals(currentName, ignoreCase = true) && isTitleTaken(title)
    val canSave = title.isNotEmpty() && !isTaken
    val focus = remember { FocusRequester() }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(heading) },
        text = {
            LaunchedEffect(Unit) { focus.requestFocus() }
            OutlinedTextField(
                name,
                Modifier.focusRequester(focus),
                label = { Text("Name") },
                supportingText = { if (isTaken) Text("There is already a song with this name") },
                isError = isTaken,
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions =
                    KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                onKeyboardAction = { if (canSave) onSave(title) },
            )
        },
        confirmButton = { TextButton(onClick = { onSave(title) }, enabled = canSave) { Text("Save") } },
        dismissButton = { TextButton(onCancel) { Text("Cancel") } },
    )
}
