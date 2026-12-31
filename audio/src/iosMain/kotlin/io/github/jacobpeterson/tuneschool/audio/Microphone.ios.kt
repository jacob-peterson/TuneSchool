package io.github.jacobpeterson.tuneschool.audio

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.get
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioPCMBuffer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionAllowAirPlay
import platform.AVFAudio.AVAudioSessionCategoryOptionAllowBluetoothA2DP
import platform.AVFAudio.AVAudioSessionCategoryOptionDefaultToSpeaker
import platform.AVFAudio.AVAudioSessionCategoryPlayAndRecord
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVAudioSessionModeDefault
import platform.AVFAudio.AVAudioSessionModeMeasurement
import platform.AVFAudio.setActive

private const val SAMPLES_AT_ONCE = 1024u

@OptIn(ExperimentalForeignApi::class)
actual fun microphone(): Flow<MicSamples> =
    callbackFlow {
        listenAndPlay()
        val engine = AVAudioEngine()
        val input = engine.inputNode
        val format = input.outputFormatForBus(0u)
        val sampleRate = format.sampleRate.toInt()
        if (sampleRate > 0) {
            input.installTapOnBus(0u, SAMPLES_AT_ONCE, format) { buffer, _ ->
                buffer?.samples()?.let { trySend(MicSamples(it, sampleRate)) }
            }
            engine.prepare()
        }
        if (sampleRate == 0 || !engine.startAndReturnError(null)) close()
        awaitClose {
            input.removeTapOnBus(0u)
            engine.stop()
            playOnly()
        }
    }.buffer(Channel.UNLIMITED)

@OptIn(ExperimentalForeignApi::class)
private fun AVAudioPCMBuffer.samples(): FloatArray? {
    val channel = floatChannelData?.get(0) ?: return null
    return FloatArray(frameLength.toInt()) { channel[it] }
}

/** The measurement mode turns off the processing meant for voices, which would muffle the bells. */
@OptIn(ExperimentalForeignApi::class)
private fun listenAndPlay() {
    val session = AVAudioSession.sharedInstance()
    session.setCategory(
        AVAudioSessionCategoryPlayAndRecord,
        mode = AVAudioSessionModeMeasurement,
        options =
            AVAudioSessionCategoryOptionDefaultToSpeaker or
                AVAudioSessionCategoryOptionAllowBluetoothA2DP or
                AVAudioSessionCategoryOptionAllowAirPlay,
        error = null,
    )
    session.setActive(true, error = null)
}

@OptIn(ExperimentalForeignApi::class)
private fun playOnly() {
    AVAudioSession.sharedInstance().setCategory(
        AVAudioSessionCategoryPlayback,
        mode = AVAudioSessionModeDefault,
        options = 0u,
        error = null,
    )
}
