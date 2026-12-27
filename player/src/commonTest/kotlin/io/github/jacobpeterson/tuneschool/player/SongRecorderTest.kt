package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Strike
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class SongRecorderTest {
    private val time = TestTimeSource()
    private val recorder = SongRecorder(time)

    @Test
    fun recordsOnlyBetweenRecordAndStop() {
        recorder.strike(Bell.LowC)
        time += 1.seconds
        recorder.record()
        recorder.strike(Bell.E)
        time += 1.seconds
        recorder.strike(Bell.G)
        recorder.stop()
        recorder.strike(Bell.B)

        assertEquals(listOf(Strike(Bell.E, 1.seconds), Strike(Bell.G, 2.seconds)), recorder.state.value.take)
        assertTrue(recorder.state.value.hasFinishedTake)
    }

    @Test
    fun stoppingWithoutAStrikeLeavesNothingToSave() {
        recorder.record()
        recorder.stop()

        assertFalse(recorder.state.value.hasFinishedTake)
    }

    @Test
    fun recordingAgainStartsOver() {
        recorder.record()
        recorder.strike(Bell.E)
        recorder.stop()
        recorder.discard()
        assertFalse(recorder.state.value.hasFinishedTake)

        recorder.record()
        recorder.strike(Bell.G)

        assertEquals(
            listOf(Bell.G),
            recorder.state.value.take
                .map { it.bell },
        )
    }

    @Test
    fun aFinishedTakeCanBeChanged() {
        recorder.record()
        recorder.strike(Bell.E)
        time += 2.seconds
        recorder.strike(Bell.G)
        recorder.stop()

        recorder.add(Strike(Bell.F, 1.seconds))
        recorder.remove(Strike(Bell.E, 0.seconds))

        assertEquals(listOf(Strike(Bell.F, 1.seconds), Strike(Bell.G, 2.seconds)), recorder.state.value.take)
    }

    @Test
    fun aStruckBellFallsFromTheTopAndThenIsGone() {
        recorder.strike(Bell.D)
        val strikes = recorder.state.value.recent

        assertEquals(listOf(FallingNote(Bell.D, 0f)), strikes.droppedBells(recorder.now()))
        assertEquals(1f, strikes.strikeGlow(Bell.D, recorder.now()))
        time += FallTime / 2
        assertEquals(listOf(FallingNote(Bell.D, 0.5f)), strikes.droppedBells(recorder.now()))
        time += FallTime / 2
        assertEquals(emptyList(), strikes.droppedBells(recorder.now()))
    }
}
