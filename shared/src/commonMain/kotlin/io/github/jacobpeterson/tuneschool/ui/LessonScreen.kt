package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.Speed
import io.github.jacobpeterson.tuneschool.ui.stage.BellStage
import kotlin.math.roundToInt

/** The song with its controls, as shown on the phone. */
@Composable
internal fun LessonScreen(
    state: PlayerState,
    lesson: LessonViewModel,
    isOnTv: Boolean,
) {
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), onBackCompleted = lesson::close)
    val settings by lesson.settings.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { lesson.pause() }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            TextButton(lesson::close, Modifier.align(Alignment.Start).heightIn(min = 48.dp)) { Text("All songs") }
            Text(
                state.song.title,
                Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            if (isOnTv) Text("Showing on your TV", style = MaterialTheme.typography.bodyMedium)
            BellStage(state, settings.noteShare, Modifier.weight(1f).fillMaxWidth())
            Controls(
                state = state,
                onTogglePlaying = lesson::togglePlaying,
                onRestart = lesson::restart,
                onSpeedChange = lesson::setSpeed,
            )
            NoteShareSlider(settings.noteShare, onChange = lesson::setNoteShare)
            BackingTrackSwitch(settings.hasBackingTrack, onChange = lesson::setBackingTrack)
        }
    }
}

@Composable
private fun Controls(
    state: PlayerState,
    onTogglePlaying: () -> Unit,
    onRestart: () -> Unit,
    onSpeedChange: (Speed) -> Unit,
) {
    Column(
        Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onTogglePlaying, Modifier.heightIn(min = 56.dp)) {
                Text(if (state.isPlaying) "Pause" else "Play", style = MaterialTheme.typography.titleMedium)
            }
            OutlinedButton(onRestart, Modifier.heightIn(min = 56.dp)) { Text("Start over") }
        }
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Speed.entries.forEach { speed ->
                FilterChip(
                    selected = speed == state.speed,
                    onClick = { onSpeedChange(speed) },
                    label = { Text(speed.label) },
                )
            }
        }
    }
}

@Composable
private fun NoteShareSlider(
    noteShare: NoteShare,
    onChange: (NoteShare) -> Unit,
) = SettingRow(Modifier) {
    val label = "${noteShare.percent}%"
    val lastStop = NoteShare.entries.lastIndex
    val slider = rememberSliderState(noteShare.ordinal.toFloat(), steps = lastStop - 1, 0f..lastStop.toFloat())
    Text("Notes")
    Slider(
        slider,
        onValueChange = {
            slider.value = it
            onChange(NoteShare.entries[it.roundToInt()])
        },
        Modifier.weight(1f).padding(horizontal = 16.dp).semantics {
            contentDescription = "Notes shown"
            stateDescription = label
        },
    )
    Text(label, Modifier.widthIn(min = 44.dp), textAlign = TextAlign.End)
}

@Composable
private fun BackingTrackSwitch(
    isOn: Boolean,
    onChange: (Boolean) -> Unit,
) = SettingRow(Modifier.toggleable(isOn, role = Role.Switch, onValueChange = onChange)) {
    Text("Backing track", Modifier.weight(1f))
    Switch(isOn, onCheckedChange = null)
}

@Composable
private fun SettingRow(
    modifier: Modifier,
    content: @Composable RowScope.() -> Unit,
) = Row(
    modifier
        .widthIn(max = 480.dp)
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .padding(horizontal = 24.dp),
    verticalAlignment = Alignment.CenterVertically,
    content = content,
)

private val Speed.label: String
    get() =
        when (this) {
            Speed.Slow -> "Slow"
            Speed.Medium -> "Medium"
            Speed.Full -> "Full speed"
        }
