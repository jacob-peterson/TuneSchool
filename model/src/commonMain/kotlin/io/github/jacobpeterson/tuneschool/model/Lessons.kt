package io.github.jacobpeterson.tuneschool.model

import io.github.jacobpeterson.tuneschool.model.songs.earlyLessons
import io.github.jacobpeterson.tuneschool.model.songs.firstLessons
import io.github.jacobpeterson.tuneschool.model.songs.lastLessons
import io.github.jacobpeterson.tuneschool.model.songs.middleLessons

/** Lessons that share an [idea]. The last of them is a song that uses it. */
data class LessonGroup(
    val name: String,
    val idea: String,
    val lessons: List<Song>,
) {
    val song: Song get() = lessons.last()
}

/** The course, in the order to learn it. Each lesson adds one bell or one idea to those before it. */
object Lessons {
    val groups: List<LessonGroup> = firstLessons + earlyLessons + middleLessons + lastLessons
    val all: List<Song> = groups.flatMap { it.lessons }
}

/** A short tune written for a lesson. */
internal fun exercise(
    title: String,
    goal: String,
    beatsPerMinute: Int,
    melody: String,
    chords: String,
    meter: Meter = Meter.FourFour,
    pickup: Double = 0.0,
): Song = parseSong(title, beatsPerMinute, melody, meter, pickup, chords).copy(goal = goal)

/** One of the other [Songs], as the last lesson of a group. */
internal fun songToPass(
    title: String,
    goal: String,
): Song = Songs.all.first { it.title == title }.copy(goal = goal)
