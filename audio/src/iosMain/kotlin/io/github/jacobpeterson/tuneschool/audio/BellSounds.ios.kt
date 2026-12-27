package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.Foundation.NSData
import platform.Foundation.dataWithBytes

actual fun createBellSounds(): BellSounds = IosBellSounds()

@OptIn(ExperimentalForeignApi::class)
private class IosBellSounds : BellSounds {
    private val players =
        Bell.entries.associateWith { AVAudioPlayer(data = wavFile(it.tone()).toNSData(), error = null) }

    init {
        // Without this category the ring switch would silence the bells.
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryPlayback, error = null)
        players.values.forEach { it.prepareToPlay() }
    }

    override fun strike(bell: Bell) {
        val player = players.getValue(bell)
        player.currentTime = 0.0
        player.play()
    }

    override fun close() = players.values.forEach { it.stop() }
}

@OptIn(ExperimentalForeignApi::class)
private fun ByteArray.toNSData(): NSData = usePinned { NSData.dataWithBytes(it.addressOf(0), length = size.toULong()) }
