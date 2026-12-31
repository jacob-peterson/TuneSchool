package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.Speed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlayModeTest {
    private val easy = LessonSettings(Speed(50), NoteShare.Quarter, bellVolume = 0.3f, backingVolume = 0.2f)

    @Test
    fun practiceKeepsEverySetting() = assertEquals(easy, easy.during(PlayMode.Practice))

    @Test
    fun theLevelDecidesTheSpeedOfTheWholeSong() =
        Level.entries.zip(listOf(60, 80, 100)).forEach { (level, percent) ->
            assertEquals(
                LessonSettings(
                    Speed(percent),
                    NoteShare.All,
                    bellVolume = 0f,
                    backingVolume = 0.2f,
                    loudestBacking = 1f,
                ),
                easy.during(PlayMode.Perform(level)),
            )
        }

    @Test
    fun theSpeedSliderCanShowEveryLevel() = assertTrue(Speed.choices.containsAll(Level.entries.map { it.speed }))
}
