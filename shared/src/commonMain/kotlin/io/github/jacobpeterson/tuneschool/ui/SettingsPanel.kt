package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.ui.stage.drawBell
import io.github.jacobpeterson.tuneschool.ui.stage.spokenName
import io.github.jacobpeterson.tuneschool.ui.theme.BellColors
import io.github.jacobpeterson.tuneschool.ui.theme.BellPaint

private val BellShape = RoundedCornerShape(12.dp)

/** Slides up with the [settings] that every profile shares. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsPanel(
    settings: DeviceSettings,
    onCalibrate: () -> Unit,
    onClose: () -> Unit,
) {
    val opensAllLessons by settings.opensAllLessons.collectAsStateWithLifecycle()
    val bellColors by settings.bellColors.collectAsStateWithLifecycle()
    val sheet =
        rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))
    ModalBottomSheet(onClose, sheetState = sheet, containerColor = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text("Settings", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
            Card(onCalibrate, Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Microphone,
                        contentDescription = null,
                        Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column(Modifier.padding(start = 16.dp)) {
                        Text("Calibrate bells", style = MaterialTheme.typography.titleMedium)
                        Text("Teach the app how your bells sound, and check that it hears them.")
                    }
                }
            }
            BellColorChoices(bellColors, settings::setBellColors)
            Row(
                Modifier.toggleable(opensAllLessons, role = Role.Switch, onValueChange = settings::setOpensAllLessons),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 16.dp)) {
                    Text("Unlock all lessons", style = MaterialTheme.typography.titleMedium)
                    Text("Play any lesson without passing the ones before it.")
                }
                Switch(opensAllLessons, onCheckedChange = null)
            }
        }
    }
}

/** Every bell in its color, and the colors to give the one that is picked. */
@Composable
private fun BellColorChoices(
    colors: BellColors,
    onChange: (BellColors) -> Unit,
) {
    var picked by rememberSaveable { mutableStateOf(Bell.LowC) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Bell colors",
                Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
            )
            TextButton(onClick = { onChange(BellColors()) }, enabled = colors != BellColors()) { Text("Reset") }
        }
        Text("Tap a bell, and then the color it has on your table.")
        Row {
            Bell.entries.forEach { bell ->
                PickableBell(bell, colors, isPicked = bell == picked, Modifier.weight(1f)) { picked = bell }
            }
        }
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            maxItemsInEachRow = BellPaint.entries.size / 2,
        ) {
            BellPaint.entries.forEach { paint ->
                Swatch(paint, isChosen = paint == colors.paints[picked]) { onChange(colors.with(picked, paint)) }
            }
        }
    }
}

@Composable
private fun PickableBell(
    bell: Bell,
    colors: BellColors,
    isPicked: Boolean,
    modifier: Modifier,
    onPick: () -> Unit,
) = Box(
    modifier
        .aspectRatio(1f)
        .clip(BellShape)
        .selectable(isPicked, role = Role.RadioButton, onClick = onPick)
        .border(2.dp, if (isPicked) MaterialTheme.colorScheme.primary else Color.Transparent, BellShape)
        .semantics(mergeDescendants = true) {
            contentDescription = "${bell.spokenName} bell, ${colors.paints.getValue(bell).label}"
        }.padding(5.dp),
    contentAlignment = Alignment.Center,
) {
    Canvas(Modifier.fillMaxWidth().aspectRatio(1f)) { drawBell(center, size.width, colors[bell]) }
    Text(
        bell.letter,
        color = colors.letterOn(bell),
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.labelLarge,
    )
}

@Composable
private fun Swatch(
    paint: BellPaint,
    isChosen: Boolean,
    onChoose: () -> Unit,
) = Box(
    Modifier
        .size(40.dp)
        .clip(CircleShape)
        .selectable(isChosen, role = Role.RadioButton, onClick = onChoose)
        .semantics { contentDescription = paint.label }
        .padding(4.dp)
        .background(paint.color, CircleShape),
    contentAlignment = Alignment.Center,
) {
    if (isChosen) Icon(Icons.Check, contentDescription = null, tint = paint.letterColor)
}
