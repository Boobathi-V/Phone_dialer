package com.scalablesis.dialer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.scalablesis.dialer.ui.icons.SisIcons
import com.scalablesis.dialer.ui.theme.InterFontFamily
import com.scalablesis.dialer.ui.theme.SisAvatarColors
import com.scalablesis.dialer.ui.theme.SisTheme

@Composable
fun SisAvatar(
    name: String?,
    modifier: Modifier = Modifier,
    photoUri: String? = null,
    size: Dp = 44.dp,
    fallbackKey: String? = null,
) {
    val palette = SisTheme.palette
    val key = fallbackKey ?: name ?: "?"
    val (bg, fg) = remember(key, palette.isDark) {
        SisAvatarColors.forKey(key, palette.isDark)
    }
    val initials = remember(name) { extractInitials(name) }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg, CircleShape)
            .border(1.dp, palette.topHighlight.copy(alpha = if (palette.isDark) 0.2f else 0.9f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = name ?: "Contact photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape),
            )
        } else if (initials != null) {
            Text(
                text = initials,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp,
                color = fg,
                maxLines = 1,
            )
        } else {
            Icon(
                imageVector = SisIcons.Users,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(size * 0.44f),
            )
        }
    }
}

fun extractInitials(name: String?): String? {
    val cleaned = name?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val lettersOnly = cleaned.split(Regex("\\s+"))
        .mapNotNull { token -> token.firstOrNull { it.isLetter() } }
    return when {
        lettersOnly.size >= 2 -> "${lettersOnly[0].uppercaseChar()}${lettersOnly[1].uppercaseChar()}"
        lettersOnly.size == 1 -> lettersOnly[0].uppercaseChar().toString()
        else -> null
    }
}
