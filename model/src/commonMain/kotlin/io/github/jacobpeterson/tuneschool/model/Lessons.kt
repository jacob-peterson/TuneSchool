package io.github.jacobpeterson.tuneschool.model

import io.github.jacobpeterson.tuneschool.model.songs.danceLessons
import io.github.jacobpeterson.tuneschool.model.songs.earlyLessons
import io.github.jacobpeterson.tuneschool.model.songs.firstLessons
import io.github.jacobpeterson.tuneschool.model.songs.lastLessons
import io.github.jacobpeterson.tuneschool.model.songs.middleLessons
import io.github.jacobpeterson.tuneschool.model.songs.patternLessons
import io.github.jacobpeterson.tuneschool.model.songs.readingLessons
import io.github.jacobpeterson.tuneschool.model.songs.staffLessons

/** Lessons that share an [idea]. The last of them is a song that uses it. */
data class LessonGroup(
    val name: String,
    val idea: String,
    val lessons: List<Song>,
) {
    val song: Song get() = lessons.last()
}

/** Groups that end in a concert. */
data class LessonBook(
    val name: String,
    val groups: List<LessonGroup>,
)

/** The course, in the order to learn it. Each lesson adds one bell or one idea to those before it. */
object Lessons {
    val books: List<LessonBook> =
        listOf(
            LessonBook("Book 1", firstLessons + earlyLessons + middleLessons + lastLessons),
            LessonBook("Book 2", patternLessons + danceLessons),
            LessonBook("Book 3: Reading Music", staffLessons + readingLessons),
        )
    val groups: List<LessonGroup> = books.flatMap { it.groups }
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
    view: NoteView = NoteView.FallingBells,
): Song = parseSong(title, beatsPerMinute, melody, meter, pickup, chords).copy(goal = goal, view = view)

/** One of the other [Songs], as the last lesson of a group. */
internal fun songToPass(
    title: String,
    goal: String,
    view: NoteView = NoteView.FallingBells,
): Song = Songs.all.first { it.title == title }.copy(goal = goal, view = view)
