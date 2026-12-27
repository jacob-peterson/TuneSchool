package io.github.jacobpeterson.tuneschool.audio

import javax.sound.sampled.BooleanControl
import kotlin.time.Duration
import kotlin.time.DurationUnit

actual fun recordingOf(file: ByteArray): Recording = DesktopRecording(file)

private class DesktopRecording(
    file: ByteArray,
) : Recording {
    private val clip = clipOf(file)
    private val mute = clip.getControl(BooleanControl.Type.MUTE) as BooleanControl

    override var isMuted by mute::value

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
