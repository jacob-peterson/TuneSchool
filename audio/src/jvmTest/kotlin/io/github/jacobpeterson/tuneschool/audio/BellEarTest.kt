package io.github.jacobpeterson.tuneschool.audio

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Songs
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.DurationUnit

private const val RATE = 48_000
private const val PIECE = 700
private const val WAVER = 0.2
private const val LEFT_AFTER_NEXT_STRIKE = 0.3

class BellEarTest {
    private class Ring(
        val bell: Bell,
        val at: Double,
        val volume: Double = 0.2,
    )

    /** A bell made of two tones for each partial that are slightly apart, so it wavers as real ones do. */
    private fun bell(
        frequency: Double,
        time: Double,
    ): Double {
        if (time < 0) return 0.0
        val partials = listOf(Triple(1.0, 1.0, 1.5), Triple(2.7, 0.5, 4.0), Triple(5.1, 0.25, 9.0))
        return partials.sumOf { (ratio, level, decay) ->
            val pitch = frequency * ratio
            level * exp(-decay * time) * (sin(2 * PI * pitch * time) + WAVER * sin(2 * PI * (pitch + 2) * time + 1))
        }
    }

    /** The clapper stops most of the ring that is left from the strike before. */
    private fun Ring.damping(
        rings: List<Ring>,
        time: Double,
    ) = if (rings.any { it.bell == bell && it.at > at && it.at <= time }) LEFT_AFTER_NEXT_STRIKE else 1.0

    private fun sound(
        rings: List<Ring>,
        octaves: Int = 1,
        noise: Double = 0.002,
        seconds: Double = rings.maxOf { it.at } + 1,
        backing: ShortArray? = null,
    ): FloatArray {
        val random = Random(seed = 1)
        return FloatArray((seconds * RATE).toInt()) { i ->
            val time = i.toDouble() / RATE
            val bells =
                rings
                    .filter { time - it.at in 0.0..4.0 }
                    .sumOf {
                        it.volume * it.damping(rings, time) *
                            bell(frequencyOf(it.bell.midiPitch + 12 * octaves), time - it.at)
                    }
            val behind = backing?.let { it[(time % 0.5 * SAMPLE_RATE).toInt()] * 0.3 / Short.MAX_VALUE } ?: 0.0
            (bells + behind + random.nextDouble(-noise, noise)).toFloat()
        }
    }

    private fun FloatArray.pieces() = asList().chunked(PIECE) { it.toFloatArray() }

    private fun learn(octaves: Int = 1): Map<Bell, BellSound> {
        val learned = mutableListOf<BellSound>()
        val learner = BellLearner(RATE, known = { learned })
        val lesson = Bell.entries.mapIndexed { i, bell -> Ring(bell, at = 1.0 + i * 1.5) }
        sound(lesson, octaves, seconds = 14.0).pieces().forEach { learner.hear(it, learned::add) }
        assertEquals(Bell.entries.size, learned.size)
        return Bell.entries.zip(learned).toMap()
    }

    private fun hear(
        sound: FloatArray,
        octaves: Int = 1,
        bells: Map<Bell, BellSound> = learn(octaves),
    ): List<HeardBell> {
        val heard = mutableListOf<HeardBell>()
        val ear = BellEar(RATE, bells)
        sound.pieces().forEach { ear.hear(it) { bell -> if (bell.isSure) heard += bell } }
        return heard
    }

    private fun assertHeard(
        rings: List<Ring>,
        heard: List<HeardBell>,
    ) {
        assertEquals(
            rings.map { it.bell },
            heard.map { it.bell },
            rings.joinToString { "${it.bell}@${it.at}" } + " but " + heard,
        )
        rings.zip(heard).forEach { (ring, strike) ->
            val lateness = strike.at.toDouble(DurationUnit.SECONDS) - ring.at
            assertTrue(abs(lateness) < 0.03, "${ring.bell} at ${ring.at} was $lateness late")
        }
    }

