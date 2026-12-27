package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private const val HEART =
    "M12 20.5 C5.5 14.8 3 12 3 8.6 C3 6 5 4 7.6 4 C9.4 4 11 5 12 6.5 C13 5 14.6 4 16.4 4 " +
        "C19 4 21 6 21 8.6 C21 12 18.5 14.8 12 20.5 Z"

internal val FilledHeart = heart(fill = SolidColor(Color.Black))
internal val OutlinedHeart = heart(fill = null)

private fun heart(fill: SolidColor?): ImageVector =
    ImageVector
        .Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(addPathNodes(HEART), fill = fill, stroke = SolidColor(Color.Black), strokeLineWidth = 2f)
        .build()
