package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.jacobpeterson.tuneschool.model.Song

@Composable
internal fun FavoriteButton(
    song: Song,
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) = IconToggleButton(isFavorite, onCheckedChange = { onToggle() }, modifier) {
    Icon(
        if (isFavorite) Icons.FilledHeart else Icons.OutlinedHeart,
        contentDescription = "Favorite ${song.title}",
        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
