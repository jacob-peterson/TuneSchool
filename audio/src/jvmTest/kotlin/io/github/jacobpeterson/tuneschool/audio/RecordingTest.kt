package io.github.jacobpeterson.tuneschool.audio

import kotlin.test.Test
import kotlin.time.Duration

class RecordingTest {
    @Test
    fun staysSilentForAFormatJavaCannotRead() {
        val m4a = "\u0000\u0000\u0000\u001cftypM4A ".encodeToByteArray() + ByteArray(64)

        recordingOf(m4a).use { it.play(from = Duration.ZERO, speed = 1.0) }
    }
}
