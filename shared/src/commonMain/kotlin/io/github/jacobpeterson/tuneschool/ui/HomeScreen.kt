package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Scale
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.Songs
import io.github.jacobpeterson.tuneschool.model.scale
import io.github.jacobpeterson.tuneschool.model.search
import io.github.jacobpeterson.tuneschool.ui.stage.drawBell
import io.github.jacobpeterson.tuneschool.ui.theme.color

/** Every song that matches the [search], grouped by scale. */
@Composable
internal fun HomeScreen(
    onPickSong: (Song) -> Unit,
    search: TextFieldState,
    listState: LazyListState,
) {
    val found = remember(search.text) { Songs.all.search(search.text.toString()).groupBy { it.scale } }
    Surface(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            ),
            state = listState,
            contentPadding = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).asPaddingValues(),
        ) {
            item {
                Text(
                    "TuneSchool",
                    Modifier.padding(horizontal = 16.dp, vertical = 12.dp).semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                )
            }
            stickyHeader { SearchField(search) }
            if (found.isEmpty()) item { NothingFound() }
            found.forEach { (scale, songs) ->
                item { ScaleHeading(scale) }
                items(songs, key = { it.title }) { song -> SongCard(song, onClick = { onPickSong(song) }) }
            }
        }
    }
}

@Composable
private fun SearchField(search: TextFieldState) {
    val focus = LocalFocusManager.current
    Surface {
        OutlinedTextField(
            search,
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Search songs") },
            trailingIcon = {
                if (search.text.isNotEmpty()) TextButton(onClick = search::clearText) { Text("Clear") }
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
            onKeyboardAction = { focus.clearFocus() },
            shape = CircleShape,
        )
    }
}

@Composable
private fun NothingFound() = Text("No songs with that name", Modifier.padding(horizontal = 16.dp, vertical = 20.dp))

@Composable
private fun ScaleHeading(scale: Scale) =
    Text(
        scale.label,
        Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp).semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleMedium,
    )

@Composable
private fun SongCard(
    song: Song,
    onClick: () -> Unit,
) {
    Card(onClick, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(song.title, style = MaterialTheme.typography.titleLarge)
            BellRow(song.bells)
        }
    }
}

/** The whole bell set in miniature, with the [needed] bells lit. */
@Composable
private fun BellRow(needed: Set<Bell>) {
    Canvas(Modifier.width(224.dp).height(24.dp)) {
        val lane = size.width / Bell.entries.size
        Bell.entries.forEach { bell ->
            val color = if (bell in needed) bell.color else bell.color.copy(alpha = 0.15f)
            drawBell(Offset(lane * (bell.ordinal + 0.5f), size.height / 2), size.height, color)
        }
    }
}

private val Scale.label: String
    get() =
        when (this) {
            Scale.CFiveNote -> "First five notes of C"
            Scale.CMajor -> "C major"
            Scale.FPentatonic -> "F pentatonic"
            Scale.FMajor -> "F major"
        }
