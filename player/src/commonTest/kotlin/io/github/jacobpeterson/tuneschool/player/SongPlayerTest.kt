package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.Note
import io.github.jacobpeterson.tuneschool.model.parseRecordedSong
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
            assertEquals(-FallTime, player.state.value.position())
            assertTrue(struck.isEmpty())
        }

    @Test
    fun waitsLessWhenMusicComesBeforeTheFirstBell() {
        fun startOf(firstBell: Int) =
            parseRecordedSong("title: Test\nrecording: test.wav\nlength: 9\n$firstBell C")
                .let { SongPlayer(it, TestScope()) {} }
                .state.value
                .position()

        assertEquals((-1).seconds, startOf(firstBell = 3))
        assertEquals(Duration.ZERO, startOf(firstBell = 6))
    }

    @Test
    fun strikesEachBellWhenItIsDue() =
        runTest {
            val player = player()
            player.play()

            pass(FallTime - 1.milliseconds)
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

            val (intro, tune) = withBacking.backing.partition { it.start < Duration.ZERO }
            pass(Duration.ZERO)
            assertEquals(listOf<Any>(intro.first()), events)
            pass(FallTime)
            assertEquals(intro + Bell.LowC + tune[0], events)
            pass(2.seconds)
            assertEquals(intro + Bell.LowC + tune[0] + tune[1] + Bell.D + tune[2], events)
        }

    @Test
    fun stopsAtTheEndAndPlaysAgainFromTheTop() =
        runTest {
            val player = player()
            player.play()

            pass(FallTime + song.duration)
            assertFalse(player.state.value.isPlaying)
            assertEquals(song.duration, player.state.value.position())

            player.play()
            assertEquals(-FallTime, player.state.value.position())
            pass(FallTime)
            assertEquals(listOf(Bell.LowC, Bell.D, Bell.E, Bell.LowC), struck)
        }

    @Test
    fun pausingHoldsTheSongAndRepeatsNoStrike() =
        runTest {
            val player = player()
            player.play()
            pass(FallTime)

            player.pause()
            pass(5.seconds)
            assertEquals(Duration.ZERO, player.state.value.position())

            player.play()
            pass(1.seconds)
            assertEquals(listOf(Bell.LowC, Bell.D), struck)
        }

    @Test
    fun jumpingAheadSkipsTheBellsBetween() =
        runTest {
            val player = player()
            player.play()
            pass(FallTime)

            player.jumpTo(2.seconds)
            assertTrue(player.state.value.isPlaying)
            pass(500.milliseconds)

            assertEquals(2500.milliseconds, player.state.value.position())
            assertEquals(listOf(Bell.LowC, Bell.E), struck)
        }

    @Test
    fun jumpingBackPlaysTheBellsAgain() =
        runTest {
            val player = player()
            player.play()
            pass(FallTime + 1.seconds)

            player.jumpTo((-1).seconds)
            pass(2.seconds)

            assertEquals(listOf(Bell.LowC, Bell.D, Bell.LowC, Bell.D), struck)
        }

    @Test
    fun jumpingWhilePausedStaysPausedWithinTheSong() =
        runTest {
            val player = player()

            player.jumpTo(1.seconds)
            pass(5.seconds)
            assertFalse(player.state.value.isPlaying)
            assertEquals(1.seconds, player.state.value.position())
            assertTrue(struck.isEmpty())

            player.jumpTo(-FallTime * 2)
            assertEquals(player.state.value.start, player.state.value.position())
            player.jumpTo(song.duration * 2)
            assertEquals(song.duration, player.state.value.position())
            assertTrue(player.state.value.isOver)
        }

    @Test
    fun changingSpeedKeepsThePlaceInTheSong() =
        runTest {
            val player = player()
            player.play()
            pass(FallTime)

            player.setSpeed(Speed(50))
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
            player.setSpeed(Speed(70))
            player.play()
            pass(8.seconds)

            player.restart()
            pass(5.seconds)

            assertFalse(player.state.value.isPlaying)
            assertEquals(-FallTime, player.state.value.position())
            assertEquals(Speed(70), player.state.value.speed)
        }

    @Test
    fun carriesOnWithAChangedSongWithoutRepeatingWhatIsDue() =
        runTest {
            val player = player()
            player.play()
            pass(FallTime + 500.milliseconds)

            val withB =
                song.copy(
                    notes = (song.notes + Note(Bell.B, 500.milliseconds, 1.seconds)).sortedBy { it.start },
                )
            player.change(withB, startsLater = Duration.ZERO)
            assertEquals(500.milliseconds, player.state.value.position())
            pass(1500.milliseconds)

            assertEquals(listOf(Bell.LowC, Bell.D, Bell.E), struck)
        }

    @Test
    fun keepsItsPlaceWhenTheFirstNoteIsRemoved() =
        runTest {
            val player = player()
            player.play()
            pass(FallTime - 1.seconds)

            val withoutC = song.copy(notes = song.notes.drop(1).map { it.copy(start = it.start - 1.seconds) })
            player.change(withoutC, startsLater = 1.seconds)
            assertEquals((-2).seconds, player.state.value.position())
            pass(2.seconds)

            assertEquals(listOf(Bell.D), struck)
        }

    @Test
    fun staysPausedWhenChanged() =
        runTest {
            val player = player()

            player.change(song.copy(notes = song.notes.dropLast(1)), startsLater = Duration.ZERO)
            pass(10.seconds)

            assertFalse(player.state.value.isPlaying)
            assertTrue(struck.isEmpty())
        }
}
