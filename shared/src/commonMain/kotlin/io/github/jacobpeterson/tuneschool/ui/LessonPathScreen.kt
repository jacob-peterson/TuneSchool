package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.jacobpeterson.tuneschool.model.Song

/** The [lessons] in order, each locked until the one before it is passed. */
@Composable
internal fun LessonPathScreen(
    profile: Profile,
    lessons: List<Song>,
    bestScores: Map<String, SongBests>,
    path: LessonPath,
    onPlay: (Song, PlayMode) -> Unit,
    onSwitchProfile: () -> Unit,
    listState: LazyListState,
) {
    var pickedTitle by rememberSaveable { mutableStateOf<String?>(null) }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding()) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Lessons", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
                    Text("Perform a lesson and earn $STARS_TO_MOVE_ON stars to open the next one.")
                }
                ProfileButton(profile, onSwitchProfile)
            }
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(lessons, key = { it.title }) { lesson ->
                    val isOpen = path.isOpen(lesson)
                    SongCard(
                        lesson,
                        stars = bestScores[lesson.title]?.topStars,
                        onClick = { pickedTitle = lesson.title },
                        Modifier.fillMaxWidth(),
                        isLocked = !isOpen,
                    ) { LessonMark(isOpen, isPassed = path.isPassed(lesson)) }
                }
            }
        }
    }
    lessons.find { it.title == pickedTitle }?.let { lesson ->
        PlayModePanel(
            lesson,
            bestScores[lesson.title].orEmpty(),
            onPick = { mode ->
                pickedTitle = null
                onPlay(lesson, mode)
            },
            onClose = { pickedTitle = null },
        )
    }
}

@Composable
private fun LessonMark(
    isOpen: Boolean,
    isPassed: Boolean,
) = Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
    when {
        !isOpen -> Icon(Icons.Lock, contentDescription = "Locked")
        isPassed -> Icon(Icons.Check, contentDescription = "Passed", tint = MaterialTheme.colorScheme.primary)
    }
}
