package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertTrue

private const val RATE = 48_000
private const val BELLS = 60
private const val STRUCK_AT = 1.0

/** Cheap bells can throb as they fade, each pitch at its own pace, which must not count as more strikes. */
class WaveringBellTest {
    private val random = Random(seed = 9)

    private inner class Partial(
        val frequency: Double,
        level: Double,
        ratio: Double,
    ) {
        private val level = level * random.nextDouble(0.4, 1.4)
        private val decay = 0.8 + ratio * random.nextDouble(0.3, 1.2)
        private val throb = random.nextDouble(0.7, 9.0)
        private val depth = random.nextDouble(0.1, 0.95)
        private val phase = random.nextDouble(2 * PI)

        fun at(time: Double): Double {
            val tone = sin(2 * PI * frequency * time) + depth * sin(2 * PI * (frequency + throb) * time + phase)
            return level * exp(-decay * time) * tone / (1 + depth)
        }
    }

    private fun bell(): (Double) -> Double {
        val pitch = 523 * 2.0.pow(random.nextInt(12) / 12.0)
        val ratios = listOf(1.0, random.nextDouble(2.0, 3.0), random.nextDouble(4.0, 5.5))
        val partials = ratios.zip(listOf(1.0, 0.7, 0.4)) { ratio, level -> Partial(pitch * ratio, level, ratio) }
        return { time -> if (time < 0) 0.0 else 0.2 * min(1.0, time / 0.001) * partials.sumOf { it.at(time) } }
    }

    private fun record(sound: (Double) -> Double) =
        FloatArray(RATE * 4) { (sound(it.toDouble() / RATE - STRUCK_AT) + random.nextDouble(-0.001, 0.001)).toFloat() }

    /** When a bell was heard, in seconds after it was first struck. */
    private fun hear(
        lesson: FloatArray,
        sound: FloatArray,
    ): List<Double> {
        val learned = mutableListOf<BellSound>()
        BellLearner(RATE, known = { learned }).hear(lesson, learned::add)
        val heard = mutableListOf<Double>()
        BellEar(RATE, mapOf(Bell.G to learned.first())).hear(sound) {
            heard += it.at.inWholeMilliseconds / 1000.0 - STRUCK_AT
        }
        return heard
    }

    @Test
    fun oneRingIsHeardOnce() {
        val timesHeard = List(BELLS) { record(bell()).let { hear(it, it) }.size }

        assertTrue(timesHeard.count { it != 1 } <= BELLS / 20, "$timesHeard")
    }

    @Test
    fun aSecondRingIsHeardToo() {
        val missed =
            (1..BELLS).count {
                val bell = bell()
                val gap = random.nextDouble(0.3, 1.5)
                val volume = random.nextDouble(0.65, 1.5)
                val twice = record { time -> bell(time) * (if (time < gap) 1.0 else 0.4) + volume * bell(time - gap) }
                hear(record(bell), twice).none { abs(it - gap) < 0.06 }
            }

        assertTrue(missed <= BELLS / 10, "$missed missed")
    }
}
