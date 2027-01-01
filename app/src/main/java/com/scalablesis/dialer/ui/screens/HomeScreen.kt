package com.scalablesis.dialer.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scalablesis.dialer.domain.CallLogGrouper
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.model.CallHistoryFilter
import com.scalablesis.dialer.domain.model.CallLogBucket
import com.scalablesis.dialer.domain.model.ContactItem
import com.scalablesis.dialer.domain.model.GroupedCallEntry
import com.scalablesis.dialer.ui.DialerUiState
import com.scalablesis.dialer.ui.components.SisAvatar
import com.scalablesis.dialer.ui.components.SisButtonStyle
import com.scalablesis.dialer.ui.components.SisCallRow
import com.scalablesis.dialer.ui.components.SisChipTone
import com.scalablesis.dialer.ui.components.SisFallbackCard
import com.scalablesis.dialer.ui.components.SisFrostedTopBar
import com.scalablesis.dialer.ui.components.SisGlassListRow
import com.scalablesis.dialer.ui.components.SisGlassPanel
import com.scalablesis.dialer.ui.components.SisPillButton
import com.scalablesis.dialer.ui.components.SisSearchField
import com.scalablesis.dialer.ui.components.SisSegmentedPill
import com.scalablesis.dialer.ui.components.SisStatusChip
import com.scalablesis.dialer.ui.components.sisPressFeedback
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisSpacing
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme

