package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.parseSong
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.testTimeSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class SongPlayerTest {
    private val song = parseSong("Test", beatsPerMinute = 60, melody = "C D E")
    private val struck = mutableListOf<Bell>()

    private fun TestScope.player() = SongPlayer(song, backgroundScope, testTimeSource) { struck += it }

    private fun TestScope.pass(time: Duration) {
        advanceTimeBy(time)
        runCurrent()
    }

    @Test
    fun waitsAtTheCountInUntilPlayed() =
        runTest {
            val player = player()

            pass(10.seconds)

            assertFalse(player.state.value.isPlaying)
            assertEquals(-SongPlayer.CountIn, player.state.value.position())
            assertTrue(struck.isEmpty())
        }

    @Test
    fun strikesEachBellWhenItIsDue() =
        runTest {
            val player = player()
            player.play()

            pass(SongPlayer.CountIn - 1.milliseconds)
            assertEquals(emptyList(), struck)
            pass(1.milliseconds)
            assertEquals(listOf(Bell.LowC), struck)
            pass(1.seconds)
            assertEquals(listOf(Bell.LowC, Bell.D), struck)
        }

    @Test
    fun playsTheBackingInTimeWithTheBells() =
        runTest {
            val withBacking = parseSong("Test", beatsPerMinute = 60, "C2 D2", Meter.TwoFour, chords = "C G7")
            val events = mutableListOf<Any>()
            val player =
                SongPlayer(
                    withBacking,
                    backgroundScope,
                    testTimeSource,
                    onBacking = events::add,
                    onStrike = events::add,
                )
            player.play()

            pass(SongPlayer.CountIn)
            assertEquals(listOf<Any>(Bell.LowC, withBacking.backing[0]), events)
            pass(1.seconds)
            assertEquals(withBacking.backing[2], events.last())
            pass(1.seconds)
            assertEquals(2 + 5, events.size)
        }

    @Test
    fun stopsAtTheEndAndPlaysAgainFromTheTop() =
        runTest {
            val player = player()
            player.play()

            pass(SongPlayer.CountIn + song.duration)
            assertFalse(player.state.value.isPlaying)
            assertEquals(song.duration, player.state.value.position())

            player.play()
            assertEquals(-SongPlayer.CountIn, player.state.value.position())
            pass(SongPlayer.CountIn)
            assertEquals(listOf(Bell.LowC, Bell.D, Bell.E, Bell.LowC), struck)
        }

    @Test
    fun pausingHoldsTheSongAndRepeatsNoStrike() =
        runTest {
            val player = player()
            player.play()
            pass(SongPlayer.CountIn)

            player.pause()
            pass(5.seconds)
            assertEquals(Duration.ZERO, player.state.value.position())

            player.play()
            pass(1.seconds)
            assertEquals(listOf(Bell.LowC, Bell.D), struck)
        }

    @Test
    fun changingSpeedKeepsThePlaceInTheSong() =
        runTest {
            val player = player()
            player.play()
            pass(SongPlayer.CountIn)

            player.setSpeed(Speed.Slow)
            pass(1.seconds)
            assertEquals(500.milliseconds, player.state.value.position())
            assertEquals(listOf(Bell.LowC), struck)
            pass(1.seconds)
            assertEquals(listOf(Bell.LowC, Bell.D), struck)
        }

    @Test
    fun restartingGoesBackToTheCountInAndKeepsTheSpeed() =
        runTest {
            val player = player()
            player.setSpeed(Speed.Medium)
            player.play()
            pass(8.seconds)

            player.restart()
            pass(5.seconds)

            assertFalse(player.state.value.isPlaying)
            assertEquals(-SongPlayer.CountIn, player.state.value.position())
            assertEquals(Speed.Medium, player.state.value.speed)
        }
}
