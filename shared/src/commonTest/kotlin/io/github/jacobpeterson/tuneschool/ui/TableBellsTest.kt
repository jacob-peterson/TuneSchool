package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.MapSettings
import io.github.jacobpeterson.tuneschool.audio.MicSamples
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

class TableBellsTest {
    @Test
    fun listeningIsOverOnlyOnceTheMicrophoneIsOff() =
        runTest {
            var isOff = false
            val isOn = CompletableDeferred<Unit>()
            val microphone =
                callbackFlow<MicSamples> {
                    isOn.complete(Unit)
                    awaitClose { isOff = true }
                }
            val bells = TableBells(MapSettings())
            val listening = launch { bells.listenTo(microphone) { _, _ -> } }
            isOn.await()
            assertTrue(bells.isListening.value)

            listening.cancel()
            bells.isListening.first { !it }

            assertTrue(isOff)
        }
}
