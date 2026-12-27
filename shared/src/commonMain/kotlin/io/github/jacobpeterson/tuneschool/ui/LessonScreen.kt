package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.Speed
import io.github.jacobpeterson.tuneschool.ui.stage.BellStage

/** The song with its controls, as shown on the phone. */
@Composable
internal fun LessonScreen(
    lesson: LessonViewModel,
    isOnTv: Boolean,
) {
    val state by lesson.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { lesson.pause() }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                state.song.title,
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            if (isOnTv) Text("Showing on your TV", style = MaterialTheme.typography.bodyMedium)
            BellStage(state, Modifier.weight(1f).fillMaxWidth())
            Controls(
                state = state,
                onTogglePlaying = lesson::togglePlaying,
                onRestart = lesson::restart,
                onSpeedChange = lesson::setSpeed,
            )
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
    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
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

private val Speed.label: String
    get() =
        when (this) {
            Speed.Slow -> "Slow"
            Speed.Medium -> "Medium"
            Speed.Full -> "Full speed"
        }
