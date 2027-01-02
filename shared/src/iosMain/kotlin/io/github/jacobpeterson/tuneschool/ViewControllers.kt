package io.github.jacobpeterson.tuneschool

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.ComposeUIViewController
import io.github.jacobpeterson.tuneschool.ui.App
import io.github.jacobpeterson.tuneschool.ui.LessonViewModel
import io.github.jacobpeterson.tuneschool.ui.TvScreen
import io.github.jacobpeterson.tuneschool.ui.theme.TuneSchoolTheme
import kotlinx.coroutines.flow.MutableStateFlow
import platform.UIKit.UIViewController

// The phone and the TV are separate windows, so what they share lives for as long as the app does.
private val lesson by lazy { LessonViewModel() }
private val isOnTv = MutableStateFlow(false)

/** The phone's screen. */
@Suppress("FunctionName")
fun MainViewController(): UIViewController =
    ComposeUIViewController {
        val onTv by isOnTv.collectAsState()
        App(lesson, onTv)
    }

/** The TV's screen, for as long as one is connected. */
@Suppress("FunctionName")
fun TvViewController(): UIViewController {
    isOnTv.value = true
    return ComposeUIViewController {
        val bellColors by lesson.deviceSettings.bellColors.collectAsState()
        TuneSchoolTheme(bellColors) { TvScreen(lesson) }
    }
}

fun tvDisconnected() {
    isOnTv.value = false
}
