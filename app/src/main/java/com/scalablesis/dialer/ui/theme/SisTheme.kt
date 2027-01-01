package com.scalablesis.dialer.ui.theme

import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

@Composable
fun SisDialerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }
    val palette = if (useDark) SisDarkPalette else SisLightPalette

    val context = LocalContext.current
    val reducedMotion = remember(context) {
        runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
            scale == 0f
        }.getOrDefault(false)
    }

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = palette.skyBlue,
            onPrimary = palette.canvas,
            secondary = palette.connected,
            onSecondary = palette.canvas,
            error = palette.missed,
            onError = palette.textPrimary,
            background = palette.canvas,
            onBackground = palette.textPrimary,
            surface = palette.solidSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.glassEdge,
        )
    } else {
        lightColorScheme(
            primary = palette.skyBlue,
            onPrimary = palette.topHighlight,
            secondary = palette.connected,
            onSecondary = palette.topHighlight,
            error = palette.missed,
            onError = palette.topHighlight,
            background = palette.canvas,
            onBackground = palette.textPrimary,
            surface = palette.solidSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.glassEdge,
        )
    }

    CompositionLocalProvider(
        LocalSisPalette provides palette,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SisMaterialTypography,
            content = content,
        )
    }
}

object SisTheme {
    val palette: SisPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalSisPalette.current

    val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReducedMotion.current
}
