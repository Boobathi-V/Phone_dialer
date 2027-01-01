package com.scalablesis.dialer.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scalablesis.dialer.R
import com.scalablesis.dialer.ui.theme.InterFontFamily
import com.scalablesis.dialer.ui.theme.SisTheme

/**
 * Circular keys with a translucent SIS finish.
 */
@Immutable
data class IphoneKeypadColors(
    val background: Color,
    val button: Color,
    val buttonPressed: Color,
    val numberText: Color,
    val alphabetText: Color,
    val callButton: Color,
    val callButtonPressed: Color,
    val deleteIcon: Color,
    val accentBlue: Color,
    val secondaryText: Color,
)

val IphoneKeypadLightColors = IphoneKeypadColors(
    background = Color(0xF8F2F6FF),
    button = Color(0xADFFFFFF),
    buttonPressed = Color(0xFFD1D1D6),
    numberText = Color(0xFF000000),
    alphabetText = Color(0xFF1C1C1E),
    callButton = Color(0xFF34C759),
    callButtonPressed = Color(0xFF28A745),
    deleteIcon = Color(0xFF636366),
    accentBlue = Color(0xFF0369A1),
    secondaryText = Color(0xFF465772),
)

val IphoneKeypadDarkColors = IphoneKeypadColors(
    background = Color(0xF818243D),
    button = Color(0xB41D2A44),
    buttonPressed = Color(0xFF505050),
    numberText = Color(0xFFFFFFFF),
    alphabetText = Color(0xFFFFFFFF),
    callButton = Color(0xFF30D158),
    callButtonPressed = Color(0xFF24B247),
    deleteIcon = Color(0xFFD1D1D6),
    accentBlue = Color(0xFF7DD3FC),
    secondaryText = Color(0xFFCBD5E1),
)

@Composable
fun iphoneKeypadColors(): IphoneKeypadColors =
    if (SisTheme.palette.isDark) IphoneKeypadDarkColors else IphoneKeypadLightColors

data class IphoneKeySpec(
    val digit: Char,
    val label: String,
    val letters: String,
    val photoRes: Int? = null,
    val a11yLabel: String,
)

val IphoneKeypadRows: List<List<IphoneKeySpec>> = listOf(
    listOf(
        IphoneKeySpec('1', "1", "", a11yLabel = "1, long press for voicemail"),
        IphoneKeySpec('2', "2", "ABC", a11yLabel = "2 A B C"),
        IphoneKeySpec('3', "3", "DEF", a11yLabel = "3 D E F"),
    ),
    listOf(
        IphoneKeySpec('4', "4", "GHI", a11yLabel = "4 G H I"),
        IphoneKeySpec('5', "5", "JKL", a11yLabel = "5 J K L"),
        IphoneKeySpec('6', "6", "MNO", a11yLabel = "6 M N O"),
    ),
    listOf(
        IphoneKeySpec('7', "7", "PQRS", a11yLabel = "7 P Q R S"),
        IphoneKeySpec('8', "8", "TUV", a11yLabel = "8 T U V"),
        IphoneKeySpec('9', "9", "", photoRes = R.drawable.key_9, a11yLabel = "9"),
    ),
    listOf(
        IphoneKeySpec('*', "*", "", a11yLabel = "Star"),
        IphoneKeySpec('0', "0", "", photoRes = R.drawable.key_0, a11yLabel = "0, long press for plus"),
        IphoneKeySpec('#', "#", "", a11yLabel = "Hash"),
    ),
)

data class KeypadMetrics(
    val buttonSize: Dp,
    val horizontalSpacing: Dp,
    val verticalSpacing: Dp,
)

/**
 * Computes responsive iPhone-style circular button metrics:
 * - Default target diameter: 78-80dp (within 76-82dp)
 * - Horizontal gap: 22-26dp
 * - Vertical gap: 12-16dp
 * Gracefully scales down only on narrow screens so all 3 columns always stay perfectly circular.
 */
fun computeIphoneKeypadMetrics(availableWidth: Dp, compactVertical: Boolean = false): KeypadMetrics {
    val hGap = when {
        availableWidth < 330.dp -> 16.dp
        availableWidth < 370.dp -> 20.dp
        else -> 24.dp
    }
    val maxBtn = ((availableWidth - hGap * 2) / 3f)
    val targetBtn = when {
        compactVertical -> 68.dp
        availableWidth >= 380.dp -> 80.dp
        else -> 76.dp
    }
    val btnSize = targetBtn.coerceAtMost(maxBtn).coerceAtLeast(56.dp)
    val vGap = if (compactVertical) 10.dp else 14.dp
    return KeypadMetrics(
        buttonSize = btnSize,
        horizontalSpacing = hGap,
        verticalSpacing = vGap,
    )
}

