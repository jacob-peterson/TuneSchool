package io.github.jacobpeterson.tuneschool.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack

internal actual fun sampleOf(samples: ShortArray): Sample = AndroidSample(trackOf(samples))

private class AndroidSample(
    private val track: AudioTrack,
) : Sample {
    override fun play(volume: Float) {
        if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
        track.reloadStaticData()
        track.setVolume(volume)
        track.play()
    }

    override fun close() = track.release()
}

private fun trackOf(samples: ShortArray): AudioTrack {
    val track =
        AudioTrack
            .Builder()
            .setAudioAttributes(
                AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            ).setAudioFormat(
                AudioFormat
                    .Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            ).setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * Short.SIZE_BYTES)
            .build()
    track.write(samples, 0, samples.size)
    return track
}
