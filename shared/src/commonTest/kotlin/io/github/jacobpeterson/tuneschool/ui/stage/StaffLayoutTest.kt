package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.ui.geometry.Size
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.parseSong
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class StaffLayoutTest {
    private val phone = Size(340f, 600f)

    private fun layoutOf(melody: String) = StaffLayout(phone, parseSong("Test", beatsPerMinute = 60, melody).notes)

    @Test
    fun bellsSitOnTheLinesAndSpacesOfTheTrebleClef() {
        val layout = layoutOf("C D")
        val (_, _, middle, second, bottom) = layout.lines

        assertEquals(listOf(bottom, second, middle), listOf(Bell.E, Bell.G, Bell.B).map(layout::noteY))
        assertEquals((bottom + second) / 2, layout.noteY(Bell.F))
        assertEquals(bottom + layout.gap, layout.noteY(Bell.LowC))
        assertEquals(middle - layout.gap / 2, layout.noteY(Bell.HighC))
    }

    @Test
    fun notesMoveLeftUntilTheyAreDue() {
        val layout = layoutOf("C D")

        assertTrue(layout.xAt(3.seconds, position = 1.seconds) > layout.xAt(3.seconds, position = 2.seconds))
        assertEquals(layout.nowX, layout.xAt(3.seconds, position = 3.seconds))
    }

    @Test
    fun notesAreGoneBeforeTheyTouchTheClef() {
        val layout = layoutOf("C D")
        val clefEnd = layout.clefX + layout.gap * 1.25f
        val touching = clefEnd + layout.gap

        assertEquals(1f, layout.visibilityAt(layout.nowX))
        assertEquals(0f, layout.visibilityAt(touching))
    }

    @Test
    fun quickNotesDoNotOverlap() {
        val layout = layoutOf("C0.25 D0.25 E")

        assertTrue(layout.xAt(250.milliseconds, 0.seconds) - layout.nowX > layout.gap * NOTE_WIDTH)
    }
}
