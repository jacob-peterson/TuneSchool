package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.ui.theme.BellColors
import io.github.jacobpeterson.tuneschool.ui.theme.BellPaint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val BELL_COLORS = "bellColors"
private const val OPENS_ALL_LESSONS = "opensAllLessons"

/** Choices that every profile shares, as they share one set of bells. They are kept after the app is closed. */
internal class DeviceSettings(
    private val storage: Settings,
) {
    private val mutableBellColors = MutableStateFlow(readColors())
    val bellColors: StateFlow<BellColors> = mutableBellColors.asStateFlow()
    private val mutableOpensAllLessons = MutableStateFlow(storage.getBoolean(OPENS_ALL_LESSONS, false))

    /** Whether lessons can be played before passing those that come first. */
    val opensAllLessons: StateFlow<Boolean> = mutableOpensAllLessons.asStateFlow()

    fun setBellColors(colors: BellColors) {
        storage[BELL_COLORS] = Bell.entries.joinToString(" ") { colors.paints.getValue(it).name }
        mutableBellColors.value = colors
    }

    fun setOpensAllLessons(opensAll: Boolean) {
        storage[OPENS_ALL_LESSONS] = opensAll
        mutableOpensAllLessons.value = opensAll
    }

    /** Uses the usual color for any bell whose own is missing or no longer offered. */
    private fun readColors(): BellColors {
        val names = storage.getString(BELL_COLORS, "").split(' ')
        return Bell.entries.zip(names).fold(BellColors()) { colors, (bell, name) ->
            BellPaint.entries.find { it.name == name }?.let { colors.with(bell, it) } ?: colors
        }
    }
}
