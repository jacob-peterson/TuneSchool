package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.audio.Recording
import io.github.jacobpeterson.tuneschool.player.SongPlayer
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** Keeps the recording in step with [player], and as loud as the [settings] ask for. */
internal suspend fun Recording.playAlongWith(
    player: SongPlayer,
    settings: Flow<LessonSettings>,
): Nothing =
    coroutineScope {
        launch { settings.collect { volume = it.backingVolume } }
        player.state.collectLatest { state ->
            if (state.isPlaying) {
                delay(-state.position() / state.speed.factor)
                play(from = state.position(), speed = state.speed.factor)
            } else {
                pause()
            }
        }
    }
