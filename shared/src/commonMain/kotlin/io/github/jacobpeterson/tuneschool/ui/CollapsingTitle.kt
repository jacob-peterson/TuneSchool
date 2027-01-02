package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.animation.core.animate
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.roundToInt

/** Hides a title of the given [height] in pixels as the [list] scrolls down, and brings it back on the way up. */
internal class CollapsingTitle(
    val list: LazyListState,
    private val height: Float,
) : NestedScrollConnection {
    private var hidden by mutableFloatStateOf(0f)
    private var settling: Job? = null

    /** How many pixels are hidden. More than the list has scrolled would leave a gap above it. */
    val collapsedBy: Int
        get() {
            val scrolled = if (list.firstVisibleItemIndex > 0) height else list.firstVisibleItemScrollOffset.toFloat()
            return min(hidden, scrolled).roundToInt()
        }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        if (consumed.y != 0f) {
            settling?.cancel()
            hidden = (hidden - consumed.y).coerceIn(0f, height)
        }
        return Offset.Zero
    }

    /** Leaves the title all shown or all hidden. */
    override suspend fun onPostFling(
        consumed: Velocity,
        available: Velocity,
    ): Velocity {
        val end = if (hidden < height / 2) 0f else height
        coroutineScope {
            settling = launch { animate(hidden, end) { value, _ -> hidden = value } }
        }
        return Velocity.Zero
    }
}

@Composable
internal fun rememberCollapsingTitle(): CollapsingTitle {
    val list = rememberLazyListState()
    val height = with(LocalDensity.current) { titleRowHeight().toPx() }
    return remember(list, height) { CollapsingTitle(list, height) }
}
