package com.scalablesis.dialer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.InterFontFamily
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisSpacing
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme

enum class SisButtonStyle {
    PRIMARY_BLUE,
    CALL_GREEN,
    DANGER_ROSE,
    GLASS_SECONDARY,
}

/**
 * Tactile pill button recreating .btn-primary, .btn-danger, call-green, and .btn-secondary.
 * Includes a subtle dark text shadow on gradients so white labels remain crisp and readable
 * across the entire gradient sweep.
 */
@Composable
fun SisPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: SisButtonStyle = SisButtonStyle.PRIMARY_BLUE,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    contentDescription: String? = null,
) {
    val palette = SisTheme.palette
    val interactionSource = remember { MutableInteractionSource() }
    val shape = SisShapes.Pill

    val brush: Brush
    val fgColor: Color
    val topRim: Color
    val bottomRim: Color
    val shadowColor: Color
    val labelShadow: Shadow?

    when (style) {
        SisButtonStyle.PRIMARY_BLUE -> {
            brush = Brush.linearGradient(
                0.0f to palette.primaryGradStart,
                0.55f to palette.primaryGradEnd,
                1.0f to palette.skyBlueDeep,
            )
            fgColor = Color.White
            topRim = Color.White.copy(alpha = 0.55f)
            bottomRim = palette.primaryBorderBottom
            shadowColor = palette.primaryGradEnd.copy(alpha = 0.34f)
            labelShadow = Shadow(Color(0x55032B45), Offset(0f, 1.5f), 4f)
        }

        SisButtonStyle.CALL_GREEN -> {
            brush = Brush.linearGradient(
                0.0f to palette.callGradStart,
                1.0f to palette.callGradEnd,
            )
            fgColor = Color.White
            topRim = Color.White.copy(alpha = 0.48f)
            bottomRim = Color(0xCC14532D)
            shadowColor = palette.callGradEnd.copy(alpha = 0.36f)
            labelShadow = Shadow(Color(0x550A351B), Offset(0f, 1.5f), 4f)
        }

        SisButtonStyle.DANGER_ROSE -> {
            brush = Brush.linearGradient(
                0.0f to palette.dangerGradStart,
                0.58f to palette.dangerGradEnd,
                1.0f to Color(0xFFBE123C),
            )
            fgColor = Color.White
            topRim = Color.White.copy(alpha = 0.45f)
            bottomRim = palette.dangerBorderBottom
            shadowColor = palette.dangerGradEnd.copy(alpha = 0.34f)
            labelShadow = Shadow(Color(0x554C0519), Offset(0f, 1.5f), 4f)
        }

        SisButtonStyle.GLASS_SECONDARY -> {
            brush = Brush.verticalGradient(listOf(palette.glassElevated, palette.glassSurface))
            fgColor = palette.textPrimary
            topRim = palette.topHighlight
            bottomRim = palette.glassEdge
            shadowColor = palette.shadowSlate
            labelShadow = null
        }
    }

    val effectiveAlpha = if (enabled) 1f else 0.55f

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = height, minWidth = SisSpacing.TouchTargetMin)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor,
            )
            .clip(shape)
            .background(brush = brush, shape = shape, alpha = effectiveAlpha)
            .border(width = 1.dp, color = bottomRim.copy(alpha = bottomRim.alpha * effectiveAlpha), shape = shape)
            .drawWithContent {
                drawContent()
                drawLine(
                    brush = Brush.horizontalGradient(
                        0.0f to Color.Transparent,
                        0.2f to topRim,
                        0.8f to topRim,
                        1.0f to Color.Transparent,
                    ),
                    start = Offset(size.height * 0.45f, 1.2.dp.toPx()),
                    end = Offset(size.width - size.height * 0.45f, 1.2.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }
            .sisPressFeedback(interactionSource = interactionSource, enabled = enabled)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fgColor.copy(alpha = effectiveAlpha),
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = fgColor.copy(alpha = effectiveAlpha),
                    shadow = labelShadow,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Header square glass control (48dp touch target, 40dp visual box with 12dp radius),
 * mirroring Topbar.jsx hamburger & theme toggle buttons.
 */
@Composable
fun SisHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color? = null,
) {
    val palette = SisTheme.palette
    val source = remember { MutableInteractionSource() }
    val tint = iconTint ?: palette.textSecondary

    Box(
        modifier = modifier
            .size(SisSpacing.TouchTargetMin)
            .clip(SisShapes.HeaderControl)
            .clickable(
                interactionSource = source,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        SisGlassPanel(
            shape = SisShapes.HeaderControl,
            cornerRadius = 12.dp,
            elevated = false,
            modifier = Modifier
                .size(40.dp)
                .sisPressFeedback(source),
        ) {
            Box(modifier = Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

/**
 * 60dp frosted top header matching mobile Topbar.jsx overrides in index.css.
 */
@Composable
fun SisFrostedTopBar(
    title: String,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector = SisIcons.Menu,
    navigationDescription: String = "Open menu",
    onNavigationClick: () -> Unit,
    trailingContent: @Composable (() -> Unit)? = null,
) {
    val palette = SisTheme.palette

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.glassSurface)
            .drawWithContent {
                drawContent()
                drawLine(
                    color = palette.glassEdge,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(SisSpacing.HeaderHeight)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SisHeaderIconButton(
                icon = navigationIcon,
                contentDescription = navigationDescription,
                onClick = onNavigationClick,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = SisTextStyles.HeaderTitle,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (trailingContent != null) {
                trailingContent()
                Spacer(modifier = Modifier.width(4.dp))
            }
            SisHeaderIconButton(
                icon = if (palette.isDark) SisIcons.Sun else SisIcons.Moon,
                contentDescription = if (palette.isDark) "Switch to light theme" else "Switch to dark theme",
                iconTint = if (palette.isDark) Color(0xFFFBBF24) else palette.textSecondary,
                onClick = onToggleTheme,
            )
        }
    }
}

/**
 * Circular floating quick action button (used for keypad Backspace, InCall End/Answer circles, etc.)
 */
@Composable
fun SisRoundActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    style: SisButtonStyle = SisButtonStyle.GLASS_SECONDARY,
    enabled: Boolean = true,
) {
    val palette = SisTheme.palette
    val source = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(percent = 50)
    val brush: Brush
    val fg: Color
    val rim: Color
    val shadowColor: Color

    when (style) {
        SisButtonStyle.PRIMARY_BLUE -> {
            brush = Brush.linearGradient(listOf(palette.primaryGradStart, palette.primaryGradEnd))
            fg = Color.White
            rim = Color.White.copy(alpha = 0.45f)
            shadowColor = palette.primaryGradEnd.copy(alpha = 0.34f)
        }
        SisButtonStyle.CALL_GREEN -> {
            brush = Brush.linearGradient(listOf(palette.callGradStart, palette.callGradEnd))
            fg = Color.White
            rim = Color.White.copy(alpha = 0.45f)
            shadowColor = palette.callGradEnd.copy(alpha = 0.36f)
        }
        SisButtonStyle.DANGER_ROSE -> {
            brush = Brush.linearGradient(listOf(palette.dangerGradStart, palette.dangerGradEnd))
            fg = Color.White
            rim = Color.White.copy(alpha = 0.45f)
            shadowColor = palette.dangerGradEnd.copy(alpha = 0.36f)
        }
        SisButtonStyle.GLASS_SECONDARY -> {
            brush = Brush.verticalGradient(listOf(palette.glassElevated, palette.glassSurface))
            fg = palette.textPrimary
            rim = palette.glassEdge
            shadowColor = palette.shadowSlate
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor,
            )
            .clip(shape)
            .background(brush, shape, alpha = if (enabled) 1f else 0.5f)
            .border(1.dp, rim, shape)
            .sisPressFeedback(source, enabled = enabled)
            .clickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = fg.copy(alpha = if (enabled) 1f else 0.5f),
            modifier = Modifier.size(size * 0.42f),
        )
    }
}
