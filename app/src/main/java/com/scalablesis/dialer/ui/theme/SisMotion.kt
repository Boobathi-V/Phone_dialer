package com.scalablesis.dialer.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * SIS Soft UI Evolution motion tokens matching cubic-bezier(0.34, 1.56, 0.64, 1).
 */
object SisMotion {
    const val PressDownMs = 90
    const val SmallStateMs = 160
    const val PillMs = 220
    const val SheetMs = 320
    const val PressScale = 0.96f

    val SpringEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

    fun <T> smallStateSpec(reducedMotion: Boolean): TweenSpec<T> =
        tween(durationMillis = if (reducedMotion) 0 else SmallStateMs, easing = SpringEasing)

    fun <T> pillSpec(reducedMotion: Boolean): TweenSpec<T> =
        tween(durationMillis = if (reducedMotion) 0 else PillMs, easing = SpringEasing)

    fun <T> sheetSpec(reducedMotion: Boolean): TweenSpec<T> =
        tween(durationMillis = if (reducedMotion) 0 else SheetMs, easing = SpringEasing)
}

val LocalReducedMotion = staticCompositionLocalOf { false }

/**
 * SIS shape & spacing tokens.
 */
object SisShapes {
    val HeaderControl = RoundedCornerShape(12.dp)
    val SearchField = RoundedCornerShape(16.dp)
    val CompactCard = RoundedCornerShape(18.dp)
    val Panel = RoundedCornerShape(24.dp)
    val Pill = RoundedCornerShape(percent = 50)
}

object SisSpacing {
    val ScreenGutter = 14.dp
    val CardPadding = 14.dp
    val CardPaddingLarge = 16.dp
    val TouchTargetMin = 48.dp
    val HeaderHeight = 60.dp
    val FloatingBottomBarClearance = 104.dp
}

/**
 * Visual blur level references matching index.css (14px / 24px / 36px).
 */
object SisBlurLevels {
    val Subtle = 14.dp
    val Card = 24.dp
    val Overlay = 36.dp
}
