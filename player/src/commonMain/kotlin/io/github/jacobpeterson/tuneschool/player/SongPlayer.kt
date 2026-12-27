package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.BackingHit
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
import kotlin.time.TimeSource

/**
 * Plays a [song]: keeps its clock, and calls [onStrike] as each bell is due and [onBacking] for what plays behind it.
 *
 * It is not thread safe. Call it from the thread that [scope] runs on, which is the main thread in the app.
 */
class SongPlayer(
    private val song: Song,
    private val scope: CoroutineScope,
    private val timeSource: TimeSource = TimeSource.Monotonic,
    private val onBacking: (BackingHit) -> Unit = {},
    private val onStrike: (Bell) -> Unit,
) {
    /** Time for the first bells to fall before one is due. Music that comes before them counts towards it. */
    private val countIn = (FallTime - song.notes.first().start).coerceAtLeast(Duration.ZERO)
    private val mutableState = MutableStateFlow(pausedAt(-countIn, Speed.Full))
    val state: StateFlow<PlayerState> = mutableState.asStateFlow()

    private val cues =
        (
            song.notes.map { Cue(it.start) { onStrike(it.bell) } } +
                song.backing.map { Cue(it.start) { onBacking(it) } }
        ).sortedBy { it.time }
    private var performance: Job? = null
    private var nextCue = 0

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
        nextCue = 0
        stopAt(-countIn)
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
        performance?.cancel()
        val clock = PlaybackClock(from, timeSource.markNow(), speed.factor)
        mutableState.value = PlayerState(song, speed, clock)
        performance =
            scope.launch {
                while (nextCue < cues.size) {
                    val cue = cues[nextCue]
                    delay(clock.timeUntil(cue.time))
                    nextCue++
                    cue.play()
                }
                delay(clock.timeUntil(song.duration))
                mutableState.value = pausedAt(song.duration, speed)
            }
    }

    private fun stopAt(position: Duration) {
        performance?.cancel()
        mutableState.value = pausedAt(position, state.value.speed)
    }

    private fun pausedAt(
        position: Duration,
        speed: Speed,
    ) = PlayerState(song, speed, PlaybackClock(position, runningSince = null, speed = speed.factor))

    private class Cue(
        val time: Duration,
        val play: () -> Unit,
    )
}
