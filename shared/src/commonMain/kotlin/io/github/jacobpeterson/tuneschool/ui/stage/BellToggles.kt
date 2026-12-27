package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import io.github.jacobpeterson.tuneschool.model.Bell

/** Touch areas over the bells at the bottom of a [BellStage] of the same size, which show or hide each bell's notes. */
@Composable
internal fun BellToggles(
    bells: List<Bell>,
    hiddenBells: Set<Bell>,
    onToggle: (Bell) -> Unit,
    modifier: Modifier = Modifier,
) = BoxWithConstraints(modifier, contentAlignment = Alignment.BottomCenter) {
    val layout = StageLayout(Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat()), bells)
    val toggleSize = with(LocalDensity.current) { DpSize(layout.laneWidth.toDp(), layout.targetHeight.toDp()) }
    Row {
        bells.forEach { bell ->
            Box(
                Modifier
                    .size(toggleSize)
                    .toggleable(
                        value = bell !in hiddenBells,
                        interactionSource = null,
                        indication = null,
                        role = Role.Switch,
                        onValueChange = { onToggle(bell) },
                    ).semantics { contentDescription = "${bell.spokenName} notes" },
            )
        }
    }
}

private val Bell.spokenName: String
    get() = if (this == Bell.HighC) "High C" else letter
