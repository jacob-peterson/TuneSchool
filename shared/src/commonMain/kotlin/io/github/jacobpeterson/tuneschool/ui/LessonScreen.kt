package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedIconToggleButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.Speed
import io.github.jacobpeterson.tuneschool.ui.stage.BellStage
import io.github.jacobpeterson.tuneschool.ui.stage.BellToggles
import kotlin.math.roundToInt

/** The song with its controls, as shown on the phone. */
@Composable
internal fun LessonScreen(
    state: PlayerState,
    lesson: LessonViewModel,
    isOnTv: Boolean,
) {
    var showsSettings by rememberSaveable { mutableStateOf(false) }
    val settings by lesson.settings.collectAsStateWithLifecycle()
    val hiddenBells by lesson.hiddenBells.collectAsStateWithLifecycle()
    val saved by lesson.savedSongs.titles.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { lesson.pause() }

    val stage: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier) {
            BellStage(state, settings.noteShare, hiddenBells, Modifier.fillMaxSize())
            BellToggles(state.song.bells, hiddenBells, onToggle = lesson::toggleBell, Modifier.fillMaxSize())
        }
    }
    val controls: @Composable () -> Unit = {
        Controls(
            isPlaying = state.isPlaying,
            showsSettings = showsSettings,
            onTogglePlaying = lesson::togglePlaying,
            onRestart = lesson::restart,
            onToggleSettings = { showsSettings = !showsSettings },
        )
    }

    Surface(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.safeDrawingPadding()) {
            val isLandscape = maxWidth > maxHeight
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Header(
                    state.song,
                    isFavorite = state.song.title in saved.favorites,
                    onBack = lesson::close,
                    onToggleFavorite = { lesson.savedSongs.toggleFavorite(state.song) },
                )
                if (isOnTv) Text("Showing on your TV", style = MaterialTheme.typography.bodyMedium)
                if (isLandscape) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        stage(Modifier.weight(1f).fillMaxHeight())
                        AnimatedVisibility(showsSettings) {
                            SettingSliders(
                                settings,
                                lesson,
                                Modifier.width(340.dp).verticalScroll(rememberScrollState()),
                            )
                        }
                        Column(
                            Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) { controls() }
                    }
                } else {
                    stage(Modifier.weight(1f).fillMaxWidth())
                    Row(
                        Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) { controls() }
                    AnimatedVisibility(showsSettings) { SettingSliders(settings, lesson) }
                }
            }
        }
    }
}

@Composable
private fun Header(
    song: Song,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
) = Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
    BackButton(destination = "all songs", onBack, Modifier.align(Alignment.CenterStart))
    Text(
        song.title,
        Modifier.padding(horizontal = 56.dp),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
    )
    FavoriteButton(song, isFavorite, onToggleFavorite, Modifier.align(Alignment.CenterEnd))
}

/** The buttons alone, for a row or a column to arrange. */
@Composable
private fun Controls(
    isPlaying: Boolean,
    showsSettings: Boolean,
    onTogglePlaying: () -> Unit,
    onRestart: () -> Unit,
    onToggleSettings: () -> Unit,
) {
    OutlinedIconButton(onRestart, Modifier.size(56.dp)) {
        Icon(Icons.StartOver, contentDescription = "Start over", Modifier.size(28.dp))
    }
    FilledIconButton(onTogglePlaying, Modifier.size(72.dp)) {
        Icon(
            if (isPlaying) Icons.Pause else Icons.Play,
            contentDescription = if (isPlaying) "Pause" else "Play",
            Modifier.size(40.dp),
        )
    }
    OutlinedIconToggleButton(
        checked = showsSettings,
        onCheckedChange = { onToggleSettings() },
        Modifier.size(56.dp).semantics { stateDescription = if (showsSettings) "Expanded" else "Collapsed" },
        border = IconButtonDefaults.outlinedIconToggleButtonBorder(enabled = true, checked = false),
    ) {
        Icon(Icons.Settings, contentDescription = "Settings", Modifier.size(28.dp))
    }
}

@Composable
private fun SettingSliders(
    settings: LessonSettings,
    lesson: LessonViewModel,
    modifier: Modifier = Modifier,
) = Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    SpeedSlider(settings.speed, onChange = lesson::setSpeed)
    NoteShareSlider(settings.noteShare, onChange = lesson::setNoteShare)
    VolumeSlider("Bell volume", settings.bellVolume, onChange = lesson::setBellVolume)
    VolumeSlider("Backing volume", settings.backingVolume, onChange = lesson::setBackingVolume)
}

@Composable
private fun SpeedSlider(
    speed: Speed,
    onChange: (Speed) -> Unit,
) = ChoiceSlider(
    name = "Speed",
    choices = Speed.choices,
    chosen = speed,
    percent = { it.percent },
    onChange = onChange,
)

@Composable
private fun NoteShareSlider(
    noteShare: NoteShare,
    onChange: (NoteShare) -> Unit,
) = ChoiceSlider(
    name = "Notes shown",
    choices = NoteShare.entries,
    chosen = noteShare,
    percent = { it.percent },
    onChange = onChange,
)

@Composable
private fun <T> ChoiceSlider(
    name: String,
    choices: List<T>,
    chosen: T,
    percent: (T) -> Int,
    onChange: (T) -> Unit,
) = SettingSlider(
    name = name,
    valueLabel = "${percent(chosen)}%",
    state =
        rememberSliderState(
            choices.indexOf(chosen).toFloat(),
            steps = choices.size - 2,
            0f..choices.lastIndex.toFloat(),
        ),
    onChange = { onChange(choices[it.roundToInt()]) },
)

@Composable
private fun VolumeSlider(
    name: String,
    volume: Float,
    onChange: (Float) -> Unit,
) = SettingSlider(
    name = name,
    valueLabel = if (volume == 0f) "Off" else "${(volume * 100).roundToInt()}%",
    state = rememberSliderState(volume, steps = 9),
    onChange = onChange,
)

@Composable
private fun SettingSlider(
    name: String,
    valueLabel: String,
    state: SliderState,
    onChange: (Float) -> Unit,
) = Row(
    Modifier
        .widthIn(max = 480.dp)
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .padding(horizontal = 24.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    val interactions = remember { MutableInteractionSource() }
    Text(name, Modifier.width(128.dp))
    Slider(
        state,
        onValueChange = {
            state.value = it
            onChange(it)
        },
        Modifier.weight(1f).padding(horizontal = 8.dp).semantics {
            contentDescription = name
            stateDescription = valueLabel
        },
        interactionSource = interactions,
        thumb = { SliderDefaults.Thumb(interactions, thumbSize = DpSize(4.dp, 28.dp)) },
    )
    Text(valueLabel, Modifier.width(48.dp), textAlign = TextAlign.End)
}
