package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.ui.graphics.Color
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.cValue
import platform.Foundation.NSOperatingSystemVersion
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIAction
import platform.UIKit.UIBlurEffect
import platform.UIKit.UIBlurEffectStyle
import platform.UIKit.UIButton
import platform.UIKit.UIButtonConfiguration
import platform.UIKit.UIButtonConfigurationCornerStyleCapsule
import platform.UIKit.UIButtonTypeSystem
import platform.UIKit.UIColor
import platform.UIKit.UIControlEventTouchUpInside
import platform.UIKit.UIGlassEffect
import platform.UIKit.UIGlassEffectStyle
import platform.UIKit.UIImage
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIVisualEffect

private const val FIRST_IOS_WITH_GLASS = 26L

internal fun glassButton(onTap: () -> Unit): UIButton =
    UIButton.buttonWithType(UIButtonTypeSystem).apply {
        overrideUserInterfaceStyle = UIUserInterfaceStyle.UIUserInterfaceStyleDark
        addAction(UIAction.actionWithHandler { onTap() }, forControlEvents = UIControlEventTouchUpInside)
    }

/** A round button with an [image] on glass, or on gray before iOS has glass. */
internal fun glassButtonStyle(image: UIImage?): UIButtonConfiguration {
    val style =
        if (hasGlass()) {
            UIButtonConfiguration.glassButtonConfiguration()
        } else {
            UIButtonConfiguration.grayButtonConfiguration()
        }
    style.image = image
    style.cornerStyle = UIButtonConfigurationCornerStyleCapsule
    return style
}

/** Glass that reacts to touch, or a blur before iOS has glass. */
internal fun glassEffect(): UIVisualEffect =
    if (hasGlass()) {
        UIGlassEffect.effectWithStyle(UIGlassEffectStyle.UIGlassEffectStyleRegular).apply { interactive = true }
    } else {
        UIBlurEffect.effectWithStyle(UIBlurEffectStyle.UIBlurEffectStyleSystemThinMaterialDark)
    }

internal fun Color.toUIColor() =
    UIColor(red = red.toDouble(), green = green.toDouble(), blue = blue.toDouble(), alpha = alpha.toDouble())

@OptIn(ExperimentalForeignApi::class)
private fun hasGlass(): Boolean =
    NSProcessInfo.processInfo.isOperatingSystemAtLeastVersion(
        cValue<NSOperatingSystemVersion> { majorVersion = FIRST_IOS_WITH_GLASS },
    )
