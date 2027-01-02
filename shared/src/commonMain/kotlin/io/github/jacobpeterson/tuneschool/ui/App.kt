package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.SongRecorder
import io.github.jacobpeterson.tuneschool.ui.theme.TuneSchoolTheme

@Composable
fun App() = App(lesson = viewModel { LessonViewModel() }, isOnTv = false)

/** Asks who is playing, and then shows the songs. */
@Composable
internal fun App(
    lesson: LessonViewModel,
    isOnTv: Boolean,
) = TuneSchoolTheme {
    val profile by lesson.profiles.current.collectAsStateWithLifecycle()
    val isProfileChosen by lesson.isProfileChosen.collectAsStateWithLifecycle()
    var isSwitching by rememberSaveable { mutableStateOf(false) }
    NavigationBackHandler(
        rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = isSwitching,
        onBackCompleted = { isSwitching = false },
    )
    if (isSwitching || !isProfileChosen) {
        ProfilesScreen(
            lesson.profiles,
            onChoose = {
                lesson.choose(it)
                isSwitching = false
            },
        )
    } else {
        key(profile.id) { SongScreens(profile, lesson, isOnTv, onSwitchProfile = { isSwitching = true }) }
    }
}

/** The song list, or the song picked from it or being made. */
@Composable
private fun SongScreens(
    profile: Profile,
    lesson: LessonViewModel,
    isOnTv: Boolean,
    onSwitchProfile: () -> Unit,
) {
    val state by lesson.state.collectAsStateWithLifecycle()
    val recorder by lesson.recorder.collectAsStateWithLifecycle()
    val micTest by lesson.micTest.collectAsStateWithLifecycle()
    val songs by lesson.songs.collectAsStateWithLifecycle()
    val saved by lesson.profiles.data.collectAsStateWithLifecycle()
    val bestScores by saved.scores.byTitle.collectAsStateWithLifecycle()
    val popularTitles by lesson.popularTitles.collectAsStateWithLifecycle()
    val search = rememberTextFieldState()
    val songListState = rememberLazyListState()
    var tab by rememberSaveable { mutableStateOf(HomeTab.Songs) }
    val passedLessons by saved.passedLessons.titles.collectAsStateWithLifecycle()
    val path = remember(passedLessons) { LessonPath(passedLessons) }
    val lessonListState = rememberLazyListState(path.currentItem)
    var pickedLesson by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(path.current) { lessonListState.scrollToItem(path.currentItem) }
    var choices by remember { mutableStateOf(SongChoices()) }
    var isLeavingRecording by rememberSaveable { mutableStateOf(false) }
    val goBack = {
        lesson.stopRecording()
        lesson.pause()
        if (recorder?.state?.value?.hasFinishedTake == true) isLeavingRecording = true else lesson.close()
    }
    SlidingScreens(
        isDetailOpen = state != null || recorder != null || micTest != null,
        onCloseDetail = goBack,
        list = { listShown ->
            HomeTabs(tab, onSelect = { tab = it }, barOpacity = listShown) { shown, barHeight ->
                when (shown) {
                    HomeTab.Songs -> {
                        HomeScreen(
                            profile,
                            songs,
                            popularTitles,
                            saved.songs,
                            bestScores,
                            onPlay = lesson::open,
                            onCreateSong = lesson::createSong,
                            onTestMic = lesson::testMic,
                            onSwitchProfile,
                            search,
                            choices,
                            onChoicesChange = { choices = it },
                            songListState,
                            barHeight,
                        )
                    }

                    HomeTab.Lessons -> {
                        LessonPathScreen(
                            profile,
                            path,
                            pickedLesson,
                            onPickLesson = { pickedLesson = it?.title },
                            onPlay = lesson::open,
                            onSwitchProfile,
                            lessonListState,
                            barHeight,
                        )
                    }
                }
            }
        },
        detail = {
            when (val shown = lastOf(micTest ?: recorder ?: state)) {
                is MicTest -> {
                    MicTestScreen(shown, lesson, goBack)
                }

                is SongRecorder -> {
                    CreatorScreen(shown, lesson, goBack)
                }

                is PlayerState -> {
                    LessonScreen(
                        shown,
                        lesson,
                        isOnTv,
                        onNextLesson = {
                            pickedLesson = it.title
                            lesson.close()
                        },
                    )
                }
            }
        },
    )
    if (isLeavingRecording) {
        DeleteRecordingDialog(
            onDelete = {
                isLeavingRecording = false
                lesson.close()
            },
            onCancel = { isLeavingRecording = false },
        )
    }
}

/** The latest [state] that was not null, so a closed screen stays on screen while it slides away. */
@Composable
internal fun <T : Any> lastOf(state: T?): T? {
    val last = remember { mutableStateOf(state) }
    if (state != null) last.value = state
    return last.value
}
