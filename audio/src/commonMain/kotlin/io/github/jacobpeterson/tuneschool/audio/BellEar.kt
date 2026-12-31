package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private const val QUIETEST_RING = 0.002f
private const val LEAST_LIKENESS = 0.7f
private const val LEAST_JOLT = 0.38f
private const val LEAST_JOLT_OF_HINT = 0.2f
private const val LEAST_SHARE = 0.6f
private const val LEAST_SHARE_OF_LOUDEST = 0.4f

/** Nobody strikes a bell again sooner than this. */
private val shortestGap = 80.milliseconds

/** The strike of one bell can shake the sound of the others for this long. */
private val timeToSettle = 110.milliseconds

/**
 * A [bell] heard [at] a time since listening began. The [likeness] goes up to 1 for exactly the sound it learned.
 *
 * One that is not sure may be the bell ringing on, so it only means something when that bell was expected.
 */
data class HeardBell(
    val bell: Bell,
    val at: Duration,
    val likeness: Float,
    val isSure: Boolean = true,
)

/** Hears which of the bells it knows the [sounds] of are struck. */
class BellEar(
    sampleRate: Int,
    sounds: Map<Bell, BellSound>,
) {
    private val meter = RiseMeter(sampleRate)
    private val listeners = sounds.map { (bell, sound) -> BellListener(bell, sound) }
    private var lastStrike = -timeToSettle

    fun hear(
        samples: FloatArray,
        onHear: (HeardBell) -> Unit,
    ) = meter.hear(samples) { rise ->
        val loudest = listeners.maxByOrNull { it.sound.levelIn(rise) }
        val firstStrikes = listeners.mapNotNull { it.follow(rise, isLoudest = it === loudest) }
        firstStrikes.forEach { lastStrike = it.at }
        (firstStrikes + struckAgain(rise)).forEach {
            lastStrike = it.at
            onHear(it)
        }
        hints(rise).forEach(onHear)
    }

    /** Bells that may have been struck again, too faintly to be sure. */
    private fun hints(rise: Rise): List<HeardBell> {
        val loudest = listeners.maxOfOrNull { it.sound.levelAfter(rise) } ?: return emptyList()
        return listeners
            .filter {
                it.sound.levelAfter(
                    rise,
                ) >= loudest * LEAST_SHARE_OF_LOUDEST
            }.mapNotNull { it.hint(rise) }
    }

    /**
     * A strike shakes how the bells next to it sound too, but those stay quiet beside it.
     *
     * It can also leave a bell no louder. Then it only counts for the loudest bell, and if no other was just struck.
     */
    private fun struckAgain(rise: Rise): List<HeardBell> {
        val loudest = listeners.maxByOrNull { it.sound.levelAfter(rise) } ?: return emptyList()
        val leastLevel = loudest.sound.levelAfter(rise) * LEAST_SHARE_OF_LOUDEST
        val louder =
            listeners.filter { it.isJolted(rise) && it.roseWithJolt() && it.sound.levelAfter(rise) >= leastLevel }
        val isLoudestJolted =
            loudest.isJolted(rise) && loudest.isAlone(rise) && loudest.joltedAt >= lastStrike + timeToSettle
        val struck = if (louder.isEmpty() && isLoudestJolted) listOf(loudest) else louder
        return struck.map { it.strikeAgain(rise) }
    }
}

/** Follows one bell as it rises and falls, to find the moment of each strike. */
private class BellListener(
    private val bell: Bell,
    val sound: BellSound,
) {
    private val joltMeter = JoltMeter(sound)
    private var jolt: Jolt? = null
    private var peak: Rise? = null
    private var lastRise: Duration? = null
    private var lastStrike: Duration? = null

    val joltedAt get() = jolt?.at ?: Duration.ZERO

    /** The first strike of this bell, if it peaked just before [rise]. */
    fun follow(
        rise: Rise,
        isLoudest: Boolean,
    ): HeardBell? {
        jolt = joltMeter.follow(rise)
        val climbing = peak
        if (climbing != null && sound.levelIn(rise) <= sound.levelIn(climbing)) {
            peak = null
            return if (couldBeStrike(climbing)) riseTo(climbing) else null
        }
        if (climbing != null || (isLoudest && couldBeStrike(rise))) peak = rise
        return null
    }

    private fun couldBeStrike(rise: Rise) =
        sound.likenessTo(rise) >= LEAST_LIKENESS && sound.levelIn(rise) > QUIETEST_RING

    private fun riseTo(top: Rise): HeardBell? {
        lastRise = top.at
        if (lastStrike != null) return null
        lastStrike = top.at
        return HeardBell(bell, top.at, sound.likenessTo(top))
    }

    fun isJolted(
        rise: Rise,
        leastShare: Float = LEAST_JOLT,
    ): Boolean {
        val earliest = (lastStrike ?: return false) + shortestGap
        return (jolt?.share ?: 0f) >= leastShare && joltedAt >= earliest && sound.levelAfter(rise) > QUIETEST_RING
    }

    fun hint(rise: Rise): HeardBell? =
        if (isJolted(rise, LEAST_JOLT_OF_HINT)) {
            HeardBell(bell, joltedAt, sound.shareAfter(rise), isSure = false)
        } else {
            null
        }

    fun roseWithJolt() = lastRise?.let { (joltedAt - it).absoluteValue < shortestGap } ?: false

    fun isAlone(rise: Rise) = sound.shareAfter(rise) >= LEAST_SHARE

    fun strikeAgain(rise: Rise): HeardBell {
        lastStrike = joltedAt
        return HeardBell(bell, joltedAt, sound.shareAfter(rise))
    }
}
