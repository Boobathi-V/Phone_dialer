package com.scalablesis.dialer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.telecom.ActiveCallUiModel
import com.scalablesis.dialer.telecom.AudioRouteOption
import com.scalablesis.dialer.telecom.AudioRouteType
import com.scalablesis.dialer.telecom.ClipState
import com.scalablesis.dialer.telecom.CallLifecycleState
import com.scalablesis.dialer.telecom.InCallUiState
import com.scalablesis.dialer.ui.components.IphoneDtmfPad
import com.scalablesis.dialer.ui.components.SisAmbientBackground
import com.scalablesis.dialer.ui.components.SisAvatar
import com.scalablesis.dialer.ui.components.SisButtonStyle
import com.scalablesis.dialer.ui.components.SisCallControlTile
import com.scalablesis.dialer.ui.components.SisChipTone
import com.scalablesis.dialer.ui.components.SisGlassPanel
import com.scalablesis.dialer.ui.components.SisPillButton
import com.scalablesis.dialer.ui.components.SisStatusChip
import com.scalablesis.dialer.ui.components.iphoneKeypadColors
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.JetBrainsMonoFontFamily
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun InCallScreen(
    uiState: InCallUiState,
    isKeyguardLocked: Boolean,
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    onDeclineWithMessage: (String) -> Unit,
    onEndCall: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleHold: () -> Unit,
    onSelectAudioRoute: (AudioRouteOption) -> Unit,
    onPlayDtmf: (Char) -> Unit,
    onStopDtmf: () -> Unit,
    onAddCall: () -> Unit,
    onSwapCalls: () -> Unit,
    onMergeCalls: () -> Unit,
    modifier: Modifier = Modifier,
    clipState: ClipState = ClipState.IDLE,
    onClipClick: (String) -> Unit = {},
) {
    val palette = SisTheme.palette
    val call = uiState.primaryCall ?: return

    var showKeypadSheet by remember { mutableStateOf(false) }
    var showAudioSheet by remember { mutableStateOf(false) }
    var showQuickReplySheet by remember { mutableStateOf(false) }
    var dtmfBuffer by remember { mutableStateOf("") }

    // Steady live duration timer anchored to Telecom connectTimeMillis
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(call.id, call.state, call.connectTimeMillis) {
        while (call.state == CallLifecycleState.ACTIVE && call.connectTimeMillis > 0L) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val elapsedSeconds = if (call.connectTimeMillis > 0L) {
        ((nowMillis - call.connectTimeMillis) / 1000L).coerceAtLeast(0L)
    } else {
        0L
    }

    val isIncoming = call.state == CallLifecycleState.RINGING

    SisAmbientBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Secondary held/waiting call chip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (uiState.secondaryCall == null && call.state == CallLifecycleState.DIALING &&
                    clipState != ClipState.IDLE
                ) {
                    val running = clipState == ClipState.PREPARING || clipState == ClipState.PLAYING
                    Box(
                        modifier = Modifier.fillMaxHeight().clickable { onClipClick(call.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        SisStatusChip(
                            text = when (clipState) {
                                ClipState.FAILED -> "Clip unavailable · Retry"
                                ClipState.SILENCED -> "Play laughter"
                                else -> "Stop laughter"
                            },
                            tone = SisChipTone.NEUTRAL,
                            icon = if (running) SisIcons.VolumeX else SisIcons.Volume2,
                        )
                    }
                }
                uiState.secondaryCall?.let { other ->
                    SisGlassPanel(
                        shape = SisShapes.Pill,
                        cornerRadius = 22.dp,
                        elevated = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = uiState.canSwap) { onSwapCalls() },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = other.displayName,
                                style = SisTextStyles.Metadata.copy(
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            SisStatusChip(
                                text = if (other.state == CallLifecycleState.HOLDING) "On hold" else other.state.label,
                                tone = if (other.state == CallLifecycleState.HOLDING) SisChipTone.WARNING else SisChipTone.INFO,
                                icon = if (other.state == CallLifecycleState.HOLDING) SisIcons.Pause else SisIcons.Phone,
                            )
                        }
                    }
                }
            }

            // Caller identity (largest visual area)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // Status badge
                val (chipTone, chipIcon, chipText) = when (call.state) {
                    CallLifecycleState.RINGING -> Triple(SisChipTone.INFO, SisIcons.PhoneIncoming, "Incoming call")
                    CallLifecycleState.DIALING -> Triple(SisChipTone.INFO, SisIcons.PhoneOutgoing, "Dialing…")
                    CallLifecycleState.CONNECTING -> Triple(SisChipTone.INFO, SisIcons.Phone, "Connecting…")
                    CallLifecycleState.ACTIVE -> Triple(SisChipTone.SUCCESS, SisIcons.Phone, "Connected")
                    CallLifecycleState.HOLDING -> Triple(SisChipTone.WARNING, SisIcons.Pause, "On hold")
                    CallLifecycleState.DISCONNECTING -> Triple(SisChipTone.DANGER, SisIcons.PhoneOff, "Ending…")
                    CallLifecycleState.DISCONNECTED -> Triple(SisChipTone.DANGER, SisIcons.PhoneOff, call.disconnectReason ?: "Call ended")
                }
                SisStatusChip(text = chipText, tone = chipTone, icon = chipIcon)

                Spacer(modifier = Modifier.height(22.dp))

                SisGlassPanel(
                    shape = RoundedCornerShape(percent = 50),
                    cornerRadius = 56.dp,
                    elevated = true,
                    modifier = Modifier.size(116.dp),
                ) {
                    Box(modifier = Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                        SisAvatar(
                            name = call.displayName,
                            photoUri = call.photoUri,
                            fallbackKey = call.number.ifEmpty { call.displayName },
                            size = 104.dp,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = call.displayName,
                    style = SisTextStyles.CallerName,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (call.formattedNumber.isNotBlank() && call.formattedNumber != call.displayName) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = call.formattedNumber,
                        style = SisTextStyles.Metadata.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 14.sp,
                        ),
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!call.simLabel.isNullOrBlank()) {
                        SisStatusChip(
                            text = call.simLabel,
                            icon = SisIcons.SimCard,
                            tone = SisChipTone.NEUTRAL,
                        )
                    }
                    if (call.state == CallLifecycleState.ACTIVE && call.connectTimeMillis > 0L) {
                        SisStatusChip(
                            text = PhoneFormatter.formatDuration(elapsedSeconds),
                            tone = SisChipTone.SUCCESS,
                            monospace = true,
                        )
                    }
                }
            }

            // Bottom action controls
            if (isIncoming) {
                IncomingControls(
                    showQuickReplies = call.canRespondViaText && call.cannedResponses.isNotEmpty(),
                    onQuickReplies = { showQuickReplySheet = true },
                    onDecline = onDecline,
                    onAnswer = onAnswer,
                )
            } else {
                ActiveCallControls(
                    call = call,
                    uiState = uiState,
                    isKeyguardLocked = isKeyguardLocked,
                    onToggleMute = onToggleMute,
                    onOpenKeypad = { showKeypadSheet = true },
                    onAudioButton = {
                        if (uiState.availableAudioRoutes.size > 2) {
                            showAudioSheet = true
                        } else {
                            val speaker = uiState.availableAudioRoutes.firstOrNull { it.type == AudioRouteType.SPEAKER }
                            val earpiece = uiState.availableAudioRoutes.firstOrNull { it.type == AudioRouteType.EARPIECE }
                            val target = if (uiState.activeAudioRoute.type == AudioRouteType.SPEAKER) {
                                earpiece ?: uiState.availableAudioRoutes.firstOrNull()
                            } else {
                                speaker ?: uiState.availableAudioRoutes.firstOrNull()
                            }
                            if (target != null) onSelectAudioRoute(target) else showAudioSheet = true
                        }
                    },
                    onToggleHold = onToggleHold,
                    onAddCall = onAddCall,
                    onSwapCalls = onSwapCalls,
                    onMergeCalls = onMergeCalls,
                    onEndCall = onEndCall,
                )
            }
        }
    }

    if (showKeypadSheet) {
        InCallDtmfSheet(
            typed = dtmfBuffer,
            onDismiss = { showKeypadSheet = false },
            onDigitDown = { ch ->
                dtmfBuffer += ch
                onPlayDtmf(ch)
            },
            onDigitUp = onStopDtmf,
        )
    }

    if (showAudioSheet) {
        AudioRouteSheet(
            routes = uiState.availableAudioRoutes,
            active = uiState.activeAudioRoute,
            onSelect = {
                onSelectAudioRoute(it)
                showAudioSheet = false
            },
            onDismiss = { showAudioSheet = false },
        )
    }

    if (showQuickReplySheet) {
        QuickReplySheet(
            replies = call.cannedResponses,
            onSelect = { msg ->
                showQuickReplySheet = false
                onDeclineWithMessage(msg)
            },
            onDismiss = { showQuickReplySheet = false },
        )
    }
}

