package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectInset
import platform.UIKit.UIAction
import platform.UIKit.UIControlEventEditingChanged
import platform.UIKit.UIControlEventEditingDidEndOnExit
import platform.UIKit.UIReturnKeyType
import platform.UIKit.UITextAutocorrectionType
import platform.UIKit.UITextField
import platform.UIKit.UITextFieldViewMode
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIVisualEffectView

private val FieldHeight = 48.dp
private const val SIDE_PADDING = 18.0

/** Apple's own text field on glass. Glass blurs all that Compose draws under it, so the text has to be Apple's too. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal actual fun SearchField(
    search: TextFieldState,
    modifier: Modifier,
) {
    val text = search.text.toString()
    val color = MaterialTheme.colorScheme.primary.toUIColor()
    UIKitView(
        factory = { GlassField(onChange = search::setTextAndPlaceCursorAtEnd) },
        update = {
            it.tintColor = color
            it.show(text)
        },
        modifier = modifier.height(FieldHeight),
        properties =
            UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                isNativeAccessibilityEnabled = true,
                placedAsOverlay = true,
            ),
    )
}

@OptIn(ExperimentalForeignApi::class)
private class GlassField(
    onChange: (String) -> Unit,
) : UIVisualEffectView(effect = glassEffect()) {
    private val field =
        UITextField().apply {
            placeholder = SEARCH_HINT
            autocorrectionType = UITextAutocorrectionType.UITextAutocorrectionTypeNo
            returnKeyType = UIReturnKeyType.UIReturnKeySearch
            clearButtonMode = UITextFieldViewMode.UITextFieldViewModeAlways
        }

    init {
        overrideUserInterfaceStyle = UIUserInterfaceStyle.UIUserInterfaceStyleDark
        clipsToBounds = true
        contentView.addSubview(field)
        field.addAction(
            UIAction.actionWithHandler { onChange(field.text.orEmpty()) },
            forControlEvents = UIControlEventEditingChanged,
        )
        field.addAction(
            UIAction.actionWithHandler { field.resignFirstResponder() },
            forControlEvents = UIControlEventEditingDidEndOnExit,
        )
    }

    fun show(text: String) {
        if (field.text != text) field.text = text
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        layer.cornerRadius = bounds.useContents { size.height } / 2
        field.setFrame(CGRectInset(bounds, SIDE_PADDING, 0.0))
    }
}
