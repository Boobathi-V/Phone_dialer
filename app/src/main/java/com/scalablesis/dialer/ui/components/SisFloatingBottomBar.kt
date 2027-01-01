package com.scalablesis.dialer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.InterFontFamily
import com.scalablesis.dialer.ui.theme.SisMotion
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisTheme

enum class DialerTab(val label: String) {
    HOME("Home"),
    KEYPAD("Keypad"),
}

/**
 * Floating frosted bottom navigation pill with two destinations (Home & Keypad)
 * and an elevated inner capsule highlighting the active destination.
 */
@Composable
fun SisFloatingBottomBar(
    selectedTab: DialerTab,
    onSelectTab: (DialerTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = SisTheme.palette
    val reducedMotion = SisTheme.reducedMotion

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 40.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        SisGlassPanel(
            shape = SisShapes.Pill,
            cornerRadius = 32.dp,
            elevated = true,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DialerTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val capsuleBg by animateColorAsState(
                        targetValue = if (isSelected) palette.pillSelectedBg else Color.Transparent,
                        animationSpec = SisMotion.pillSpec(reducedMotion),
                        label = "navCapsuleBg",
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) palette.skyBlue else palette.textMuted,
                        animationSpec = SisMotion.pillSpec(reducedMotion),
                        label = "navContentColor",
                    )
                    val capsuleElev by animateDpAsState(
                        targetValue = if (isSelected) 7.dp else 0.dp,
                        animationSpec = SisMotion.pillSpec(reducedMotion),
                        label = "navCapsuleElev",
                    )
                    val source = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .shadow(
                                elevation = capsuleElev,
                                shape = SisShapes.Pill,
                                ambientColor = palette.shadowSlate,
                                spotColor = palette.shadowBlue,
                            )
                            .clip(SisShapes.Pill)
                            .background(capsuleBg, SisShapes.Pill)
                            .sisPressFeedback(source, pressedScale = 0.96f)
                            .clickable(
                                interactionSource = source,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) },
                            )
                            .semantics { selected = isSelected }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = if (tab == DialerTab.HOME) SisIcons.Home else SisIcons.Keypad,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(19.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tab.label,
                                fontFamily = InterFontFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp,
                                color = contentColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
