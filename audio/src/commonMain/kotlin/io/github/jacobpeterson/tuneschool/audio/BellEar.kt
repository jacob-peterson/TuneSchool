package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private const val QUIETEST_RING = 0.002f
private const val LEAST_LIKENESS = 0.7f
private const val LEAST_OF_RINGING = 0.05f

/** Quicker than anyone can strike one bell twice. */
private val shortestGap = 100.milliseconds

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
    private var peak: Rise? = null
    private var lowestSinceRing = 0f
    private var restsUntil = Duration.ZERO

    /** The strike that peaked just before [rise], or null if none did. */
    fun follow(
        rise: Rise,
        isLoudest: Boolean,
    ): HeardBell? {
        val level = sound.levelIn(rise)
        val climbing = peak
        if (climbing != null && level <= sound.levelIn(climbing)) {
            peak = null
            lowestSinceRing = level
            restsUntil = climbing.at + shortestGap
            val likeness = sound.likenessTo(climbing)
            return if (likeness >= LEAST_LIKENESS) HeardBell(bell, climbing.at, likeness) else null
        }
        lowestSinceRing = minOf(lowestSinceRing, level)
        if (climbing != null || (isLoudest && isStrike(rise, level))) peak = rise
        return null
    }

    /** Bells waver as they ring, so a new strike has to stand out from what is left of the last one. */
    private fun isStrike(
        rise: Rise,
        level: Float,
    ) = rise.at >= restsUntil &&
        sound.likenessTo(rise) >= LEAST_LIKENESS &&
        level > lowestSinceRing + maxOf(QUIETEST_RING, sound.levelBefore(rise) * LEAST_OF_RINGING)
}
