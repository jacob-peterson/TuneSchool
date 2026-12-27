package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.jacobpeterson.tuneschool.model.Difficulty
import kotlinx.coroutines.launch

private val bellLimits = 5..7
private val AnimalShape = RoundedCornerShape(16.dp)

/** Slides up from the bottom to sort and filter the songs. The list behind it changes with every tap. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SongChoicesPanel(
    choices: SongChoices,
    kinds: List<SongKind>,
    songCount: Int,
    onChange: (SongChoices) -> Unit,
    onClose: () -> Unit,
) {
    val sheet =
        rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))
    val scope = rememberCoroutineScope()
    ModalBottomSheet(onClose, sheetState = sheet, containerColor = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Sort and filter",
                    Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                )
                TextButton(onClick = { onChange(SongChoices()) }, enabled = !choices.isDefault) { Text("Reset") }
            }
            Choices("Sort") {
                SongOrder.entries.forEach { order ->
                    Choice(order.label, order == choices.order) { onChange(choices.copy(order = order)) }
                }
            }
            DifficultyChoices(choices.difficulties) { onChange(choices.copy(difficulties = it)) }
            Choices("Kind of song") {
                kinds.forEach { kind ->
                    Choice(kind.label, kind in choices.kinds) {
                        onChange(choices.copy(kinds = choices.kinds.toggle(kind)))
                    }
                }
            }
            Choices("Bells you need") {
                bellLimits.forEach { limit ->
                    val isChosen = limit == choices.mostBells
                    Choice("$limit or fewer", isChosen) {
                        onChange(choices.copy(mostBells = if (isChosen) null else limit))
                    }
                }
            }
            Button(
                onClick = { scope.launch { sheet.hide() }.invokeOnCompletion { onClose() } },
                Modifier.fillMaxWidth(),
            ) { Text(if (songCount == 1) "Show 1 song" else "Show $songCount songs") }
        }
    }
}

@Composable
private fun Choices(
    name: String,
    chips: @Composable () -> Unit,
) = Column {
    ChoicesHeading(name)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { chips() }
}

@Composable
private fun ChoicesHeading(name: String) =
    Text(
        name,
        Modifier.padding(bottom = 4.dp).semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleMedium,
    )

@Composable
private fun Choice(
    label: String,
    isChosen: Boolean,
    onClick: () -> Unit,
) = FilterChip(
    isChosen,
    onClick,
    label = { Text(label) },
    colors =
        FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
)

@Composable
private fun DifficultyChoices(
    chosen: Set<Difficulty>,
    onChange: (Set<Difficulty>) -> Unit,
) = Column {
    ChoicesHeading("Difficulty")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Difficulty.entries.forEach { difficulty ->
            val isChosen = difficulty in chosen
            DifficultyIcon(
                difficulty,
                Modifier
                    .clip(AnimalShape)
                    .toggleable(isChosen, role = Role.Checkbox) { onChange(chosen.toggle(difficulty)) }
                    .background(if (isChosen) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent)
                    .border(2.dp, if (isChosen) MaterialTheme.colorScheme.primary else Color.Transparent, AnimalShape)
                    .padding(6.dp)
                    .size(48.dp),
            )
        }
    }
}
