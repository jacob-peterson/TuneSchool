package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.MapSettings
import io.github.jacobpeterson.tuneschool.audio.HeardBell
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
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

class ScoredPlayTest {
    private val clock = TestTimeSource()
    private val scope = CoroutineScope(Dispatchers.Unconfined)
    private val best = BestScores(MapSettings())
    private val play = ScoredPlay { best }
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

        val result = play.result.value!!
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
}
