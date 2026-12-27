package io.github.jacobpeterson.tuneschool.audio

import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioPlayer
import kotlin.time.Duration
import kotlin.time.DurationUnit

actual fun recordingOf(file: ByteArray): Recording = IosRecording(file)

@OptIn(ExperimentalForeignApi::class)
private class IosRecording(
    file: ByteArray,
) : Recording {
    private val player = AVAudioPlayer(data = file.toNSData(), error = null)

    init {
        player.enableRate = true
        player.prepareToPlay()
    }

    override var isMuted = false
        set(value) {
            field = value
            player.volume = if (value) 0f else 1f
        }

    override fun play(
        from: Duration,
        speed: Double,
    ) {
        player.rate = speed.toFloat()
        player.currentTime = from.toDouble(DurationUnit.SECONDS)
        player.play()
    }

    override fun pause() = player.pause()

    override fun close() = player.stop()
}
