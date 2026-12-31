package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.audio.HeardBell
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.player.FallTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration
import kotlin.time.TimeSource

/** The [recent] strikes, which may still be falling, and the [gap] between the last two. */
internal data class MicTestState(
    val recent: List<Strike> = emptyList(),
    val last: HeardBell? = null,
    val gap: Duration? = null,
    val count: Int = 0,
)

/** Shows which of the bells on the table it hears. */
internal class MicTest(
    timeSource: TimeSource = TimeSource.Monotonic,
) {
    private val opened = timeSource.markNow()
    private val mutableState = MutableStateFlow(MicTestState())
    val state: StateFlow<MicTestState> = mutableState.asStateFlow()

    /** The time that strikes are measured in. */
    fun now(): Duration = opened.elapsedNow()

    fun resetCount() = mutableState.update { it.copy(last = null, gap = null, count = 0) }

    fun show(heard: HeardBell) =
        mutableState.update { state ->
            val strike = Strike(heard.bell, now())
            state.copy(
                recent = state.recent.filter { it.at > strike.at - FallTime } + strike,
                last = heard,
                gap = state.last?.let { heard.at - it.at }?.takeIf { it.isPositive() },
                count = state.count + 1,
            )
        }
}
