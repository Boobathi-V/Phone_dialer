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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scalablesis.dialer.BuildConfig
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.model.SimPreferenceMode
import com.scalablesis.dialer.ui.DialerUiState
import com.scalablesis.dialer.ui.components.SisButtonStyle
import com.scalablesis.dialer.ui.components.SisChipTone
import com.scalablesis.dialer.ui.components.SisFrostedTopBar
import com.scalablesis.dialer.ui.components.SisGlassPanel
import com.scalablesis.dialer.ui.components.SisPillButton
import com.scalablesis.dialer.ui.components.SisSegmentedPill
import com.scalablesis.dialer.ui.components.SisStatusChip
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.JetBrainsMonoFontFamily
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisSpacing
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme
import com.scalablesis.dialer.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    state: DialerUiState,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetOutgoingClip: (Boolean) -> Unit,
    onSetKeypadSound: (Boolean) -> Unit,
    onSetKeypadVibration: (Boolean) -> Unit,
    onSetSimPreference: (SimPreferenceMode, String?) -> Unit,
    onRequestDefaultDialer: () -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onConfigureVoicemail: () -> Unit,
    onOpenBlocked: () -> Unit,
    onOpenContacts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = SisTheme.palette

    Column(modifier = modifier.fillMaxSize()) {
        SisFrostedTopBar(
            title = "Settings",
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Default phone status
            item(key = "sec_default") {
                SettingsGroupCard(title = "Default phone role") {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Phone dialer role",
                                style = SisTextStyles.RowName,
                                color = palette.textPrimary,
                            )
                            SisStatusChip(
                                text = if (state.permissions.isDefaultDialer) "Active" else "Not set",
                                tone = if (state.permissions.isDefaultDialer) SisChipTone.SUCCESS else SisChipTone.WARNING,
                                icon = if (state.permissions.isDefaultDialer) SisIcons.ShieldCheck else SisIcons.AlertTriangle,
                            )
                        }
                        Text(
                            text = if (state.permissions.isDefaultDialer) {
                                "Phone handles incoming calls, ongoing calls, call history, and blocked numbers."
                            } else {
                                "Set Phone as default to answer calls with this UI and read restricted call history."
                            },
                            style = SisTextStyles.Metadata,
                            color = palette.textMuted,
                        )
                        if (!state.permissions.isDefaultDialer) {
                            SisPillButton(
                                text = "Set as default phone",
                                icon = SisIcons.Phone,
                                onClick = onRequestDefaultDialer,
                                style = SisButtonStyle.PRIMARY_BLUE,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Appearance
            item(key = "sec_appearance") {
                SettingsGroupCard(title = "Appearance") {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(SisIcons.Palette, null, tint = palette.skyBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Theme", style = SisTextStyles.RowName, color = palette.textPrimary)
                        }
                        SisSegmentedPill(
                            items = listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM),
                            selectedItem = state.preferences.themeMode,
                            labelFor = {
                                when (it) {
                                    ThemeMode.LIGHT -> "Light"
                                    ThemeMode.DARK -> "Dark"
                                    ThemeMode.SYSTEM -> "System"
                                }
                            },
                            onSelect = onSetThemeMode,
                        )
                        Text(
                            text = "Scalable SIS Soft UI palette is locked (wallpaper dynamic color disabled).",
                            style = SisTextStyles.Metadata,
                            color = palette.textMuted,
                        )
                    }
                }
            }

            // Sound & Vibration
            item(key = "sec_feedback") {
                val context = LocalContext.current
                val preview = remember(context) { ClipPreview(context.applicationContext) }
                LifecycleResumeEffect(preview) {
                    onPauseOrDispose { preview.stop() }
                }
                SettingsGroupCard(title = "Sound & vibration") {
                    ToggleRow(
                        icon = SisIcons.PhoneOutgoing,
                        title = "Outgoing laughter",
                        subtitle = if (state.permissions.isDefaultDialer)
                            "Plays locally while dialling. Carrier tones may also be audible."
                        else "Set this app as your default phone to use the clip.",
                        checked = state.preferences.outgoingClipEnabled,
                        onCheckedChange = onSetOutgoingClip,
                    )
                    HorizontalDivider(color = palette.divider)
                    ActionLinkRow(
                        icon = if (preview.playing) SisIcons.VolumeX else SisIcons.Volume2,
                        title = if (preview.playing) "Stop preview" else "Preview laughter",
                        subtitle = preview.message,
                        onClick = preview::toggle,
                    )
                    HorizontalDivider(color = palette.divider)
                    ToggleRow(
                        icon = if (state.preferences.keypadSoundEnabled) SisIcons.Volume2 else SisIcons.VolumeX,
                        title = "Keypad sounds",
                        subtitle = "Play a different voice clip for each digit at media volume",
                        checked = state.preferences.keypadSoundEnabled,
                        onCheckedChange = onSetKeypadSound,
                    )
                    HorizontalDivider(color = palette.divider)
                    ToggleRow(
                        icon = SisIcons.Vibrate,
                        title = "Keypad vibration",
                        subtitle = "Subtle haptic tap feedback",
                        checked = state.preferences.keypadVibrationEnabled,
                        onCheckedChange = onSetKeypadVibration,
                    )
                }
            }

            // Preferred SIM
            item(key = "sec_sim") {
                SettingsGroupCard(title = "Preferred SIM") {
                    if (state.simAccounts.isEmpty()) {
                        Text(
                            text = if (!state.permissions.hasReadPhoneState) {
                                "Grant Phone state permission to view SIM cards."
                            } else {
                                "No active SIM accounts reported on this device."
                            },
                            style = SisTextStyles.Metadata,
                            color = palette.textMuted,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        SimOptionRow(
                            title = "Ask every time",
                            subtitle = "Show frosted SIM chooser for dual SIM",
                            selected = state.preferences.simPreferenceMode == SimPreferenceMode.ASK_EVERY_TIME,
                            onClick = { onSetSimPreference(SimPreferenceMode.ASK_EVERY_TIME, null) },
                        )
                        HorizontalDivider(color = palette.divider)
                        SimOptionRow(
                            title = "System default",
                            subtitle = "Follow Android SIM calling preference",
                            selected = state.preferences.simPreferenceMode == SimPreferenceMode.SYSTEM_DEFAULT,
                            onClick = { onSetSimPreference(SimPreferenceMode.SYSTEM_DEFAULT, null) },
                        )
                        state.simAccounts.forEach { sim ->
                            HorizontalDivider(color = palette.divider)
                            SimOptionRow(
                                title = sim.label,
                                subtitle = "SIM slot ${sim.slotIndex + 1}",
                                selected = state.preferences.simPreferenceMode == SimPreferenceMode.SPECIFIC &&
                                    state.preferences.preferredSimId == sim.id,
                                onClick = { onSetSimPreference(SimPreferenceMode.SPECIFIC, sim.id) },
                            )
                        }
                    }
                }
            }

            // Contacts, Voicemail & Blocked
            item(key = "sec_tools") {
                SettingsGroupCard(title = "Contacts & calling") {
                    ActionLinkRow(
                        icon = SisIcons.Users,
                        title = "Contacts",
                        subtitle = if (state.permissions.hasReadContacts) {
                            "${state.contacts.size} loaded"
                        } else {
                            "Permission needed"
                        },
                        onClick = onOpenContacts,
                    )
                    HorizontalDivider(color = palette.divider)
                    ActionLinkRow(
                        icon = SisIcons.Voicemail,
                        title = "Voicemail",
                        subtitle = state.voicemailNumber?.let {
                            PhoneFormatter.formatForDisplay(it, state.defaultRegion)
                        } ?: "Not configured",
                        onClick = onConfigureVoicemail,
                    )
                    HorizontalDivider(color = palette.divider)
                    ActionLinkRow(
                        icon = SisIcons.Ban,
                        title = "Blocked numbers",
                        subtitle = if (state.permissions.isDefaultDialer) {
                            "${state.blockedNumbers.size} blocked"
                        } else {
                            "Default role required"
                        },
                        onClick = onOpenBlocked,
                    )
                }
            }

            // Permissions
            item(key = "sec_perms") {
                SettingsGroupCard(title = "Permissions") {
                    PermissionStatusRow("Contacts", state.permissions.hasReadContacts)
                    HorizontalDivider(color = palette.divider)
                    PermissionStatusRow("Call history", state.permissions.canReadCallLogNow)
                    HorizontalDivider(color = palette.divider)
                    PermissionStatusRow("Phone calling", state.permissions.hasCallPhone)
                    HorizontalDivider(color = palette.divider)
                    PermissionStatusRow("Notifications", state.permissions.hasPostNotifications)
                    HorizontalDivider(color = palette.divider)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SisPillButton(
                            text = "Grant missing",
                            style = SisButtonStyle.PRIMARY_BLUE,
                            height = 44.dp,
                            onClick = onRequestPermissions,
                            modifier = Modifier.weight(1f),
                        )
                        SisPillButton(
                            text = "App settings",
                            style = SisButtonStyle.GLASS_SECONDARY,
                            height = 44.dp,
                            onClick = onOpenAppSettings,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Privacy & App Info
            item(key = "sec_privacy") {
                SettingsGroupCard(title = "Privacy") {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(SisIcons.Lock, null, tint = palette.connectedText, modifier = Modifier.size(17.dp))
                            Text("On-device only", style = SisTextStyles.RowName, color = palette.textPrimary)
                        }
                        Text(
                            text = "Contacts, numbers, and call history stay strictly on your phone. No cloud sync, no ads, no analytics, no number logging, and no call recording.",
                            style = SisTextStyles.Metadata,
                            color = palette.textMuted,
                        )
                    }
                }
            }

            item(key = "sec_about") {
                SettingsGroupCard(title = "App information") {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("Scalable SIS Phone", style = SisTextStyles.RowName, color = palette.textPrimary)
                        Text(
                            text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            style = SisTextStyles.MonoMeta,
                            color = palette.textMuted,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Soft UI Evolution visual system · Inter & JetBrains Mono bundled locally.",
                            style = SisTextStyles.Metadata,
                            color = palette.textMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val palette = SisTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            style = SisTextStyles.SectionLabel.copy(color = palette.textMuted),
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        SisGlassPanel(shape = SisShapes.Panel, cornerRadius = 24.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = SisTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 62.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = palette.skyBlue, modifier = Modifier.size(19.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = SisTextStyles.RowName, color = palette.textPrimary)
            Text(subtitle, style = SisTextStyles.Metadata, color = palette.textMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.skyBlue,
                uncheckedThumbColor = palette.textMuted,
                uncheckedTrackColor = palette.neutralBg,
            ),
        )
    }
}

@Composable
private fun SimOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = SisTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(SisIcons.SimCard, null, tint = if (selected) palette.skyBlue else palette.textMuted, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = SisTextStyles.RowName.copy(
                    color = if (selected) palette.skyBlue else palette.textPrimary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                ),
            )
            Text(subtitle, style = SisTextStyles.Metadata, color = palette.textMuted)
        }
        if (selected) {
            Icon(SisIcons.Check, "Selected", tint = palette.skyBlue, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun ActionLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val palette = SisTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = palette.skyBlue, modifier = Modifier.size(19.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = SisTextStyles.RowName, color = palette.textPrimary)
            Text(subtitle, style = SisTextStyles.Metadata, color = palette.textMuted)
        }
        Icon(SisIcons.ChevronRight, null, tint = palette.textDim, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun PermissionStatusRow(label: String, granted: Boolean) {
    val palette = SisTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = SisTextStyles.Body, color = palette.textPrimary)
        SisStatusChip(
            text = if (granted) "Allowed" else "Needed",
            tone = if (granted) SisChipTone.SUCCESS else SisChipTone.WARNING,
            icon = if (granted) SisIcons.Check else SisIcons.AlertTriangle,
        )
    }
}
