package io.github.jacobpeterson.tuneschool.ui

import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.Speed
import kotlin.test.Test
import kotlin.test.assertEquals

class PlayModeTest {
    private val easy = LessonSettings(Speed(50), NoteShare.Quarter, bellVolume = 0.3f, backingVolume = 0.2f)

    @Test
    fun practiceKeepsEverySetting() = assertEquals(easy, easy.during(PlayMode.Practice))

    @Test
    fun performingTakesTheWholeSongAtFullSpeedWithTheBellsSilent() =
        assertEquals(
            LessonSettings(Speed.Full, NoteShare.All, bellVolume = 0f, backingVolume = 0.2f),
            easy.during(PlayMode.Perform),
        )
}
