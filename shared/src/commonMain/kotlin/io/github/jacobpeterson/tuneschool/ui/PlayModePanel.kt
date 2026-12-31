package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.difficulty

/** Slides up when a [song] is picked, to choose how to play it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayModePanel(
    song: Song,
    best: BestScore?,
    onPick: (PlayMode) -> Unit,
    onClose: () -> Unit,
) {
    val sheet =
        rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))
    ModalBottomSheet(onClose, sheetState = sheet, containerColor = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DifficultyIcon(song.difficulty, Modifier.size(48.dp))
                Text(
                    song.title,
                    Modifier.padding(start = 12.dp).semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            ModeCard(
                "Practice",
                "The app plays the bells with you. Slow it down or start with fewer notes.",
                Icons.Play,
                onClick = { onPick(PlayMode.Practice) },
            )
            ModeCard(
                "Perform",
                "Ring your own bells while the app listens, and earn up to three stars.",
                Icons.Star,
                onClick = { onPick(PlayMode.Perform) },
            ) {
                if (best != null) {
                    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StarRow(best.stars, starSize = 20.dp)
                        Text("Best ${best.points.grouped()}", Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeCard(
    name: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    extra: @Composable () -> Unit = {},
) = Card(onClick, Modifier.fillMaxWidth()) {
    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.padding(start = 16.dp)) {
            Text(name, style = MaterialTheme.typography.titleLarge)
            Text(description, style = MaterialTheme.typography.bodyMedium)
            extra()
        }
    }
}
