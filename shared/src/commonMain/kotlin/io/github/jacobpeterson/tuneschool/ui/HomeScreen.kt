package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jacobpeterson.tuneschool.model.Genre
import io.github.jacobpeterson.tuneschool.model.NoteView
import io.github.jacobpeterson.tuneschool.model.Scale
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.scale
import io.github.jacobpeterson.tuneschool.model.search
import io.github.jacobpeterson.tuneschool.ui.theme.color
import kotlinx.coroutines.launch

private const val MY_SONGS = "My Songs"

/**
 * Recent, favorite, popular and custom songs, then songs by genre and every other song by scale. A [search]
 * or any [choices] show only the songs that match them.
 */
@Composable
internal fun HomeScreen(
    profile: Profile,
    songs: List<Song>,
    popularTitles: List<String>,
    savedSongs: SavedSongs,
    bestScores: Map<String, SongBests>,
    noteView: NoteView,
    onNoteViewChange: (NoteView) -> Unit,
    onPlay: (Song, PlayMode) -> Unit,
    onCreateSong: () -> Unit,
    onOpenSettings: () -> Unit,
    onSwitchProfile: () -> Unit,
    search: TextFieldState,
    choices: SongChoices,
    onChoicesChange: (SongChoices) -> Unit,
    listState: LazyListState,
    barHeight: Dp,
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
    var pickedTitle by rememberSaveable { mutableStateOf<String?>(null) }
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
            stars = bestScores[song.title]?.topStars,
            onClick = { pickedTitle = song.title },
            modifier,
        ) { FavoriteButton(song, song.title in saved.favorites, onToggle = { savedSongs.toggleFavorite(song) }) }
    }
    val titleHeight = titleRowHeight()
    val titlePixels = with(LocalDensity.current) { titleHeight.roundToPx() }
    val songsLayer = rememberGraphicsLayer()
    val collapsedBy = {
        if (listState.firstVisibleItemIndex > 0) titlePixels else listState.firstVisibleItemScrollOffset
    }
    Scaffold(
        topBar = {
            HomeToolbar(
                profile,
                search,
                hasChoices = !choices.isDefault,
                onChoose = { isChoosing = true },
                onCreateSong,
                onOpenSettings,
                onSwitchProfile,
                songsLayer,
                collapsedBy,
            )
        },
        contentWindowInsets =
            WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).union(WindowInsets(bottom = barHeight)),
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .shownBehindToolbar(songsLayer)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            state = listState,
            contentPadding =
                PaddingValues(
                    top = padding.calculateTopPadding() - titleHeight,
                    bottom = padding.calculateBottomPadding(),
                ),
        ) {
            item { Spacer(Modifier.height(titleHeight)) }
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
    songsByTitle[pickedTitle]?.let { song ->
        PlayModePanel(
            song,
            bestScores[song.title].orEmpty(),
            noteView,
            onNoteViewChange,
            onPick = { mode ->
                pickedTitle = null
                onPlay(song, mode)
            },
            onClose = { pickedTitle = null },
        )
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
private fun NothingFound() = Text("No songs match", Modifier.padding(horizontal = 16.dp, vertical = 20.dp))

@Composable
private fun SectionHeading(name: String) =
    Text(
        name,
        Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp).semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleMedium,
    )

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
            Genre.Christmas -> "Christmas"
        }

private val Scale.label: String
    get() =
        when (this) {
            Scale.CFiveNote -> "First five notes of C"
            Scale.CMajor -> "C major"
            Scale.FPentatonic -> "F pentatonic"
            Scale.FMajor -> "F major"
        }
