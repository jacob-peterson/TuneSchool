package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import platform.UIKit.UIColor
import platform.UIKit.UIImage
import platform.UIKit.UIImageRenderingMode
import platform.UIKit.accessibilityLabel

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal actual fun HeaderButton(
    action: HeaderAction,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier,
    isHighlighted: Boolean,
    opacity: Float,
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val color = if (isHighlighted) MaterialTheme.colorScheme.primary.toUIColor() else UIColor.whiteColor
    UIKitView(
        factory = { glassButton { currentOnClick() } },
        update = {
            it.configuration = glassButtonStyle(action.image(color))
            it.accessibilityLabel = label
            it.alpha = opacity.toDouble()
        },
        modifier = modifier.size(44.dp),
        properties = UIKitInteropProperties(isNativeAccessibilityEnabled = true, placedAsOverlay = true),
    )
}

/** The name of Apple's own icon for this action. */
private val HeaderAction.symbol: String
    get() =
        when (this) {
            HeaderAction.Back -> "chevron.backward"
            HeaderAction.Delete -> "trash"
            HeaderAction.Done -> "checkmark"
            HeaderAction.Filter -> "line.3.horizontal.decrease"
            HeaderAction.Settings -> "gearshape"
            HeaderAction.Add -> "plus"
        }

private fun HeaderAction.image(color: UIColor): UIImage? =
    UIImage
        .systemImageNamed(symbol)
        ?.imageWithTintColor(color, UIImageRenderingMode.UIImageRenderingModeAlwaysOriginal)
