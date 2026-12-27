package io.github.jacobpeterson.tuneschool.audio

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.Foundation.NSData
import platform.Foundation.dataWithBytes

internal actual fun sampleOf(samples: ShortArray): Sample = IosSample(wavFile(samples))

@OptIn(ExperimentalForeignApi::class)
private class IosSample(
    wav: ByteArray,
) : Sample {
    private val player = AVAudioPlayer(data = wav.toNSData(), error = null)

    init {
        // Without this category the ring switch would silence the app.
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryPlayback, error = null)
        player.prepareToPlay()
    }

    override fun play(volume: Float) {
        player.volume = volume
        player.currentTime = 0.0
        player.play()
    }

    override fun close() = player.stop()
}

@OptIn(ExperimentalForeignApi::class)
internal fun ByteArray.toNSData(): NSData = usePinned { NSData.dataWithBytes(it.addressOf(0), length = size.toULong()) }