@Composable
fun HomeScreen(
    state: DialerUiState,
    listState: LazyListState,
    onOpenMenu: () -> Unit,
    onToggleTheme: () -> Unit,
    onSearchChange: (String) -> Unit,
    onVoiceSearchClick: (() -> Unit)?,
    onFilterSelect: (CallHistoryFilter) -> Unit,
    onCallNumber: (String) -> Unit,
    onOpenCallDetail: (GroupedCallEntry) -> Unit,
    onOpenContact: (ContactItem) -> Unit,
    onToggleFavourite: (ContactItem) -> Unit,
    onMessageNumber: (String) -> Unit,
    onAddFavouriteClick: () -> Unit,
    onRequestDefaultDialer: () -> Unit,
    onRequestContactsPermission: () -> Unit,
    onRequestCallLogPermission: () -> Unit,
    onDismissOnboarding: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = SisTheme.palette

    Column(modifier = modifier.fillMaxSize()) {
        SisFrostedTopBar(
            title = "Phone",
            onNavigationClick = onOpenMenu,
            onToggleTheme = onToggleTheme,
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SisSpacing.ScreenGutter,
                end = SisSpacing.ScreenGutter,
                top = 12.dp,
                bottom = SisSpacing.FloatingBottomBarClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Optional role/onboarding card when not yet default dialer
            if (!state.permissions.isDefaultDialer && !state.preferences.onboardingDismissed) {
                item(key = "onboarding_role") {
                    SisGlassPanel(shape = SisShapes.Panel, cornerRadius = 24.dp, elevated = true) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SisStatusChip(
                                    text = if (state.roleLostBannerVisible) "Role removed" else "Setup",
                                    tone = SisChipTone.WARNING,
                                    icon = SisIcons.ShieldCheck,
                                )
                                Text(
                                    text = "Later",
                                    style = SisTextStyles.Metadata.copy(color = palette.textMuted),
                                    modifier = Modifier
                                        .clip(SisShapes.Pill)
                                        .clickable(onClick = onDismissOnboarding)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            Text(
                                text = "Set Phone as your default dialer",
                                style = SisTextStyles.RowName.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                            )
                            Text(
                                text = "Enables incoming & active call screens, full call history, and blocked number controls.",
                                style = SisTextStyles.Body,
                                color = palette.textSecondary,
                            )
                            SisPillButton(
                                text = "Set as default",
                                icon = SisIcons.Phone,
                                onClick = onRequestDefaultDialer,
                                style = SisButtonStyle.PRIMARY_BLUE,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Inset search bar
            item(key = "home_search") {
                SisSearchField(
                    value = state.homeSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = "Search contacts or numbers",
                    onVoiceSearchClick = if (state.voiceSearchAvailable) onVoiceSearchClick else null,
                )
            }

            // Favourites strip (hidden while actively searching)
            if (state.homeSearchQuery.isBlank()) {
                item(key = "favourites_strip") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Favourites",
                            style = SisTextStyles.SectionTitle,
                            color = palette.textPrimary,
                            modifier = Modifier.padding(horizontal = 2.dp),
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp),
                        ) {
                            items(state.favourites, key = { it.id }) { contact ->
                                FavouriteTile(
                                    contact = contact,
                                    onCall = { contact.primaryNumber?.let(onCallNumber) },
                                    onOpenContact = { onOpenContact(contact) },
                                    onMessage = { contact.primaryNumber?.let(onMessageNumber) },
                                    onRemove = { onToggleFavourite(contact) },
                                )
                            }
                            item(key = "add_fav") {
                                AddFavouriteTile(
                                    onClick = if (state.permissions.hasReadContacts) {
                                        onAddFavouriteClick
                                    } else {
                                        onRequestContactsPermission
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // Matching contacts during search
            if (state.homeSearchQuery.isNotBlank() && state.homeMatchingContacts.isNotEmpty()) {
                item(key = "search_contacts_header") {
                    Text(
                        text = "Contacts",
                        style = SisTextStyles.SectionTitle,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 2.dp),
                    )
                }
                items(
                    items = state.homeMatchingContacts,
                    key = { "match_${it.id}" },
                    contentType = { "match" },
                ) { contact ->
                    SisGlassListRow {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 60.dp)
                                .clickable { onOpenContact(contact) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SisAvatar(
                                name = contact.displayName,
                                photoUri = contact.photoUri,
                                size = 42.dp,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contact.displayName,
                                    style = SisTextStyles.RowName,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                contact.primaryNumber?.let {
                                    Text(
                                        text = contact.primaryDisplay ?: it,
                                        style = SisTextStyles.Metadata,
                                        color = palette.textMuted,
                                    )
                                }
                            }
                            contact.primaryNumber?.let { num ->
                                Box(
                                    modifier = Modifier
                                        .size(SisSpacing.TouchTargetMin)
                                        .clip(CircleShape)
                                        .clickable { onCallNumber(num) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .background(palette.connectedBg, CircleShape)
                                            .border(1.dp, palette.connectedBorder, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = SisIcons.Phone,
                                            contentDescription = "Call ${contact.displayName}",
                                            tint = palette.connectedText,
                                            modifier = Modifier.size(17.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Segmented pill filter bar
            item(key = "filter_pill") {
                SisSegmentedPill(
                    items = CallHistoryFilter.entries,
                    selectedItem = state.selectedFilter,
                    labelFor = { it.label },
                    onSelect = onFilterSelect,
                )
            }

            // Call history content or explicit graceful fallbacks
            when {
                !state.hasTelephony -> {
                    item(key = "no_telephony") {
                        SisFallbackCard(
                            icon = SisIcons.AlertTriangle,
                            chipText = "Service unavailable",
                            chipTone = SisChipTone.WARNING,
                            title = "Cellular calling unavailable",
                            body = "This device does not report telephony hardware. You can still browse contacts and explore the SIS dialer.",
                        )
                    }
                }
                !state.permissions.isDefaultDialer -> {
                    item(key = "call_log_role_required") {
                        SisFallbackCard(
                            icon = SisIcons.Lock,
                            chipText = "Restricted access",
                            chipTone = SisChipTone.INFO,
                            title = "Recent calls require default phone role",
                            body = "Android restricts call history until Phone is set as the default dialer. Set it to view Today, Yesterday, and Earlier calls.",
                            actionText = "Set as default phone",
                            onAction = onRequestDefaultDialer,
                        )
                    }
                }
                !state.permissions.hasReadCallLog -> {
                    item(key = "call_log_perm_required") {
                        SisFallbackCard(
                            icon = SisIcons.Clock,
                            chipText = "Permission needed",
                            chipTone = SisChipTone.WARNING,
                            title = "Allow call log access",
                            body = "Grant call log permission so your recent calls appear grouped by day.",
                            actionText = "Grant permission",
                            onAction = onRequestCallLogPermission,
                        )
                    }
                }
                state.groupedCalls.isEmpty() -> {
                    item(key = "empty_history") {
                        SisFallbackCard(
                            icon = SisIcons.Clock,
                            title = if (state.homeSearchQuery.isNotBlank()) {
                                "No matching calls"
                            } else {
                                "No ${state.selectedFilter.label.lowercase()} calls yet"
                            },
                            body = if (state.homeSearchQuery.isNotBlank()) {
                                "Try another name or phone number."
                            } else {
                                "Recent calls placed or received on your SIM will appear here."
                            },
                        )
                    }
                }
                else -> {
                    val orderedBuckets = listOf(CallLogBucket.TODAY, CallLogBucket.YESTERDAY, CallLogBucket.EARLIER)
                    orderedBuckets.forEach { bucket ->
                        val groups = state.groupedCalls[bucket].orEmpty()
                        if (groups.isNotEmpty()) {
                            item(key = "header_${bucket.name}") {
                                Text(
                                    text = bucket.title,
                                    style = SisTextStyles.SectionTitle,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(top = 4.dp, start = 2.dp, end = 2.dp),
                                )
                            }
                            items(
                                items = groups,
                                key = { it.ids.first() },
                                contentType = { "call" },
                            ) { entry ->
                                SisGlassListRow {
                                    SisCallRow(
                                        displayName = entry.displayName,
                                        formattedNumber = entry.formattedNumber,
                                        direction = entry.direction,
                                        timeLabel = remember(entry.latestTimestampMillis, entry.bucket) {
                                            CallLogGrouper.formatCallTime(entry.latestTimestampMillis, entry.bucket)
                                        },
                                        photoUri = entry.photoUri,
                                        repeatCount = entry.repeatCount,
                                        simLabel = entry.simLabel,
                                        avatarKey = entry.number.ifEmpty { entry.displayName },
                                        onRowClick = { onOpenCallDetail(entry) },
                                        onCallClick = {
                                            if (!entry.isSpecialPresentation && entry.number.isNotBlank()) {
                                                onCallNumber(entry.number)
                                            } else {
                                                onOpenCallDetail(entry)
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavouriteTile(
    contact: ContactItem,
    onCall: () -> Unit,
    onOpenContact: () -> Unit,
    onMessage: () -> Unit,
    onRemove: () -> Unit,
) {
    val palette = SisTheme.palette
    val source = remember { MutableInteractionSource() }
    var menuOpen by remember { mutableStateOf(false) }

    Box {
        Column(
            modifier = Modifier
                .width(74.dp)
                .clip(SisShapes.CompactCard)
                .sisPressFeedback(source)
                .combinedClickable(
                    interactionSource = source,
                    indication = null,
                    onClickLabel = "Call ${contact.displayName}",
                    onLongClickLabel = "Favourite options for ${contact.displayName}",
                    onClick = onCall,
                    onLongClick = { menuOpen = true },
                )
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SisGlassPanel(
                shape = CircleShape,
                cornerRadius = 29.dp,
                elevated = true,
                modifier = Modifier.size(58.dp),
            ) {
                Box(modifier = Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                    SisAvatar(
                        name = contact.displayName,
                        photoUri = contact.photoUri,
                        size = 52.dp,
                    )
                }
            }
            Text(
                text = contact.displayName.substringBefore(" "),
                style = SisTextStyles.Metadata.copy(
                    color = palette.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
            containerColor = palette.solidSurface,
        ) {
            DropdownMenuItem(
                text = { Text("Call", color = palette.textPrimary) },
                leadingIcon = { Icon(SisIcons.Phone, null, tint = palette.connectedText, modifier = Modifier.size(18.dp)) },
                onClick = { menuOpen = false; onCall() },
            )
            DropdownMenuItem(
                text = { Text("Message", color = palette.textPrimary) },
                leadingIcon = { Icon(SisIcons.MessageSquare, null, tint = palette.skyBlue, modifier = Modifier.size(18.dp)) },
                onClick = { menuOpen = false; onMessage() },
            )
            DropdownMenuItem(
                text = { Text("View contact", color = palette.textPrimary) },
                leadingIcon = { Icon(SisIcons.Users, null, tint = palette.textSecondary, modifier = Modifier.size(18.dp)) },
                onClick = { menuOpen = false; onOpenContact() },
            )
            DropdownMenuItem(
                text = { Text("Remove favourite", color = palette.missedText) },
                leadingIcon = { Icon(SisIcons.Trash, null, tint = palette.missedText, modifier = Modifier.size(18.dp)) },
                onClick = { menuOpen = false; onRemove() },
            )
        }
    }
}

@Composable
private fun AddFavouriteTile(onClick: () -> Unit) {
    val palette = SisTheme.palette
    val source = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .width(74.dp)
            .clip(SisShapes.CompactCard)
            .sisPressFeedback(source)
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        SisGlassPanel(
            shape = CircleShape,
            cornerRadius = 29.dp,
            elevated = false,
            borderColor = palette.selectedBorder,
            modifier = Modifier.size(58.dp),
        ) {
            Box(modifier = Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = SisIcons.Plus,
                    contentDescription = "Add favourite",
                    tint = palette.skyBlue,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(
            text = "Add",
            style = SisTextStyles.Metadata.copy(color = palette.textMuted),
            maxLines = 1,
        )
    }
}
