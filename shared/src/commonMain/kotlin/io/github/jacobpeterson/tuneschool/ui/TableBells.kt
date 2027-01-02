package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import io.github.jacobpeterson.tuneschool.audio.BellEar
import io.github.jacobpeterson.tuneschool.audio.BellLearner
import io.github.jacobpeterson.tuneschool.audio.BellSound
import io.github.jacobpeterson.tuneschool.audio.HeardBell
import io.github.jacobpeterson.tuneschool.audio.MicSamples
import io.github.jacobpeterson.tuneschool.audio.parseBellSound
import io.github.jacobpeterson.tuneschool.model.Bell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val BELL_SOUNDS = "bellSounds"

/** The bell to ring next so that it can be learned, or null once they all are. */
internal val Map<Bell, BellSound>.nextToLearn: Bell? get() = Bell.entries.getOrNull(size)

/** Learns the bells on the table, lowest first, and then hears them. It remembers them after the app is closed. */
internal class TableBells(
    private val storage: Settings,
) {
    private val mutableSounds =
        MutableStateFlow(
            Bell.entries
                .zip(
                    storage
                        .getString(BELL_SOUNDS, "")
                        .lines()
                        .filter { it.isNotEmpty() }
                        .map(::parseBellSound),
                ).toMap(),
        )

    /** The bells learned so far. */
    val sounds: StateFlow<Map<Bell, BellSound>> = mutableSounds.asStateFlow()

    private val mutableIsListening = MutableStateFlow(false)

    /** Whether the microphone is on. An iPhone plays everything more quietly until it is off. */
    val isListening: StateFlow<Boolean> = mutableIsListening.asStateFlow()

    fun learn(sound: BellSound) {
        val bell = sounds.value.nextToLearn ?: return
        save(sounds.value + (bell to sound))
    }

    /** Forgets the bell learned last, in case it was some other sound. */
    fun forgetLast() = save(sounds.value.filterKeys { it.ordinal < sounds.value.size - 1 })

    fun forgetAll() = save(emptyMap())

    private fun save(changed: Map<Bell, BellSound>) {
        storage[BELL_SOUNDS] =
            Bell.entries.mapNotNull(changed::get).joinToString("\n") { it.toText() }
        mutableSounds.value = changed
    }

    /** Calls [onHear] with each bell in the [microphone] and how long ago it was struck, once all are learned. */
    suspend fun listenTo(
        microphone: Flow<MicSamples>,
        onHear: (HeardBell, ago: Duration) -> Unit,
    ) = withContext(Dispatchers.Default) {
        mutableIsListening.value = true
        try {
            sounds
                .map { learned -> learned.takeIf { it.nextToLearn == null } }
                .distinctUntilChanged()
                .collectLatest { learned ->
                    if (learned == null) learnFrom(microphone) else hearIn(microphone, learned, onHear)
                }
        } finally {
            mutableIsListening.value = false
        }
    }

    private suspend fun learnFrom(microphone: Flow<MicSamples>) {
        var learner: BellLearner? = null
        microphone.collect { (samples, sampleRate) ->
            forgetUnlike(sampleRate)
            val learning = learner ?: BellLearner(sampleRate, known = { sounds.value.values }).also { learner = it }
            learning.hear(samples, ::learn)
        }
    }

    private suspend fun hearIn(
        microphone: Flow<MicSamples>,
        learned: Map<Bell, BellSound>,
        onHear: (HeardBell, ago: Duration) -> Unit,
    ) {
        var ear: BellEar? = null
        var samplesHeard = 0L
        microphone.collect { (samples, sampleRate) ->
            if (forgetUnlike(sampleRate)) return@collect
            val hearing = ear ?: BellEar(sampleRate, learned).also { ear = it }
            samplesHeard += samples.size
            val now = (samplesHeard.toDouble() / sampleRate).seconds
            hearing.hear(samples) { onHear(it, now - it.at) }
        }
    }

    /** Bells have to be learned anew with a microphone of another [sampleRate], such as in a headset. */
    private fun forgetUnlike(sampleRate: Int): Boolean {
        val isOther = sounds.value.values.any { it.sampleRate != sampleRate }
        if (isOther) forgetAll()
        return isOther
    }
}
