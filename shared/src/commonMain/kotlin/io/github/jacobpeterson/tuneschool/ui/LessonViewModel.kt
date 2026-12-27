package io.github.jacobpeterson.tuneschool.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jacobpeterson.tuneschool.audio.createBellSounds
import io.github.jacobpeterson.tuneschool.model.Songs
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.SongPlayer
import io.github.jacobpeterson.tuneschool.player.Speed
import kotlinx.coroutines.flow.StateFlow

internal class LessonViewModel : ViewModel() {
    private val sounds = createBellSounds()
    private val player = SongPlayer(Songs.twinkleTwinkle, viewModelScope, onStrike = sounds::strike)

    val state: StateFlow<PlayerState> = player.state

    fun togglePlaying() = if (state.value.isPlaying) player.pause() else player.play()

    fun pause() = player.pause()

    fun restart() = player.restart()

    fun setSpeed(speed: Speed) = player.setSpeed(speed)

    override fun onCleared() = sounds.close()
}
