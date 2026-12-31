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

/** How differently a bell can throb from one ring to the next. */
private const val TURN = 0.3
private const val STRUCK_AT = 1.0

/** From a bell with several pitches to one with a single pitch. */
private val RICHNESSES = listOf(1.0, 0.1, 0.0)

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

        fun at(
            time: Double,
            turn: Double,
        ): Double {
            val tone = sin(2 * PI * frequency * time) + depth * sin(2 * PI * (frequency + throb) * time + phase + turn)
            return level * exp(-decay * time) * tone / (1 + depth)
        }
    }

    private fun bell(
        richness: Double,
        pitch: Double = 523 * 2.0.pow(random.nextInt(12) / 12.0),
    ): (Double, Double) -> Double {
        val attack = random.nextDouble(0.001, 0.008)
        val ratios = listOf(1.0, random.nextDouble(2.0, 3.0), random.nextDouble(4.0, 5.5))
        val partials =
            ratios.zip(
                listOf(1.0, 0.7 * richness, 0.4 * richness),
            ) { ratio, level -> Partial(pitch * ratio, level, ratio) }
        return { time, turn ->
            if (time < 0) 0.0 else 0.2 * min(1.0, time / attack) * partials.sumOf { it.at(time, turn) }
        }
    }

    private fun record(
        seconds: Int = 4,
        sound: (Double) -> Double,
    ) = FloatArray(RATE * seconds) {
        (sound(it.toDouble() / RATE - STRUCK_AT) + random.nextDouble(-0.001, 0.001)).toFloat()
    }

    /** When a bell was heard, in seconds after it was first struck. */
    private fun hear(
        lesson: FloatArray,
        sound: FloatArray,
        withHints: Boolean = false,
    ): List<Double> {
        val learned = mutableListOf<BellSound>()
        BellLearner(RATE, known = { learned }).hear(lesson, learned::add)
        val heard = mutableListOf<Double>()
        BellEar(RATE, mapOf(Bell.G to learned.first())).hear(sound) {
            if (it.isSure || withHints) heard += it.at.inWholeMilliseconds / 1000.0 - STRUCK_AT
        }
        return heard
    }

    @Test
    fun oneRingIsHeardOnce() {
        for (richness in RICHNESSES) {
            val timesHeard =
                List(BELLS) {
                    val bell = bell(richness)
                    val turn = random.nextDouble(-TURN, TURN)
                    hear(record { bell(it, 0.0) }, record { bell(it, turn) }).size
                }

            assertTrue(timesHeard.count { it != 1 } <= BELLS / 20, "$richness: $timesHeard")
        }
    }

    @Test
    fun aBellIsLearnedWhileTheLastOneWavers() {
        val missed =
            (1..BELLS).count {
                val wavering = bell(RICHNESSES.last(), pitch = 988.0)
                val next = bell(RICHNESSES.first(), pitch = 1046.5)
                val learned = mutableListOf<BellSound>()
                val lesson = record(seconds = 7) { wavering(it, 0.0) + 0.3 * next(it - 2.4, 0.0) }
                BellLearner(RATE, known = { learned }).hear(lesson, learned::add)
                learned.size != 2
            }

        assertTrue(missed <= BELLS / 20, "$missed missed")
    }

    @Test
    fun aBounceOfTheClapperIsNotAnotherRing() {
        val wrong =
            (1..BELLS).count {
                val bell = bell(RICHNESSES.random(random))
                val gap = random.nextDouble(0.03, 0.1)
                val volume = random.nextDouble(0.1, 0.3)
                hear(record { bell(it, 0.0) }, record { bell(it, TURN) + volume * bell(it - gap, -TURN) }).size != 1
            }

        assertTrue(wrong <= BELLS / 20, "$wrong wrong")
    }

    @Test
    fun bothRingsOfADoubleTapAreHeard() {
        for (gaps in listOf(0.13 to 0.2, 0.2 to 0.35, 0.35 to 1.5)) {
            val wrong = (1..BELLS).count { !isDoubleTapHeard(bell(RICHNESSES.random(random)), gaps) }

            assertTrue(wrong <= BELLS / 5, "$gaps: $wrong wrong")
        }
    }

    @Test
    fun theSecondRingIsAtLeastHintedAt() {
        val missed =
            (1..BELLS).count {
                val gap = random.nextDouble(0.2, 1.5)
                val heard = doubleTap(bell(RICHNESSES.random(random)), gap, withHints = true)
                heard.none { abs(it - gap) < 0.06 }
            }

        assertTrue(missed <= BELLS / 30, "$missed missed")
    }

    private fun isDoubleTapHeard(
        bell: (Double, Double) -> Double,
        gaps: Pair<Double, Double>,
    ): Boolean {
        val gap = random.nextDouble(gaps.first, gaps.second)
        val heard = doubleTap(bell, gap)
        return heard.size == 2 && abs(heard.last() - gap) < 0.05
    }

    private fun doubleTap(
        bell: (Double, Double) -> Double,
        gap: Double,
        withHints: Boolean = false,
    ): List<Double> {
        val volume = random.nextDouble(0.65, 1.4)
        val left = random.nextDouble(0.3, 0.9)
        val twice =
            record { time -> bell(time, TURN) * (if (time < gap) 1.0 else left) + volume * bell(time - gap, -TURN) }
        return hear(record { bell(it, 0.0) }, twice, withHints)
    }
}
