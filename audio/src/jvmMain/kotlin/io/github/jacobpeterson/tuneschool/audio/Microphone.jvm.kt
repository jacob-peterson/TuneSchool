package io.github.jacobpeterson.tuneschool.audio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.DataLine
import javax.sound.sampled.TargetDataLine

private const val SAMPLES_AT_ONCE = 512

actual fun microphone(): Flow<MicSamples> =
    flow {
        val format = AudioFormat(SAMPLE_RATE.toFloat(), Short.SIZE_BITS, 1, true, false)
        if (!AudioSystem.isLineSupported(DataLine.Info(TargetDataLine::class.java, format))) return@flow
        AudioSystem.getTargetDataLine(format).use { line ->
            line.open(format)
            line.start()
            val bytes = ByteArray(SAMPLES_AT_ONCE * Short.SIZE_BYTES)
            while (line.read(bytes, 0, bytes.size) == bytes.size) {
                val shorts = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                emit(MicSamples(FloatArray(SAMPLES_AT_ONCE) { shorts[it] / -Short.MIN_VALUE.toFloat() }, SAMPLE_RATE))
            }
        }
    }.flowOn(Dispatchers.IO)
