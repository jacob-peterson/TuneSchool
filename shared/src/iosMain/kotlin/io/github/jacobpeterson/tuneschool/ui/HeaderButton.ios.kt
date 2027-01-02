package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.cValue
import platform.Foundation.NSOperatingSystemVersion
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIAction
import platform.UIKit.UIButton
import platform.UIKit.UIButtonConfiguration
import platform.UIKit.UIButtonConfigurationCornerStyleCapsule
import platform.UIKit.UIButtonTypeSystem
import platform.UIKit.UIColor
import platform.UIKit.UIControlEventTouchUpInside
import platform.UIKit.UIImage
import platform.UIKit.UIImageRenderingMode
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.accessibilityLabel

private const val FIRST_IOS_WITH_GLASS = 26L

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
        factory = { UIButton.buttonWithType(UIButtonTypeSystem).apply { onTap { currentOnClick() } } },
        update = {
            it.configuration = glassStyle(action.symbol, color)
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

private fun UIButton.onTap(action: () -> Unit) {
    overrideUserInterfaceStyle = UIUserInterfaceStyle.UIUserInterfaceStyleDark
    addAction(UIAction.actionWithHandler { action() }, forControlEvents = UIControlEventTouchUpInside)
}

private fun glassStyle(
    symbol: String,
    color: UIColor,
): UIButtonConfiguration {
    val style =
        if (hasGlass()) {
            UIButtonConfiguration.glassButtonConfiguration()
        } else {
            UIButtonConfiguration
                .grayButtonConfiguration()
        }
    style.image =
        UIImage
            .systemImageNamed(symbol)
            ?.imageWithTintColor(color, UIImageRenderingMode.UIImageRenderingModeAlwaysOriginal)
    style.cornerStyle = UIButtonConfigurationCornerStyleCapsule
    return style
}

internal fun Color.toUIColor() =
    UIColor(red = red.toDouble(), green = green.toDouble(), blue = blue.toDouble(), alpha = alpha.toDouble())

@OptIn(ExperimentalForeignApi::class)
private fun hasGlass(): Boolean =
    NSProcessInfo.processInfo.isOperatingSystemAtLeastVersion(
        cValue<NSOperatingSystemVersion> { majorVersion = FIRST_IOS_WITH_GLASS },
    )
