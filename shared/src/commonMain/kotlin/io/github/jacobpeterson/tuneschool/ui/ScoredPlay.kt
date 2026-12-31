package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.audio.HeardBell
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.player.Performance
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.Score
import io.github.jacobpeterson.tuneschool.player.notesToShow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration

/** The final [score] of a song. */
internal data class SongResult(
    val score: Score,
    val isNewBest: Boolean,
)

/** Follows one go at a song on real bells, from the first note to the [result]. */
internal class ScoredPlay(
    private val bestScores: BestScores,
) {
    private val mutablePerformance = MutableStateFlow<Performance?>(null)

    /** How the song is going, or null while nothing is being scored. */
    val performance: StateFlow<Performance?> = mutablePerformance.asStateFlow()
    private val mutableResult = MutableStateFlow<SongResult?>(null)

    /** How the song went, once it is over. */
    val result: StateFlow<SongResult?> = mutableResult.asStateFlow()

    fun start(
        playing: PlayerState,
        settings: LessonSettings,
        hiddenBells: Set<Bell>,
    ) {
        val notes = playing.song.notesToShow(settings.noteShare, hiddenBells)
        mutablePerformance.value = Performance(playing.song, notes, playing.speed)
        mutableResult.value = null
    }

    fun stop() {
        mutablePerformance.value = null
        mutableResult.value = null
    }

    /** Counts a bell [heard] a while [ago] in real time. */
    fun hear(
        heard: HeardBell,
        ago: Duration,
        playing: PlayerState,
    ) {
        if (!playing.isPlaying) return
        val strike = Strike(heard.bell, playing.position() - ago * playing.speed.factor)
        mutablePerformance.update { it?.strike(strike, heard.isSure) }
    }

    fun finish() {
        val finished = performance.value ?: return
        val score = finished.finalScore()
        mutableResult.value = SongResult(score, isNewBest = bestScores.add(finished.song, score))
    }
}
