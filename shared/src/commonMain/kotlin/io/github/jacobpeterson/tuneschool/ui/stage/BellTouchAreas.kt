package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.toSize
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Note
import io.github.jacobpeterson.tuneschool.player.PlayerState

/** Touch areas over the bells at the bottom of a [BellStage] of the same size, which show or hide each bell's notes. */
@Composable
internal fun BellToggles(
    bells: List<Bell>,
    hiddenBells: Set<Bell>,
    onToggle: (Bell) -> Unit,
    modifier: Modifier = Modifier,
) = BellTouchAreas(bells, modifier) { bell ->
    Modifier
        .toggleable(
            value = bell !in hiddenBells,
            interactionSource = null,
            indication = null,
            role = Role.Switch,
            onValueChange = { onToggle(bell) },
        ).semantics { contentDescription = "${bell.spokenName} notes" }
}

/** Touch areas over the bells at the bottom of a stage of the same size with every bell. Several can ring at once. */
@Composable
internal fun BellStrikers(
    onStrike: (Bell) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnStrike by rememberUpdatedState(onStrike)
    BellTouchAreas(Bell.entries, modifier) { bell ->
        Modifier
            .pointerInput(bell) {
                // A tap would only count once the finger lifts, which is too late for music.
                awaitEachGesture {
                    awaitFirstDown().consume()
                    currentOnStrike(bell)
                }
            }.semantics {
                contentDescription = "${bell.spokenName} bell"
                role = Role.Button
                onClick {
                    currentOnStrike(bell)
                    true
                }
            }
    }
}

/** Touch area over the falling bells of a [BellStage] of the same size with every bell. */
@Composable
internal fun FallingBellTouchArea(
    state: PlayerState,
    onTouch: (Note) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentState by rememberUpdatedState(state)
    val currentOnTouch by rememberUpdatedState(onTouch)
    Box(
        modifier.pointerInput(Unit) {
            awaitEachGesture {
                val touch = awaitFirstDown().position
                StageLayout(size.toSize(), Bell.entries)
                    .fallingNoteAt(touch, currentState.song.notes, currentState.position())
                    ?.let(currentOnTouch)
            }
        },
    )
}

@Composable
private fun BellTouchAreas(
    bells: List<Bell>,
    modifier: Modifier,
    touch: (Bell) -> Modifier,
) = BoxWithConstraints(modifier, contentAlignment = Alignment.BottomCenter) {
    val layout = StageLayout(Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat()), bells)
    val areaSize = with(LocalDensity.current) { DpSize(layout.laneWidth.toDp(), layout.targetHeight.toDp()) }
    Row { bells.forEach { Box(Modifier.size(areaSize).then(touch(it))) } }
}

internal val Bell.spokenName: String
    get() = if (this == Bell.HighC) "High C" else letter
