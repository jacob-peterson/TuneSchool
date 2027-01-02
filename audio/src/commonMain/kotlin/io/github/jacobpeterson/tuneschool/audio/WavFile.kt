package io.github.jacobpeterson.tuneschool.audio

private const val HEADER_SIZE = 44
private const val FORMAT_CHUNK_SIZE = 16
private const val PCM: Short = 1
private const val MONO: Short = 1

/** Wraps mono 16-bit samples as a WAV file, which both Apple's players and Java Sound can read. */
internal fun wavFile(samples: ShortArray): ByteArray {
    val dataSize = samples.size * Short.SIZE_BYTES
    val file = LittleEndianBytes(HEADER_SIZE + dataSize)
    file.put("RIFF")
    file.put(HEADER_SIZE - 8 + dataSize)
    file.put("WAVEfmt ")
    file.put(FORMAT_CHUNK_SIZE)
    file.put(PCM)
    file.put(MONO)
    file.put(SAMPLE_RATE)
    file.put(SAMPLE_RATE * Short.SIZE_BYTES)
    file.put(Short.SIZE_BYTES.toShort())
    file.put(Short.SIZE_BITS.toShort())
    file.put("data")
    file.put(dataSize)
    samples.forEach(file::put)
    return file.bytes
}

/** The samples in a [file] like those [wavFile] makes. */
internal fun samplesIn(file: ByteArray): ShortArray =
    ShortArray((file.size - HEADER_SIZE) / Short.SIZE_BYTES) { i ->
        val at = HEADER_SIZE + i * Short.SIZE_BYTES
        (file[at].toUByte().toInt() or (file[at + 1].toInt() shl Byte.SIZE_BITS)).toShort()
    }

private class LittleEndianBytes(
    size: Int,
) {
    val bytes = ByteArray(size)
    private var next = 0

    fun put(text: String) = text.forEach { bytes[next++] = it.code.toByte() }

    fun put(value: Int) = repeat(Int.SIZE_BYTES) { bytes[next++] = (value shr (it * Byte.SIZE_BITS)).toByte() }

    fun put(value: Short) =
        repeat(Short.SIZE_BYTES) { bytes[next++] = (value.toInt() shr (it * Byte.SIZE_BITS)).toByte() }
}
