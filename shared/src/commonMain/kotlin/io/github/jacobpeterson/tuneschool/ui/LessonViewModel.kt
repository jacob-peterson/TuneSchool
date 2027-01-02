package io.github.jacobpeterson.tuneschool.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.russhwolf.settings.Settings
import io.github.jacobpeterson.tuneschool.audio.HeardBell
import io.github.jacobpeterson.tuneschool.audio.SongSounds
import io.github.jacobpeterson.tuneschool.audio.recordingOf
import io.github.jacobpeterson.tuneschool.model.BackingHit
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Lessons
import io.github.jacobpeterson.tuneschool.model.Note
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.Songs
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.model.customBackingSounds
import io.github.jacobpeterson.tuneschool.model.customSong
import io.github.jacobpeterson.tuneschool.model.easiestFirst
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.SongPlayer
import io.github.jacobpeterson.tuneschool.player.SongRecorder
import io.github.jacobpeterson.tuneschool.player.Speed
import io.github.jacobpeterson.tuneschool.shared.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal const val NEW_SONG = "New song"

/** Enough for a late strike on the last note to be heard and counted. */
private val timeToFinish = 1.seconds

private val longestWaitForMic = 1.seconds

private val SongRecorder.startOfTake: Duration
    get() =
        state.value.take
            .first()
            .at

internal class LessonViewModel : ViewModel() {
    private val storage = Settings()
    val profiles = Profiles(storage)
    val tableBells = TableBells(storage)
    val deviceSettings = DeviceSettings(storage)
    val scoredPlay = ScoredPlay({ profiles.data.value.scores }, { profiles.data.value.passedLessons })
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
    private val mutableMicTest = MutableStateFlow<MicTest?>(null)

    /** The open microphone test, or null while it is closed. */
    val micTest: StateFlow<MicTest?> = mutableMicTest.asStateFlow()
    private val mutablePopularTitles = MutableStateFlow(emptyList<String>())
    val popularTitles: StateFlow<List<String>> = mutablePopularTitles.asStateFlow()
    private val mutableMode = MutableStateFlow<PlayMode>(PlayMode.Practice)

    /** How the open song is played. */
    val mode: StateFlow<PlayMode> = mutableMode.asStateFlow()

    /** The settings in use, which are not all up to the player while performing. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val settings: StateFlow<LessonSettings> =
        combine(profiles.data.flatMapLatest { it.settings.current }, mode, LessonSettings::during)
            .stateIn(viewModelScope, SharingStarted.Eagerly, profiles.data.value.settings.current.value)

    private val mutableIsProfileChosen = MutableStateFlow(profiles.all.value.size == 1)

    /** Whether it is clear who is playing. With more than one profile, the app asks each time it starts. */
    val isProfileChosen: StateFlow<Boolean> = mutableIsProfileChosen.asStateFlow()

