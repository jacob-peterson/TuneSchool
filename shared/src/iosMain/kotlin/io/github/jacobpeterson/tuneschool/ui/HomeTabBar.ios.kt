package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.CValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import platform.CoreGraphics.CGRectZero
import platform.UIKit.UIEdgeInsets
import platform.UIKit.UIImage
import platform.UIKit.UITabBar
import platform.UIKit.UITabBarDelegateProtocol
import platform.UIKit.UITabBarItem
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.safeAreaInsets
import platform.darwin.NSObject

private val BarHeight = 49.dp

/** Apple's own tab bar, which is made of glass from iOS 26 and blurs what is behind it before that. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal actual fun HomeTabBar(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    opacity: () -> Float,
) {
    val currentOnSelect by rememberUpdatedState(onSelect)
    val taps = remember { TabTaps { currentOnSelect(it) } }
    val color = MaterialTheme.colorScheme.primary.toUIColor()
    val belowBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    UIKitView(
        factory = {
            BottomTabBar().apply {
                overrideUserInterfaceStyle = UIUserInterfaceStyle.UIUserInterfaceStyleDark
                setItems(HomeTab.entries.map { it.toItem() })
                delegate = taps
            }
        },
        update = {
            it.tintColor = color
            it.selectedItem = it.items?.get(selected.ordinal) as UITabBarItem?
            it.alpha = opacity().toDouble()
        },
        modifier = Modifier.fillMaxWidth().height(BarHeight + belowBar),
        properties =
            UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                isNativeAccessibilityEnabled = true,
                placedAsOverlay = true,
            ),
    )
}

/** Compose hides the safe area from the views inside it, which would put the tabs under the home indicator. */
@OptIn(ExperimentalForeignApi::class)
private class BottomTabBar : UITabBar(frame = CGRectZero.readValue()) {
    override fun safeAreaInsets(): CValue<UIEdgeInsets> = window?.safeAreaInsets ?: super.safeAreaInsets()
}

private class TabTaps(
    private val onSelect: (HomeTab) -> Unit,
) : NSObject(),
    UITabBarDelegateProtocol {
    override fun tabBar(
        tabBar: UITabBar,
        didSelectItem: UITabBarItem,
    ) = onSelect(HomeTab.entries[didSelectItem.tag.toInt()])
}

private fun HomeTab.toItem() = UITabBarItem(name, UIImage.systemImageNamed(symbol), ordinal.toLong())

/** The name of Apple's own icon for this tab. */
private val HomeTab.symbol: String
    get() =
        when (this) {
            HomeTab.Songs -> "music.note"
            HomeTab.Lessons -> "graduationcap.fill"
        }
