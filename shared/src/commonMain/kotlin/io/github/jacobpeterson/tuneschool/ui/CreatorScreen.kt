package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jacobpeterson.tuneschool.player.SongRecorder
import io.github.jacobpeterson.tuneschool.ui.stage.BellStrikers
import io.github.jacobpeterson.tuneschool.ui.stage.StrikeStage

private val RecordRed = Color(0xFFE53935)

/** All eight bells to tap, and a button that records them as a new song. */
@Composable
internal fun CreatorScreen(
    recorder: SongRecorder,
    lesson: LessonViewModel,
) {
    val state by recorder.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { recorder.stop() }

    val stage: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier) {
            StrikeStage(state.recent, recorder::now, Modifier.fillMaxSize())
            BellStrikers(onStrike = lesson::tapBell, Modifier.fillMaxSize())
        }
    }
    val recordButton: @Composable () -> Unit = {
        RecordButton(state.isRecording, onClick = { if (state.isRecording) recorder.stop() else recorder.record() })
    }

    Surface(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.safeDrawingPadding()) {
            val isLandscape = maxWidth > maxHeight
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ScreenHeader("New song", onBack = lesson::close)
                Text(
                    if (state.isRecording) "Recording. Tap the bells!" else "Tap the bells. Record to save a song.",
                    Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                if (isLandscape) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        stage(Modifier.weight(1f).fillMaxHeight())
                        Box(Modifier.padding(horizontal = 16.dp)) { recordButton() }
                    }
                } else {
                    stage(Modifier.weight(1f).fillMaxWidth())
                    Box(Modifier.padding(16.dp)) { recordButton() }
                }
            }
        }
    }
    if (state.hasFinishedTake) {
        SaveDialog(lesson::isTitleTaken, onSave = lesson::saveRecording, onDiscard = recorder::discard)
    }
}

@Composable
private fun RecordButton(
    isRecording: Boolean,
    onClick: () -> Unit,
) = FilledIconButton(
    onClick,
    Modifier.size(72.dp),
    colors = IconButtonDefaults.filledIconButtonColors(containerColor = RecordRed, contentColor = Color.White),
) {
    Icon(
        if (isRecording) Icons.Stop else Icons.Record,
        contentDescription = if (isRecording) "Stop recording" else "Record",
        Modifier.size(40.dp),
    )
}

/** Asks for a name. Only its buttons close it, so that a stray tap cannot lose the recording. */
@Composable
private fun SaveDialog(
    isTitleTaken: (String) -> Boolean,
    onSave: (String) -> Unit,
    onDiscard: () -> Unit,
) {
    val name = rememberTextFieldState()
    val title = name.text.trim().toString()
    val isTaken = isTitleTaken(title)
    val canSave = title.isNotEmpty() && !isTaken
    val focus = remember { FocusRequester() }
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Save your song") },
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
        dismissButton = { TextButton(onDiscard) { Text("Discard") } },
    )
}
