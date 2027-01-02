package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.MapSettings
import io.github.jacobpeterson.tuneschool.model.NoteView
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.Speed
import kotlin.test.Test
import kotlin.test.assertEquals

class SavedSettingsTest {
    @Test
    fun startsWithTheDefaults() = assertEquals(LessonSettings(), SavedSettings(MapSettings()).current.value)

    @Test
    fun remembersAfterARestart() {
        val storage = MapSettings()
        val chosen =
            LessonSettings(
                Speed(70),
                NoteShare.Half,
                bellVolume = 0f,
                backingVolume = 0.3f,
                NoteView.ColoredStaff,
            )

        SavedSettings(storage).update { chosen }

        assertEquals(chosen, SavedSettings(storage).current.value)
    }

    @Test
    fun ignoresChoicesTheAppNoLongerOffers() {
        val storage = MapSettings("speed" to 75, "noteShare" to 10, "noteView" to "Tablature")

        assertEquals(LessonSettings(), SavedSettings(storage).current.value)
    }
}
