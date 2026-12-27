package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jacobpeterson.tuneschool.ui.theme.TuneSchoolTheme

@Composable
fun App() = App(lesson = viewModel { LessonViewModel() }, isOnTv = false)

/** The song list, or the song picked from it. */
@Composable
internal fun App(
    lesson: LessonViewModel,
    isOnTv: Boolean,
) = TuneSchoolTheme {
    val state by lesson.state.collectAsStateWithLifecycle()
    val songs by lesson.songs.collectAsStateWithLifecycle()
    val search = rememberTextFieldState()
    val songListState = rememberLazyListState()
    when (val playing = state) {
        null -> HomeScreen(songs, lesson.savedSongs, onPickSong = lesson::open, search, songListState)
        else -> LessonScreen(playing, lesson, isOnTv)
    }
}
