package com.scalablesis.dialer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scalablesis.dialer.ui.theme.InterFontFamily
import com.scalablesis.dialer.ui.theme.SisMotion
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisTheme

/**
 * Recreates SIS .pill-tab-bar / .pill-tab-item:
 * Recessed rounded track with an elevated white (light) or lighter navy (dark) active capsule.
 * Scrolls horizontally if labels grow due to font scaling or narrow screens.
 */
@Composable
fun <T> SisSegmentedPill(
    items: List<T>,
    selectedItem: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = SisTheme.palette
    val reducedMotion = SisTheme.reducedMotion
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .sisInsetSurface(
                cornerRadius = 999.dp,
                backgroundColor = palette.pillTrackBg,
                borderColor = palette.glassEdge,
                insetDark = palette.insetShadowDark,
                insetLight = palette.insetShadowLight,
            )
            .padding(5.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val isSelected = item == selectedItem
                val bg by animateColorAsState(
                    targetValue = if (isSelected) palette.pillSelectedBg else Color.Transparent,
                    animationSpec = SisMotion.pillSpec(reducedMotion),
                    label = "pillBg",
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) palette.skyBlue else palette.textMuted,
                    animationSpec = SisMotion.pillSpec(reducedMotion),
                    label = "pillFg",
                )
                val elevation by animateDpAsState(
                    targetValue = if (isSelected) 6.dp else 0.dp,
                    animationSpec = SisMotion.pillSpec(reducedMotion),
                    label = "pillElev",
                )
                val source = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .defaultMinSize(minHeight = 40.dp, minWidth = 72.dp)
                        .shadow(
                            elevation = elevation,
                            shape = SisShapes.Pill,
                            ambientColor = palette.shadowSlate,
                            spotColor = palette.shadowSlate,
                        )
                        .clip(SisShapes.Pill)
                        .background(bg, RoundedCornerShape(50))
                        .sisPressFeedback(source, pressedScale = 0.97f)
                        .clickable(
                            interactionSource = source,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(item) },
                        )
                        .semantics { selected = isSelected }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = labelFor(item),
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
