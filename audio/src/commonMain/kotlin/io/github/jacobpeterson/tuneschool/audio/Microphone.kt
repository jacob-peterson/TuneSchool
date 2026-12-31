package io.github.jacobpeterson.tuneschool.audio

import kotlinx.coroutines.flow.Flow

/** Listens for as long as it is collected. The app needs permission first. Without a microphone it ends at once. */
expect fun microphone(): Flow<MicSamples>
