package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Strike
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

/** The [recent] strikes, which may still be falling, and the [take] recorded so far or last. */
data class RecorderState(
    val recent: List<Strike> = emptyList(),
    val take: List<Strike> = emptyList(),
    val isRecording: Boolean = false,
) {
    /** Whether there is a finished take to save or discard. */
    val hasFinishedTake: Boolean get() = !isRecording && take.isNotEmpty()
}

/** A microphone also hears the sound the app makes for a tap, around this long after it. */
private val echoOfTap = (-100).milliseconds..500.milliseconds

/** Follows bells struck by hand and records them on request. It is not thread safe. */
class SongRecorder(
    timeSource: TimeSource = TimeSource.Monotonic,
) {
    private val opened = timeSource.markNow()
    private val mutableState = MutableStateFlow(RecorderState())
    val state: StateFlow<RecorderState> = mutableState.asStateFlow()
    private var lastTap = -Duration.INFINITE

    /** The time that strikes are measured in. */
    fun now(): Duration = opened.elapsedNow()

    /** Counts a [bell] tapped on the screen now. */
    fun tap(bell: Bell) {
        lastTap = now()
        count(Strike(bell, lastTap))
    }

    /** Counts a real [bell] that was struck a while [ago], unless it was only the sound of a tap. */
    fun hear(
        bell: Bell,
        ago: Duration,
    ) {
        val struckAt = now() - ago
        if (struckAt - lastTap !in echoOfTap) count(Strike(bell, struckAt))
    }

    private fun count(strike: Strike) {
        val current = state.value
        mutableState.value =
            current.copy(
                recent = current.recent.filter { it.at > strike.at - FallTime }.with(strike),
                take = if (current.isRecording) current.take.with(strike) else current.take,
            )
    }

    fun record() {
        mutableState.value = state.value.copy(take = emptyList(), isRecording = true)
    }

    fun stop() {
        mutableState.value = state.value.copy(isRecording = false)
    }

    /** Adds [strike] to the finished take. */
    fun add(strike: Strike) {
        mutableState.value = state.value.copy(take = state.value.take.with(strike))
    }

    /** Takes [strike] out of the finished take. */
    fun remove(strike: Strike) {
        mutableState.value = state.value.copy(take = state.value.take - strike)
    }

    fun discard() {
        mutableState.value = state.value.copy(take = emptyList())
    }
}

private fun List<Strike>.with(strike: Strike) = (this + strike).sortedBy { it.at }
