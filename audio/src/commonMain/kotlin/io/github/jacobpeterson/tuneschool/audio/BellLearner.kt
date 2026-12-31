package io.github.jacobpeterson.tuneschool.audio

import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val QUIETEST_RING = 0.004f
private const val RISE_ABOVE_ROOM = 6f
private const val ROOM_MEMORY = 0.98f
private const val PURITY = 0.6f
private const val PURE_TONES = 16
private const val SAME_BELL = 0.75f
private const val LEAST_SHARE_LATER = 0.6f

/** A bell still sounds the same after this long, when a voice has moved on. The strike itself is over by then. */
private val timeToRingOn = 300.milliseconds

/** By now a bell has faded enough that its wavering can't pass for another bell. */
private val timeToFade = 2.seconds

/** Learns the sound of each bell from a single ring, one bell after another. The [known] ones do not count again. */
class BellLearner(
    private val sampleRate: Int,
    private val known: () -> Collection<BellSound>,
) {
    private val meter = RiseMeter(sampleRate)
    private var room = 0f
    private var loudest: Rise? = null
    private var ringing: RingingBell? = null

    /** Calls [onLearn] with each new bell in [samples], once it has rung for a while. */
    fun hear(
        samples: FloatArray,
        onLearn: (BellSound) -> Unit,
    ) = meter.hear(samples) { rise ->
        val bell = ringing
        if (bell == null) {
            waitForBell(rise)
        } else if (rise.at >= bell.strike.at + timeToRingOn) {
            follow(bell, rise, onLearn)
        }
        room = room * ROOM_MEMORY + rise.level * (1 - ROOM_MEMORY)
    }

    private fun follow(
        bell: RingingBell,
        rise: Rise,
        onLearn: (BellSound) -> Unit,
    ) {
        if (!bell.isConfirmed && bell.sound.shareAfter(rise) < LEAST_SHARE_LATER) {
            ringing = null
            return
        }
        bell.isConfirmed = true
        val isOtherBell = rise.standsOut() && bell.sound.shareOf(rise.spectrum) < LEAST_SHARE_LATER
        if (isOtherBell || rise.at >= bell.strike.at + timeToFade) {
            ringing = null
            onLearn(bell.sound)
        }
        if (isOtherBell) waitForBell(rise)
    }

    private fun waitForBell(rise: Rise) {
        val climbing = loudest
        if (climbing != null && rise.level <= climbing.level) {
            loudest = null
            if (climbing.isNewBell()) ringing = RingingBell(climbing, sampleRate)
        } else if (climbing != null || rise.standsOut()) {
            loudest = rise
        }
    }

    private fun Rise.standsOut() = level > QUIETEST_RING && level > room * RISE_ABOVE_ROOM

    private fun Rise.isNewBell() = purity() >= PURITY && known().none { it.likenessTo(this) > SAME_BELL }
}

private class RingingBell(
    val strike: Rise,
    sampleRate: Int,
) {
    val sound = BellSound(strike, sampleRate)
    var isConfirmed = false
}

/** How much of the sound is in its few strongest pitches. A bell has hardly any others, but a voice or a knock does. */
private fun Rise.purity(): Float {
    val strongest = spectrum.sortedArrayDescending().copyOf(PURE_TONES)
    return (strongest dot strongest) / (spectrum dot spectrum)
}
