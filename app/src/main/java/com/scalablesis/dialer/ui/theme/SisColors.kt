package com.scalablesis.dialer.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Exact Scalable SIS "Soft UI Evolution" color system adapted for native Android.
 * Source: scalable-sis-frontend/src/index.css
 *
 * Wallpaper-based dynamic color is intentionally disabled by default so the SIS
 * pastel canvas, sky-blue accent, and semantic calling colors remain recognizable.
 */
@Immutable
data class SisPalette(
    val isDark: Boolean,
    val canvas: Color,
    val solidSurface: Color,
    val glassSurface: Color,
    val glassElevated: Color,
    val glassHover: Color,
    val glassEdge: Color,
    val glassEdgeLight: Color,
    val topHighlight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textDim: Color,
    val skyBlue: Color,
    val skyBlueLight: Color,
    val skyBlueDeep: Color,
    val selectedTint: Color,
    val selectedBorder: Color,
    val connected: Color,
    val connectedText: Color,
    val connectedBg: Color,
    val connectedBorder: Color,
    val missed: Color,
    val missedText: Color,
    val missedBg: Color,
    val missedBorder: Color,
    val onHold: Color,
    val onHoldText: Color,
    val onHoldBg: Color,
    val onHoldBorder: Color,
    val infoBg: Color,
    val infoBorder: Color,
    val infoText: Color,
    val lavenderBg: Color,
    val lavenderBorder: Color,
    val lavenderText: Color,
    val neutralBg: Color,
    val neutralBorder: Color,
    val orbSky: Color,
    val orbPlum: Color,
    val orbPink: Color,
    val orbOpacity: Float,
    val shadowSlate: Color,
    val shadowBlue: Color,
    val insetShadowDark: Color,
    val insetShadowLight: Color,
    val pillTrackBg: Color,
    val pillSelectedBg: Color,
    val searchBg: Color,
    val searchFocusedBg: Color,
    val divider: Color,
    val scrim: Color,
    // Action button gradients
    val primaryGradStart: Color,
    val primaryGradEnd: Color,
    val callGradStart: Color,
    val callGradEnd: Color,
    val dangerGradStart: Color,
    val dangerGradEnd: Color,
    val dangerBorderBottom: Color,
    val primaryBorderBottom: Color,
)

val SisLightPalette = SisPalette(
    isDark = false,
    canvas = Color(0xFFF0F4F8),
    solidSurface = Color(0xFFF8FAFC),
    glassSurface = Color(0xB8FFFFFF),       // #FFFFFF @ 72%
    glassElevated = Color(0xD9FFFFFF),      // #FFFFFF @ 85%
    glassHover = Color(0xE0FFFFFF),         // #FFFFFF @ 88%
    glassEdge = Color(0xD9FFFFFF),          // #FFFFFF @ 85%
    glassEdgeLight = Color(0xFAFFFFFF),     // #FFFFFF @ 98%
    topHighlight = Color(0xFFFFFFFF),       // #FFFFFF @ 100%
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF334155),
    textMuted = Color(0xFF64748B),
    textDim = Color(0xFF94A3B8),
    skyBlue = Color(0xFF0284C7),
    skyBlueLight = Color(0xFF38BDF8),
    skyBlueDeep = Color(0xFF0369A1),
    selectedTint = Color(0x1A0284C7),       // #0284C7 @ 10%
    selectedBorder = Color(0x4D0284C7),     // #0284C7 @ 30%
    connected = Color(0xFF16A34A),
    connectedText = Color(0xFF15803D),      // Strengthened for WCAG AA on mint chip
    connectedBg = Color(0xFFDCFCE7),
    connectedBorder = Color(0xFF86EFAC),
    missed = Color(0xFFE11D48),
    missedText = Color(0xFFBE123C),         // Strengthened for WCAG AA on rose chip
    missedBg = Color(0xFFFFE4E6),
    missedBorder = Color(0xFFFECDD3),
    onHold = Color(0xFFD97706),
    onHoldText = Color(0xFFB45309),         // Strengthened for WCAG AA on amber chip
    onHoldBg = Color(0xFFFEF3C7),
    onHoldBorder = Color(0xFFFDE68A),
    infoBg = Color(0xFFE0F2FE),
    infoBorder = Color(0xFFBAE6FD),
    infoText = Color(0xFF0369A1),
    lavenderBg = Color(0xFFF3E8FF),
    lavenderBorder = Color(0xFFDDD6FE),
    lavenderText = Color(0xFF7C3AED),
    neutralBg = Color(0xD9F0F4F8),
    neutralBorder = Color(0x66CBD5E1),
    orbSky = Color(0xFF87CEEB),
    orbPlum = Color(0xFFDDA0DD),
    orbPink = Color(0xFFFFB6C1),
    orbOpacity = 0.42f,
    shadowSlate = Color(0x2464748B),
    shadowBlue = Color(0x3687CEEB),
    insetShadowDark = Color(0x2164748B),
    insetShadowLight = Color(0xE6FFFFFF),
    pillTrackBg = Color(0xC4F0F4F8),
    pillSelectedBg = Color(0xFFFFFFFF),
    searchBg = Color(0xBDFFFFFF),
    searchFocusedBg = Color(0xFFFFFFFF),
    divider = Color(0x2E94A3B8),
    scrim = Color(0x660F172A),
    primaryGradStart = Color(0xFF38BDF8),
    primaryGradEnd = Color(0xFF0284C7),
    callGradStart = Color(0xFF22C55E),
    callGradEnd = Color(0xFF15803D),
    dangerGradStart = Color(0xFFFB7185),
    dangerGradEnd = Color(0xFFE11D48),
    dangerBorderBottom = Color(0xCCBE123C),
    primaryBorderBottom = Color(0xB30369A1),
)

