package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.readValue
import kotlinx.cinterop.usePinned
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.NSDirectionalEdgeInsetsZero
import platform.UIKit.UIImage
import platform.UIKit.UIImageRenderingMode
import platform.UIKit.accessibilityLabel
import kotlin.math.roundToInt

private val AnimalSize = 31.dp

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal actual fun ProfileButton(
    profile: Profile,
    onSwitchProfile: () -> Unit,
    opacity: Float,
) {
    val currentOnSwitch by rememberUpdatedState(onSwitchProfile)
    val painter = painterResource(profile.animal.picture)
    val density = LocalDensity.current
    val animal = remember(painter, density) { painter.toUIImage(density) }
    UIKitView(
        factory = { glassButton { currentOnSwitch() } },
        update = {
            it.configuration =
                animalStyle(animal)
            it.accessibilityLabel = profile.buttonLabel
            it.alpha = opacity.toDouble()
        },
        modifier = Modifier.size(ProfileButtonSize),
        properties = UIKitInteropProperties(isNativeAccessibilityEnabled = true, placedAsOverlay = true),
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun animalStyle(animal: UIImage?) =
    glassButtonStyle(animal).apply { contentInsets = NSDirectionalEdgeInsetsZero.readValue() }

/** Apple's buttons cannot show what Compose draws, except as a picture. */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun Painter.toUIImage(density: Density): UIImage? {
    val pixels = with(density) { AnimalSize.toPx() }.roundToInt()
    val bitmap = ImageBitmap(pixels, pixels)
    val size = Size(pixels.toFloat(), pixels.toFloat())
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(bitmap), size) { draw(size) }
    val png = Image.makeFromBitmap(bitmap.asSkiaBitmap()).encodeToData()?.bytes ?: return null
    val data = png.usePinned { NSData.create(bytes = it.addressOf(0), length = png.size.toULong()) }
    return UIImage
        .imageWithData(data, scale = density.density.toDouble())
        ?.imageWithRenderingMode(UIImageRenderingMode.UIImageRenderingModeAlwaysOriginal)
}
