package com.scalablesis.dialer.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.scalablesis.dialer.ui.theme.SisTheme

/**
 * Draws the Scalable SIS atmospheric canvas once and reuses it across scroll & call updates.
 * Three feathered radial color fields:
 * - Sky blue (#87CEEB) upper left
 * - Plum (#DDA0DD) center right
 * - Pink (#FFB6C1) lower right
 * Source opacity: 42% light / 18% dark, gently softened on narrow screens to protect contrast.
 * Kept intentionally static during calls and scrolling.
 */
@Composable
fun SisAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = SisTheme.palette

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isNarrow = maxWidth <= 380.dp
        val effectiveOpacity = if (palette.isDark) {
            if (isNarrow) 0.19f else 0.23f
        } else {
            if (isNarrow) 0.44f else 0.49f
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val base = maxOf(w, h)

                    val skyCenter = Offset(x = w * 0.14f, y = h * 0.08f)
                    val skyRadius = base * 0.62f
                    val skyBrush = Brush.radialGradient(
                        0.0f to palette.orbSky.copy(alpha = effectiveOpacity),
                        0.45f to palette.orbSky.copy(alpha = effectiveOpacity * 0.55f),
                        0.75f to palette.orbSky.copy(alpha = effectiveOpacity * 0.16f),
                        1.0f to Color.Transparent,
                        center = skyCenter,
                        radius = skyRadius,
                    )

                    val plumCenter = Offset(x = w * 0.86f, y = h * 0.44f)
                    val plumRadius = base * 0.54f
                    val plumBrush = Brush.radialGradient(
                        0.0f to palette.orbPlum.copy(alpha = effectiveOpacity * 0.92f),
                        0.45f to palette.orbPlum.copy(alpha = effectiveOpacity * 0.48f),
                        0.78f to palette.orbPlum.copy(alpha = effectiveOpacity * 0.12f),
                        1.0f to Color.Transparent,
                        center = plumCenter,
                        radius = plumRadius,
                    )

                    val pinkCenter = Offset(x = w * 0.82f, y = h * 0.94f)
                    val pinkRadius = base * 0.64f
                    val pinkBrush = Brush.radialGradient(
                        0.0f to palette.orbPink.copy(alpha = effectiveOpacity),
                        0.45f to palette.orbPink.copy(alpha = effectiveOpacity * 0.52f),
                        0.78f to palette.orbPink.copy(alpha = effectiveOpacity * 0.14f),
                        1.0f to Color.Transparent,
                        center = pinkCenter,
                        radius = pinkRadius,
                    )

                    onDrawBehind {
                        drawRect(color = palette.canvas)
                        drawCircle(brush = skyBrush, radius = skyRadius, center = skyCenter)
                        drawCircle(brush = plumBrush, radius = plumRadius, center = plumCenter)
                        drawCircle(brush = pinkBrush, radius = pinkRadius, center = pinkCenter)
                    }
                },
            content = content,
        )
    }
}
