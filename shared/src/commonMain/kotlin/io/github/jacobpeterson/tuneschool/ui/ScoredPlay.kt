package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.audio.HeardBell
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.player.Performance
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.Score
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration

internal sealed interface PlayResult {
    val score: Score
}

/** The final [score] of a song performed at a [level]. */
internal data class SongResult(
    override val score: Score,
    val level: Level,
    val isNewBest: Boolean,
) : PlayResult

/** How a [lesson] went, which has no levels and is either passed or not. */
internal data class LessonResult(
    override val score: Score,
    val lesson: Song,
) : PlayResult {
    val isPassed: Boolean get() = score.passesLesson
}

/** Follows one go at a song on real bells, from the first note to the [result]. */
internal class ScoredPlay(
    private val bestScores: () -> BestScores,
    private val passedLessons: () -> PassedLessons,
) {
    private var level = Level.Hard
    private val mutablePerformance = MutableStateFlow<Performance?>(null)

    /** How the song is going, or null while nothing is being scored. */
    val performance: StateFlow<Performance?> = mutablePerformance.asStateFlow()
    private val mutableResult = MutableStateFlow<PlayResult?>(null)

    /** How the song went, once it is over. */
    val result: StateFlow<PlayResult?> = mutableResult.asStateFlow()

    fun start(
        playing: PlayerState,
        level: Level,
    ) {
        this.level = level
        mutablePerformance.value = Performance(playing.song, playing.song.notes, playing.speed)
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
        mutableResult.value =
            if (finished.song.isLesson) {
                LessonResult(score, finished.song).also { if (it.isPassed) passedLessons().add(it.lesson) }
            } else {
                SongResult(score, level, isNewBest = bestScores().add(finished.song, level, score))
            }
    }
}
