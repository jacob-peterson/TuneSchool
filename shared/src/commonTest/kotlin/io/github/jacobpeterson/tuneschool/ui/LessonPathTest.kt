package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.MapSettings
import io.github.jacobpeterson.tuneschool.model.Lessons
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LessonPathTest {
    private val lessons = Lessons.all

    private fun pathAfter(count: Int) = LessonPath(lessons.take(count).map { it.title }.toSet())

    @Test
    fun onlyTheFirstLessonIsOpenAtFirst() {
        val path = pathAfter(0)

        assertEquals(lessons.take(1), lessons.filter(path::isOpen))
        assertEquals(lessons.first(), path.current)
        assertEquals(0, path.currentItem)
    }

    @Test
    fun passingALessonOpensOnlyTheNextOne() {
        val path = pathAfter(7)

        assertEquals(lessons.take(8), lessons.filter(path::isOpen))
        assertEquals(lessons[7], path.current)
        assertEquals(lessons[8], path.after(path.current))
    }

    @Test
    fun everyLessonCanBeOpenedAtOnceWithoutPassingAny() {
        val path = LessonPath(emptySet(), opensAll = true)

        assertEquals(lessons, lessons.filter(path::isOpen))
        assertEquals(lessons.first(), path.current)
        assertEquals(0, path.passedCount)
    }

    @Test
    fun aGroupOpensOnceTheSongBeforeItIsPassed() {
        val (first, second) = Lessons.groups

        assertEquals(first.song, pathAfter(4).current)
        assertEquals(second.lessons.first(), pathAfter(5).current)
        assertEquals(6, pathAfter(5).currentItem)
    }

    @Test
    fun theLastLessonHasNoneAfterIt() {
        val path = pathAfter(lessons.size)

        assertEquals(lessons.last(), path.current)
        assertNull(path.after(path.current))
    }

    @Test
    fun passedLessonsAreKeptForEachProfile() {
        val storage = MapSettings()
        val profiles = Profiles(storage)
        profiles.data.value.passedLessons
            .add(lessons.first())
        profiles.add("Kid", Animal.Fox)

        assertEquals(
            setOf(lessons.first().title),
            Profiles(storage)
                .data.value.passedLessons.titles.value,
        )
        profiles.choose(profiles.all.value.last())
        assertEquals(
            emptySet(),
            profiles.data.value.passedLessons.titles.value,
        )
    }
}
