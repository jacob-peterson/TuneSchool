package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

internal enum class HeaderAction(
    val icon: ImageVector,
) {
    Back(Icons.Back),
    Delete(Icons.Delete),
    Done(Icons.Check),
    Filter(Icons.Filter),
}

/** A button for the top of a screen in the style of the platform. The [label] is read aloud, not shown. */
@Composable
internal expect fun HeaderButton(
    action: HeaderAction,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
)

@Composable
internal fun PlainHeaderButton(
    action: HeaderAction,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier,
    isHighlighted: Boolean,
) = IconButton(onClick, modifier) {
    Icon(
        action.icon,
        contentDescription = label,
        tint = if (isHighlighted) MaterialTheme.colorScheme.primary else LocalContentColor.current,
    )
}
