package io.github.jacobpeterson.tuneschool.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

private const val MIC_SAMPLE_RATE = 48_000
private const val SAMPLES_AT_ONCE = 512
private const val BUFFERED_SECONDS = 0.5

actual fun microphone(): Flow<MicSamples> =
    flow {
        val record = audioRecord()
        try {
            if (record.state != AudioRecord.STATE_INITIALIZED) return@flow
            record.startRecording()
            val samples = FloatArray(SAMPLES_AT_ONCE)
            while (true) {
                val count = record.read(samples, 0, samples.size, AudioRecord.READ_BLOCKING)
                if (count <= 0) break
                emit(MicSamples(samples.copyOf(count), MIC_SAMPLE_RATE))
            }
        } finally {
            record.release()
        }
    }.flowOn(Dispatchers.IO)

@SuppressLint("MissingPermission")
private fun audioRecord(): AudioRecord {
    val buffer = (MIC_SAMPLE_RATE * BUFFERED_SECONDS).toInt() * Float.SIZE_BYTES
    return AudioRecord(
        MediaRecorder.AudioSource.UNPROCESSED,
        MIC_SAMPLE_RATE,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_FLOAT,
        buffer,
    )
}
