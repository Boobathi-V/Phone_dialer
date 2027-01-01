package com.scalablesis.dialer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scalablesis.dialer.ui.theme.InterFontFamily
import com.scalablesis.dialer.ui.theme.SisMotion
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme

/**
 * Balanced frosted control tile for the in-call action grid.
 * Selected toggles use SIS blue tint and clear active border/icon state.
 */
@Composable
fun SisCallControlTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
) {
    val palette = SisTheme.palette
    val reducedMotion = SisTheme.reducedMotion
    val source = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(20.dp)

    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> palette.glassSurface.copy(alpha = 0.42f)
            selected -> palette.selectedTint
            else -> palette.glassElevated
        },
        animationSpec = SisMotion.smallStateSpec(reducedMotion),
        label = "callCtrlBg",
    )
    val rim by animateColorAsState(
        targetValue = when {
            !enabled -> palette.glassEdge.copy(alpha = 0.4f)
            selected -> palette.selectedBorder
            else -> palette.glassEdge
        },
        animationSpec = SisMotion.smallStateSpec(reducedMotion),
        label = "callCtrlRim",
    )
    val fg by animateColorAsState(
        targetValue = when {
            !enabled -> palette.textDim
            selected -> palette.skyBlue
            else -> palette.textPrimary
        },
        animationSpec = SisMotion.smallStateSpec(reducedMotion),
        label = "callCtrlFg",
    )

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .shadow(
                elevation = if (enabled && !selected) 8.dp else 0.dp,
                shape = shape,
                ambientColor = palette.shadowSlate,
                spotColor = palette.shadowBlue,
            )
            .clip(shape)
            .background(bg, shape)
            .border(width = if (selected) 1.5.dp else 1.dp, color = rim, shape = shape)
            .sisPressFeedback(source, enabled = enabled)
            .clickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                if (selected) {
                    stateDescription = "On"
                }
            }
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(23.dp),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Reusable empty / permission / unavailable fallback card in SIS glass style.
 */
@Composable
fun SisFallbackCard(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    chipText: String? = null,
    chipTone: SisChipTone = SisChipTone.INFO,
) {
    val palette = SisTheme.palette
    SisGlassPanel(
        modifier = modifier.fillMaxWidth(),
        shape = SisShapes.Panel,
        cornerRadius = 24.dp,
        elevated = false,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(palette.selectedTint, RoundedCornerShape(16.dp))
                    .border(1.dp, palette.selectedBorder, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.skyBlue,
                    modifier = Modifier.size(24.dp),
                )
            }
            if (chipText != null) {
                SisStatusChip(text = chipText, tone = chipTone)
            }
            Text(
                text = title,
                style = SisTextStyles.SectionTitle.copy(fontSize = 17.sp),
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = body,
                style = SisTextStyles.Body,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
            )
            if (actionText != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                SisPillButton(
                    text = actionText,
                    onClick = onAction,
                    style = SisButtonStyle.PRIMARY_BLUE,
                    height = 46.dp,
                )
            }
        }
    }
}
