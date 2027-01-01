package com.scalablesis.dialer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.SisMotion
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme

/**
 * SIS inset search field mirroring .form-input with 16dp radius,
 * recessed top inner shadow, sky-blue focus ring, clear button, and optional voice search.
 */
@Composable
fun SisSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onVoiceSearchClick: (() -> Unit)? = null,
    onSearchAction: (() -> Unit)? = null,
) {
    val palette = SisTheme.palette
    val reducedMotion = SisTheme.reducedMotion
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()

    val bg by animateColorAsState(
        targetValue = if (focused) palette.searchFocusedBg else palette.searchBg,
        animationSpec = SisMotion.smallStateSpec(reducedMotion),
        label = "searchBg",
    )
    val border by animateColorAsState(
        targetValue = if (focused) palette.skyBlue else palette.glassEdge,
        animationSpec = SisMotion.smallStateSpec(reducedMotion),
        label = "searchBorder",
    )
    val ringColor = if (focused) palette.skyBlue.copy(alpha = 0.22f) else null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .sisInsetSurface(
                cornerRadius = 16.dp,
                backgroundColor = bg,
                borderColor = border,
                insetDark = palette.insetShadowDark,
                insetLight = palette.insetShadowLight,
                focusRingColor = ringColor,
            )
            .padding(start = 14.dp, end = 4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = SisIcons.Search,
                contentDescription = null,
                tint = if (focused) palette.skyBlue else palette.textMuted,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = SisTextStyles.Body,
                        color = palette.textDim,
                        maxLines = 1,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    interactionSource = interactionSource,
                    textStyle = SisTextStyles.Body.copy(color = palette.textPrimary),
                    cursorBrush = SolidColor(palette.skyBlue),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchAction?.invoke() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (value.isNotEmpty()) {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = SisIcons.X,
                        contentDescription = "Clear search",
                        tint = palette.textMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            } else if (onVoiceSearchClick != null) {
                IconButton(
                    onClick = onVoiceSearchClick,
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = SisIcons.Mic,
                        contentDescription = "Voice search",
                        tint = palette.skyBlue,
                        modifier = Modifier.size(19.dp),
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(10.dp))
            }
        }
    }
}
