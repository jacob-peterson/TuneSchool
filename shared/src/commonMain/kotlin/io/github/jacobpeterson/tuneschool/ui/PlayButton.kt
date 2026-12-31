package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
internal fun PlayButton(
    isPlaying: Boolean,
    onToggle: () -> Unit,
) = if (isPlaying) BigButton(Icons.Pause, "Pause", onToggle) else BigButton(Icons.Play, "Play", onToggle)

/** Plays a song that cannot be paused, only started over. */
@Composable
internal fun PerformButton(
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onRestart: () -> Unit,
) = if (isPlaying) BigButton(Icons.StartOver, "Start over", onRestart) else BigButton(Icons.Play, "Play", onPlay)

@Composable
private fun BigButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) = FilledIconButton(onClick, Modifier.size(72.dp)) {
    Icon(icon, contentDescription = description, Modifier.size(40.dp))
}
