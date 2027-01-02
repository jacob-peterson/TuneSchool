package io.github.jacobpeterson.tuneschool.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LessonsTest {
    @Test
    fun thereAreAHundredLessonsInTwentyGroups() {
        assertEquals(List(20) { 5 }, Lessons.groups.map { it.lessons.size })
        assertEquals(100, Lessons.all.distinctBy { it.title }.size)
        assertTrue(Lessons.all.all { it.isLesson })
    }

    @Test
    fun lessonsAddOneBellAtATimeUntilAllAreKnown() {
        val known = Lessons.all.runningFold(emptySet<Bell>()) { bells, lesson -> bells + lesson.bells }

        assertTrue(known.zipWithNext().all { (before, after) -> after.size - before.size <= 1 })
        assertEquals(Bell.entries.toSet(), known.last())
    }

    @Test
    fun theSongOfAGroupNeedsNoNewBells() {
        var known = emptySet<Bell>()
        for (group in Lessons.groups) {
            known = known + group.lessons.dropLast(1).flatMap { it.bells }
            assertTrue(known.containsAll(group.song.bells), group.name)
        }
    }

    @Test
    fun songsInLessonsArePlayedJustLikeTheOthers() {
        val lesson = Lessons.all.first { it.title == "Ode to Joy" }

        assertEquals(Songs.odeToJoy.notes, lesson.notes)
        assertTrue(Songs.all.none { it.isLesson })
    }
}
