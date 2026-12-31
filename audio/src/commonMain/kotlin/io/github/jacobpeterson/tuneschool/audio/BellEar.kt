package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private const val QUIETEST_RING = 0.002f
private const val LEAST_LIKENESS = 0.7f
private const val LEAST_REGROWTH = 0.4f
private const val LEAST_SUDDENNESS = 0.7f

/** Bells that swell this much by themselves could pass for struck again. */
private const val STEADY_WAVER = 0.3f

/** A clapper can bounce this soon after a strike. Hardly any song repeats a bell as quickly. */
private val shortestGap = 250.milliseconds

/** A [bell] heard [at] a time since listening began. The [likeness] goes up to 1 for exactly the sound it learned. */
data class HeardBell(
    val bell: Bell,
    val at: Duration,
    val likeness: Float,
)

/** Hears which of the bells it knows the [sounds] of are struck. */
class BellEar(
    sampleRate: Int,
    sounds: Map<Bell, BellSound>,
) {
    private val meter = RiseMeter(sampleRate)
    private val listeners = sounds.map { (bell, sound) -> BellListener(bell, sound) }

    fun hear(
        samples: FloatArray,
        onHear: (HeardBell) -> Unit,
    ) = meter.hear(samples) { rise ->
        val loudest = listeners.maxByOrNull { it.sound.levelIn(rise) }
        listeners.forEach { listener -> listener.follow(rise, isLoudest = listener === loudest)?.let(onHear) }
    }
}

/** Follows one bell as it rises and falls, to find the moment of each strike. */
private class BellListener(
    private val bell: Bell,
    val sound: BellSound,
) {
    private val isSteady = sound.waver < STEADY_WAVER
    private var peak: Rise? = null
    private var lastStrike = -shortestGap
    private var loudestStrike: Rise? = null

    /** The strike that peaked just before [rise], or null if none did. */
    fun follow(
        rise: Rise,
        isLoudest: Boolean,
    ): HeardBell? {
        val climbing = peak
        if (climbing != null && sound.levelIn(rise) <= sound.levelIn(climbing)) {
            peak = null
            if (!isStrike(climbing)) return null
            lastStrike = climbing.at
            if (climbing.level >= levelLeftAt(climbing.at)) loudestStrike = climbing
            return HeardBell(bell, climbing.at, sound.likenessTo(climbing))
        }
        if (climbing != null || (isLoudest && couldBeStrike(rise))) peak = rise
        return null
    }

    private fun couldBeStrike(rise: Rise) =
        sound.likenessTo(rise) >= LEAST_LIKENESS && sound.levelIn(rise) > QUIETEST_RING

    /** Bells waver as they ring, so a new strike has to stand out from the loudest one, less so as that fades. */
    private fun isStrike(rise: Rise): Boolean {
        if (!couldBeStrike(rise) || rise.at < lastStrike + shortestGap) return false
        val loudest = loudestStrike ?: return true
        return sound.regrowth(rise, loudest) >= LEAST_REGROWTH &&
            (isSteady || sound.suddenness(rise) >= LEAST_SUDDENNESS)
    }

    private fun levelLeftAt(time: Duration) = loudestStrike?.let { it.level * it.shareLeftAt(time) } ?: 0f
}
