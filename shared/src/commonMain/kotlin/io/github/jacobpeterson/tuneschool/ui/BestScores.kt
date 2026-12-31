package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.player.Score
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val BEST_SCORES = "bestScores"

internal data class BestScore(
    val points: Int,
    val stars: Int,
)

/** Remembers the best score for each song by its title, even after the app is closed. */
internal class BestScores(
    private val storage: Settings,
) {
    private val mutableByTitle = MutableStateFlow(read())
    val byTitle: StateFlow<Map<String, BestScore>> = mutableByTitle.asStateFlow()

    /** Keeps [score] if it beats the best so far, and says whether it did. */
    fun add(
        song: Song,
        score: Score,
    ): Boolean {
        val isBest = score.points > (byTitle.value[song.title]?.points ?: 0)
        if (isBest) save(byTitle.value + (song.title to BestScore(score.points, score.stars)))
        return isBest
    }

    fun rename(
        title: String,
        newTitle: String,
    ) = save(byTitle.value.mapKeys { if (it.key == title) newTitle else it.key })

    fun forget(song: Song) = save(byTitle.value - song.title)

    private fun save(changed: Map<String, BestScore>) {
        storage[BEST_SCORES] =
            changed.entries.joinToString("\n") { (title, best) -> "${best.points} ${best.stars} $title" }
        mutableByTitle.value = changed
    }

    private fun read(): Map<String, BestScore> =
        storage.getString(BEST_SCORES, "").lines().filter { it.isNotEmpty() }.associate { line ->
            val (points, stars, title) = line.split(' ', limit = 3)
            title to BestScore(points.toInt(), stars.toInt())
        }
}
