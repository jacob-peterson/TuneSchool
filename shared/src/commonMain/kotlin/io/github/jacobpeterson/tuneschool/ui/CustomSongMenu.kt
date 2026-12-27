package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.jacobpeterson.tuneschool.model.Song

private enum class Step { Closed, Choosing, Renaming, Deleting }

/** Renames or deletes a [song] made in the app. */
@Composable
internal fun CustomSongMenu(
    song: Song,
    lesson: LessonViewModel,
) {
    var step by rememberSaveable { mutableStateOf(Step.Closed) }
    val close = { step = Step.Closed }
    val choose = { next: Step ->
        lesson.pause()
        step = next
    }
    Box {
        IconButton(onClick = { step = Step.Choosing }) { Icon(Icons.More, contentDescription = "More") }
        DropdownMenu(expanded = step == Step.Choosing, onDismissRequest = close) {
            DropdownMenuItem(text = { Text("Rename") }, onClick = { choose(Step.Renaming) })
            DropdownMenuItem(text = { Text("Delete") }, onClick = { choose(Step.Deleting) })
        }
    }
    when (step) {
        Step.Renaming -> {
            NameDialog(
                heading = "Rename your song",
                currentName = song.title,
                lesson::isTitleTaken,
                onSave = {
                    close()
                    lesson.rename(song, it)
                },
                onCancel = close,
            )
        }

        Step.Deleting -> {
            DeleteDialog(
                song,
                onDelete = {
                    close()
                    lesson.delete(song)
                },
                onCancel = close,
            )
        }

        Step.Closed, Step.Choosing -> {}
    }
}

@Composable
private fun DeleteDialog(
    song: Song,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) = AlertDialog(
    onDismissRequest = onCancel,
    title = { Text("Delete ${song.title}?") },
    text = { Text("You can't get it back.") },
    confirmButton = { TextButton(onDelete) { Text("Delete") } },
    dismissButton = { TextButton(onCancel) { Text("Cancel") } },
)
