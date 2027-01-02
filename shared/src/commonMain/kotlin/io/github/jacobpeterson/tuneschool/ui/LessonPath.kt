package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.model.LessonGroup
import io.github.jacobpeterson.tuneschool.model.Lessons
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.player.Score

internal const val PERCENT_TO_PASS = 75

internal val Score.passesLesson: Boolean get() = percentHit >= PERCENT_TO_PASS

/** How far a player who [passed] some lessons has come through the [groups]. Lessons open one after another. */
internal class LessonPath(
    private val passed: Set<String>,
    val groups: List<LessonGroup> = Lessons.groups,
) {
    val lessons: List<Song> = groups.flatMap { it.lessons }

    /** The first lesson still to pass, or the last one when there are none. */
    val current: Song = lessons.firstOrNull { !isPassed(it) } ?: lessons.last()
    val passedCount: Int = lessons.count(::isPassed)

    fun isPassed(lesson: Song): Boolean = lesson.title in passed

    /** The first lesson is always open. Every other one opens when the one before it is passed. */
    fun isOpen(lesson: Song): Boolean = lesson == lessons.first() || isPassed(lessons[lessons.indexOf(lesson) - 1])

    fun numberOf(lesson: Song): Int = lessons.indexOf(lesson) + 1

    fun after(lesson: Song): Song? = lessons.getOrNull(lessons.indexOf(lesson) + 1)
}
