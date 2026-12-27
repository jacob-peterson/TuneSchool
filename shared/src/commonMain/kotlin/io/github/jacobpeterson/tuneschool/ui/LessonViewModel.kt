package io.github.jacobpeterson.tuneschool.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jacobpeterson.tuneschool.audio.createBellSounds
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.SongPlayer
import io.github.jacobpeterson.tuneschool.player.Speed
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

internal class LessonViewModel : ViewModel() {
    private val sounds = createBellSounds()
    private val player = MutableStateFlow<SongPlayer?>(null)
    private var speed = Speed.Full

    /** The open song, or null while choosing one. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<PlayerState?> =
        player
            .flatMapLatest { it?.state ?: flowOf(null) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun open(song: Song) {
        pause()
        player.value = SongPlayer(song, viewModelScope, onStrike = sounds::strike).also { it.setSpeed(speed) }
    }

    fun close() {
        pause()
        player.value = null
    }

    fun togglePlaying() {
        val player = player.value ?: return
        if (player.state.value.isPlaying) player.pause() else player.play()
    }

    fun pause() {
        player.value?.pause()
    }

    fun restart() {
        player.value?.restart()
    }

    /** Keeps [speed] for the songs opened after this one too. */
    fun setSpeed(speed: Speed) {
        this.speed = speed
        player.value?.setSpeed(speed)
    }

    override fun onCleared() = sounds.close()
}
