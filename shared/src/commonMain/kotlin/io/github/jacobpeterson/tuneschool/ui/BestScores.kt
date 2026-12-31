package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.player.Score
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class BestScore(
    val points: Int,
    val stars: Int,
)

/** Stars earned at a [level], which gives them their color. */
internal data class EarnedStars(
    val count: Int,
    val level: Level,
)

/** The best score for one song at each level it was performed at. */
internal typealias SongBests = Map<Level, BestScore>

/** The most stars earned at any level, and the hardest of those levels. */
internal val SongBests.topStars: EarnedStars?
    get() =
        map { (level, best) -> EarnedStars(best.stars, level) }
            .maxWithOrNull(compareBy(EarnedStars::count, EarnedStars::level))

/** Remembers the best scores for each song by its title, even after the app is closed. */
internal class BestScores(
    private val storage: Settings,
    private val prefix: String = "",
) {
    private val mutableByTitle = MutableStateFlow(read())
    val byTitle: StateFlow<Map<String, SongBests>> = mutableByTitle.asStateFlow()

    /** Keeps [score] if it beats the best so far at its [level], and says whether it did. */
    fun add(
        song: Song,
        level: Level,
        score: Score,
    ): Boolean {
        val bests = byTitle.value[song.title].orEmpty()
        val isBest = score.points > (bests[level]?.points ?: 0)
        if (isBest) {
            save(byTitle.value + (song.title to bests + (level to BestScore(score.points, score.stars))))
        }
        return isBest
    }

    fun rename(
        title: String,
        newTitle: String,
    ) = save(byTitle.value.mapKeys { if (it.key == title) newTitle else it.key })

    fun forget(song: Song) = save(byTitle.value - song.title)

    fun erase() = Level.entries.forEach { storage.remove(prefix + it.storageKey) }

    private fun save(changed: Map<String, SongBests>) {
        Level.entries.forEach { level ->
            storage[prefix + level.storageKey] =
                changed.entries
                    .mapNotNull { (title, bests) -> bests[level]?.let { "${it.points} ${it.stars} $title" } }
                    .joinToString("\n")
        }
        mutableByTitle.value = changed
    }

    private fun read(): Map<String, SongBests> =
        Level.entries
            .flatMap { level ->
                storage.getString(prefix + level.storageKey, "").lines().filter { it.isNotEmpty() }.map { line ->
                    val (points, stars, title) = line.split(' ', limit = 3)
                    Triple(title, level, BestScore(points.toInt(), stars.toInt()))
                }
            }.groupBy({ (title) -> title }, { (_, level, best) -> level to best })
            .mapValues { (_, bests) -> bests.toMap() }
}

/** Songs were only performed at full speed before there were levels, so those scores are the hard ones. */
private val Level.storageKey: String
    get() =
        when (this) {
            Level.Easy -> "bestScoresEasy"
            Level.Medium -> "bestScoresMedium"
            Level.Hard -> "bestScores"
        }
