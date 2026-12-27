package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun PlayButton(
    isPlaying: Boolean,
    onToggle: () -> Unit,
) = FilledIconButton(onToggle, Modifier.size(72.dp)) {
    Icon(
        if (isPlaying) Icons.Pause else Icons.Play,
        contentDescription = if (isPlaying) "Pause" else "Play",
        Modifier.size(40.dp),
    )
}
