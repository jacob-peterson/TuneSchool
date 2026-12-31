package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Whether the app plays the bells for practice, or listens to real ones and scores them. */
@Composable
internal fun ModePicker(
    isScored: Boolean,
    onChange: (isScored: Boolean) -> Unit,
) = SingleChoiceSegmentedButtonRow(Modifier.padding(horizontal = 24.dp).widthIn(max = 400.dp).fillMaxWidth()) {
    listOf("Practice" to false, "Scored" to true).forEachIndexed { i, (name, scored) ->
        SegmentedButton(
            selected = isScored == scored,
            onClick = { onChange(scored) },
            shape = SegmentedButtonDefaults.itemShape(i, count = 2),
        ) { Text(name) }
    }
}
