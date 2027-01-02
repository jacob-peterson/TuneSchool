package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp

private val ButtonHeight = 48.dp
private val TitlePadding = 12.dp

/** The title is gone after this much scrolling, before it reaches the clock and battery. */
private val FadeDistance = 32.dp

/** How far the toolbar slides up as the songs scroll, which leaves only the search. */
@Composable
internal fun titleRowHeight(): Dp {
    val textHeight =
        with(LocalDensity.current) {
            MaterialTheme.typography.headlineLarge.lineHeight
                .toDp()
        }
    return max(ButtonHeight, textHeight) + TitlePadding * 2
}

/** The app's name and the search, moved up by [collapsedBy] pixels, over a backdrop of the songs [behind] it. */
@Composable
internal fun HomeToolbar(
    profile: Profile,
    search: TextFieldState,
    hasChoices: Boolean,
    onChoose: () -> Unit,
    onCreateSong: () -> Unit,
    onOpenSettings: () -> Unit,
    onSwitchProfile: () -> Unit,
    behind: GraphicsLayer,
    collapsedBy: () -> Int,
) = Column(
    Modifier
        .toolbarBackdrop(behind, MaterialTheme.colorScheme.background, collapsedBy)
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        .offset { IntOffset(0, -collapsedBy()) }
        .keepTouches(),
) {
    TitleRow(profile, onCreateSong, onOpenSettings, onSwitchProfile, collapsedBy)
    SearchRow(search, hasChoices, onChoose)
}

/** Stops touches between the buttons from reaching the songs behind them. */
private fun Modifier.keepTouches() = pointerInput(Unit) {}

@Composable
private fun TitleRow(
    profile: Profile,
    onCreateSong: () -> Unit,
    onOpenSettings: () -> Unit,
    onSwitchProfile: () -> Unit,
    collapsedBy: () -> Int,
) {
    val fadeDistance = with(LocalDensity.current) { FadeDistance.toPx() }
    val opacity by remember(collapsedBy, fadeDistance) {
        derivedStateOf { (1 - collapsedBy() / fadeDistance).coerceAtLeast(0f) }
    }
    Row(
        Modifier.height(titleRowHeight()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "TuneSchool",
            Modifier.weight(1f).graphicsLayer { alpha = opacity }.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 18.sp, maxFontSize = 32.sp),
        )
        if (opacity > 0f) {
            HeaderButton(HeaderAction.Add, "Create a song", onCreateSong, opacity = opacity)
            HeaderButton(HeaderAction.Settings, "Settings", onOpenSettings, opacity = opacity)
            ProfileButton(profile, onSwitchProfile, Modifier.graphicsLayer { alpha = opacity })
        }
    }
}

@Composable
internal fun ProfileButton(
    profile: Profile,
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) = ProfilePicture(
    profile.animal,
    size = 44.dp,
    modifier
        .clip(CircleShape)
        .clickable(onClickLabel = "Switch profile", role = Role.Button, onClick = onSwitchProfile)
        .semantics { contentDescription = "Profile: ${profile.name}" },
)

@Composable
private fun SearchRow(
    search: TextFieldState,
    hasChoices: Boolean,
    onChoose: () -> Unit,
) = Row(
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
