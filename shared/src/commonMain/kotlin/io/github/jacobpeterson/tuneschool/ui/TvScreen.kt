package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jacobpeterson.tuneschool.ui.stage.BellStage

/** The song alone, filling a TV while the phone keeps the controls. */
@Composable
internal fun TvScreen(lesson: LessonViewModel) {
    val state by lesson.state.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize()) {
        // TVs can crop the edge of the picture, so nothing sits right against it.
        Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(state.song.title, style = MaterialTheme.typography.headlineMedium)
            BellStage(state, Modifier.weight(1f).fillMaxWidth())
        }
    }
}
