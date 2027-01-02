package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.MapSettings
import io.github.jacobpeterson.tuneschool.audio.HeardBell
import io.github.jacobpeterson.tuneschool.model.Lessons
import io.github.jacobpeterson.tuneschool.model.Songs
import io.github.jacobpeterson.tuneschool.player.SongPlayer
import io.github.jacobpeterson.tuneschool.player.Speed
import io.github.jacobpeterson.tuneschool.player.Timing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

class ScoredPlayTest {
    private val clock = TestTimeSource()
    private val scope = CoroutineScope(Dispatchers.Unconfined)
    private val best = BestScores(MapSettings())
    private val passed = PassedLessons(MapSettings())
    private val play = ScoredPlay({ best }, { passed })
    private val song = Songs.odeToJoy
    private val player = SongPlayer(song, scope, clock) {}
    private val firstBell = HeardBell(song.notes.first().bell, at = Duration.ZERO, likeness = 1f)

    @AfterTest
    fun stop() = scope.cancel()

    @Test
    fun allowsForTheTimeItTakesToHearABellAtAnySpeed() {
        player.setSpeed(Speed(50))
        play.start(player.state.value, Level.Easy)
        player.play()
        val untilFirstNote = -player.state.value.position() / 0.5
        clock += untilFirstNote + 250.milliseconds

        play.hear(firstBell, ago = 250.milliseconds, player.state.value)
        play.finish()

        val result = play.result.value as SongResult
        assertEquals(Timing.Perfect, result.score.timings.first())
        assertTrue(result.isNewBest)
        assertEquals(
            1,
            best.byTitle.value[song.title]
                ?.get(Level.Easy)
                ?.stars,
        )
    }

    @Test
    fun ignoresBellsWhilePaused() {
        play.start(player.state.value, Level.Easy)
        play.hear(firstBell, ago = 0.milliseconds, player.state.value)

        assertTrue(
            play.performance.value!!
                .strikes
                .isEmpty(),
        )
    }

    private fun performLesson(missed: Int): LessonResult {
        val lesson = Lessons.all.first { it.notes.size == 20 }
        val player = SongPlayer(lesson, scope, clock) {}
        play.start(player.state.value, Level.Hard)
        player.play()
        clock += -player.state.value.position()
        lesson.notes.forEachIndexed { i, note ->
            clock += note.start - player.state.value.position()
            if (i >= missed) play.hear(HeardBell(note.bell, Duration.ZERO, 1f), ago = Duration.ZERO, player.state.value)
        }
        play.finish()
        return play.result.value as LessonResult
    }

    @Test
    fun hittingThreeQuartersOfTheNotesPassesALesson() {
        val result = performLesson(missed = 5)

        assertEquals(75, result.score.percentHit)
        assertTrue(result.isPassed)
        assertEquals(setOf(result.lesson.title), passed.titles.value)
        assertTrue(best.byTitle.value.isEmpty())
    }

    @Test
    fun hittingFewerNotesDoesNotPassALesson() {
        val result = performLesson(missed = 6)

        assertEquals(70, result.score.percentHit)
        assertFalse(result.isPassed)
        assertTrue(passed.titles.value.isEmpty())
    }
}
