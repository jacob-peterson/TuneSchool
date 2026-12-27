package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Card
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Genre
import io.github.jacobpeterson.tuneschool.model.Scale
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.difficulty
import io.github.jacobpeterson.tuneschool.model.scale
import io.github.jacobpeterson.tuneschool.model.search
import io.github.jacobpeterson.tuneschool.ui.stage.drawBell
import io.github.jacobpeterson.tuneschool.ui.theme.color
import kotlinx.coroutines.launch

private const val MY_SONGS = "My Songs"

/**
 * Recent, favorite, popular and custom songs, then classical pieces, hymns and every other song by scale. A [search]
 * or any [choices] show only the songs that match them.
 */
@Composable
internal fun HomeScreen(
    songs: List<Song>,
    popularTitles: List<String>,
    savedSongs: SavedSongs,
    onPickSong: (Song) -> Unit,
    onCreateSong: () -> Unit,
    search: TextFieldState,
    choices: SongChoices,
    onChoicesChange: (SongChoices) -> Unit,
    listState: LazyListState,
) {
    val saved by savedSongs.titles.collectAsStateWithLifecycle()
    val kinds = remember(saved.favorites, popularTitles) { SongKinds(saved.favorites, popularTitles) }
    val isBrowsing = search.text.isBlank() && choices.isDefault
    val found =
        remember(songs, search.text, choices, kinds) { choices.choose(songs.search(search.text.toString()), kinds) }
    val sections =
        if (choices.order == SongOrder.Grouped) {
            found.filterNot { isBrowsing && it.isCustom }.groupBy { it.section }
        } else {
            mapOf(choices.order.label to found).filterValues { it.isNotEmpty() }
        }
    var isChoosing by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val changeChoices = { changed: SongChoices ->
        onChoicesChange(changed)
        scope.launch { listState.scrollToItem(0) }
        Unit
    }
    val songsByTitle = remember(songs) { songs.associateBy { it.title } }
    val card: @Composable (Song, Modifier) -> Unit = { song, modifier ->
        SongCard(
            song,
            isFavorite = song.title in saved.favorites,
            onClick = { onPickSong(song) },
            onToggleFavorite = { savedSongs.toggleFavorite(song) },
            modifier,
        )
    }
    Surface(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            ),
            state = listState,
            contentPadding = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).asPaddingValues(),
        ) {
            item {
                Row(
                    Modifier.padding(start = 16.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "TuneSchool",
                        Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    FilledIconButton(onCreateSong) { Icon(Icons.Add, contentDescription = "Create a song") }
                }
            }
            stickyHeader { SearchBar(search, hasChoices = !choices.isDefault, onChoose = { isChoosing = true }) }
            if (isBrowsing) {
                shelf("Recents", saved.recents.mapNotNull(songsByTitle::get), card)
                shelf("Favorites", saved.favorites.mapNotNull(songsByTitle::get), card)
                shelf("Popular", popularTitles.mapNotNull(songsByTitle::get), card)
                shelf(MY_SONGS, songs.filter { it.isCustom }, card)
            }
            if (sections.isEmpty()) item { NothingFound() }
            sections.forEach { (section, matches) ->
                item { SectionHeading(section) }
                items(matches, key = { it.title }) { song ->
                    card(song, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp))
                }
            }
        }
    }
    if (isChoosing) {
        SongChoicesPanel(
            choices,
            kinds = remember(songs, kinds) { songs.flatMap(kinds::of).distinct().sorted() },
            songCount = found.size,
            onChange = changeChoices,
            onClose = { isChoosing = false },
        )
    }
}

/** A row of songs that scrolls sideways, or nothing when there are none. */
private fun LazyListScope.shelf(
    name: String,
    songs: List<Song>,
    card: @Composable (Song, Modifier) -> Unit,
) {
    if (songs.isEmpty()) return
    item(key = name) {
        SectionHeading(name)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(songs, key = { it.title }) { song -> card(song, Modifier.width(320.dp)) }
        }
    }
}

@Composable
private fun SearchBar(
    search: TextFieldState,
    hasChoices: Boolean,
    onChoose: () -> Unit,
) = Surface {
    Row(
        Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SearchField(search, Modifier.weight(1f))
        HeaderButton(
            HeaderAction.Filter,
            if (hasChoices) "Sort and filter, on" else "Sort and filter",
            onChoose,
            isHighlighted = hasChoices,
        )
    }
}

@Composable
private fun SearchField(
    search: TextFieldState,
    modifier: Modifier,
) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        search,
        modifier,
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

@Composable
private fun NothingFound() = Text("No songs match", Modifier.padding(horizontal = 16.dp, vertical = 20.dp))

@Composable
private fun SectionHeading(name: String) =
    Text(
        name,
        Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp).semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleMedium,
    )

@Composable
private fun SongCard(
    song: Song,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier,
) {
    val difficulty = remember(song) { song.difficulty }
    Card(onClick, modifier) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            DifficultyIcon(difficulty, Modifier.size(56.dp))
            Column(Modifier.padding(start = 12.dp, top = 4.dp, bottom = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        song.title,
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 22.sp),
                    )
                    FavoriteButton(song, isFavorite, onToggleFavorite)
                }
                BellRow(song.bells)
            }
        }
    }
}

/** The whole bell set in miniature, with the [needed] bells lit. */
@Composable
private fun BellRow(needed: List<Bell>) {
    Canvas(Modifier.width(224.dp).height(24.dp)) {
        val lane = size.width / Bell.entries.size
        Bell.entries.forEach { bell ->
            val color = if (bell in needed) bell.color else bell.color.copy(alpha = 0.15f)
            drawBell(Offset(lane * (bell.ordinal + 0.5f), size.height / 2), size.height, color)
        }
    }
}

private val Song.section: String
    get() =
        when {
            isCustom -> MY_SONGS
            else -> genre?.label ?: scale.label
        }

private val Genre.label: String
    get() =
        when (this) {
            Genre.Classical -> "Classical"
            Genre.Hymn -> "Hymns"
        }

private val Scale.label: String
    get() =
        when (this) {
            Scale.CFiveNote -> "First five notes of C"
            Scale.CMajor -> "C major"
            Scale.FPentatonic -> "F pentatonic"
            Scale.FMajor -> "F major"
        }
