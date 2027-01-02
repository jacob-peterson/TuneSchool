package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jacobpeterson.tuneschool.model.NoteView
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.Speed
import io.github.jacobpeterson.tuneschool.ui.stage.BellToggles
import io.github.jacobpeterson.tuneschool.ui.stage.SongStage
import kotlin.math.roundToInt

private const val LOCKED_ALPHA = 0.5f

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
    val profileData by lesson.profiles.data.collectAsStateWithLifecycle()
    val saved by profileData.songs.titles.collectAsStateWithLifecycle()
    val mode by lesson.mode.collectAsStateWithLifecycle()
    val performance by lesson.scoredPlay.performance.collectAsStateWithLifecycle()
    val result by lesson.scoredPlay.result.collectAsStateWithLifecycle()
    val bestScores by profileData.scores.byTitle.collectAsStateWithLifecycle()
    val isLessonPassed = (result as? LessonResult)?.isPassed == true
    val view = settings.viewOf(state.song)
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { lesson.pause() }

    val stage: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier, contentAlignment = Alignment.Center) {
            SongStage(
                state,
                view,
                settings.noteShare,
                hiddenBells,
                performance?.strikes,
                Modifier.fillMaxSize(),
            )
            if (mode == PlayMode.Practice && view == NoteView.FallingBells) {
                BellToggles(state.song.bells, hiddenBells, onToggle = lesson::toggleBell, Modifier.fillMaxSize())
            }
            result?.let { shown ->
                Result(shown) {
                    if (shown is LessonResult) {
                        LessonButtons(shown, onRetry = lesson::togglePlaying, onNextLesson = lesson::openLesson)
                    }
                }
            }
            state.song.goal
                ?.takeIf { result == null && !state.isPlaying }
                ?.let {
                    val place = if (view == NoteView.FallingBells) Alignment.Center else Alignment.TopCenter
                    GoalCard(it, Modifier.align(place))
                }
        }
    }
    val controls: @Composable () -> Unit = {
        Controls(
            mode,
            isPlaying = state.isPlaying,
            showsSettings = showsSettings,
            onTogglePlaying = lesson::togglePlaying,
            onRestart = lesson::restart,
            onToggleSettings = { showsSettings = !showsSettings },
        )
    }

    val scrubber: @Composable () -> Unit = {
        if (mode == PlayMode.Practice) {
            Scrubber(
                state,
                onScrub = lesson::scrubTo,
                onStopScrubbing = lesson::stopScrubbing,
                onJump = lesson::jumpBy,
            )
        }
    }
    val player: @Composable ColumnScope.(isLandscape: Boolean) -> Unit = { isLandscape ->
        if (isLandscape) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                stage(Modifier.weight(1f).fillMaxHeight())
                AnimatedVisibility(showsSettings) {
                    SettingSliders(
                        settings,
                        lesson,
                        mode,
                        state.song.isLesson,
                        Modifier.width(340.dp).verticalScroll(rememberScrollState()),
                    )
                }
                Column(
                    Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) { controls() }
            }
            scrubber()
        } else {
            stage(Modifier.weight(1f).fillMaxWidth())
            scrubber()
            Row(
                Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) { controls() }
            AnimatedVisibility(showsSettings) { SettingSliders(settings, lesson, mode, state.song.isLesson) }
        }
    }

    Surface(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.safeDrawingPadding()) {
            val isLandscape = maxWidth > maxHeight
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ScreenHeader(
                    state.song.title,
                    onBack = lesson::close,
                    actionCount = if (state.song.isCustom) 2 else 1,
                ) {
                    if (!state.song.isLesson) {
                        FavoriteButton(
                            state.song,
                            isFavorite = state.song.title in saved.favorites,
                            onToggle = { profileData.songs.toggleFavorite(state.song) },
                        )
                    }
                    if (state.song.isCustom) CustomSongMenu(state.song, lesson)
                }
                if (isOnTv) Text("Showing on your TV", style = MaterialTheme.typography.bodyMedium)
                if (mode is PlayMode.Perform) {
                    HearingBells(lesson.tableBells, lesson::hear, isOn = !isLessonPassed) {
                        performance?.let { ScoreLine(it, state, mode, bestScores[state.song.title]) }
                        player(isLandscape)
                    }
                } else {
                    player(isLandscape)
                }
            }
        }
    }
}