    private fun tune(gap: Double) =
        "CDEFGABcCcCGGEECCcBAGFEDC".mapIndexed { i, letter ->
            val bell = if (letter == 'c') Bell.HighC else Bell.entries.first { it.letter == "$letter" }
            Ring(bell, at = 0.5 + i * gap, volume = if (i % 3 == 0) 0.14 else 0.2)
        }

    @Test
    fun hearsEveryBellOnceAndOnTime() {
        for (octaves in 1..2) assertHeard(tune(gap = 0.5), hear(sound(tune(gap = 0.5), octaves), octaves))
    }

    @Test
    fun hearsQuickNotes() = assertHeard(tune(gap = 0.3), hear(sound(tune(gap = 0.3))))

    @Test
    fun knowsSavedBellsAsWellAsNewOnes() {
        val saved = learn().mapValues { (_, sound) -> parseBellSound(sound.toText()) }

        assertHeard(tune(gap = 0.4), hear(sound(tune(gap = 0.4)), bells = saved))
    }

    @Test
    fun hearsDoubleTapsWhileOtherBellsRing() {
        for (gap in listOf(0.15, 0.2, 0.3)) {
            val taps =
                Bell.entries.flatMapIndexed { i, bell ->
                    listOf(Ring(bell, at = 0.5 + i), Ring(bell, at = 0.5 + i + gap, volume = 0.18))
                }
            assertHeard(taps, hear(sound(taps)))
        }
    }

    @Test
    fun hearsBellsInANoisyRoom() = assertHeard(tune(gap = 0.4), hear(sound(tune(gap = 0.4), noise = 0.05)))

    @Test
    fun hearsBellsOverTheBacking() {
        val strum =
            Songs.twinkleTwinkle.backing
                .maxBy { it.sound.pitches.size }
                .sound
                .tone()
        assertHeard(tune(gap = 0.4), hear(sound(tune(gap = 0.4), backing = strum)))
    }

    @Test
    fun theBackingAloneIsNotABell() {
        for (backing in Songs.twinkleTwinkle.backing
            .map { it.sound }
            .distinct()) {
            val silentBells = sound(emptyList(), seconds = 5.0, backing = backing.tone())
            assertEquals(emptyList(), hear(silentBells), "$backing")
        }
    }

    @Test
    fun aRingingBellIsHeardOnlyOnce() {
        val ring = listOf(Ring(Bell.G, at = 0.5))
        assertHeard(ring, hear(sound(ring, seconds = 5.0)))
    }

    @Test
    fun learnsABellRungTwiceOnlyOnce() {
        val rings = listOf(Ring(Bell.LowC, 0.5), Ring(Bell.LowC, 3.0, volume = 0.3), Ring(Bell.HighC, 5.5))
        val learned = mutableListOf<BellSound>()
        BellLearner(RATE, known = { learned }).hear(sound(rings, seconds = 8.0), learned::add)

        assertEquals(2, learned.size)
    }

    @Test
    fun aVoiceIsNotLearned() {
        val voice =
            FloatArray(RATE * 3) { i ->
                val time = i.toDouble() / RATE - 1
                val pitch = 220 * time + 60 * time * time
                if (time !in 0.0..1.5) 0f else (1..6).sumOf { 0.1 / it * sin(2 * PI * it * pitch) }.toFloat()
            }
        val learned = mutableListOf<BellSound>()
        BellLearner(RATE, known = { learned }).hear(voice, learned::add)

        assertEquals(0, learned.size)
    }

    @Test
    fun aKnockIsNotLearned() {
        val random = Random(seed = 2)
        val knock =
            FloatArray(RATE * 2) { i ->
                val time = i.toDouble() / RATE - 1
                if (time < 0) 0f else (0.5 * exp(-40 * time) * random.nextDouble(-1.0, 1.0)).toFloat()
            }
        val learned = mutableListOf<BellSound>()
        BellLearner(RATE, known = { learned }).hear(knock, learned::add)

        assertEquals(0, learned.size)
    }
}
