package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.Songs

internal const val STARS_TO_MOVE_ON = 2

/** How far a player with these [bests] has come through the [lessons], which open one after another. */
internal class LessonPath(
    private val lessons: List<Song>,
    private val bests: Map<String, SongBests>,
) {
    /** The first lesson that still needs stars, or the last one when none do. */
    val current: Song = lessons.firstOrNull { !isPassed(it) } ?: lessons.last()

    fun isPassed(lesson: Song): Boolean = (bests[lesson.title]?.topStars?.count ?: 0) >= STARS_TO_MOVE_ON

    /** The first lesson is always open. Every other one opens when the one before it is passed. */
    fun isOpen(lesson: Song): Boolean {
        val before = lessons.getOrNull(lessons.indexOf(lesson) - 1)
        return before == null || isPassed(before)
    }

    /** What the stars for this [lesson] lead to. */
    fun outlookAfter(lesson: Song): String =
        when {
            !isPassed(lesson) -> "Earn $STARS_TO_MOVE_ON stars to move on"
            lesson == lessons.last() -> "You finished every lesson!"
            else -> "The next lesson is open!"
        }
}

/** What the stars for [song] lead to, which is nothing unless it is a lesson. */
internal fun outlookAfter(
    song: Song,
    bests: Map<String, SongBests>,
): String? = if (song.isLesson) LessonPath(Songs.lessons, bests).outlookAfter(song) else null
