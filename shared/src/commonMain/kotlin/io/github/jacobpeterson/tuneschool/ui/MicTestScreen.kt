package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import io.github.jacobpeterson.tuneschool.audio.microphone
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.ui.stage.StrikeStage
import io.github.jacobpeterson.tuneschool.ui.stage.drawBell
import io.github.jacobpeterson.tuneschool.ui.theme.color
import io.github.jacobpeterson.tuneschool.ui.theme.letterColor
import kotlin.math.roundToInt
import kotlin.time.DurationUnit

/** Learns the bells on the table, and then drops one down the screen for each that it hears. */
@Composable
internal fun MicTestScreen(
    test: MicTest,
    lesson: LessonViewModel,
    onBack: () -> Unit,
) {
    val state by test.state.collectAsStateWithLifecycle()
    val music by lesson.state.collectAsStateWithLifecycle()
    val isAllowed = rememberMicAccess()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(test, isAllowed) {
        if (isAllowed == true) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { test.listenTo(microphone()) }
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { lesson.pause() }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            ScreenHeader("Microphone test", onBack)
            val bell = state.nextToLearn
            when {
                isAllowed == false -> {
                    Message("TuneSchool needs the microphone to hear your bells. You can allow it in Settings.")
                }

                bell != null -> {
                    Lesson(bell, test::forgetLastBell)
                }

                else -> {
                    Hearing(state, test, music?.isPlaying == true, lesson::togglePlaying)
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.Lesson(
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
private fun ColumnScope.Hearing(
    state: MicTestState,
    test: MicTest,
    isMusicPlaying: Boolean,
    onToggleMusic: () -> Unit,
) {
    Message("Now ring any bells. One should fall for each.")
    Text(
        state.last?.let { "${it.bell.letter}, ${(it.likeness * 100).roundToInt()}% match" } ?: "Listening",
        style = MaterialTheme.typography.headlineSmall,
    )
    Text(if (state.count == 1) "1 ring heard" else "${state.count} rings heard")
    Text(state.gap?.let { "${it.toString(DurationUnit.SECONDS, decimals = 2)} after the one before" }.orEmpty())
    StrikeStage(state.recent, test::now, Modifier.weight(1f).fillMaxWidth())
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Play music too", Modifier.weight(1f))
        Switch(isMusicPlaying, onCheckedChange = { onToggleMusic() })
    }
    Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(test::resetCount) { Text("Reset count") }
        TextButton(test::startOver) { Text("Learn bells again") }
    }
}

@Composable
private fun Message(text: String) =
    Text(
        text,
        Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
