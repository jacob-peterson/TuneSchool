package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import io.github.jacobpeterson.tuneschool.audio.HeardBell
import io.github.jacobpeterson.tuneschool.audio.microphone
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.ui.stage.drawBell
import io.github.jacobpeterson.tuneschool.ui.theme.color
import io.github.jacobpeterson.tuneschool.ui.theme.letterColor
import kotlin.time.Duration

internal const val MIC_NEEDED = "TuneSchool needs the microphone to hear your bells. You can allow it in Settings."

/** Listens to the [bells] on the table while it [isOn]. The [content] waits until each has been learned. */
@Composable
internal fun ColumnScope.HearingBells(
    bells: TableBells,
    onHear: (HeardBell, ago: Duration) -> Unit,
    isOn: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sounds by bells.sounds.collectAsStateWithLifecycle()
    val isAllowed = listenTo(bells, onHear, isOn)
    val next = sounds.nextToLearn
    when {
        isAllowed == false -> {
            Message(MIC_NEEDED)
        }

        next != null -> {
            BellLesson(next, bells::forgetLast)
        }

        else -> {
            content()
        }
    }
}

/** Listens to the [bells] while it [isOn]. Returns whether it may, which is null until there is an answer. */
@Composable
internal fun listenTo(
    bells: TableBells,
    onHear: (HeardBell, ago: Duration) -> Unit,
    isOn: Boolean = true,
): Boolean? {
    val isAllowed = rememberMicAccess()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnHear by rememberUpdatedState(onHear)
    LaunchedEffect(bells, isAllowed, isOn) {
        if (isAllowed == true && isOn) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                bells.listenTo(microphone()) { heard, ago -> currentOnHear(heard, ago) }
            }
        }
    }
    return isAllowed
}

@Composable
internal fun ColumnScope.BellLesson(
    bell: Bell,
    onGoBack: () -> Unit,
) {
    Message("Ring this bell once. Let it ring until the next one shows.")
    Column(
        Modifier.weight(1f),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(180.dp)) { drawBell(Offset(size.width / 2, size.height / 2), size.width, bell.color) }
            Text(
                bell.letter,
                color = bell.letterColor,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.displayLarge,
            )
        }
        Text(bell.description, Modifier.padding(top = 16.dp), style = MaterialTheme.typography.headlineSmall)
        Text("${bell.ordinal + 1} of ${Bell.entries.size}", Modifier.padding(top = 4.dp))
    }
    if (bell != Bell.entries.first()) TextButton(onGoBack, Modifier.padding(8.dp)) { Text("Go back a bell") }
}

private val Bell.description: String
    get() =
        when (this) {
            Bell.LowC -> "Low C, the biggest sound"
            Bell.HighC -> "High C"
            else -> letter
        }

@Composable
internal fun Message(text: String) =
    Text(
        text,
        Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
