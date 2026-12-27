package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.SongRecorder
import io.github.jacobpeterson.tuneschool.ui.theme.TuneSchoolTheme

@Composable
fun App() = App(lesson = viewModel { LessonViewModel() }, isOnTv = false)

/** The song list, or the song picked from it or being made. */
@Composable
internal fun App(
    lesson: LessonViewModel,
    isOnTv: Boolean,
) = TuneSchoolTheme {
    val state by lesson.state.collectAsStateWithLifecycle()
    val recorder by lesson.recorder.collectAsStateWithLifecycle()
    val songs by lesson.songs.collectAsStateWithLifecycle()
    val popularTitles by lesson.popularTitles.collectAsStateWithLifecycle()
    val search = rememberTextFieldState()
    val songListState = rememberLazyListState()
    SlidingScreens(
        isDetailOpen = state != null || recorder != null,
        onCloseDetail = lesson::close,
        list = {
            HomeScreen(
                songs,
                popularTitles,
                lesson.savedSongs,
                onPickSong = lesson::open,
                onCreateSong = lesson::createSong,
                search,
                songListState,
            )
        },
        detail = {
            when (val shown = lastOf(recorder ?: state)) {
                is SongRecorder -> CreatorScreen(shown, lesson)
                is PlayerState -> LessonScreen(shown, lesson, isOnTv)
            }
        },
    )
}

/** The latest [state] that was not null, so a closed screen stays on screen while it slides away. */
@Composable
internal fun <T : Any> lastOf(state: T?): T? {
    val last = remember { mutableStateOf(state) }
    if (state != null) last.value = state
    return last.value
}
