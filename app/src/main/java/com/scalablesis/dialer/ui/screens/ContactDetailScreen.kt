package com.scalablesis.dialer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.scalablesis.dialer.domain.CallLogGrouper
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.model.CallLogEntry
import com.scalablesis.dialer.domain.model.ContactItem
import com.scalablesis.dialer.ui.components.SisAvatar
import com.scalablesis.dialer.ui.components.SisChipTone
import com.scalablesis.dialer.ui.components.SisFrostedTopBar
import com.scalablesis.dialer.ui.components.SisGlassListRow
import com.scalablesis.dialer.ui.components.SisGlassPanel
import com.scalablesis.dialer.ui.components.SisHeaderIconButton
import com.scalablesis.dialer.ui.components.SisStatusChip
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.JetBrainsMonoFontFamily
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisSpacing
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme

@Composable
fun ContactDetailScreen(
    contact: ContactItem,
    history: List<CallLogEntry>,
    isDefaultDialer: Boolean,
    isBlocked: Boolean,
    defaultRegion: String,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onCall: (String) -> Unit,
    onMessage: (String) -> Unit,
    onCopy: (String) -> Unit,
    onToggleFavourite: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onToggleBlock: (String) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = SisTheme.palette
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val primaryNum = contact.primaryNumber ?: contact.numbers.firstOrNull()?.number

    Column(modifier = modifier.fillMaxSize()) {
        SisFrostedTopBar(
            title = "Contact",
            navigationIcon = SisIcons.ArrowLeft,
            navigationDescription = "Back",
            onNavigationClick = onBack,
            onToggleTheme = onToggleTheme,
            trailingContent = {
                SisHeaderIconButton(
                    icon = if (contact.starred) SisIcons.StarFilled else SisIcons.Star,
                    contentDescription = if (contact.starred) "Remove from favourites" else "Add to favourites",
                    iconTint = if (contact.starred) palette.onHold else palette.textSecondary,
                    onClick = onToggleFavourite,
                )
            },
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                horizontal = SisSpacing.ScreenGutter,
                vertical = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "hero") {
                SisGlassPanel(shape = SisShapes.Panel, cornerRadius = 24.dp, elevated = true) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SisAvatar(
                            name = contact.displayName,
                            photoUri = contact.photoUri,
                            size = 88.dp,
                        )
                        Text(
                            text = contact.displayName,
                            style = SisTextStyles.CallerName,
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center,
                        )
                        if (contact.starred) {
                            SisStatusChip(
                                text = "Favourite",
                                tone = SisChipTone.WARNING,
                                icon = SisIcons.StarFilled,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            QuickCircleAction(
                                icon = SisIcons.Phone,
                                label = "Call",
                                tint = palette.connectedText,
                                bg = palette.connectedBg,
                                border = palette.connectedBorder,
                                enabled = primaryNum != null,
                                onClick = { primaryNum?.let(onCall) },
                            )
                            QuickCircleAction(
                                icon = SisIcons.MessageSquare,
                                label = "Message",
                                tint = palette.skyBlue,
                                bg = palette.infoBg,
                                border = palette.infoBorder,
                                enabled = primaryNum != null,
                                onClick = { primaryNum?.let(onMessage) },
                            )
                            QuickCircleAction(
                                icon = SisIcons.Pencil,
                                label = "Edit",
                                tint = palette.textPrimary,
                                bg = palette.neutralBg,
                                border = palette.neutralBorder,
                                onClick = onEdit,
                            )
                            QuickCircleAction(
                                icon = SisIcons.Share,
                                label = "Share",
                                tint = palette.lavenderText,
                                bg = palette.lavenderBg,
                                border = palette.lavenderBorder,
                                onClick = onShare,
                            )
                        }
                    }
                }
            }

            // Labelled phone numbers
            item(key = "numbers_header") {
                Text(
                    text = "Phone numbers",
                    style = SisTextStyles.SectionTitle,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            item(key = "numbers_panel") {
                SisGlassPanel(shape = SisShapes.CompactCard, cornerRadius = 18.dp) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        contact.numbers.forEachIndexed { idx, num ->
                            if (idx > 0) HorizontalDivider(color = palette.divider)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 64.dp)
                                    .clickable { onCall(num.number) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = PhoneFormatter.formatForDisplay(num.number, defaultRegion),
                                        style = SisTextStyles.RowName.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = palette.textPrimary,
                                    )
                                    Text(
                                        text = num.label,
                                        style = SisTextStyles.Metadata,
                                        color = palette.textMuted,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .clickable { onCopy(num.number) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(SisIcons.Copy, "Copy number", tint = palette.textMuted, modifier = Modifier.size(18.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .clickable { onMessage(num.number) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(SisIcons.MessageSquare, "Message ${num.number}", tint = palette.skyBlue, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Call history
            if (history.isNotEmpty()) {
                item(key = "history_header") {
                    Text(
                        text = "Call history",
                        style = SisTextStyles.SectionTitle,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
                items(
                    items = history.take(20),
                    key = { "history_${it.id}" },
                    contentType = { "contact_call" },
                ) { entry ->
                    SisGlassListRow {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = remember(entry.timestampMillis) { CallLogGrouper.formatExactDateTime(entry.timestampMillis) },
                                    style = SisTextStyles.Metadata,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    text = buildString {
                                        append(entry.direction.label)
                                        if (!entry.simLabel.isNullOrBlank()) append(" · ${entry.simLabel}")
                                    },
                                    style = SisTextStyles.ChipLabel,
                                    color = if (entry.direction.name == "MISSED") palette.missedText else palette.textMuted,
                                )
                            }
                            Text(
                                text = PhoneFormatter.formatDurationVerbose(entry.durationSeconds),
                                style = SisTextStyles.MonoMeta,
                                color = palette.textSecondary,
                            )
                        }
                    }
                }
            }

            // Destructive / block actions
            item(key = "danger_panel") {
                SisGlassPanel(shape = SisShapes.CompactCard, cornerRadius = 18.dp) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (isDefaultDialer && primaryNum != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp)
                                    .clickable { onToggleBlock(primaryNum) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(SisIcons.Ban, null, tint = palette.missedText, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (isBlocked) "Unblock number" else "Block number",
                                    style = SisTextStyles.Body.copy(fontWeight = FontWeight.Medium, color = palette.missedText),
                                )
                            }
                            HorizontalDivider(color = palette.divider)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .clickable { showDeleteConfirm = true }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(SisIcons.Trash, null, tint = palette.missedText, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Delete contact",
                                style = SisTextStyles.Body.copy(fontWeight = FontWeight.Medium, color = palette.missedText),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = palette.solidSurface,
            title = { Text("Delete ${contact.displayName}?", color = palette.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This removes the contact from your device permanently.",
                    color = palette.textSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) {
                    Text("Delete", color = palette.missedText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun QuickCircleAction(
    icon: ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    bg: androidx.compose.ui.graphics.Color,
    border: androidx.compose.ui.graphics.Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val palette = SisTheme.palette
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(bg.copy(alpha = if (enabled) 1f else 0.4f), CircleShape)
                .border(1.dp, border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        }
        Text(text = label, style = SisTextStyles.ChipLabel, color = palette.textSecondary)
    }
}
