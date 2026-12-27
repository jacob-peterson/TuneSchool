package io.github.jacobpeterson.tuneschool.audio

import kotlin.time.Duration

/** A whole recorded song, which can start from anywhere in it. */
interface Recording : AutoCloseable {
    var isMuted: Boolean

    /** Plays at [speed] times the usual tempo without changing the pitch. */
    fun play(
        from: Duration,
        speed: Double,
    )

    fun pause()
}

/** Opens the bytes of a WAV [file]. It takes long enough to notice, so call it in the background. */
expect fun recordingOf(file: ByteArray): Recording