val SisDarkPalette = SisPalette(
    isDark = true,
    canvas = Color(0xFF0B1120),
    solidSurface = Color(0xFF131D31),
    glassSurface = Color(0xBD131D31),       // #131D31 @ 74%
    glassElevated = Color(0xDB18243D),      // #18243D @ 86%
    glassHover = Color(0xE01E293B),         // #1E293B @ 88%
    glassEdge = Color(0x1FFFFFFF),          // #FFFFFF @ 12%
    glassEdgeLight = Color(0x33FFFFFF),     // #FFFFFF @ 20%
    topHighlight = Color(0x47FFFFFF),       // #FFFFFF @ 28%
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFFCBD5E1),
    textMuted = Color(0xFF94A3B8),
    textDim = Color(0xFF64748B),
    skyBlue = Color(0xFF38BDF8),
    skyBlueLight = Color(0xFF7DD3FC),
    skyBlueDeep = Color(0xFF0EA5E9),
    selectedTint = Color(0x2438BDF8),       // #38BDF8 @ 14%
    selectedBorder = Color(0x5938BDF8),     // #38BDF8 @ 35%
    connected = Color(0xFF4ADE80),
    connectedText = Color(0xFF4ADE80),
    connectedBg = Color(0x2E22C55E),
    connectedBorder = Color(0x594ADE80),
    missed = Color(0xFFFB7185),
    missedText = Color(0xFFFB7185),
    missedBg = Color(0x2EF43F5E),
    missedBorder = Color(0x59FB7185),
    onHold = Color(0xFFFBBF24),
    onHoldText = Color(0xFFFBBF24),
    onHoldBg = Color(0x2EF59E0B),
    onHoldBorder = Color(0x59FBBF24),
    infoBg = Color(0x330284C7),
    infoBorder = Color(0x5938BDF8),
    infoText = Color(0xFF7DD3FC),
    lavenderBg = Color(0x388B5CF6),
    lavenderBorder = Color(0x66A78BFA),
    lavenderText = Color(0xFFDDD6FE),
    neutralBg = Color(0xB81E293B),
    neutralBorder = Color(0x1FFFFFFF),
    orbSky = Color(0xFF87CEEB),
    orbPlum = Color(0xFFDDA0DD),
    orbPink = Color(0xFFFFB6C1),
    orbOpacity = 0.18f,
    shadowSlate = Color(0x73000000),
    shadowBlue = Color(0x2438BDF8),
    insetShadowDark = Color(0x6B000000),
    insetShadowLight = Color(0x10FFFFFF),
    pillTrackBg = Color(0xBD0F172A),
    pillSelectedBg = Color(0xFF1E293B),
    searchBg = Color(0xBD131D31),
    searchFocusedBg = Color(0xEB18243D),
    divider = Color(0x1AFFFFFF),
    scrim = Color(0xA6020617),
    primaryGradStart = Color(0xFF38BDF8),
    primaryGradEnd = Color(0xFF0284C7),
    callGradStart = Color(0xFF22C55E),
    callGradEnd = Color(0xFF15803D),
    dangerGradStart = Color(0xFFFB7185),
    dangerGradEnd = Color(0xFFE11D48),
    dangerBorderBottom = Color(0xCCBE123C),
    primaryBorderBottom = Color(0xB30369A1),
)

val LocalSisPalette = staticCompositionLocalOf { SisLightPalette }

/**
 * Pastel avatar pairs chosen to harmonize with the SIS pastel canvas while maintaining
 * strong WCAG contrast on initials.
 */
object SisAvatarColors {
    private val lightPairs = listOf(
        Color(0xFFE0F2FE) to Color(0xFF0369A1), // Sky
        Color(0xFFF3E8FF) to Color(0xFF6D28D9), // Lavender
        Color(0xFFFFE4E6) to Color(0xFFBE123C), // Rose
        Color(0xFFDCFCE7) to Color(0xFF15803D), // Mint
        Color(0xFFFEF3C7) to Color(0xFFB45309), // Amber
        Color(0xFFE0E7FF) to Color(0xFF4338CA), // Indigo
    )

    private val darkPairs = listOf(
        Color(0xFF0C4A6E) to Color(0xFF7DD3FC), // Sky
        Color(0xFF4C1D95) to Color(0xFFDDD6FE), // Lavender
        Color(0xFF881337) to Color(0xFFFECDD3), // Rose
        Color(0xFF14532D) to Color(0xFF86EFAC), // Mint
        Color(0xFF78350F) to Color(0xFFFDE68A), // Amber
        Color(0xFF312E81) to Color(0xFFC7D2FE), // Indigo
    )

    fun forKey(key: String, isDark: Boolean): Pair<Color, Color> {
        val list = if (isDark) darkPairs else lightPairs
        val index = (key.hashCode() and Int.MAX_VALUE) % list.size
        return list[index]
    }
}
