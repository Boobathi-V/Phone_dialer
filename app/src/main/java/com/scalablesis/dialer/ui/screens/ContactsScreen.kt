package com.scalablesis.dialer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.model.ContactItem
import com.scalablesis.dialer.ui.DialerUiState
import com.scalablesis.dialer.ui.components.SisAvatar
import com.scalablesis.dialer.ui.components.SisChipTone
import com.scalablesis.dialer.ui.components.SisFallbackCard
import com.scalablesis.dialer.ui.components.SisFrostedTopBar
import com.scalablesis.dialer.ui.components.SisGlassListRow
import com.scalablesis.dialer.ui.components.SisGlassPanel
import com.scalablesis.dialer.ui.components.SisHeaderIconButton
import com.scalablesis.dialer.ui.components.SisSearchField
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.InterFontFamily
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisSpacing
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme

@Composable
fun ContactsScreen(
    state: DialerUiState,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onSearchChange: (String) -> Unit,
    onAddContact: () -> Unit,
    onOpenContact: (ContactItem) -> Unit,
    onCallNumber: (String) -> Unit,
    onRequestContactsPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = SisTheme.palette
    val listState = rememberLazyListState()

    val grouped = state.contactSections
    val letters = remember(grouped) { grouped.keys.toList() }
    val letterToListIndex = remember(grouped) {
        buildMap<String, Int> {
            var index = 1 // the search field comes first
            for ((letter, entries) in grouped) {
                put(letter, index)
                index += 1 + entries.size
            }
        }
    }
    var indexBarHeight by remember { mutableStateOf(1) }
    var activeLetter by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        SisFrostedTopBar(
            title = "Contacts",
            navigationIcon = SisIcons.ArrowLeft,
            navigationDescription = "Back",
            onNavigationClick = onBack,
            onToggleTheme = onToggleTheme,
            trailingContent = {
                SisHeaderIconButton(
                    icon = SisIcons.UserPlus,
                    contentDescription = "Create contact",
                    iconTint = palette.skyBlue,
                    onClick = onAddContact,
                )
            },
        )

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    start = SisSpacing.ScreenGutter,
                    end = if (letters.size > 3) 34.dp else SisSpacing.ScreenGutter,
                    top = 12.dp,
                    bottom = 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "contacts_search") {
                    SisSearchField(
                        value = state.contactsSearchQuery,
                        onValueChange = onSearchChange,
                        placeholder = "Search contacts",
                    )
                }

                when {
                    !state.permissions.hasReadContacts -> {
                        item(key = "contacts_perm") {
                            SisFallbackCard(
                                icon = SisIcons.Users,
                                chipText = "Permission needed",
                                chipTone = SisChipTone.WARNING,
                                title = "Allow contacts access",
                                body = "Grant Contacts permission to view, search, call, and favourite your saved contacts.",
                                actionText = "Grant permission",
                                onAction = onRequestContactsPermission,
                            )
                        }
                    }
                    grouped.isEmpty() -> {
                        item(key = "contacts_empty") {
                            SisFallbackCard(
                                icon = SisIcons.Users,
                                title = if (state.contactsSearchQuery.isNotBlank()) "No matching contacts" else "No contacts found",
                                body = if (state.contactsSearchQuery.isNotBlank()) {
                                    "Try another search query."
                                } else {
                                    "Add a contact to see it here and in T9 keypad suggestions."
                                },
                                actionText = if (state.contactsSearchQuery.isBlank()) "Create contact" else null,
                                onAction = if (state.contactsSearchQuery.isBlank()) onAddContact else null,
                            )
                        }
                    }
                    else -> {
                        grouped.forEach { (letter, list) ->
                            item(key = "hdr_$letter") {
                                Text(
                                    text = letter,
                                    style = SisTextStyles.SectionLabel.copy(
                                        color = palette.skyBlue,
                                        fontSize = 13.sp,
                                    ),
                                    modifier = Modifier.padding(start = 6.dp, top = 8.dp, bottom = 2.dp),
                                )
                            }
                            items(
                                items = list,
                                key = { it.id },
                                contentType = { "contact" },
                            ) { contact ->
                                SisGlassListRow {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 62.dp)
                                            .clickable { onOpenContact(contact) }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        SisAvatar(
                                            name = contact.displayName,
                                            photoUri = contact.photoUri,
                                            size = 44.dp,
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = contact.displayName,
                                                    style = SisTextStyles.RowName,
                                                    color = palette.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false),
                                                )
                                                if (contact.starred) {
                                                    Icon(
                                                        imageVector = SisIcons.StarFilled,
                                                        contentDescription = "Favourite",
                                                        tint = palette.onHold,
                                                        modifier = Modifier.size(13.dp),
                                                    )
                                                }
                                            }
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
                                                    .clickable { onCallNumber(num) },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = SisIcons.Phone,
                                                    contentDescription = "Call ${contact.displayName}",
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
                }
            }

            // Quick index scrubber bar
            if (letters.size > 3 && state.permissions.hasReadContacts) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp, top = 76.dp, bottom = 24.dp)
                        .width(24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.glassSurface.copy(alpha = 0.65f))
                        .onSizeChanged { indexBarHeight = it.height.coerceAtLeast(1) }
                        .pointerInput(letters, letterToListIndex) {
                            detectVerticalDragGestures(
                                onDragEnd = { activeLetter = null },
                                onDragCancel = { activeLetter = null },
                                onVerticalDrag = { change, _ ->
                                    val fraction = (change.position.y / indexBarHeight).coerceIn(0f, 0.999f)
                                    val target = letters[(fraction * letters.size).toInt().coerceIn(0, letters.lastIndex)]
                                    if (target != activeLetter) {
                                        activeLetter = target
                                        letterToListIndex[target]?.let { idx ->
                                            listState.requestScrollToItem(idx)
                                        }
                                    }
                                },
                            )
                        }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    letters.forEach { letter ->
                        Text(
                            text = letter,
                            fontFamily = InterFontFamily,
                            fontSize = 10.sp,
                            fontWeight = if (letter == activeLetter) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (letter == activeLetter) palette.skyBlue else palette.textMuted,
                            modifier = Modifier
                                .clickable {
                                    letterToListIndex[letter]?.let { idx ->
                                        listState.requestScrollToItem(idx)
                                    }
                                }
                                .padding(vertical = 1.dp),
                        )
                    }
                }
            }
        }
    }
}
