package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.unit.IntOffset
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState.InProgress
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.NavigationEventState
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

private const val SLIDE_MILLIS = 350
private const val DRIFT = 4

/**
 * Slides the [detail] in from the right over the [list]. Swiping back drags it out again under the finger.
 *
 * The list is told how much of it is showing, from 0 to 1.
 */
@Composable
internal fun SlidingScreens(
    isDetailOpen: Boolean,
    onCloseDetail: () -> Unit,
    list: @Composable (shown: () -> Float) -> Unit,
    detail: @Composable () -> Unit,
) {
    val back = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(back, isBackEnabled = isDetailOpen, onBackCompleted = onCloseDetail)

    val slide = remember { SeekableTransitionState(isDetailOpen) }
    val isSwiping = back.swipeProgress != null
    LaunchedEffect(isDetailOpen, isSwiping) {
        when {
            isSwiping -> snapshotFlow { back.swipeProgress }.filterNotNull().collect { slide.seekTo(it, false) }
            slide.currentState == isDetailOpen -> slide.undo()
            else -> slide.finish(isDetailOpen)
        }
    }

    rememberTransition(slide).AnimatedContent(
        transitionSpec = {
            val easing = if (isSwiping) LinearEasing else FastOutSlowInEasing
            if (targetState) slideForward(easing) else slideBack(easing)
        },
    ) { showsDetail ->
        if (showsDetail) {
            detail()
        } else {
            val shown =
                transition.animateFloat({ tween(SLIDE_MILLIS) }) {
                    if (it ==
                        EnterExitState.Visible
                    ) {
                        1f
                    } else {
                        0f
                    }
                }
            list { shown.value }
        }
    }
}

private val NavigationEventState<*>.swipeProgress: Float?
    get() = (transitionState as? InProgress)?.latestEvent?.progress

/** Lays the next screen out before moving it, so that the work does not eat into the slide. */
private suspend fun SeekableTransitionState<Boolean>.finish(showsDetail: Boolean) {
    if (targetState != showsDetail) {
        seekTo(0f, showsDetail)
        withFrameNanos {}
    }
    animateTo(showsDetail)
}

/** Slides back to where a swipe started. */
private suspend fun SeekableTransitionState<Boolean>.undo() =
    coroutineScope {
        if (targetState == currentState) return@coroutineScope
        animate(fraction, 0f, animationSpec = tween((fraction * SLIDE_MILLIS).toInt())) { value, _ ->
            launch { seekTo(value) }
        }
        snapTo(currentState)
    }

private fun slideForward(easing: Easing) =
    ContentTransform(
        targetContentEnter = slideInHorizontally(slide(easing)) { it },
        initialContentExit = slideOutHorizontally(slide(easing)) { -it / DRIFT },
        targetContentZIndex = 1f,
    )

private fun slideBack(easing: Easing) =
    ContentTransform(
        targetContentEnter = slideInHorizontally(slide(easing)) { -it / DRIFT },
        initialContentExit = slideOutHorizontally(slide(easing)) { it },
        targetContentZIndex = 0f,
    )

private fun slide(easing: Easing) = tween<IntOffset>(SLIDE_MILLIS, easing = easing)
