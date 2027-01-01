package com.scalablesis.dialer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.scalablesis.dialer.ui.theme.JetBrainsMonoFontFamily
import com.scalablesis.dialer.ui.theme.SisShapes
import com.scalablesis.dialer.ui.theme.SisTextStyles
import com.scalablesis.dialer.ui.theme.SisTheme

enum class SisChipTone {
    SUCCESS,
    WARNING,
    DANGER,
    INFO,
    PURPLE,
    NEUTRAL,
}

/**
 * Recreates SIS capsule badges (.chip-success, .chip-warning, .chip-danger, .chip-info, .chip-purple).
 * Always pairs status colors with an icon and descriptive text label for accessibility.
 */
@Composable
fun SisStatusChip(
    text: String,
    modifier: Modifier = Modifier,
    tone: SisChipTone = SisChipTone.NEUTRAL,
    icon: ImageVector? = null,
    monospace: Boolean = false,
) {
    val palette = SisTheme.palette
    val (bg, fg, border) = when (tone) {
        SisChipTone.SUCCESS -> Triple(palette.connectedBg, palette.connectedText, palette.connectedBorder)
        SisChipTone.WARNING -> Triple(palette.onHoldBg, palette.onHoldText, palette.onHoldBorder)
        SisChipTone.DANGER -> Triple(palette.missedBg, palette.missedText, palette.missedBorder)
        SisChipTone.INFO -> Triple(palette.infoBg, palette.infoText, palette.infoBorder)
        SisChipTone.PURPLE -> Triple(palette.lavenderBg, palette.lavenderText, palette.lavenderBorder)
        SisChipTone.NEUTRAL -> Triple(palette.neutralBg, palette.textSecondary, palette.neutralBorder)
    }

    Row(
        modifier = modifier
            .background(bg, SisShapes.Pill)
            .border(1.dp, border, SisShapes.Pill)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp),
            )
        }
        Text(
            text = text,
            style = if (monospace) {
                SisTextStyles.MonoMeta.copy(color = fg)
            } else {
                SisTextStyles.ChipLabel.copy(color = fg)
            },
            maxLines = 1,
        )
    }
}
