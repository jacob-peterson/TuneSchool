package io.github.jacobpeterson.tuneschool.audio

/** Sound from the microphone, from -1 to 1. */
data class MicSamples(
    val samples: FloatArray,
    val sampleRate: Int,
)
