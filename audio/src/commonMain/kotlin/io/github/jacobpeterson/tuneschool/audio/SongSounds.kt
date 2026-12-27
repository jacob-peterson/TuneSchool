package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.BackingSound
import io.github.jacobpeterson.tuneschool.model.Bell

/**
 * The bells, and every sound in the [backing] behind them.
 *
 * Making one takes long enough to notice, so do that in the background. Then play it from the main thread.
 */
class SongSounds(
    backing: Set<BackingSound>,
) : AutoCloseable {
    private val bells = Bell.entries.associateWith { sampleOf(it.tone()) }
    private val backing = backing.associateWith { sampleOf(it.tone()) }

    fun strike(
        bell: Bell,
        volume: Float,
    ) = bells.getValue(bell).play(volume)

    fun play(
        sound: BackingSound,
        volume: Float,
    ) = backing.getValue(sound).play(volume)

    override fun close() = (bells.values + backing.values).forEach { it.close() }
}
