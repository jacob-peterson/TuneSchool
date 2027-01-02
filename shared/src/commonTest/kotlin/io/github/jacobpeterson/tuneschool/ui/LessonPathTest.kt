package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.model.Songs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LessonPathTest {
    private val lessons = Songs.lessons.take(3)
    private val first = lessons[0]
    private val second = lessons[1]
    private val third = lessons[2]

    private fun path(vararg stars: Pair<Level, Int>) =
        LessonPath(
            lessons,
            lessons.zip(stars).associate { (lesson, earned) ->
                lesson.title to mapOf(earned.first to BestScore(points = 100, stars = earned.second))
            },
        )

    @Test
    fun onlyTheFirstLessonIsOpenAtFirst() {
        val path = path()

        assertEquals(listOf(first), lessons.filter(path::isOpen))
        assertEquals(first, path.current)
    }

    @Test
    fun oneStarIsNotEnoughToMoveOn() {
        val path = path(Level.Hard to 1)

        assertFalse(path.isOpen(second))
        assertEquals("Earn 2 stars to move on", path.outlookAfter(first))
    }

    @Test
    fun twoStarsAtAnyLevelOpenOnlyTheNextLesson() {
        for (level in Level.entries) {
            val path = path(level to 2)

            assertTrue(path.isOpen(second))
            assertFalse(path.isOpen(third))
            assertEquals(second, path.current)
            assertEquals("The next lesson is open!", path.outlookAfter(first))
        }
    }

    @Test
    fun theLastLessonHasNoneAfterIt() {
        val path = path(Level.Easy to 3, Level.Easy to 2, Level.Easy to 2)

        assertEquals(third, path.current)
        assertEquals("You finished every lesson!", path.outlookAfter(third))
    }
}