@Composable
private fun IncomingControls(
    showQuickReplies: Boolean,
    onQuickReplies: () -> Unit,
    onDecline: () -> Unit,
    onAnswer: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        if (showQuickReplies) {
            SisPillButton(
                text = "Quick reply",
                icon = SisIcons.MessageSquare,
                style = SisButtonStyle.GLASS_SECONDARY,
                height = 44.dp,
                onClick = onQuickReplies,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SisPillButton(
                text = "Decline",
                icon = SisIcons.PhoneOff,
                style = SisButtonStyle.DANGER_ROSE,
                height = 60.dp,
                contentDescription = "Decline incoming call",
                onClick = onDecline,
                modifier = Modifier.weight(1f),
            )
            SisPillButton(
                text = "Answer",
                icon = SisIcons.Phone,
                style = SisButtonStyle.CALL_GREEN,
                height = 60.dp,
                contentDescription = "Answer incoming call",
                onClick = onAnswer,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ActiveCallControls(
    call: ActiveCallUiModel,
    uiState: InCallUiState,
    isKeyguardLocked: Boolean,
    onToggleMute: () -> Unit,
    onOpenKeypad: () -> Unit,
    onAudioButton: () -> Unit,
    onToggleHold: () -> Unit,
    onAddCall: () -> Unit,
    onSwapCalls: () -> Unit,
    onMergeCalls: () -> Unit,
    onEndCall: () -> Unit,
) {
    val isHeld = call.state == CallLifecycleState.HOLDING
    val isEnded = call.state == CallLifecycleState.DISCONNECTED || call.state == CallLifecycleState.DISCONNECTING
    val audioIcon = when (uiState.activeAudioRoute.type) {
        AudioRouteType.BLUETOOTH -> SisIcons.Bluetooth
        AudioRouteType.WIRED_HEADSET -> SisIcons.Headphones
        AudioRouteType.SPEAKER -> SisIcons.Volume2
        else -> SisIcons.Volume2
    }
    val audioSelected = uiState.activeAudioRoute.type != AudioRouteType.EARPIECE

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Balanced 3x2 glass control grid (kept structurally stable across state changes)
        SisGlassPanel(shape = SisShapes.Panel, cornerRadius = 24.dp, elevated = false) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SisCallControlTile(
                        icon = if (uiState.isMuted) SisIcons.MicOff else SisIcons.Mic,
                        label = if (uiState.isMuted) "Muted" else "Mute",
                        selected = uiState.isMuted,
                        enabled = !isEnded && call.canMute,
                        onClick = onToggleMute,
                        modifier = Modifier.weight(1f),
                    )
                    SisCallControlTile(
                        icon = SisIcons.Keypad,
                        label = "Keypad",
                        enabled = !isEnded,
                        onClick = onOpenKeypad,
                        modifier = Modifier.weight(1f),
                    )
                    SisCallControlTile(
                        icon = audioIcon,
                        label = uiState.activeAudioRoute.label,
                        selected = audioSelected,
                        enabled = !isEnded,
                        onClick = onAudioButton,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SisCallControlTile(
                        icon = if (isHeld) SisIcons.Play else SisIcons.Pause,
                        label = if (isHeld) "Resume" else "Hold",
                        selected = isHeld,
                        enabled = !isEnded && (call.canHold || call.canSupportHold || isHeld),
                        onClick = onToggleHold,
                        modifier = Modifier.weight(1f),
                    )
                    SisCallControlTile(
                        icon = SisIcons.UserPlus,
                        label = "Add call",
                        enabled = !isEnded && !isKeyguardLocked,
                        onClick = onAddCall,
                        modifier = Modifier.weight(1f),
                    )
                    when {
                        uiState.canMerge -> SisCallControlTile(
                            icon = SisIcons.Merge,
                            label = "Merge",
                            enabled = !isEnded,
                            onClick = onMergeCalls,
                            modifier = Modifier.weight(1f),
                        )
                        else -> SisCallControlTile(
                            icon = SisIcons.Swap,
                            label = "Swap",
                            enabled = !isEnded && uiState.canSwap,
                            onClick = onSwapCalls,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Visually separate End call pill
        SisPillButton(
            text = if (isEnded) "Ended" else "End call",
            icon = SisIcons.PhoneOff,
            style = SisButtonStyle.DANGER_ROSE,
            height = 60.dp,
            enabled = !isEnded,
            contentDescription = "End call",
            onClick = onEndCall,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InCallDtmfSheet(
    typed: String,
    onDismiss: () -> Unit,
    onDigitDown: (Char) -> Unit,
    onDigitUp: () -> Unit,
) {
    val palette = SisTheme.palette
    val colors = iphoneKeypadColors()
    val scope = rememberCoroutineScope()

    // Guarantee no stuck DTMF tone if the sheet is dismissed mid-press.
    DisposableEffect(Unit) {
        onDispose { onDigitUp() }
    }

    ModalBottomSheet(
        onDismissRequest = {
            onDigitUp()
            onDismiss()
        },
        containerColor = colors.background,
        scrimColor = palette.scrim,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = typed.ifEmpty { "In-call keypad" },
                style = SisTextStyles.DialDigits.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 26.sp,
                    color = if (typed.isEmpty()) colors.secondaryText else colors.numberText,
                ),
                maxLines = 1,
            )

            IphoneDtmfPad(
                onDigitDown = onDigitDown,
                onDigitUp = onDigitUp,
                onAccessibilityClick = { key ->
                    scope.launch {
                        onDigitDown(key)
                        delay(160L)
                        onDigitUp()
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AudioRouteSheet(
    routes: List<AudioRouteOption>,
    active: AudioRouteOption,
    onSelect: (AudioRouteOption) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Audio route", style = SisTextStyles.SectionTitle, color = palette.textPrimary)
            SisGlassPanel(shape = SisShapes.CompactCard, cornerRadius = 18.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    routes.forEachIndexed { idx, route ->
                        if (idx > 0) HorizontalDivider(color = palette.divider)
                        val isSelected = route.id == active.id
                        val icon = when (route.type) {
                            AudioRouteType.BLUETOOTH -> SisIcons.Bluetooth
                            AudioRouteType.WIRED_HEADSET -> SisIcons.Headphones
                            AudioRouteType.SPEAKER -> SisIcons.Volume2
                            else -> SisIcons.Phone
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .clickable { onSelect(route) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(icon, null, tint = if (isSelected) palette.skyBlue else palette.textSecondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = route.label,
                                style = SisTextStyles.RowName.copy(
                                    color = if (isSelected) palette.skyBlue else palette.textPrimary,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(SisIcons.Check, "Selected", tint = palette.skyBlue, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickReplySheet(
    replies: List<String>,
    onSelect: (String) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Decline with message", style = SisTextStyles.SectionTitle, color = palette.textPrimary)
            SisGlassPanel(shape = SisShapes.CompactCard, cornerRadius = 18.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    replies.forEachIndexed { idx, msg ->
                        if (idx > 0) HorizontalDivider(color = palette.divider)
                        Text(
                            text = msg,
                            style = SisTextStyles.Body.copy(color = palette.textPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(msg) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        )
                    }
                }
            }
        }
    }
}
