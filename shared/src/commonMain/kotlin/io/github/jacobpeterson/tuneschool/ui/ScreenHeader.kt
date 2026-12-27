package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** The top of a screen opened from the song list, with room for an [action] on the right. */
@Composable
internal fun ScreenHeader(
    title: String,
    onBack: () -> Unit,
    action: @Composable () -> Unit = {},
) = Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
    BackButton(destination = "all songs", onBack, Modifier.align(Alignment.CenterStart))
    Text(
        title,
        Modifier.padding(horizontal = 56.dp),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
    )
    Box(Modifier.align(Alignment.CenterEnd)) { action() }
}
