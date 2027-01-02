package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.BackingSound
import io.github.jacobpeterson.tuneschool.model.Bell
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * The bells, every sound in the [backing] behind them, and the [celebration], which is a mono 16-bit WAV file.
 *
 * Making one takes long enough to notice, so do that in the background. Playing never blocks: starting a sound can take
 * as long as drawing a frame, so the sounds start one after another on a queue of their own.
 */
class SongSounds(
    backing: Set<BackingSound>,
    celebration: ByteArray,
) : AutoCloseable {
    private val queue = CoroutineScope(Dispatchers.Default.limitedParallelism(1))
    private val bells = Bell.entries.associateWith { sampleOf(it.tone()) }
    private val backing = backing.associateWith { sampleOf(it.tone()) }
    private val celebration = sampleOf(samplesIn(celebration))

    fun celebrate() {
        queue.launch { celebration.play(1f) }
    }

    fun strike(
        bell: Bell,
        volume: Float,
    ) {
        queue.launch { bells.getValue(bell).play(volume) }
    }

    fun play(
        sound: BackingSound,
        volume: Float,
    ) {
        queue.launch { backing.getValue(sound).play(volume) }
    }

    override fun close() {
        queue.launch { (bells.values + backing.values + celebration).forEach { it.close() } }
    }
}
