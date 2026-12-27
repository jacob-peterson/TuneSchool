package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Note
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class StageLayoutTest {
    private val layout = StageLayout(Size(800f, 1600f), Bell.entries)
    private val soon = Note(Bell.E, start = 1.seconds, length = 1.seconds)
    private val later = Note(Bell.E, start = 3.seconds, length = 1.seconds)
    private val notes = listOf(soon, later)

    @Test
    fun findsTheFallingNoteUnderATouch() {
        val lane = layout.laneCenter(Bell.E)

        assertEquals(soon, layout.fallingNoteAt(Offset(lane, layout.fallingY(0.75f)), notes, 0.seconds))
        assertEquals(later, layout.fallingNoteAt(Offset(lane, layout.fallingY(0.25f)), notes, 0.seconds))
    }

    @Test
    fun ignoresTouchesBetweenNotesAndInOtherLanes() {
        val height = layout.fallingY(0.75f)

        assertNull(layout.fallingNoteAt(Offset(layout.laneCenter(Bell.E), layout.fallingY(0.5f)), notes, 0.seconds))
        assertNull(layout.fallingNoteAt(Offset(layout.laneCenter(Bell.F), height), notes, 0.seconds))
        assertNull(layout.fallingNoteAt(Offset(layout.laneCenter(Bell.E), height), notes, 1.seconds))
    }
}
