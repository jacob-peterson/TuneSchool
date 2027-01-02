package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.jacobpeterson.tuneschool.model.NoteView
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.difficulty
import io.github.jacobpeterson.tuneschool.player.Speed
import io.github.jacobpeterson.tuneschool.ui.stage.NoteViewPicture
import io.github.jacobpeterson.tuneschool.ui.theme.color

/** Slides up when a [song] is picked, to choose how to play it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayModePanel(
    song: Song,
    bests: SongBests,
    view: NoteView,
    onViewChange: (NoteView) -> Unit,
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
            NoteViews(view, onViewChange)
            SongModes(bests, onPick)
        }
    }
}

@Composable
private fun NoteViews(
    chosen: NoteView,
    onChoose: (NoteView) -> Unit,
) = Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    NoteView.entries.forEach { view ->
        NoteViewButton(view, isChosen = view == chosen, Modifier.weight(1f)) { onChoose(view) }
    }
}

@Composable
private fun NoteViewButton(
    view: NoteView,
    isChosen: Boolean,
    modifier: Modifier,
    onChoose: () -> Unit,
) {
    val highlight = MaterialTheme.colorScheme.primary
    Card(
        modifier.clip(CardDefaults.shape).selectable(isChosen, role = Role.RadioButton, onClick = onChoose),
        border = BorderStroke(3.dp, if (isChosen) highlight else Color.Transparent),
    ) {
        NoteViewPicture(view, Modifier.fillMaxWidth().padding(12.dp).height(84.dp))
        Text(
            view.label,
            Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp),
            color = if (isChosen) highlight else Color.Unspecified,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

private val NoteView.label: String
    get() =
        when (this) {
            NoteView.FallingBells -> "Falling bells"
            NoteView.Staff -> "Music staff"
        }

@Composable
private fun SongModes(
    bests: SongBests,
    onPick: (PlayMode) -> Unit,
) {
    Card(onClick = { onPick(PlayMode.Practice) }, Modifier.fillMaxWidth()) {
        ModeSummary(
            "Practice",
            "The app plays the bells with you. Slow it down or start with fewer notes.",
            Icons.Play,
        )
    }
    Card(Modifier.fillMaxWidth()) {
        ModeSummary(
            "Perform",
            "Ring your own bells while the app listens, and earn up to three stars.",
            Icons.Star,
        )
        Row(
            Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Level.entries.forEach { level ->
                LevelButton(level, bests[level], Modifier.weight(1f)) { onPick(PlayMode.Perform(level)) }
            }
        }
    }
}

@Composable
private fun ModeSummary(
    name: String,
    description: String,
    icon: ImageVector,
) = Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
    Icon(icon, contentDescription = null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
    Column(Modifier.padding(start = 16.dp)) {
        Text(name, style = MaterialTheme.typography.titleLarge)
        Text(description, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Starts a performance at a [level], and shows how the [best] one went. */
@Composable
private fun LevelButton(
    level: Level,
    best: BestScore?,
    modifier: Modifier,
    onClick: () -> Unit,
) = Card(
    onClick,
    modifier,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
    border = BorderStroke(2.dp, level.color),
) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(level.name, style = MaterialTheme.typography.titleMedium)
        Text(
            if (level.speed == Speed.Full) "Full speed" else "${level.speed.percent}% speed",
            style = MaterialTheme.typography.bodySmall,
        )
        StarRow(EarnedStars(best?.stars ?: 0, level), starSize = 20.dp)
        Text(best?.points?.grouped() ?: "No score", style = MaterialTheme.typography.bodySmall)
    }
}
