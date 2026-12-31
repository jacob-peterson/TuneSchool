package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

private const val LONGEST_NAME = 20
private val AnimalShape = RoundedCornerShape(12.dp)

/** Asks for the name and animal of a profile. */
@Composable
internal fun ProfileDialog(
    heading: String,
    name: String,
    animal: Animal,
    onSave: (name: String, animal: Animal) -> Unit,
    onCancel: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val typed = rememberTextFieldState(name)
    var chosen by rememberSaveable { mutableStateOf(animal) }
    val trimmed = typed.text.trim().toString()
    val save = { if (trimmed.isNotEmpty()) onSave(trimmed, chosen) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(heading) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AnimalChoices(chosen, onChoose = { chosen = it })
                OutlinedTextField(
                    typed,
                    label = { Text("Name") },
                    inputTransformation = InputTransformation.maxLengthTrim(LONGEST_NAME),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    keyboardOptions =
                        KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                    onKeyboardAction = { save() },
                )
                if (onDelete != null) {
                    TextButton(onDelete) { Text("Delete profile", color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = { TextButton(onClick = save, enabled = trimmed.isNotEmpty()) { Text("Save") } },
        dismissButton = { TextButton(onCancel) { Text("Cancel") } },
    )
}

@Composable
private fun AnimalChoices(
    chosen: Animal,
    onChoose: (Animal) -> Unit,
) = Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    Animal.entries.forEach { animal ->
        val isChosen = animal == chosen
        AnimalIcon(
            animal,
            contentDescription = animal.name,
            Modifier
                .weight(1f)
                .aspectRatio(1f)
                .clip(AnimalShape)
                .selectable(isChosen, role = Role.RadioButton) { onChoose(animal) }
                .background(if (isChosen) MaterialTheme.colorScheme.background else Color.Transparent)
                .border(2.dp, if (isChosen) MaterialTheme.colorScheme.primary else Color.Transparent, AnimalShape)
                .padding(6.dp),
        )
    }
}
