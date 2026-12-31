package io.github.jacobpeterson.tuneschool.audio

import kotlin.time.Duration.Companion.milliseconds

private const val QUIETEST_RING = 0.004f
private const val RISE_ABOVE_ROOM = 6f
private const val ROOM_MEMORY = 0.98f
private const val PURITY = 0.6f
private const val PURE_TONES = 16
private const val SAME_BELL = 0.75f
private const val LEAST_SHARE_LATER = 0.6f

/** A bell still sounds the same after this long, when a voice has moved on. */
private val timeToRingOn = 300.milliseconds

/** Learns the sound of each bell from a single ring, one bell after another. The [known] ones do not count again. */
class BellLearner(
    sampleRate: Int,
    private val known: () -> Collection<BellSound>,
) {
    private val meter = RiseMeter(sampleRate)
    private var room = 0f
    private var loudest: Rise? = null
    private var candidate: Rise? = null

    /** Calls [onLearn] with each new bell in [samples]. */
    fun hear(
        samples: FloatArray,
        onLearn: (BellSound) -> Unit,
    ) = meter.hear(samples) { rise ->
        val ringing = loudest
        val waiting = candidate
        when {
            waiting != null -> {
                if (rise.at < waiting.at + timeToRingOn) return@hear
                candidate = null
                BellSound(waiting).takeIf { it.shareAfter(rise) > LEAST_SHARE_LATER }?.let(onLearn)
            }

            ringing != null && rise.level <= ringing.level -> {
                loudest = null
                candidate = ringing.takeIf { it.isNewBell() }
            }

            ringing != null || rise.standsOut() -> {
                loudest = rise
            }
        }
        room = room * ROOM_MEMORY + rise.level * (1 - ROOM_MEMORY)
    }

    private fun Rise.standsOut() = level > QUIETEST_RING && level > room * RISE_ABOVE_ROOM

    private fun Rise.isNewBell() = purity() >= PURITY && known().none { it.likenessTo(this) > SAME_BELL }
}

/** How much of the sound is in its few strongest pitches. A bell has hardly any others, but a voice or a knock does. */
private fun Rise.purity(): Float {
    val strongest = spectrum.sortedArrayDescending().copyOf(PURE_TONES)
    return (strongest dot strongest) / (spectrum dot spectrum)
}
