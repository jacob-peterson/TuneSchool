package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Goes back in the style of the platform. The [destination] is read aloud, not shown. */
@Composable
internal expect fun BackButton(
    destination: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
)

@Composable
internal fun ArrowBackButton(
    destination: String,
    onClick: () -> Unit,
    modifier: Modifier,
) = IconButton(onClick, modifier) { Icon(Icons.Back, contentDescription = "Back to $destination") }
