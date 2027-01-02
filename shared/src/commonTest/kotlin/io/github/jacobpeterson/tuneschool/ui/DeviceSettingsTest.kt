package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.MapSettings
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.ui.theme.BellColors
import io.github.jacobpeterson.tuneschool.ui.theme.BellPaint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DeviceSettingsTest {
    @Test
    fun remembersAfterARestart() {
        val storage = MapSettings()
        val colors = BellColors().with(Bell.G, BellPaint.Blue).with(Bell.HighC, BellPaint.White)
        DeviceSettings(storage).apply {
            setBellColors(colors)
            setOpensAllLessons(true)
        }

        val restarted = DeviceSettings(storage)

        assertEquals(colors, restarted.bellColors.value)
        assertTrue(restarted.opensAllLessons.value)
    }

    @Test
    fun startsWithTheUsualColorsAndLockedLessons() {
        val settings = DeviceSettings(MapSettings())

        assertEquals(BellColors(), settings.bellColors.value)
        assertFalse(settings.opensAllLessons.value)
    }

    @Test
    fun aColorNoLongerOfferedGoesBackToTheUsualOne() {
        val settings = DeviceSettings(MapSettings("bellColors" to "Blue Plaid Blue"))

        val expected = BellColors().with(Bell.LowC, BellPaint.Blue).with(Bell.E, BellPaint.Blue)
        assertEquals(expected, settings.bellColors.value)
    }
}
