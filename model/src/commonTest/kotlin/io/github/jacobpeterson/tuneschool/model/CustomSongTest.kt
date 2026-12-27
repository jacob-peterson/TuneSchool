package io.github.jacobpeterson.tuneschool.model

import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class CustomSongTest {
    private fun strikes(
        bells: String,
        vararg times: Int,
    ) = bells.split(' ').zip(times.toList()) { bell, time -> Strike(bellFor(bell), time.milliseconds) }

    @Test
    fun startsWithTheFirstStrikeAndKeepsTheTimingOfTheRest() {
        val song = customSong("Mine", strikes("C E c", 5000, 5480, 6130))

        assertEquals(listOf(Bell.LowC, Bell.E, Bell.HighC), song.notes.map { it.bell })
        assertEquals(listOf(0, 480, 1130), song.notes.map { it.start.inWholeMilliseconds.toInt() })
        assertTrue(song.isCustom)
    }

    @Test
    fun aSteadyTuneGetsASteadyBacking() {
        val song = customSong("Mine", strikes("C C G G A A G", 0, 500, 1000, 1500, 2000, 2500, 3000))

        assertEquals(List(16) { 500.milliseconds * (it - 8) }, song.backing.map { it.start })
        assertEquals(4.seconds, song.duration)
    }

    @Test
    fun theBackingStaysWithUnevenTapping() {
        val random = Random(seed = 7)
        val bells = Songs.twinkleTwinkle.notes.map { it.bell }
        var time = Duration.ZERO
        val tapped = bells.map { bell -> Strike(bell, time).also { time += random.nextInt(430, 570).milliseconds } }

        val song = customSong("Mine", tapped)

        val hits = song.backing.map { it.start }
        assertEquals(hits.sorted(), hits)
        song.notes.forEach { note -> assertTrue(hits.any { abs((it - note.start).inWholeMilliseconds) <= 1 }) }
    }

    @Test
    fun theChordsSuitTheBells() {
        val beats = List(16) { it.toDouble() }
        val bells = "C E G C F A c A G B D G C E C C".split(' ').map(::bellFor)

        assertEquals("C F G7 C", chordsFor(bells, beats))
    }

    @Test
    fun survivesTappingWithNoTuneAtAll() {
        val random = Random(seed = 3)
        repeat(300) {
            var time = Duration.ZERO
            val tapped =
                List(random.nextInt(1, 40)) {
                    time += random.nextInt(0, if (random.nextInt(8) == 0) 9000 else 700).milliseconds
                    Strike(Bell.entries.random(random), time)
                }

            val song = customSong("Mine", tapped)

            val hits = song.backing.map { it.start }
            assertEquals(hits.sorted(), hits)
            assertTrue(hits.all { it < song.duration })
            assertTrue(song.notes.all { it.length >= Duration.ZERO })
            assertTrue(customBackingSounds.containsAll(song.backing.map { it.sound }))
        }
    }

    @Test
    fun readsBackWhatItWrites() {
        val song = customSong("Mine: the 1st", strikes("C c G", 0, 512, 1490))

        assertEquals(song, parseCustomSong(song.toCustomText()))
    }
}