    private var playsAfterScrubbing = false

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
        val bundled = Lessons.all + Songs.all
        val backing = bundled.flatMap { song -> song.backing.map { it.sound } }.toSet() + customBackingSounds
        viewModelScope.launch {
            val celebration = Res.readBytes("files/celebration.wav")
            sounds = withContext(Dispatchers.Default) { SongSounds(backing, celebration) }
        }
        viewModelScope.launch { builtInSongs.value = (Songs.all + PrivateSongs.load()).easiestFirst() }
        viewModelScope.launch {
            scoredPlay.result.collectLatest { if (it is LessonResult && it.isPassed) celebrate() }
        }
        viewModelScope.launch { mutablePopularTitles.value = PrivateSongs.popularTitles() }
    }

    fun choose(profile: Profile) {
        profiles.choose(profile)
        mutableIsProfileChosen.value = true
    }

    fun open(
        song: Song,
        mode: PlayMode,
    ) {
        close()
        mutableMode.value = mode
        if (!song.isLesson) {
            profiles.data.value.songs
                .addRecent(song)
        }
        mutableHiddenBells.value = emptySet()
        val opened = playerOf(song, runOut = if (mode is PlayMode.Perform) timeToFinish else Duration.ZERO)
        opened.setSpeed(
            profiles.data.value.settings.current.value
                .during(mode)
                .speed,
        )
        player.value = opened
        startScoring()
        recording =
            viewModelScope.launch {
                launch { opened.state.collect { if (it.isOver) scoredPlay.finish() } }
                playRecording(song, opened)
            }
    }

    /** Opens a [lesson], which is always performed at full speed. */
    fun openLesson(lesson: Song) = open(lesson, PlayMode.Perform(Level.Hard))

    private suspend fun celebrate() {
        withTimeoutOrNull(longestWaitForMic) { tableBells.isListening.first { !it } }
        sounds?.celebrate()
    }

    private fun startScoring() {
        val opened = player.value?.state?.value ?: return
        (mode.value as? PlayMode.Perform)?.let { scoredPlay.start(opened, it.level) }
    }

    /** Counts a real bell that was struck a while [ago] towards the score. */
    fun hear(
        heard: HeardBell,
        ago: Duration,
    ) {
        state.value?.let { scoredPlay.hear(heard, ago, it) }
    }

    private fun playerOf(
        song: Song,
        runOut: Duration = Duration.ZERO,
    ) = SongPlayer(song, viewModelScope, runOut = runOut, onBacking = ::playBacking, onStrike = ::strike)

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
        scoredPlay.stop()
        mutableRecorder.value = null
        mutableMicTest.value = null
    }

    fun createSong() {
        close()
        mutableMode.value = PlayMode.Practice
        mutableRecorder.value = SongRecorder()
    }

    /** Opens the microphone test, with the band behind a song ready to play but not its bells. */
    fun testMic() {
        close()
        mutableMode.value = PlayMode.Practice
        player.value = SongPlayer(Songs.twinkleTwinkle, viewModelScope, onBacking = ::playBacking, onStrike = {})
        mutableMicTest.value = MicTest()
    }

    /** Strikes [bell] by hand, always loud enough to hear whatever the volume of the bells in songs. */
    fun tapBell(bell: Bell) {
        sounds?.strike(bell, volume = 1f)
        recorder.value?.tap(bell)
    }

    /** Puts a real bell that was struck a while [ago] in the new song. */
    fun hearNewBell(
        heard: HeardBell,
        ago: Duration,
    ) {
        if (heard.isSure) viewModelScope.launch { recorder.value?.hear(heard.bell, ago) }
    }

    /** Stops recording and gets what was recorded ready to play. */
    fun stopRecording() {
        val recorder = recorder.value ?: return
        if (!recorder.state.value.isRecording) return
        recorder.stop()
        val take = recorder.state.value.take
        if (take.isNotEmpty()) player.value = playerOf(customSong(NEW_SONG, take))
    }

    /** Strikes [bell] by hand and, while the recording plays, adds it there. */
    fun addNote(bell: Bell) {
        sounds?.strike(bell, volume = 1f)
        val playing = state.value?.takeIf { it.isPlaying } ?: return
        val position = playing.position()
        editRecording { start -> add(Strike(bell, start + position)) }
    }

    fun removeNote(note: Note) = editRecording { start -> remove(Strike(note.bell, start + note.start)) }

    /** Makes an [edit], given the time the recording starts at, and carries on playing the result. */
    private fun editRecording(edit: SongRecorder.(start: Duration) -> Unit) {
        val recorder = recorder.value?.takeIf { it.state.value.hasFinishedTake } ?: return
        val start = recorder.startOfTake
        recorder.edit(start)
        if (recorder.state.value.hasFinishedTake) {
            val changed = customSong(NEW_SONG, recorder.state.value.take)
            player.value?.change(changed, startsLater = recorder.startOfTake - start)
        } else {
            discardRecording()
        }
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

    fun isTitleTaken(title: String): Boolean =
        (Lessons.all + songs.value).any { it.title.equals(title, ignoreCase = true) }

    /** Gives a custom [song] a new title and opens it again under that. */
    fun rename(
        song: Song,
        title: String,
    ) {
        val renamed = song.copy(title = title)
        customSongs.replace(song, renamed)
        profiles.renameSong(song.title, title)
        open(renamed, mode.value)
    }

    /** Deletes a custom [song] for good and goes back to the song list. */
    fun delete(song: Song) {
        close()
        customSongs.delete(song)
        profiles.forgetSong(song)
    }

    fun togglePlaying() {
        val player = player.value ?: return
        if (player.state.value.isOver) restart()
        if (player.state.value.isPlaying) pause() else player.play()
    }

    fun jumpBy(time: Duration) {
        player.value?.let { it.jumpTo(it.state.value.position() + time) }
    }

    /** Holds the song still at [position] until [stopScrubbing]. */
    fun scrubTo(position: Duration) {
        val player = player.value ?: return
        if (player.state.value.isPlaying) {
            player.pause()
            playsAfterScrubbing = true
        }
        player.jumpTo(position)
    }

    /** Carries on from there if the song was playing before. */
    fun stopScrubbing() {
        val player = player.value ?: return
        if (playsAfterScrubbing && !player.state.value.isOver) player.play()
        playsAfterScrubbing = false
    }

    /** Stops the song where it is. A performance cannot carry on from there, so it goes back to the start. */
    fun pause() {
        playsAfterScrubbing = false
        val player = player.value?.takeIf { it.state.value.isPlaying } ?: return
        if (mode.value is PlayMode.Perform) restart() else player.pause()
    }

    fun restart() {
        player.value?.restart()
        startScoring()
    }

    fun toggleBell(bell: Bell) =
        mutableHiddenBells.update { hidden -> if (bell in hidden) hidden - bell else hidden + bell }

    /** Keeps [speed] for the songs opened after this one too. */
    fun setSpeed(speed: Speed) {
        profiles.data.value.settings
            .update { it.copy(speed = speed) }
        player.value?.setSpeed(speed)
    }

    fun setNoteShare(noteShare: NoteShare) =
        profiles.data.value.settings
            .update { it.copy(noteShare = noteShare) }

    fun setBellVolume(volume: Float) =
        profiles.data.value.settings
            .update { it.copy(bellVolume = volume) }

    fun setBackingVolume(volume: Float) =
        profiles.data.value.settings
            .update { it.copy(backingVolume = volume) }

    /** A new recording has no volume to turn up, so its bells are as loud as they were when tapped. */
    private fun strike(bell: Bell) {
        val volume = if (recorder.value == null) settings.value.bellVolume else 1f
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
