package io.github.jacobpeterson.tuneschool.audio

/** A short sound held ready so that it plays without delay. */
internal interface Sample : AutoCloseable {
    /** Plays from the start, even if it is still sounding. */
    fun play()
}

internal expect fun sampleOf(samples: ShortArray): Sample
