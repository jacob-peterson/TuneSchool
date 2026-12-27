package io.github.jacobpeterson.tuneschool.audio

import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import kotlin.math.log10

private const val DECIBELS_PER_TENFOLD = 20f

internal actual fun sampleOf(samples: ShortArray): Sample = DesktopSample(clipOf(wavFile(samples)))

private class DesktopSample(
    private val clip: Clip,
) : Sample {
    override fun play(volume: Float) {
        clip.stop()
        clip.setVolume(volume)
        clip.framePosition = 0
        clip.start()
    }

    override fun close() = clip.close()
}

internal fun Clip.setVolume(volume: Float) {
    val gain = getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
    gain.value = (DECIBELS_PER_TENFOLD * log10(volume)).coerceAtLeast(gain.minimum)
}

internal fun clipOf(wav: ByteArray): Clip {
    val clip = AudioSystem.getClip()
    AudioSystem.getAudioInputStream(wav.inputStream()).use { clip.open(it) }
    return clip
}
