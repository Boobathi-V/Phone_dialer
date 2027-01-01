package com.scalablesis.dialer.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.model.BlockedNumberItem
import com.scalablesis.dialer.ui.DialerUiState
import com.scalablesis.dialer.ui.components.SisButtonStyle
import com.scalablesis.dialer.ui.components.SisChipTone
import com.scalablesis.dialer.ui.components.SisFallbackCard
import com.scalablesis.dialer.ui.components.SisFrostedTopBar
import com.scalablesis.dialer.ui.components.SisGlassListRow
import com.scalablesis.dialer.ui.components.SisGlassPanel
import com.scalablesis.dialer.ui.components.SisPillButton
import com.scalablesis.dialer.ui.components.sisInsetSurface
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.JetBrainsMonoFontFamily
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisSpacing
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme

@Composable
fun BlockedNumbersScreen(
    state: DialerUiState,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onBlockNumber: (String) -> Unit,
    onUnblockNumber: (String) -> Unit,
    onRequestDefaultDialer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = SisTheme.palette
    var newNumber by remember { mutableStateOf("") }
    var pendingUnblock by remember { mutableStateOf<BlockedNumberItem?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        SisFrostedTopBar(
            title = "Blocked numbers",
            navigationIcon = SisIcons.ArrowLeft,
            navigationDescription = "Back",
            onNavigationClick = onBack,
            onToggleTheme = onToggleTheme,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(SisSpacing.ScreenGutter),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!state.permissions.isDefaultDialer) {
                item(key = "blocked_role") {
                    SisFallbackCard(
                        icon = SisIcons.Ban,
                        chipText = "Default role required",
                        chipTone = SisChipTone.WARNING,
                        title = "Set Phone as default to manage blocked callers",
                        body = "Android only allows the default phone app to read, add, or remove system blocked numbers.",
                        actionText = "Set as default",
                        onAction = onRequestDefaultDialer,
                    )
                }
            } else {
                item(key = "add_block") {
                    SisGlassPanel(shape = SisShapes.Panel, cornerRadius = 24.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "Add a number to block",
                                style = SisTextStyles.RowName,
                                color = palette.textPrimary,
                            )
                            Text(
                                text = "Blocked callers won't ring or send SMS through system blocking.",
                                style = SisTextStyles.Metadata,
                                color = palette.textMuted,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                BasicTextField(
                                    value = newNumber,
                                    onValueChange = { newNumber = PhoneFormatter.stripNonDialChars(it) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    textStyle = SisTextStyles.Body.copy(
                                        color = palette.textPrimary,
                                        fontFamily = JetBrainsMonoFontFamily,
                                    ),
                                    cursorBrush = SolidColor(palette.skyBlue),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .sisInsetSurface(
                                            cornerRadius = 16.dp,
                                            backgroundColor = palette.searchBg,
                                            borderColor = palette.glassEdge,
                                            insetDark = palette.insetShadowDark,
                                            insetLight = palette.insetShadowLight,
                                        )
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    decorationBox = { inner ->
                                        if (newNumber.isEmpty()) {
                                            Text(
                                                "Phone number",
                                                style = SisTextStyles.Body.copy(color = palette.textDim),
                                            )
                                        }
                                        inner()
                                    },
                                )
                                SisPillButton(
                                    text = "Block",
                                    style = SisButtonStyle.DANGER_ROSE,
                                    enabled = newNumber.isNotBlank(),
                                    onClick = {
                                        onBlockNumber(newNumber)
                                        newNumber = ""
                                    },
                                )
                            }
                        }
                    }
                }

                if (state.blockedNumbers.isEmpty()) {
                    item(key = "blocked_empty") {
                        SisFallbackCard(
                            icon = SisIcons.ShieldCheck,
                            title = "No blocked numbers",
                            body = "Numbers you block from call history or contacts will appear here.",
                        )
                    }
                } else {
                    items(
                        items = state.blockedNumbers,
                        key = { it.id },
                        contentType = { "blocked" },
                    ) { item ->
                        SisGlassListRow {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 56.dp)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(SisIcons.Ban, null, tint = palette.missedText, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = remember(item, state.defaultRegion) {
                                        PhoneFormatter.formatForDisplay(
                                            item.e164Number ?: item.originalNumber, state.defaultRegion,
                                        )
                                    },
                                    style = SisTextStyles.RowName.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = palette.textPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "Unblock",
                                    style = SisTextStyles.ChipLabel.copy(
                                        color = palette.skyBlue,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    modifier = Modifier
                                        .clickable { pendingUnblock = item }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingUnblock?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingUnblock = null },
            containerColor = palette.solidSurface,
            title = { Text("Unblock number?", color = palette.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Allow calls from ${target.originalNumber} again?",
                    color = palette.textSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val num = target.originalNumber
                    pendingUnblock = null
                    onUnblockNumber(num)
                }) {
                    Text("Unblock", color = palette.skyBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingUnblock = null }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            },
        )
    }
}
