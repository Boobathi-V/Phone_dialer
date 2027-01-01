package com.scalablesis.dialer.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme

/**
 * Tactile frosted keypad key with specular top highlight, thin glass rim,
 * pressed scale (0.96 over 90ms) and shallow inset shadow.
 * Does NOT apply a separate live blur per key for smooth performance.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SisKeypadKey(
    digit: String,
    letters: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    showVoicemailIcon: Boolean = false,
    keyHeight: Dp = 64.dp,
    a11yLabel: String = digit,
) {
    val palette = SisTheme.palette
    val source = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .height(keyHeight)
            .shadow(
                elevation = 7.dp,
                shape = shape,
                ambientColor = palette.shadowSlate,
                spotColor = palette.shadowBlue,
            )
            .clip(shape)
            .background(palette.glassElevated, shape)
            .border(1.dp, palette.glassEdge, shape)
            .drawWithContent {
                drawContent()
                drawLine(
                    brush = Brush.horizontalGradient(
                        0.0f to Color.Transparent,
                        0.15f to palette.topHighlight.copy(alpha = if (palette.isDark) 0.30f else 0.95f),
                        0.85f to palette.topHighlight.copy(alpha = if (palette.isDark) 0.30f else 0.95f),
                        1.0f to Color.Transparent,
                    ),
                    start = Offset(14.dp.toPx(), 1.2.dp.toPx()),
                    end = Offset(size.width - 14.dp.toPx(), 1.2.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }
            .sisPressFeedback(source, pressedScale = 0.96f)
            .combinedClickable(
                interactionSource = source,
                indication = null,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics { contentDescription = a11yLabel },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = digit,
                style = SisTextStyles.KeypadDigit,
                color = palette.textPrimary,
            )
            if (showVoicemailIcon) {
                Icon(
                    imageVector = SisIcons.Voicemail,
                    contentDescription = null,
                    tint = palette.textMuted,
                    modifier = Modifier.size(13.dp),
                )
            } else if (letters.isNotEmpty()) {
                Text(
                    text = letters,
                    style = SisTextStyles.KeypadLetters,
                    color = palette.textMuted,
                )
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
