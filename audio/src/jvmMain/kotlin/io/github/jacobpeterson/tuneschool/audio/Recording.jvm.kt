package io.github.jacobpeterson.tuneschool.audio

import javax.sound.sampled.UnsupportedAudioFileException
import kotlin.time.Duration
import kotlin.time.DurationUnit

/** Java reads WAV files but not M4A ones, so those stay silent. */
actual fun recordingOf(file: ByteArray): Recording =
    try {
        DesktopRecording(file)
    } catch (_: UnsupportedAudioFileException) {
        SilentRecording()
    }

private class SilentRecording : Recording {
    override var volume = 1f

    override fun play(
        from: Duration,
        speed: Double,
    ) = Unit

    override fun pause() = Unit

    override fun close() = Unit
}

private class DesktopRecording(
    file: ByteArray,
) : Recording {
    private val clip = clipOf(file)

    override var volume = 1f
        set(value) {
            field = value
            clip.setVolume(value)
        }

    /** Java cannot stretch a sound without changing its pitch, so slower speeds stay silent. */
    override fun play(
        from: Duration,
        speed: Double,
    ) {
        clip.stop()
        if (speed != 1.0) return
        clip.framePosition = (from.toDouble(DurationUnit.SECONDS) * clip.format.frameRate).toInt()
        clip.start()
    }

    override fun pause() = clip.stop()

    override fun close() = clip.close()
}
