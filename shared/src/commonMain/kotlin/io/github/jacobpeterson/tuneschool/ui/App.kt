package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jacobpeterson.tuneschool.ui.theme.TuneSchoolTheme

@Composable
fun App() {
    val lesson = viewModel { LessonViewModel() }
    TuneSchoolTheme { LessonScreen(lesson, isOnTv = false) }
}
