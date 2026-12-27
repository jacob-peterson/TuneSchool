package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell

/**
 * The bells, and the strings behind them for each of the [chords] that will be plucked, given as MIDI numbers.
 *
 * Making one takes long enough to notice, so do that in the background. Then play it from the main thread.
 */
class SongSounds(
    chords: Set<List<Int>>,
) : AutoCloseable {
    private val bells = Bell.entries.associateWith { sampleOf(it.tone()) }
    private val strings = chords.associateWith { sampleOf(pluckTone(it)) }

    fun strike(bell: Bell) = bells.getValue(bell).play()

    fun pluck(chord: List<Int>) = strings.getValue(chord).play()

    override fun close() = (bells.values + strings.values).forEach { it.close() }
}
