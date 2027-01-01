package com.scalablesis.dialer.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scalablesis.dialer.domain.CallLogGrouper
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.model.ContactItem
import com.scalablesis.dialer.domain.model.GroupedCallEntry
import com.scalablesis.dialer.domain.model.SimAccountInfo
import com.scalablesis.dialer.ui.components.SisAvatar
import com.scalablesis.dialer.ui.components.SisButtonStyle
import com.scalablesis.dialer.ui.components.SisChipTone
import com.scalablesis.dialer.ui.components.SisGlassPanel
import com.scalablesis.dialer.ui.components.SisPillButton
import com.scalablesis.dialer.ui.components.SisStatusChip
import com.scalablesis.dialer.ui.components.sisPressFeedback
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.JetBrainsMonoFontFamily
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SisMenuSheet(
    isDefaultDialer: Boolean,
    onDismiss: () -> Unit,
    onOpenContacts: () -> Unit,
    onOpenBlocked: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestDefaultDialer: () -> Unit,
) {
    val palette = SisTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.glassElevated,
        scrimColor = palette.scrim,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Menu",
                    style = SisTextStyles.SectionTitle,
                    color = palette.textPrimary,
                )
                SisStatusChip(
                    text = if (isDefaultDialer) "Default phone" else "Not default",
                    tone = if (isDefaultDialer) SisChipTone.SUCCESS else SisChipTone.WARNING,
                    icon = if (isDefaultDialer) SisIcons.ShieldCheck else SisIcons.AlertTriangle,
                )
            }

            if (!isDefaultDialer) {
                SisPillButton(
                    text = "Set as default phone app",
                    icon = SisIcons.Phone,
                    onClick = {
                        onDismiss()
                        onRequestDefaultDialer()
                    },
                    style = SisButtonStyle.PRIMARY_BLUE,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            SisGlassPanel(shape = SisShapes.Panel, cornerRadius = 24.dp, elevated = false) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MenuRowItem(
                        icon = SisIcons.Users,
                        title = "Contacts",
                        subtitle = "Browse, edit & search directory",
                        onClick = {
                            onDismiss()
                            onOpenContacts()
                        },
                    )
                    HorizontalDivider(color = palette.divider, thickness = 1.dp)
                    MenuRowItem(
                        icon = SisIcons.Ban,
                        title = "Blocked numbers",
                        subtitle = "Manage unwanted callers",
                        onClick = {
                            onDismiss()
                            onOpenBlocked()
                        },
                    )
                    HorizontalDivider(color = palette.divider, thickness = 1.dp)
                    MenuRowItem(
                        icon = SisIcons.Settings,
                        title = "Settings",
                        subtitle = "Theme, SIM, sound & privacy",
                        onClick = {
                            onDismiss()
                            onOpenSettings()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val palette = SisTheme.palette
    val source = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 62.dp)
            .sisPressFeedback(source, pressedScale = 0.985f)
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(palette.selectedTint, RoundedCornerShape(12.dp))
                .border(1.dp, palette.selectedBorder, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.skyBlue,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = SisTextStyles.RowName, color = palette.textPrimary)
            Text(text = subtitle, style = SisTextStyles.Metadata, color = palette.textMuted)
        }
        Icon(
            imageVector = SisIcons.ChevronRight,
            contentDescription = null,
            tint = palette.textDim,
            modifier = Modifier.size(18.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimChooserSheet(
    number: String,
    accounts: List<SimAccountInfo>,
    onSelect: (SimAccountInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = SisTheme.palette
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.glassElevated,
        scrimColor = palette.scrim,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Choose SIM for call",
                style = SisTextStyles.SectionTitle,
                color = palette.textPrimary,
            )
            Text(
                text = PhoneFormatter.formatForDisplay(number),
                style = SisTextStyles.Metadata.copy(fontFamily = JetBrainsMonoFontFamily),
                color = palette.textMuted,
            )
            SisGlassPanel(shape = SisShapes.CompactCard, cornerRadius = 18.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    accounts.forEachIndexed { idx, sim ->
                        if (idx > 0) HorizontalDivider(color = palette.divider)
                        val source = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 60.dp)
                                .sisPressFeedback(source, pressedScale = 0.985f)
                                .clickable(
                                    interactionSource = source,
                                    indication = null,
                                    onClick = { onSelect(sim) },
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(palette.selectedTint, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = SisIcons.SimCard,
                                    contentDescription = null,
                                    tint = palette.skyBlue,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sim.label,
                                    style = SisTextStyles.RowName,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    text = "SIM slot ${sim.slotIndex + 1}" +
                                        if (sim.isSystemDefault) " · System default" else "",
                                    style = SisTextStyles.Metadata,
                                    color = palette.textMuted,
                                )
                            }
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CallDetailSheet(
    group: GroupedCallEntry,
    isBlocked: Boolean,
    isDefaultDialer: Boolean,
    canWriteCallLog: Boolean,
    onDismiss: () -> Unit,
    onCall: () -> Unit,
    onMessage: () -> Unit,
    onCopy: () -> Unit,
    onSaveContact: () -> Unit,
    onOpenContact: (Long) -> Unit,
    onToggleBlock: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = SisTheme.palette
    var confirmDelete by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.glassElevated,
        scrimColor = palette.scrim,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SisAvatar(
                    name = group.displayName,
                    photoUri = group.photoUri,
                    fallbackKey = group.number.ifEmpty { group.displayName },
                    size = 56.dp,
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.displayName,
                        style = SisTextStyles.SectionTitle,
                        color = palette.textPrimary,
                    )
                    if (!group.formattedNumber.isNullOrBlank() && group.formattedNumber != group.displayName) {
                        Text(
                            text = group.formattedNumber,
                            style = SisTextStyles.Metadata.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = palette.textMuted,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        SisStatusChip(
                            text = group.direction.label,
                            tone = when (group.direction.name) {
                                "MISSED", "REJECTED" -> SisChipTone.DANGER
                                "INCOMING" -> SisChipTone.SUCCESS
                                "OUTGOING" -> SisChipTone.INFO
                                else -> SisChipTone.NEUTRAL
                            },
                        )
                        if (!group.simLabel.isNullOrBlank()) {
                            SisStatusChip(text = group.simLabel, icon = SisIcons.SimCard)
                        }
                    }
                }
            }

            if (!group.isSpecialPresentation && group.number.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SisPillButton(
                        text = "Call",
                        icon = SisIcons.Phone,
                        style = SisButtonStyle.CALL_GREEN,
                        onClick = {
                            onDismiss()
                            onCall()
                        },
                        modifier = Modifier.weight(1f),
                    )
                    SisPillButton(
                        text = "Message",
                        icon = SisIcons.MessageSquare,
                        style = SisButtonStyle.GLASS_SECONDARY,
                        onClick = {
                            onDismiss()
                            onMessage()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Individual call events
            SisGlassPanel(shape = SisShapes.CompactCard, cornerRadius = 18.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    group.entries.take(5).forEachIndexed { idx, entry ->
                        if (idx > 0) HorizontalDivider(color = palette.divider)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = CallLogGrouper.formatExactDateTime(entry.timestampMillis),
                                    style = SisTextStyles.Metadata,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    text = buildString {
                                        append(entry.direction.label)
                                        if (!entry.simLabel.isNullOrBlank()) append(" · ${entry.simLabel}")
                                    },
                                    style = SisTextStyles.ChipLabel,
                                    color = palette.textMuted,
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

            // Secondary actions
            SisGlassPanel(shape = SisShapes.CompactCard, cornerRadius = 18.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (!group.isSpecialPresentation && group.number.isNotBlank()) {
                        if (group.contactId != null) {
                            DetailActionRow(SisIcons.Users, "View contact") {
                                onDismiss()
                                onOpenContact(group.contactId)
                            }
                        } else {
                            DetailActionRow(SisIcons.UserPlus, "Save to contacts") {
                                onDismiss()
                                onSaveContact()
                            }
                        }
                        HorizontalDivider(color = palette.divider)
                        DetailActionRow(SisIcons.Copy, "Copy number") {
                            onCopy()
                            onDismiss()
                        }
                        if (isDefaultDialer) {
                            HorizontalDivider(color = palette.divider)
                            DetailActionRow(
                                SisIcons.Ban,
                                if (isBlocked) "Unblock number" else "Block number",
                                tintDanger = !isBlocked,
                            ) {
                                onToggleBlock()
                            }
                        }
                    }
                    if (isDefaultDialer && canWriteCallLog) {
                        HorizontalDivider(color = palette.divider)
                        DetailActionRow(
                            SisIcons.Trash,
                            if (group.ids.size > 1) "Delete ${group.ids.size} entries" else "Delete from history",
                            tintDanger = true,
                        ) {
                            confirmDelete = true
                        }
                    }
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = palette.solidSurface,
            title = { Text("Delete call history?", color = palette.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Remove this call log entry permanently from this device?",
                    color = palette.textSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) {
                    Text("Delete", color = palette.missedText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun DetailActionRow(
    icon: ImageVector,
    label: String,
    tintDanger: Boolean = false,
    onClick: () -> Unit,
) {
    val palette = SisTheme.palette
    val color = if (tintDanger) palette.missedText else palette.textPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, style = SisTextStyles.Body.copy(fontWeight = FontWeight.Medium, color = color))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFavouritePickerSheet(
    contacts: List<ContactItem>,
    onPick: (ContactItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = SisTheme.palette
    val candidates = remember(contacts) { contacts.filter { !it.starred } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.glassElevated,
        scrimColor = palette.scrim,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Add to Favourites",
                style = SisTextStyles.SectionTitle,
                color = palette.textPrimary,
            )
            if (candidates.isEmpty()) {
                Text(
                    text = "All available contacts are already pinned, or no contacts are loaded.",
                    style = SisTextStyles.Body,
                    color = palette.textMuted,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                ) {
                    items(candidates, key = { it.id }) { contact ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .clickable {
                                    onPick(contact)
                                    onDismiss()
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SisAvatar(
                                name = contact.displayName,
                                photoUri = contact.photoUri,
                                size = 40.dp,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contact.displayName,
                                    style = SisTextStyles.RowName,
                                    color = palette.textPrimary,
                                )
                                contact.primaryNumber?.let {
                                    Text(
                                        text = PhoneFormatter.formatForDisplay(it),
                                        style = SisTextStyles.Metadata,
                                        color = palette.textMuted,
                                    )
                                }
                            }
                            Icon(
                                imageVector = SisIcons.Star,
                                contentDescription = null,
                                tint = palette.skyBlue,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
