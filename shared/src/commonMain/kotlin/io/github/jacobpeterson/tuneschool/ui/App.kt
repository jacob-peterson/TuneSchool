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
) {
    val bellColors by lesson.deviceSettings.bellColors.collectAsStateWithLifecycle()
    TuneSchoolTheme(bellColors) { ProfileScreens(lesson, isOnTv) }
}

@Composable
private fun ProfileScreens(
    lesson: LessonViewModel,
    isOnTv: Boolean,
) {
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
    val settings by saved.settings.current.collectAsStateWithLifecycle()
    val bestScores by saved.scores.byTitle.collectAsStateWithLifecycle()
    val popularTitles by lesson.popularTitles.collectAsStateWithLifecycle()
    val search = rememberTextFieldState()
    val songListState = rememberLazyListState()
    var tab by rememberSaveable { mutableStateOf(HomeTab.Songs) }
    val passedLessons by saved.passedLessons.titles.collectAsStateWithLifecycle()
    val opensAllLessons by lesson.deviceSettings.opensAllLessons.collectAsStateWithLifecycle()
    val path =
        remember(passedLessons, opensAllLessons) { LessonPath(passedLessons, opensAll = opensAllLessons) }
    val lessonListState = rememberLazyListState(path.currentItem)
    LaunchedEffect(path.current) { lessonListState.scrollToItem(path.currentItem) }
    var choices by remember { mutableStateOf(SongChoices()) }
    var showsSettings by rememberSaveable { mutableStateOf(false) }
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
                            settings.noteView,
                            onNoteViewChange = { view -> saved.settings.update { it.copy(noteView = view) } },
                            onPlay = lesson::open,
                            onCreateSong = lesson::createSong,
                            onOpenSettings = { showsSettings = true },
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
                            onPlay = lesson::openLesson,
                            onOpenSettings = { showsSettings = true },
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
                    LessonScreen(shown, lesson, isOnTv)
                }
            }
        },
    )
    if (showsSettings) {
        SettingsPanel(
            lesson.deviceSettings,
            onCalibrate = {
                showsSettings = false
                lesson.testMic()
            },
            onClose = { showsSettings = false },
        )
    }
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
