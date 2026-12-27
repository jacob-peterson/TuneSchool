package io.github.jacobpeterson.tuneschool

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.jacobpeterson.tuneschool.ui.App

fun main() =
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "TuneSchool",
            state = rememberWindowState(width = 420.dp, height = 860.dp),
        ) {
            App()
        }
    }
