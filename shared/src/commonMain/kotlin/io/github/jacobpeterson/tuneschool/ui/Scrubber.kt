package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.ui.stage.playbackPosition
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val JumpTime = 5.seconds

/** Shows how far along the song is, and goes to anywhere in it. */
@Composable
internal fun Scrubber(
    state: PlayerState,
    onScrub: (Duration) -> Unit,
    onStopScrubbing: () -> Unit,
    onJump: (Duration) -> Unit,
) {
    val current by rememberUpdatedState(state)
    val position = playbackPosition(state)
    val time by remember(position) { derivedStateOf { current.timeAt(position.value) } }
    val slider = rememberSliderState(state.fractionAt(state.position()))
    LaunchedEffect(position) { snapshotFlow { current.fractionAt(position.value) }.collect { slider.value = it } }
    val interactions = remember { MutableInteractionSource() }

    Row(
        Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        JumpButton(isForward = false, onClick = { onJump(-JumpTime) })
        TimeText(time)
        Slider(
            slider,
            onValueChange = {
                slider.value = it
                onScrub(current.positionAt(it))
            },
            Modifier.weight(1f).padding(horizontal = 8.dp).semantics {
                contentDescription = "Place in the song"
                stateDescription = time
            },
            onValueChangeFinished = onStopScrubbing,
            interactionSource = interactions,
            thumb = { SliderDefaults.Thumb(interactions, thumbSize = DpSize(4.dp, 28.dp)) },
        )
        TimeText(state.timeAt(state.song.duration))
        JumpButton(isForward = true, onClick = { onJump(JumpTime) })
    }
}

/** Its digits are all as wide as each other, so the slider beside it keeps still. */
@Composable
private fun TimeText(time: String) =
    Text(time, style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"))

@Composable
private fun JumpButton(
    isForward: Boolean,
    onClick: () -> Unit,
) = IconButton(onClick) {
    Box(contentAlignment = Alignment.Center) {
        Icon(
            Icons.StartOver,
            contentDescription = if (isForward) "Forward 5 seconds" else "Back 5 seconds",
            Modifier.size(36.dp).scale(scaleX = if (isForward) -1f else 1f, scaleY = 1f),
        )
        Text(
            "${JumpTime.inWholeSeconds}",
            Modifier.padding(top = 3.dp).clearAndSetSemantics {},
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun PlayerState.fractionAt(position: Duration): Float = ((position - start) / (song.duration - start)).toFloat()

private fun PlayerState.positionAt(fraction: Float): Duration = start + (song.duration - start) * fraction.toDouble()

/** Counts from the start of the count-in, so that the time and the slider always move together. */
private fun PlayerState.timeAt(position: Duration): String =
    (position - start).toComponents { minutes, seconds, _ -> "$minutes:${"$seconds".padStart(2, '0')}" }
