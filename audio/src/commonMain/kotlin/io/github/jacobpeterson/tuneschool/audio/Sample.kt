package io.github.jacobpeterson.tuneschool.audio

/** A short sound held ready so that it plays without delay. */
internal interface Sample : AutoCloseable {
    /** Plays from the start, even if it is still sounding. The [volume] goes from 0 to 1. */
    fun play(volume: Float = 1f)
}

internal expect fun sampleOf(samples: ShortArray): Sample
