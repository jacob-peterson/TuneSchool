package io.github.jacobpeterson.tuneschool.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.time.Duration

/** Snippets this far apart share no sound. */
private const val HOPS_APART = 2
private const val FADE_PER_HOP = 0.995f

private const val HOPS_KEPT = 13
private const val HOPS_OF_CALM = 3
private const val TOP = 5

/** A jolt tops out this much later than the strike, less the head start that every [Rise.at] has. */
private const val STRUCK = 8

/** A sudden break in the ring of a bell, with its [share] of how loud that ring was before. */
internal class Jolt(
    val at: Duration,
    val share: Float,
)

/**
 * Finds breaks in the ring of one bell, by how far it strays from carrying on as it was.
 *
 * A bell that wavers swells smoothly, but a strike breaks the wave even when it makes the bell no louder.
 */
internal class JoltMeter(
    sound: BellSound,
) {
    private class Moment(
        val at: Duration,
        val stray: Float,
        val loudest: Float,
    )

    private val pitches = sound.mainPitches.map(::PitchFollower)
    private val moments = ArrayDeque<Moment>()
    private var loudest = 0f

    /** The jolt that topped out a few hops before [rise], if one did. */
    fun follow(rise: Rise): Jolt? {
        pitches.forEach { it.follow(rise.latest) }
        loudest = maxOf(pitches.sumOf { it.level }.toFloat(), loudest * FADE_PER_HOP)
        moments.addLast(Moment(rise.at, pitches.sumOf { it.stray }.toFloat(), loudest))
        if (moments.size > HOPS_KEPT) moments.removeFirst()
        return if (moments.size == HOPS_KEPT) jolt() else null
    }

    private fun jolt(): Jolt? {
        val top = moments[TOP].stray
        val isTop = moments.withIndex().none { (i, it) -> i >= HOPS_OF_CALM && i != TOP && it.stray > top }
        val calm = moments.take(HOPS_OF_CALM).minOf { it.stray }
        val before = moments.first().loudest
        return if (isTop && before > 0) Jolt(moments[STRUCK].at, share = (top - calm) / before) else null
    }
}

/** Follows the wave of one [pitch] from snippet to snippet. */
private class PitchFollower(
    private val pitch: Pitch,
) {
    private class Wave(
        val real: Double,
        val imaginary: Double,
    )

    private val waves = ArrayDeque<Wave>()
    private var cosines = DoubleArray(0)
    private var sines = DoubleArray(0)

    val level get() = pitch.level * waves.last().let { hypot(it.real, it.imaginary) }

    val stray: Double
        get() {
            if (waves.size <= 2 * HOPS_APART) return 0.0
            val (first, middle, last) = listOf(waves[0], waves[HOPS_APART], waves[2 * HOPS_APART])
            return pitch.level *
                hypot(
                    last.real - 2 * middle.real + first.real,
                    last.imaginary - 2 * middle.imaginary + first.imaginary,
                )
        }

    fun follow(snippet: Snippet) {
        val samples = snippet.samples
        if (cosines.size != samples.size) prepare(samples.size)
        var real = 0.0
        var imaginary = 0.0
        for (i in samples.indices) {
            real += samples[i] * cosines[i]
            imaginary -= samples[i] * sines[i]
        }
        val turn = pitch.radiansPerSample * snippet.start
        waves.addLast(
            Wave(real * cos(turn) + imaginary * sin(turn), imaginary * cos(turn) - real * sin(turn)),
        )
        if (waves.size > 2 * HOPS_APART + 1) waves.removeFirst()
    }

    private fun prepare(size: Int) {
        val fade = DoubleArray(size) { (1 - cos(2 * PI * it / size)) * 2 / size }
        cosines = DoubleArray(size) { fade[it] * cos(pitch.radiansPerSample * it) }
        sines = DoubleArray(size) { fade[it] * sin(pitch.radiansPerSample * it) }
    }
}
