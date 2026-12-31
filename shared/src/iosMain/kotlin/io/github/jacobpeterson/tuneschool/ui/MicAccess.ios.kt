package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AVFAudio.AVAudioApplication
import kotlin.coroutines.resume

@Composable
internal actual fun rememberMicAccess(): Boolean? =
    produceState<Boolean?>(null) {
        value =
            suspendCancellableCoroutine { answer ->
                AVAudioApplication.requestRecordPermissionWithCompletionHandler { answer.resume(it) }
            }
    }.value
