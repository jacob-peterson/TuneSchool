package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell

/** Rings the bells out loud. Call it from the main thread. */
interface BellSounds : AutoCloseable {
    /** Rings [bell] at once, from the start if it is still ringing. */
    fun strike(bell: Bell)
}

expect fun createBellSounds(): BellSounds
