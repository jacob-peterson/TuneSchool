package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import kotlin.test.Test
import kotlin.test.assertEquals

class CollapsingTitleTest {
    private fun titleOver(list: LazyListState) = CollapsingTitle(list, height = 100f)

    private fun CollapsingTitle.scrollDown(pixels: Float) =
        onPostScroll(Offset(0f, -pixels), Offset.Zero, NestedScrollSource.UserInput)

    @Test
    fun hidesOnTheWayDownAndComesBackOnTheWayUpFarFromTheTop() {
        val title = titleOver(LazyListState(firstVisibleItemIndex = 20))

        title.scrollDown(500f)
        assertEquals(100, title.collapsedBy)

        title.scrollDown(-30f)
        assertEquals(70, title.collapsedBy)

        title.scrollDown(-500f)
        assertEquals(0, title.collapsedBy)
    }

    @Test
    fun neverLeavesAGapAboveTheFirstItem() {
        val title = titleOver(LazyListState(firstVisibleItemIndex = 0, firstVisibleItemScrollOffset = 40))

        title.scrollDown(500f)

        assertEquals(40, title.collapsedBy)
    }
}
