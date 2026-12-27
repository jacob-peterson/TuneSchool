package io.github.jacobpeterson.tuneschool.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.russhwolf.settings.Settings
import io.github.jacobpeterson.tuneschool.audio.SongSounds
import io.github.jacobpeterson.tuneschool.audio.recordingOf
import io.github.jacobpeterson.tuneschool.model.BackingHit
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.Songs
import io.github.jacobpeterson.tuneschool.model.customBackingSounds
import io.github.jacobpeterson.tuneschool.model.customSong
import io.github.jacobpeterson.tuneschool.model.easiestFirst
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.SongPlayer
import io.github.jacobpeterson.tuneschool.player.SongRecorder
import io.github.jacobpeterson.tuneschool.player.Speed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class LessonViewModel : ViewModel() {
    private val storage = Settings()
    private val savedSettings = SavedSettings(storage)
    val savedSongs = SavedSongs(storage)
    private var sounds: SongSounds? = null
    private val player = MutableStateFlow<SongPlayer?>(null)
    private var recording: Job? = null
    private val customSongs = CustomSongs(storage)
    private val builtInSongs = MutableStateFlow(Songs.all)

    /** The custom songs, newest first, and then every other song. No two share a title. */
    val songs: StateFlow<List<Song>> =
        combine(customSongs.songs, builtInSongs) { custom, builtIn -> (custom + builtIn).distinctBy { it.title } }
            .stateIn(viewModelScope, SharingStarted.Eagerly, customSongs.songs.value + builtInSongs.value)

    private val mutableRecorder = MutableStateFlow<SongRecorder?>(null)

    /** Where a new song is being made, or null while none is. */
    val recorder: StateFlow<SongRecorder?> = mutableRecorder.asStateFlow()
    private val mutablePopularTitles = MutableStateFlow(emptyList<String>())
    val popularTitles: StateFlow<List<String>> = mutablePopularTitles.asStateFlow()
    val settings: StateFlow<LessonSettings> = savedSettings.current

    private val mutableHiddenBells = MutableStateFlow(emptySet<Bell>())

    /** Bells whose notes do not fall in the open song. They still sound, so the tune stays whole. */
    val hiddenBells: StateFlow<Set<Bell>> = mutableHiddenBells.asStateFlow()

    /** The open song, or null while choosing one. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<PlayerState?> =
        player
            .flatMapLatest { it?.state ?: flowOf(null) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        val backing = Songs.all.flatMap { song -> song.backing.map { it.sound } }.toSet() + customBackingSounds
        viewModelScope.launch { sounds = withContext(Dispatchers.Default) { SongSounds(backing) } }
        viewModelScope.launch { builtInSongs.value = (Songs.all + PrivateSongs.load()).easiestFirst() }
        viewModelScope.launch { mutablePopularTitles.value = PrivateSongs.popularTitles() }
    }

    fun open(song: Song) {
        close()
        savedSongs.addRecent(song)
        mutableHiddenBells.value = emptySet()
        val opened = playerOf(song)
        opened.setSpeed(settings.value.speed)
        player.value = opened
        recording = viewModelScope.launch { playRecording(song, opened) }
    }

    private fun playerOf(song: Song) = SongPlayer(song, viewModelScope, onBacking = ::playBacking, onStrike = ::strike)

    private suspend fun playRecording(
        song: Song,
        player: SongPlayer,
    ) {
        val file = PrivateSongs.recordingFile(song) ?: return
        withContext(Dispatchers.Default) { recordingOf(file) }.use { it.playAlongWith(player, settings) }
    }

    fun close() {
        pause()
        recording?.cancel()
        player.value = null
        mutableRecorder.value = null
    }

    fun createSong() {
        close()
        mutableRecorder.value = SongRecorder()
    }

    /** Strikes [bell] by hand, always loud enough to hear whatever the volume of the bells in songs. */
    fun tapBell(bell: Bell) {
        sounds?.strike(bell, volume = 1f)
        recorder.value?.strike(bell)
    }

    /** Stops recording and gets what was recorded ready to play. */
    fun stopRecording() {
        val recorder = recorder.value ?: return
        if (!recorder.state.value.isRecording) return
        recorder.stop()
        val take = recorder.state.value.take
        if (take.isNotEmpty()) player.value = playerOf(customSong("New song", take))
    }

    fun discardRecording() {
        pause()
        player.value = null
        recorder.value?.discard()
    }

    /** Saves what was recorded and goes back to the song list. */
    fun saveRecording(title: String) {
        val recorded = recorder.value?.state?.value ?: return
        close()
        customSongs.add(customSong(title, recorded.take))
    }

    fun isTitleTaken(title: String): Boolean = songs.value.any { it.title.equals(title, ignoreCase = true) }

    /** Gives a custom [song] a new title and opens it again under that. */
    fun rename(
        song: Song,
        title: String,
    ) {
        val renamed = song.copy(title = title)
        customSongs.replace(song, renamed)
        savedSongs.rename(song.title, title)
        open(renamed)
    }

    /** Deletes a custom [song] for good and goes back to the song list. */
    fun delete(song: Song) {
        close()
        customSongs.delete(song)
        savedSongs.forget(song)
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

    fun toggleBell(bell: Bell) =
        mutableHiddenBells.update { hidden -> if (bell in hidden) hidden - bell else hidden + bell }

    /** Keeps [speed] for the songs opened after this one too. */
    fun setSpeed(speed: Speed) {
        savedSettings.update { it.copy(speed = speed) }
        player.value?.setSpeed(speed)
    }

    fun setNoteShare(noteShare: NoteShare) = savedSettings.update { it.copy(noteShare = noteShare) }

    fun setBellVolume(volume: Float) = savedSettings.update { it.copy(bellVolume = volume) }

    fun setBackingVolume(volume: Float) = savedSettings.update { it.copy(backingVolume = volume) }

    private fun strike(bell: Bell) {
        val volume = settings.value.bellVolume
        if (volume > 0) sounds?.strike(bell, volume)
    }

    private fun playBacking(hit: BackingHit) {
        val volume = hit.volume * settings.value.backingGain
        if (volume > 0) sounds?.play(hit.sound, volume)
    }

    override fun onCleared() {
        sounds?.close()
    }
}
