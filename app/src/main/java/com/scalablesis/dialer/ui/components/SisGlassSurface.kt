package com.scalablesis.dialer.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.scalablesis.dialer.ui.theme.SisMotion
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisTheme

/**
 * Two static brushes shared by a row's draws. They leave text and photos sharp.
 * Keep scrolling rows free of hardware shadows, offscreen blur and bitmap copies.
 */
private fun Modifier.frostedSurface(
    shape: Shape, fill: Color, edge: Color, dark: Boolean, radius: Dp,
): Modifier = clip(shape).drawWithCache {
    val glaze = Brush.linearGradient(
        colors = listOf(
            if (dark) Color(0xE42A3B57) else Color(0xEBFFFFFF),
            fill,
            if (dark) Color(0xBF17243F) else Color(0x8FF4FAFF)
        ),
        start = Offset.Zero,
        end = Offset(size.width * 0.88f, size.height),
    )
    val rim = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (dark) .34f else 1f),
            edge,
            if (dark) Color(0x354F9CC6) else Color(0x568AC3E6),
        )
    )
    val line = 1.dp.toPx()
    val half = line / 2
    val cr = (radius.toPx().coerceAtMost(size.minDimension / 2) - half).coerceAtLeast(0f)
    val bounds = Size((size.width - line).coerceAtLeast(0f), (size.height - line).coerceAtLeast(0f))
    val stroke = Stroke(width = line)
    onDrawBehind {
        drawRect(brush = glaze)
        drawRoundRect(brush = rim, topLeft = Offset(half, half), size = bounds,
            cornerRadius = CornerRadius(cr), style = stroke)
    }
}

@Composable
fun SisGlassListRow(content: @Composable BoxScope.() -> Unit) {
    val palette = SisTheme.palette
    Box(
        modifier = Modifier.frostedSurface(
            SisShapes.CompactCard, palette.glassSurface, palette.glassEdge, palette.isDark, 18.dp,
        ),
        content = content,
    )
}

@Composable
fun SisGlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = SisShapes.CompactCard,
    cornerRadius: Dp = 18.dp,
    elevated: Boolean = false,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = SisTheme.palette
    val fill = backgroundColor ?: if (elevated) palette.glassElevated else palette.glassSurface
    val rim = borderColor ?: palette.glassEdge
    val base = if (elevated) modifier.shadow(
        elevation = 8.dp, shape = shape, clip = false,
        ambientColor = palette.shadowSlate, spotColor = palette.shadowBlue,
    ) else modifier
    Box(
        modifier = if (backgroundColor == null) {
            base.frostedSurface(shape, fill, rim, palette.isDark, cornerRadius)
        } else base.clip(shape).background(fill).border(1.dp, rim, shape),
        content = content,
    )
}

/**
 * Tactile SIS press animation:
 * Scales to 0.96 over 90ms with shallow inset shadow, then springs back smoothly.
 * Respects reduced motion and never delays click callbacks.
 */
@Composable
fun Modifier.sisPressFeedback(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = SisMotion.PressScale,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = SisTheme.reducedMotion
    val palette = SisTheme.palette

    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed && !reducedMotion) pressedScale else 1f,
        animationSpec = if (pressed) {
            tween(durationMillis = if (reducedMotion) 0 else SisMotion.PressDownMs)
        } else {
            SisMotion.smallStateSpec(reducedMotion)
        },
        label = "sisPressScale",
    )

    val insetAlpha by animateFloatAsState(
        targetValue = if (enabled && pressed) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else SisMotion.PressDownMs),
        label = "sisPressInset",
    )

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            translationY = if (enabled && pressed && !reducedMotion) 1.5.dp.toPx() else 0f
        }
        .drawWithContent {
            drawContent()
            if (insetAlpha > 0.01f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to palette.insetShadowDark.copy(alpha = 0.25f * insetAlpha),
                        0.28f to Color.Transparent,
                        1.0f to palette.insetShadowLight.copy(alpha = 0.08f * insetAlpha),
                    ),
                )
            }
        }
}

/**
 * Draws a subtle inset-bevel rim (used for search field & segmented pill track).
 */
fun Modifier.sisInsetSurface(
    cornerRadius: Dp,
    backgroundColor: Color,
    borderColor: Color,
    insetDark: Color,
    insetLight: Color,
    focusRingColor: Color? = null,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .drawBehind {
            if (focusRingColor != null) {
                val ringSpread = 3.dp.toPx()
                drawRoundRect(
                    color = focusRingColor,
                    topLeft = Offset(-ringSpread, -ringSpread),
                    size = Size(size.width + ringSpread * 2, size.height + ringSpread * 2),
                    cornerRadius = CornerRadius((cornerRadius + 3.dp).toPx()),
                )
            }
        }
        .clip(shape)
        .background(backgroundColor, shape)
        .drawWithContent {
            drawContent()
            val cr = CornerRadius(cornerRadius.toPx())
            // Top/left recessed inner shadow
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.0f to insetDark.copy(alpha = 0.55f),
                    0.22f to Color.Transparent,
                    0.85f to Color.Transparent,
                    1.0f to insetLight.copy(alpha = 0.45f),
                ),
                cornerRadius = cr,
            )
            // Outer rim border
            drawRoundRect(
                color = borderColor,
                cornerRadius = cr,
                style = Stroke(width = 1.dp.toPx()),
            )
        }
}

@Composable
fun sisClickable(
    enabled: Boolean = true,
    role: Role = Role.Button,
    onClickLabel: String? = null,
    onClick: () -> Unit,
): Pair<MutableInteractionSource, Modifier> {
    val source = remember { MutableInteractionSource() }
    val mod = Modifier.clickable(
        interactionSource = source,
        indication = null,
        enabled = enabled,
        onClickLabel = onClickLabel,
        role = role,
        onClick = onClick,
    )
    return source to mod
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun sisCombinedClickable(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    onLongClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
): Pair<MutableInteractionSource, Modifier> {
    val source = remember { MutableInteractionSource() }
    val mod = Modifier.combinedClickable(
        interactionSource = source,
        indication = null,
        enabled = enabled,
        onClickLabel = onClickLabel,
        onLongClickLabel = onLongClickLabel,
        role = Role.Button,
        onLongClick = onLongClick,
        onClick = onClick,
    )
    return source to mod
}
