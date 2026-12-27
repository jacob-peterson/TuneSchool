package io.github.jacobpeterson.tuneschool.audio

import android.media.MediaDataSource
import android.media.MediaPlayer
import android.media.PlaybackParams
import kotlin.time.Duration

actual fun recordingOf(file: ByteArray): Recording = AndroidRecording(file)

private class AndroidRecording(
    file: ByteArray,
) : Recording {
    private val player =
        MediaPlayer().apply {
            setDataSource(ByteArraySource(file))
            prepare()
        }

    override var isMuted = false
        set(value) {
            field = value
            val volume = if (value) 0f else 1f
            player.setVolume(volume, volume)
        }

    override fun play(
        from: Duration,
        speed: Double,
    ) {
        player.seekTo(from.inWholeMilliseconds, MediaPlayer.SEEK_CLOSEST)
        player.playbackParams = PlaybackParams().setSpeed(speed.toFloat())
        player.start()
    }

    override fun pause() {
        if (player.isPlaying) player.pause()
    }

    override fun close() = player.release()
}

private class ByteArraySource(
    private val bytes: ByteArray,
) : MediaDataSource() {
    override fun getSize(): Long = bytes.size.toLong()

    override fun readAt(
        position: Long,
        buffer: ByteArray,
        offset: Int,
        size: Int,
    ): Int {
        if (position >= bytes.size) return -1
        val start = position.toInt()
        val count = minOf(size, bytes.size - start)
        bytes.copyInto(buffer, offset, start, start + count)
        return count
    }

    override fun close() = Unit
}
