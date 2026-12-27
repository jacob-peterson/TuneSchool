package io.github.jacobpeterson.tuneschool.audio

import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

internal actual fun sampleOf(samples: ShortArray): Sample = DesktopSample(clipOf(wavFile(samples)))

private class DesktopSample(
    private val clip: Clip,
) : Sample {
    override fun play() {
        clip.stop()
        clip.framePosition = 0
        clip.start()
    }

    override fun close() = clip.close()
}

private fun clipOf(wav: ByteArray): Clip {
    val clip = AudioSystem.getClip()
    AudioSystem.getAudioInputStream(wav.inputStream()).use { clip.open(it) }
    return clip
}
