package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.SongRecorder
import io.github.jacobpeterson.tuneschool.ui.stage.BellStage
import io.github.jacobpeterson.tuneschool.ui.stage.BellStrikers
import io.github.jacobpeterson.tuneschool.ui.stage.FallingBellTouchArea
import io.github.jacobpeterson.tuneschool.ui.stage.StrikeStage

private val RecordRed = Color(0xFFE53935)

/** All eight bells to tap or ring for real, and a button to record them. A finished recording can be changed. */
@Composable
internal fun CreatorScreen(
    recorder: SongRecorder,
    lesson: LessonViewModel,
    onBack: () -> Unit,
) {
    val state by recorder.state.collectAsStateWithLifecycle()
    val playing by lesson.state.collectAsStateWithLifecycle()
    val preview = lastOf(playing)?.takeIf { state.hasFinishedTake }
    val sounds by lesson.tableBells.sounds.collectAsStateWithLifecycle()
    val bellToLearn = sounds.nextToLearn
    var usesRealBells by rememberSaveable { mutableStateOf(bellToLearn == null) }
    // While a recording plays, the microphone would hear it too.
    val isMicAllowed = if (usesRealBells && preview == null) listenTo(lesson.tableBells, lesson::hearNewBell) else null
    var isNaming by rememberSaveable { mutableStateOf(false) }
    var isDiscarding by rememberSaveable { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        lesson.stopRecording()
        lesson.pause()
    }

    val stage: @Composable (Modifier) -> Unit = { modifier ->
        if (preview == null) {
            Box(modifier) {
                StrikeStage(state.recent, recorder::now, Modifier.fillMaxSize())
                BellStrikers(onStrike = lesson::tapBell, Modifier.fillMaxSize())
            }
        } else {
            Box(modifier) {
                BellStage(preview, NoteShare.All, hiddenBells = emptySet(), Modifier.fillMaxSize(), Bell.entries)
                FallingBellTouchArea(preview, onTouch = lesson::removeNote, Modifier.fillMaxSize())
                BellStrikers(onStrike = lesson::addNote, Modifier.fillMaxSize())
            }
        }
    }
    val controls: @Composable () -> Unit = {
        if (preview == null) {
            RecordButton(state.isRecording, if (state.isRecording) lesson::stopRecording else recorder::record)
        } else {
            OutlinedIconButton(lesson::restart, Modifier.size(56.dp)) {
                Icon(Icons.StartOver, contentDescription = "Start over", Modifier.size(28.dp))
            }
            PlayButton(preview.isPlaying, lesson::togglePlaying)
        }
    }

    Surface(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.safeDrawingPadding()) {
            val isLandscape = maxWidth > maxHeight
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ScreenHeader(NEW_SONG, onBack, actionCount = 2) {
                    if (preview != null) {
                        HeaderButton(
                            HeaderAction.Delete,
                            "Delete",
                            onClick = {
                                lesson.pause()
                                isDiscarding = true
                            },
                        )
                        HeaderButton(
                            HeaderAction.Done,
                            "Done",
                            onClick = {
                                lesson.pause()
                                isNaming = true
                            },
                        )
                    }
                }
                if (isMicAllowed == true && bellToLearn != null) {
                    BellLesson(bellToLearn, lesson.tableBells::forgetLast)
                    TextButton(onClick = { usesRealBells = false }) { Text("Just tap instead") }
                    return@Column
                }
                Text(
                    when {
                        preview?.isPlaying == true -> "Tap to add bells. Tap falling ones to remove."
                        preview != null -> "Play it back to hear it or change it."
                        isMicAllowed == false -> MIC_NEEDED
                        isMicAllowed == true && state.isRecording -> "Recording. Ring your bells or tap these!"
                        isMicAllowed == true -> "Ring your bells or tap these. Record to save a song."
                        state.isRecording -> "Recording. Tap the bells!"
                        else -> "Tap the bells. Record to save a song."
                    },
                    Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                if (!usesRealBells && preview == null && !state.isRecording) {
                    TextButton(onClick = { usesRealBells = true }) { Text("Use my real bells") }
                }
                if (isLandscape) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        stage(Modifier.weight(1f).fillMaxHeight())
                        Column(
                            Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) { controls() }
                    }
                } else {
                    stage(Modifier.weight(1f).fillMaxWidth())
                    Row(
                        Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) { controls() }
                }
            }
        }
    }
    if (isDiscarding) {
        DeleteRecordingDialog(
            onDelete = {
                isDiscarding = false
                lesson.discardRecording()
            },
            onCancel = { isDiscarding = false },
        )
    }
    if (isNaming) {
        NameDialog(
            heading = "Save your song",
            currentName = "",
            lesson::isTitleTaken,
            onSave = {
                isNaming = false
                lesson.saveRecording(it)
            },
            onCancel = { isNaming = false },
        )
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

@Composable
internal fun DeleteRecordingDialog(
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) = DeleteDialog(heading = "Delete this recording?", warning = "You haven't saved it.", onDelete, onCancel)
