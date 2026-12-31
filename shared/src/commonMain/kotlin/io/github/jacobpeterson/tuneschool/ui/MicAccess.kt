package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.runtime.Composable

/** Whether the app may use the microphone. It asks if it has to, and is null until there is an answer. */
@Composable
internal expect fun rememberMicAccess(): Boolean?
