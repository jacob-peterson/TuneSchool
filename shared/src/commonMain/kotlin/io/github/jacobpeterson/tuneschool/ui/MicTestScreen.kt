package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jacobpeterson.tuneschool.ui.stage.StrikeStage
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
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { lesson.pause() }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            ScreenHeader("Calibrate bells", onBack)
            HearingBells(lesson.tableBells, onHear = { heard, _ -> if (heard.isSure) test.show(heard) }) {
                Hearing(
                    state,
                    test,
                    music?.isPlaying == true,
                    onToggleMusic = lesson::togglePlaying,
                    onLearnAgain = lesson.tableBells::forgetAll,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.Hearing(
    state: MicTestState,
    test: MicTest,
    isMusicPlaying: Boolean,
    onToggleMusic: () -> Unit,
    onLearnAgain: () -> Unit,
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
        TextButton(onLearnAgain) { Text("Learn bells again") }
    }
}
