package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/**
 * Plays a [song]: keeps its clock and calls [onStrike] as each bell is due.
 *
 * It is not thread safe. Call it from the thread that [scope] runs on, which is the main thread in the app.
 */
class SongPlayer(
    private val song: Song,
    private val scope: CoroutineScope,
    private val timeSource: TimeSource = TimeSource.Monotonic,
    private val onStrike: (Bell) -> Unit,
) {
    private val mutableState = MutableStateFlow(pausedAt(-CountIn, Speed.Full))
    val state: StateFlow<PlayerState> = mutableState.asStateFlow()

    private var strikes: Job? = null
    private var nextNote = 0

    fun play() {
        if (state.value.isPlaying) return
        if (state.value.position() >= song.duration) restart()
        run(from = state.value.position(), speed = state.value.speed)
    }

    fun pause() {
        if (state.value.isPlaying) stopAt(state.value.position())
    }

    /** Goes back to the count-in and waits there. */
    fun restart() {
        nextNote = 0
        stopAt(-CountIn)
    }

    fun setSpeed(speed: Speed) {
        val current = state.value
        if (current.isPlaying) {
            run(from = current.position(), speed = speed)
        } else {
            mutableState.value = pausedAt(current.position(), speed)
        }
    }

    private fun run(
        from: Duration,
        speed: Speed,
    ) {
        strikes?.cancel()
        val clock = PlaybackClock(from, timeSource.markNow(), speed.factor)
        mutableState.value = PlayerState(song, speed, clock)
        strikes =
            scope.launch {
                while (nextNote < song.notes.size) {
                    val note = song.notes[nextNote]
                    delay(clock.timeUntil(note.start))
                    nextNote++
                    onStrike(note.bell)
                }
                delay(clock.timeUntil(song.duration))
                mutableState.value = pausedAt(song.duration, speed)
            }
    }

    private fun stopAt(position: Duration) {
        strikes?.cancel()
        mutableState.value = pausedAt(position, state.value.speed)
    }

    private fun pausedAt(
        position: Duration,
        speed: Speed,
    ) = PlayerState(song, speed, PlaybackClock(position, runningSince = null, speed = speed.factor))

    companion object {
        /** Time for the first bells to fall before one is due. */
        val CountIn = 4.seconds
    }
}