/**
 * Classic Apple iPhone-style 3x4 circular keypad for number entry.
 * Replaces key 9 with key_9.png and key 0 with key_0.png using pure CircleShape + ContentScale.Crop.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IphoneDialPad(
    onKeyPress: (Char) -> Unit,
    modifier: Modifier = Modifier,
    onVoicemailLongPress: (() -> Unit)? = null,
    metrics: KeypadMetrics? = null,
    bottomRow: (@Composable (KeypadMetrics) -> Unit)? = null,
) {
    val colors = iphoneKeypadColors()
    val reducedMotion = SisTheme.reducedMotion

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val m = metrics ?: computeIphoneKeypadMetrics(maxWidth)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(m.verticalSpacing),
            ) {
                IphoneKeypadRows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(m.horizontalSpacing),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        row.forEach { spec ->
                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed by interactionSource.collectIsPressedAsState()

                            val longClick: (() -> Unit)? = when (spec.digit) {
                                '0' -> ({ onKeyPress('+') })
                                '1' -> onVoicemailLongPress
                                else -> null
                            }

                            IphoneKeyCircle(
                                spec = spec,
                                size = m.buttonSize,
                                isPressed = isPressed,
                                colors = colors,
                                reducedMotion = reducedMotion,
                                modifier = Modifier
                                    .combinedClickable(
                                        interactionSource = interactionSource,
                                        indication = null,
                                        role = Role.Button,
                                        onClick = { onKeyPress(spec.digit) },
                                        onLongClick = longClick,
                                        onLongClickLabel = when {
                                            spec.digit == '0' -> "Insert plus"
                                            spec.digit == '1' && onVoicemailLongPress != null -> "Call voicemail"
                                            else -> null
                                        },
                                    )
                                    .semantics {
                                        contentDescription = spec.a11yLabel
                                    },
                            )
                        }
                    }
                }
                if (bottomRow != null) {
                    bottomRow(m)
                }
            }
        }
    }
}

/**
 * Identical iPhone-style circular keypad for the active in-call DTMF sheet.
 * Sends DTMF start on press and stops on release, cancellation, or sheet dismissal.
 */
@Composable
fun IphoneDtmfPad(
    onDigitDown: (Char) -> Unit,
    onDigitUp: () -> Unit,
    onAccessibilityClick: (Char) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = iphoneKeypadColors()
    val reducedMotion = SisTheme.reducedMotion

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val m = computeIphoneKeypadMetrics(maxWidth, compactVertical = maxWidth < 360.dp)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(m.verticalSpacing),
            ) {
                IphoneKeypadRows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(m.horizontalSpacing),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        row.forEach { spec ->
                            var isPressed by remember { mutableStateOf(false) }
                            val label = when (spec.digit) {
                                '*' -> "Star"
                                '#' -> "Hash"
                                else -> spec.digit.toString()
                            }

                            IphoneKeyCircle(
                                spec = spec,
                                size = m.buttonSize,
                                isPressed = isPressed,
                                colors = colors,
                                reducedMotion = reducedMotion,
                                modifier = Modifier
                                    .pointerInput(spec.digit) {
                                        detectTapGestures(
                                            onPress = {
                                                isPressed = true
                                                onDigitDown(spec.digit)
                                                try {
                                                    tryAwaitRelease()
                                                } finally {
                                                    isPressed = false
                                                    onDigitUp()
                                                }
                                            },
                                        )
                                    }
                                    .semantics {
                                        contentDescription = label
                                        onClick(label = "Send tone $label") {
                                            onAccessibilityClick(spec.digit)
                                            true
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

@Composable
private fun IphoneKeyCircle(
    spec: IphoneKeySpec,
    size: Dp,
    isPressed: Boolean,
    colors: IphoneKeypadColors,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 0.94f else 1.0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else if (isPressed) 80 else 150),
        label = "iphoneKeyScale",
    )

    val bgColor by animateColorAsState(
        targetValue = if (isPressed) colors.buttonPressed else colors.button,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else if (isPressed) 80 else 150),
        label = "iphoneKeyBg",
    )

    val dark = SisTheme.palette.isDark
    val shine = remember(dark) {
        Brush.linearGradient(listOf(
            Color.White.copy(alpha = if (dark) .16f else .76f),
            Color.Transparent, Color.Transparent,
            Color(0x339FDEFF),
        ))
    }
    val edge = remember(dark) {
        Brush.verticalGradient(listOf(
            Color.White.copy(alpha = if (dark) .50f else 1f),
            Color.White.copy(alpha = if (dark) .12f else .52f),
            Color(0x698FC3E1),
        ))
    }
    val digitSize = (size.value * 0.43f).sp
    val letterSize = (size.value * 0.125f).sp

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .then(
                if (spec.photoRes == null) {
                    Modifier.background(bgColor)
                        .background(shine)
                        .border(1.dp, edge, CircleShape)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (spec.photoRes != null) {
            // Exact photographic button: circular crop filling the entire button area.
            // Zero padding, zero border, zero color filter, zero text/label overlay.
            Image(
                painter = painterResource(id = spec.photoRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = spec.label,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = if (spec.digit == '*') (size.value * 0.56f).sp else digitSize,
                    lineHeight = if (spec.digit == '*') (size.value * 0.56f).sp else digitSize,
                    color = colors.numberText,
                )
                if (spec.letters.isNotEmpty()) {
                    Text(
                        text = spec.letters,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = letterSize,
                        lineHeight = letterSize,
                        letterSpacing = 1.6.sp,
                        color = colors.alphabetText,
                    )
                } else if (spec.digit == '1') {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}
