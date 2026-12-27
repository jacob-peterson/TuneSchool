package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

actual fun createBellSounds(): BellSounds = DesktopBellSounds()

private class DesktopBellSounds : BellSounds {
    private val clips = Bell.entries.associateWith { clipOf(wavFile(it.tone())) }

    override fun strike(bell: Bell) {
        val clip = clips.getValue(bell)
        clip.stop()
        clip.framePosition = 0
        clip.start()
    }

    override fun close() = clips.values.forEach { it.close() }
}

private fun clipOf(wav: ByteArray): Clip {
    val clip = AudioSystem.getClip()
    AudioSystem.getAudioInputStream(wav.inputStream()).use { clip.open(it) }
    return clip
}
