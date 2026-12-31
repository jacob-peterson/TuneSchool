package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.audio.BellEar
import io.github.jacobpeterson.tuneschool.audio.BellLearner
import io.github.jacobpeterson.tuneschool.audio.BellSound
import io.github.jacobpeterson.tuneschool.audio.HeardBell
import io.github.jacobpeterson.tuneschool.audio.MicSamples
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.player.FallTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlin.time.Duration
import kotlin.time.TimeSource

/** The bells learned so far, and then what was heard of them. The [recent] strikes may still be falling, and
 * the [gap] is the time between the last two. */
internal data class MicTestState(
    val sounds: Map<Bell, BellSound> = emptyMap(),
    val recent: List<Strike> = emptyList(),
    val last: HeardBell? = null,
    val gap: Duration? = null,
    val count: Int = 0,
) {
    /** The bell to ring so that it can be learned, or null once they all are. */
    val nextToLearn: Bell? get() = Bell.entries.getOrNull(sounds.size)
}

/** Learns the bells on the table from the microphone, lowest first, and then shows which ones it hears. */
internal class MicTest(
    timeSource: TimeSource = TimeSource.Monotonic,
) {
    private val opened = timeSource.markNow()
    private val mutableState = MutableStateFlow(MicTestState())
    val state: StateFlow<MicTestState> = mutableState.asStateFlow()

    /** The time that strikes are measured in. */
    fun now(): Duration = opened.elapsedNow()

    /** Forgets the bell learned last, in case it was some other sound. */
    fun forgetLastBell() =
        mutableState.update { state ->
            state.copy(sounds = state.sounds.filterKeys { it.ordinal < state.sounds.size - 1 })
        }

    fun startOver() {
        mutableState.value = MicTestState()
    }

    fun resetCount() = mutableState.update { it.copy(last = null, gap = null, count = 0) }

    suspend fun listenTo(microphone: Flow<MicSamples>) =
        withContext(Dispatchers.Default) {
            state
                .map {
                    if (it.nextToLearn ==
                        null
                    ) {
                        it.sounds
                    } else {
                        null
                    }
                }.distinctUntilChanged()
                .collectLatest { sounds ->
                    if (sounds == null) learnFrom(microphone) else hearIn(microphone, sounds)
                }
        }

    private suspend fun learnFrom(microphone: Flow<MicSamples>) {
        var learner: BellLearner? = null
        microphone.collect { (samples, sampleRate) ->
            val learning =
                learner ?: BellLearner(sampleRate, known = { state.value.sounds.values }).also { learner = it }
            learning.hear(samples, ::learn)
        }
    }

    private suspend fun hearIn(
        microphone: Flow<MicSamples>,
        sounds: Map<Bell, BellSound>,
    ) {
        var ear: BellEar? = null
        microphone.collect { (samples, sampleRate) ->
            val hearing = ear ?: BellEar(sampleRate, sounds).also { ear = it }
            hearing.hear(samples, ::show)
        }
    }

    private fun learn(sound: BellSound) =
        mutableState.update { state ->
            val bell = state.nextToLearn ?: return@update state
            state.copy(sounds = state.sounds + (bell to sound))
        }

    private fun show(heard: HeardBell) =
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
