package io.github.jacobpeterson.tuneschool.audio

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayAndRecord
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
        keepPlayingWhenSilenced()
        player.prepareToPlay()
    }

    override fun play(volume: Float) {
        player.volume = volume
        player.currentTime = 0.0
        player.play()
    }

    override fun close() = player.stop()
}

/** Without this the ring switch would silence the app. Listening does the same, and changing that would stop it. */
@OptIn(ExperimentalForeignApi::class)
private fun keepPlayingWhenSilenced() {
    val session = AVAudioSession.sharedInstance()
    if (session.category != AVAudioSessionCategoryPlayAndRecord) {
        session.setCategory(AVAudioSessionCategoryPlayback, error = null)
    }
}

@OptIn(ExperimentalForeignApi::class)
internal fun ByteArray.toNSData(): NSData = usePinned { NSData.dataWithBytes(it.addressOf(0), length = size.toULong()) }
