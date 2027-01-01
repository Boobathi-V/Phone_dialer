package com.scalablesis.dialer.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalTextInputService
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.model.ContactItem
import com.scalablesis.dialer.domain.model.T9MatchResult
import com.scalablesis.dialer.ui.DialerUiState
import com.scalablesis.dialer.ui.components.IphoneDialPad
import com.scalablesis.dialer.ui.components.SisAvatar
import com.scalablesis.dialer.ui.components.computeIphoneKeypadMetrics
import com.scalablesis.dialer.ui.components.iphoneKeypadColors
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.InterFontFamily
import com.scalablesis.dialer.ui.theme.SisSpacing
import com.scalablesis.dialer.ui.theme.SisTheme

private fun toneForKey(key: Char): Int? = when (key) {
    '*' -> ToneGenerator.TONE_DTMF_S
    '#' -> ToneGenerator.TONE_DTMF_P
    else -> null
}

/**
 * Classic Apple iPhone Phone keypad screen with customized circular photo keys for 9 and 0.
 * Clear backdrop uses the shared pastel surface.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeypadScreen(
    state: DialerUiState,
    onOpenMenu: () -> Unit,
    onToggleTheme: () -> Unit,
    onDialValueChange: (TextFieldValue) -> Unit,
    onKeyPress: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onPaste: (String) -> Unit,
    onVoicemailLongPress: () -> Unit,
    onCallPressed: () -> Unit,
    onCallNumber: (String) -> Unit,
    onOpenContact: (ContactItem) -> Unit,
    onSaveNumber: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = iphoneKeypadColors()
    val isDark = SisTheme.palette.isDark
    val reducedMotion = SisTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    var showAllMatches by remember { mutableStateOf(false) }

    val context = LocalContext.current.applicationContext
    val sounds = remember(context) { DigitSounds(context) }
    DisposableEffect(sounds) { onDispose { sounds.release() } }
    LifecycleResumeEffect(sounds) { onPauseOrDispose { sounds.stop() } }

    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_DTMF, 62) }.getOrNull()
    }
    DisposableEffect(toneGenerator) {
        onDispose { runCatching { toneGenerator?.release() } }
    }

    fun feedbackAndTone(tone: Int?) {
        if (state.preferences.keypadVibrationEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        if (state.preferences.keypadSoundEnabled && tone != null) {
            runCatching { toneGenerator?.startTone(tone, 90) }
        }
    }

    val rawDigits = state.dialValue.text
    val autoFontSize = when {
        rawDigits.length <= 10 -> 38.sp
        rawDigits.length <= 13 -> 33.sp
        rawDigits.length <= 16 -> 27.sp
        else -> 22.sp
    }

    Box(
        modifier = modifier
            .fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            // Minimal iPhone-clean top bar preserving menu & theme toggle access
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.button)
                        .border(1.dp, SisTheme.palette.glassEdge, CircleShape)
                        .clickable(onClick = onOpenMenu),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = SisIcons.Menu,
                        contentDescription = "Open menu",
                        tint = colors.secondaryText,
                        modifier = Modifier.size(22.dp),
                    )
                }

                if (state.simAccounts.size == 1) {
                    Text(
                        text = state.simAccounts.first().label,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.secondaryText,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.button)
                        .border(1.dp, SisTheme.palette.glassEdge, CircleShape)
                        .clickable(onClick = onToggleTheme),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isDark) SisIcons.Sun else SisIcons.Moon,
                        contentDescription = if (isDark) "Switch to light theme" else "Switch to dark theme",
                        tint = if (isDark) Color(0xFFFBBF24) else colors.secondaryText,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val compactVertical = maxHeight < 680.dp
                val metrics = computeIphoneKeypadMetrics(
                    availableWidth = maxWidth - 40.dp,
                    compactVertical = compactVertical,
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (compactVertical) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                        .padding(horizontal = 20.dp)
                        .padding(bottom = SisSpacing.FloatingBottomBarClearance),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = if (compactVertical) {
                        Arrangement.spacedBy(14.dp)
                    } else {
                        Arrangement.SpaceBetween
                    },
                ) {
                    // Upper classic iPhone phone number display & T9 suggestion area
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (compactVertical) Modifier else Modifier.weight(1f)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        // Centered editable number field (soft keyboard suppressed)
                        CompositionLocalProvider(LocalTextInputService provides null) {
                            BasicTextField(
                                value = state.dialValue,
                                onValueChange = onDialValueChange,
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = autoFontSize,
                                    lineHeight = autoFontSize * 1.15f,
                                    letterSpacing = 0.4.sp,
                                    fontFeatureSettings = "tnum",
                                    color = colors.numberText,
                                    textAlign = TextAlign.Center,
                                ),
                                cursorBrush = SolidColor(colors.accentBlue),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics {
                                        contentDescription = if (rawDigits.isEmpty()) {
                                            "Phone number display, empty"
                                        } else {
                                            "Entered number $rawDigits"
                                        }
                                    },
                                decorationBox = { inner ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        inner()
                                    }
                                },
                            )
                        }

                        // Formatted international / +91 hint when spacing differs from raw digits
                        val formatted = state.dialFormattedPreview
                        if (rawDigits.isNotEmpty() && formatted.isNotBlank() && formatted != rawDigits) {
                            Text(
                                text = formatted,
                                fontFamily = InterFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                color = colors.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // T9 contact suggestion OR blue "Add Number" action
                        val bestMatch = state.t9Matches.firstOrNull()
                        when {
                            bestMatch != null -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { sounds.stop(); onCallNumber(bestMatch.matchedNumber) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = buildAnnotatedString {
                                            append(bestMatch.contact.displayName)
                                            val hr = bestMatch.nameHighlightRange
                                            if (hr != null &&
                                                hr.first in bestMatch.contact.displayName.indices &&
                                                hr.last in bestMatch.contact.displayName.indices
                                            ) {
                                                addStyle(
                                                    SpanStyle(
                                                        color = colors.accentBlue,
                                                        fontWeight = FontWeight.SemiBold,
                                                    ),
                                                    start = hr.first,
                                                    end = hr.last + 1,
                                                )
                                            }
                                        },
                                        fontFamily = InterFontFamily,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = colors.accentBlue,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (state.t9Matches.size > 1) {
                                        Text(
                                            text = if (showAllMatches) "Hide" else "+${state.t9Matches.size - 1}",
                                            fontFamily = InterFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.secondaryText,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(colors.button)
                                                .clickable { showAllMatches = !showAllMatches }
                                                .padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }

                                if (showAllMatches && state.t9Matches.size > 1) {
                                    T9MatchesDropdown(
                                        matches = state.t9Matches.drop(1),
                                        defaultRegion = state.defaultRegion,
                                        onCallNumber = { sounds.stop(); onCallNumber(it) },
                                        onOpenContact = onOpenContact,
                                    )
                                }
                            }

                            rawDigits.isNotEmpty() -> {
                                Text(
                                    text = "Add Number",
                                    fontFamily = InterFontFamily,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = colors.accentBlue,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onSaveNumber(rawDigits) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                )
                            }

                            else -> {
                                Text(
                                    text = "Paste",
                                    fontFamily = InterFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = colors.accentBlue.copy(alpha = 0.72f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            val text = clipboard.getText()?.text.orEmpty()
                                            onPaste(text)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    // Native iPhone 3x4 circular keypad + Call & Backspace row
                    IphoneDialPad(
                        metrics = metrics,
                        onKeyPress = { key ->
                            if (state.preferences.keypadSoundEnabled) {
                                toneGenerator?.stopTone()
                                sounds.tap(key)
                            }
                            feedbackAndTone(toneForKey(key))
                            onKeyPress(key)
                        },
                        onVoicemailLongPress = if (!state.voicemailNumber.isNullOrBlank()) {
                            {
                                sounds.stop()
                                feedbackAndTone(null)
                                onVoicemailLongPress()
                            }
                        } else {
                            null
                        },
                        bottomRow = { m ->
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(m.horizontalSpacing),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                // Column 1 spacer (keeps Call perfectly centered under 0)
                                Spacer(modifier = Modifier.size(m.buttonSize))

                                // Column 2: Classic iPhone green circular Call button
                                val callSource = remember { MutableInteractionSource() }
                                val callPressed by callSource.collectIsPressedAsState()
                                val callScale by animateFloatAsState(
                                    targetValue = if (callPressed && !reducedMotion) 0.94f else 1f,
                                    animationSpec = tween(if (reducedMotion) 0 else if (callPressed) 80 else 150),
                                    label = "callScale",
                                )
                                val callBg by animateColorAsState(
                                    targetValue = if (callPressed) colors.callButtonPressed else colors.callButton,
                                    animationSpec = tween(if (reducedMotion) 0 else if (callPressed) 80 else 150),
                                    label = "callBg",
                                )
                                Box(
                                    modifier = Modifier
                                        .size(m.buttonSize)
                                        .graphicsLayer {
                                            scaleX = callScale
                                            scaleY = callScale
                                        }
                                        .clip(CircleShape)
                                        .background(callBg)
                                        .background(Brush.verticalGradient(listOf(
                                            Color(0x49FFFFFF), Color.Transparent, Color(0x21015B2C)
                                        )))
                                        .border(1.dp, Color(0xA6FFFFFF), CircleShape)
                                        .clickable(
                                            interactionSource = callSource,
                                            indication = null,
                                            role = Role.Button,
                                            onClick = {
                                                sounds.stop()
                                                feedbackAndTone(null)
                                                onCallPressed()
                                            },
                                        )
                                        .semantics {
                                            contentDescription = if (rawDigits.isEmpty()) {
                                                "Recall last dialled number"
                                            } else {
                                                "Call $rawDigits"
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = SisIcons.Phone,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(m.buttonSize * 0.40f),
                                    )
                                }

                                // Column 3: Backspace button (visible when digits are entered)
                                Box(
                                    modifier = Modifier.size(m.buttonSize),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = rawDigits.isNotEmpty(),
                                        enter = fadeIn(tween(if (reducedMotion) 0 else 120)),
                                        exit = fadeOut(tween(if (reducedMotion) 0 else 120)),
                                    ) {
                                        val delSource = remember { MutableInteractionSource() }
                                        val delPressed by delSource.collectIsPressedAsState()
                                        val delScale by animateFloatAsState(
                                            targetValue = if (delPressed && !reducedMotion) 0.90f else 1f,
                                            animationSpec = tween(if (reducedMotion) 0 else 80),
                                            label = "delScale",
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .graphicsLayer {
                                                    scaleX = delScale
                                                    scaleY = delScale
                                                }
                                                .clip(CircleShape)
                                                .combinedClickable(
                                                    interactionSource = delSource,
                                                    indication = null,
                                                    role = Role.Button,
                                                    onClickLabel = "Delete last digit",
                                                    onLongClickLabel = "Clear all digits",
                                                    onClick = {
                                                        sounds.stop()
                                                        feedbackAndTone(null)
                                                        onBackspace()
                                                    },
                                                    onLongClick = {
                                                        sounds.stop()
                                                        feedbackAndTone(null)
                                                        onClearAll()
                                                    },
                                                )
                                                .semantics {
                                                    contentDescription = "Backspace, long press to clear"
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = SisIcons.Delete,
                                                contentDescription = null,
                                                tint = colors.deleteIcon,
                                                modifier = Modifier.size(28.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun T9MatchesDropdown(
    matches: List<T9MatchResult>,
    defaultRegion: String,
    onCallNumber: (String) -> Unit,
    onOpenContact: (ContactItem) -> Unit,
) {
    val colors = iphoneKeypadColors()
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 156.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.button.copy(alpha = 0.65f)),
    ) {
        items(matches, key = { it.contact.id }) { m ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCallNumber(m.matchedNumber) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SisAvatar(
                    name = m.contact.displayName,
                    photoUri = m.contact.photoUri,
                    size = 34.dp,
                    modifier = Modifier.clickable { onOpenContact(m.contact) },
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = m.contact.displayName,
                        fontFamily = InterFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.numberText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = PhoneFormatter.formatForDisplay(m.matchedNumber, defaultRegion),
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = colors.secondaryText,
                    )
                }
                Icon(
                    imageVector = SisIcons.Phone,
                    contentDescription = "Call ${m.contact.displayName}",
                    tint = colors.callButton,
                    modifier = Modifier.size(18.dp),
                )
            }
            HorizontalDivider(color = colors.secondaryText.copy(alpha = 0.16f))
        }
    }
}
