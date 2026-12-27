package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
internal fun DeleteDialog(
    heading: String,
    warning: String,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) = AlertDialog(
    onDismissRequest = onCancel,
    title = { Text(heading) },
    text = { Text(warning) },
    confirmButton = { TextButton(onDelete) { Text("Delete") } },
    dismissButton = { TextButton(onCancel) { Text("Cancel") } },
)
