package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val ActionSize = 48.dp

/** The top of a screen opened from the song list, with room for [actionCount] of [actions] on the right. */
@Composable
internal fun ScreenHeader(
    title: String,
    onBack: () -> Unit,
    actionCount: Int = 1,
    actions: @Composable () -> Unit = {},
) = Box(
    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).heightIn(min = ActionSize),
    contentAlignment = Alignment.Center,
) {
    HeaderButton(HeaderAction.Back, "Back to all songs", onBack, Modifier.align(Alignment.CenterStart))
    Text(
        title,
        Modifier.padding(horizontal = 8.dp + ActionSize * actionCount),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
    )
    Row(Modifier.align(Alignment.CenterEnd), horizontalArrangement = Arrangement.spacedBy(8.dp)) { actions() }
}
