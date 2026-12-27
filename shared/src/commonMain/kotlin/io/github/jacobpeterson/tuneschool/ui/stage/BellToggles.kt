package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.jacobpeterson.tuneschool.model.Bell

/** Touch areas over the bells at the bottom of a [BellStage], which show or hide each bell's notes. */
@Composable
internal fun BellToggles(
    bells: List<Bell>,
    hiddenBells: Set<Bell>,
    onToggle: (Bell) -> Unit,
    modifier: Modifier = Modifier,
) = Row(modifier.fillMaxWidth().heightIn(min = 64.dp).fillMaxHeight(0.2f)) {
    bells.forEach { bell ->
        Box(
            Modifier
                .weight(1f)
                .fillMaxHeight()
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

private val Bell.spokenName: String
    get() = if (this == Bell.HighC) "High C" else letter
