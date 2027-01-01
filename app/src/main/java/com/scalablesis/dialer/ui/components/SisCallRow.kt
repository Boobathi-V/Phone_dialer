package com.scalablesis.dialer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.JetBrainsMonoFontFamily
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisSpacing
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme

enum class CallDirectionKind(val label: String) {
    INCOMING("Incoming"),
    OUTGOING("Outgoing"),
    MISSED("Missed"),
    REJECTED("Declined"),
    BLOCKED("Blocked"),
}

/**
 * Single recent call entry inside a grouped SIS glass card.
 * Tapping the row opens details; tapping the separate handset initiates a call.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SisCallRow(
    displayName: String,
    formattedNumber: String?,
    direction: CallDirectionKind,
    timeLabel: String,
    onRowClick: () -> Unit,
    onCallClick: () -> Unit,
    modifier: Modifier = Modifier,
    photoUri: String? = null,
    repeatCount: Int = 1,
    simLabel: String? = null,
    avatarKey: String? = null,
) {
    val palette = SisTheme.palette
    val rowSource = remember { MutableInteractionSource() }
    val callSource = remember { MutableInteractionSource() }

    val isMissed = direction == CallDirectionKind.MISSED || direction == CallDirectionKind.REJECTED
    val dirColor = when (direction) {
        CallDirectionKind.MISSED, CallDirectionKind.REJECTED -> palette.missedText
        CallDirectionKind.INCOMING -> palette.connectedText
        CallDirectionKind.OUTGOING -> palette.skyBlue
        CallDirectionKind.BLOCKED -> palette.textMuted
    }
    val dirIcon = when (direction) {
        CallDirectionKind.INCOMING -> SisIcons.PhoneIncoming
        CallDirectionKind.OUTGOING -> SisIcons.PhoneOutgoing
        CallDirectionKind.MISSED, CallDirectionKind.REJECTED -> SisIcons.PhoneMissed
        CallDirectionKind.BLOCKED -> SisIcons.Ban
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 68.dp)
            .clickable(
                interactionSource = rowSource,
                indication = null,
                onClickLabel = "View call details for $displayName",
                onClick = onRowClick,
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SisAvatar(
            name = displayName,
            photoUri = photoUri,
            fallbackKey = avatarKey ?: formattedNumber ?: displayName,
            size = 44.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = displayName,
                    style = SisTextStyles.RowName.copy(
                        color = if (isMissed) palette.missedText else palette.textPrimary,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (repeatCount > 1) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "($repeatCount)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = palette.textMuted,
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = dirIcon,
                        contentDescription = null,
                        tint = dirColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = direction.label,
                        style = SisTextStyles.Metadata.copy(color = dirColor),
                    )
                }
                Text(
                    text = "·",
                    style = SisTextStyles.Metadata.copy(color = palette.textDim),
                )
                Text(
                    text = timeLabel,
                    style = SisTextStyles.Metadata.copy(color = palette.textMuted),
                )
                if (!simLabel.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .background(palette.neutralBg, SisShapes.Pill)
                            .border(1.dp, palette.neutralBorder, SisShapes.Pill)
                            .padding(horizontal = 7.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = simLabel,
                            style = SisTextStyles.ChipLabel.copy(
                                fontSize = 10.sp,
                                color = palette.textSecondary,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        // Separate 48dp quick-call handset button
        Box(
            modifier = Modifier
                .size(SisSpacing.TouchTargetMin)
                .clip(CircleShape)
                .sisPressFeedback(callSource, pressedScale = 0.92f)
                .clickable(
                    interactionSource = callSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onCallClick,
                )
                .semantics {
                    contentDescription = "Call $displayName"
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(palette.connectedBg, CircleShape)
                    .border(1.dp, palette.connectedBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = SisIcons.Phone,
                    contentDescription = null,
                    tint = palette.connectedText,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