/** The buttons alone, for a row or a column to arrange. */
@Composable
private fun Controls(
    mode: PlayMode,
    isPlaying: Boolean,
    showsSettings: Boolean,
    onTogglePlaying: () -> Unit,
    onRestart: () -> Unit,
    onToggleSettings: () -> Unit,
) {
    when (mode) {
        PlayMode.Practice -> {
            OutlinedIconButton(onRestart, Modifier.size(56.dp)) {
                Icon(Icons.StartOver, contentDescription = "Start over", Modifier.size(28.dp))
            }
            PlayButton(isPlaying, onTogglePlaying)
        }

        is PlayMode.Perform -> {
            PerformButton(isPlaying, onPlay = onTogglePlaying, onRestart)
        }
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
    mode: PlayMode,
    isLesson: Boolean,
    modifier: Modifier = Modifier,
) = Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    val isPractice = mode == PlayMode.Practice
    if (!isPractice && !isLesson) {
        Text(
            "Available in Practice mode",
            Modifier.padding(top = 4.dp),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge,
        )
    }
    if (!isLesson) {
        SpeedSlider(settings.speed, isPractice, onChange = lesson::setSpeed)
        NoteShareSlider(settings.noteShare, isPractice, onChange = lesson::setNoteShare)
        VolumeSlider("Bell volume", settings.bellVolume, isPractice, onChange = lesson::setBellVolume)
    }
    VolumeSlider("Backing volume", settings.backingVolume, isEnabled = true, onChange = lesson::setBackingVolume)
}

@Composable
private fun SpeedSlider(
    speed: Speed,
    isEnabled: Boolean,
    onChange: (Speed) -> Unit,
) = ChoiceSlider(
    name = "Speed",
    choices = Speed.choices,
    chosen = speed,
    percent = { it.percent },
    isEnabled,
    onChange = onChange,
)

@Composable
private fun NoteShareSlider(
    noteShare: NoteShare,
    isEnabled: Boolean,
    onChange: (NoteShare) -> Unit,
) = ChoiceSlider(
    name = "Notes shown",
    choices = NoteShare.entries,
    chosen = noteShare,
    percent = { it.percent },
    isEnabled,
    onChange = onChange,
)

@Composable
private fun <T> ChoiceSlider(
    name: String,
    choices: List<T>,
    chosen: T,
    percent: (T) -> Int,
    isEnabled: Boolean,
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
    isEnabled,
    onChange = { onChange(choices[it.roundToInt()]) },
)

@Composable
private fun VolumeSlider(
    name: String,
    volume: Float,
    isEnabled: Boolean,
    onChange: (Float) -> Unit,
) = SettingSlider(
    name = name,
    valueLabel = if (volume == 0f) "Off" else "${(volume * 100).roundToInt()}%",
    state = rememberSliderState(volume, steps = 9),
    isEnabled,
    onChange = onChange,
)

@Composable
private fun SettingSlider(
    name: String,
    valueLabel: String,
    state: SliderState,
    isEnabled: Boolean,
    onChange: (Float) -> Unit,
) = Row(
    Modifier
        .widthIn(max = 480.dp)
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .alpha(if (isEnabled) 1f else LOCKED_ALPHA)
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
        isEnabled,
        interactionSource = interactions,
        thumb = { SliderDefaults.Thumb(interactions, thumbSize = DpSize(4.dp, 28.dp)) },
    )
    Text(valueLabel, Modifier.width(48.dp), textAlign = TextAlign.End)
}
