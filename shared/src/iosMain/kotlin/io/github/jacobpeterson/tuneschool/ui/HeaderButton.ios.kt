package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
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
import platform.UIKit.UIColor
import platform.UIKit.UIImage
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
) {
    val currentOnClick by rememberUpdatedState(onClick)
    UIKitView(
        factory = { glassButton(action.symbol, label) { currentOnClick() } },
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
        }

private fun glassButton(
    symbol: String,
    label: String,
    onClick: () -> Unit,
): UIButton {
    val style =
        if (hasGlass()) {
            UIButtonConfiguration.glassButtonConfiguration()
        } else {
            UIButtonConfiguration
                .grayButtonConfiguration()
        }
    style.image = UIImage.systemImageNamed(symbol)
    style.baseForegroundColor = UIColor.whiteColor
    style.cornerStyle = UIButtonConfigurationCornerStyleCapsule
    return UIButton.buttonWithConfiguration(style, primaryAction = UIAction.actionWithHandler { onClick() }).apply {
        overrideUserInterfaceStyle = UIUserInterfaceStyle.UIUserInterfaceStyleDark
        accessibilityLabel = label
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun hasGlass(): Boolean =
    NSProcessInfo.processInfo.isOperatingSystemAtLeastVersion(
        cValue<NSOperatingSystemVersion> { majorVersion = FIRST_IOS_WITH_GLASS },
    )
