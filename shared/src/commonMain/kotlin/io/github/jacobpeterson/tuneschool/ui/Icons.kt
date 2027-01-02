package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private const val HEART =
    "M12 20.5 C5.5 14.8 3 12 3 8.6 C3 6 5 4 7.6 4 C9.4 4 11 5 12 6.5 C13 5 14.6 4 16.4 4 " +
        "C19 4 21 6 21 8.6 C21 12 18.5 14.8 12 20.5 Z"

// The paths below are from Google's Material Icons, under the Apache License 2.0.
private const val BACK = "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"
private const val PLAY = "M8 5v14l11-7z"
private const val PAUSE = "M6 19h4V5H6v14z M14 5v14h4V5h-4z"
private const val START_OVER =
    "M12 5V1L7 6l5 5V7c3.31 0 6 2.69 6 6s-2.69 6-6 6-6-2.69-6-6H4c0 4.42 3.58 8 8 8s8-3.58 8-8-3.58-8-8-8z"
private const val ADD = "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"
private const val RECORD = "M12 5a7 7 0 1 0 0 14a7 7 0 1 0 0-14z"
private const val STOP = "M6 6h12v12H6z"
private const val CHECK = "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"
private const val DELETE =
    "M6 19c0 1.1 .9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12z M19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"
private const val MORE =
    "M12 8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2z M12 10c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z " +
        "M12 16c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z"
private const val STAR =
    "M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"
private const val FILTER = "M10 18h4v-2h-4v2z M3 6v2h18V6H3z M6 13h12v-2H6v2z"
private const val MICROPHONE =
    "M12 14c1.66 0 2.99-1.34 2.99-3L15 5c0-1.66-1.34-3-3-3S9 3.34 9 5v6c0 1.66 1.34 3 3 3z " +
        "M17.3 11c0 3-2.54 5.1-5.3 5.1S6.7 14 6.7 11H5c0 3.41 2.72 6.23 6 6.72V21h2v-3.28c3.28-.48 6-3.3 6-6.72h-1.7z"
private const val SETTINGS =
    "M19.14 12.94c.04-.3 .06-.61 .06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14 .23-.41 .12-.61l-1.92-3.32" +
        "c-.12-.22-.37-.29-.59-.22l-2.39 .96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84" +
        "c-.24 0-.43 .17-.47 .41l-.36 2.54c-.59 .24-1.13 .57-1.62 .94l-2.39-.96c-.22-.08-.47 0-.59 .22L2.74 8.87" +
        "c-.12 .21-.08 .47 .12 .61l2.03 1.58c-.05 .3-.09 .63-.09 .94s.02 .64 .07 .94l-2.03 1.58" +
        "c-.18 .14-.23 .41-.12 .61l1.92 3.32c.12 .22 .37 .29 .59 .22l2.39-.96c.5 .38 1.03 .7 1.62 .94l.36 2.54" +
        "c.05 .24 .24 .41 .48 .41h3.84c.24 0 .44-.17 .47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39 .96" +
        "c.22 .08 .47 0 .59-.22l1.92-3.32c.12-.22 .07-.47-.12-.61l-2.01-1.58z" +
        "M12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"

private const val LOCK =
    "M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1 .9 2 2 2h12c1.1 0 2-.9 2-2V10" +
        "c0-1.1-.9-2-2-2z M9 8V6c0-1.66 1.34-3 3-3s3 1.34 3 3v2z"
private const val MUSIC_NOTE =
    "M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z"
private const val SCHOOL = "M5 13.18v4L12 21l7-3.82v-4L12 17l-7-3.82z M12 3L1 9l11 6 9-4.91V17h2V9L12 3z"

private val Ink = SolidColor(Color.Black)

internal object Icons {
    val FilledHeart = icon(HEART, stroke = Ink)
    val OutlinedHeart = icon(HEART, fill = null, stroke = Ink)
    val Back = icon(BACK)
    val Play = icon(PLAY)
    val Pause = icon(PAUSE)
    val StartOver = icon(START_OVER)
    val Add = icon(ADD)
    val Record = icon(RECORD)
    val Stop = icon(STOP)
    val Check = icon(CHECK)
    val Delete = icon(DELETE)
    val More = icon(MORE)
    val Filter = icon(FILTER)
    val Microphone = icon(MICROPHONE)
    val Star = icon(STAR)
    val Settings = icon(SETTINGS)
    val Lock = icon(LOCK)
    val MusicNote = icon(MUSIC_NOTE)
    val School = icon(SCHOOL)
}

private fun icon(
    path: String,
    fill: SolidColor? = Ink,
    stroke: SolidColor? = null,
): ImageVector =
    ImageVector
        .Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(addPathNodes(path), fill = fill, stroke = stroke, strokeLineWidth = 2f)
        .build()
