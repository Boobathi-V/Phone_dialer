package com.scalablesis.dialer.domain

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import kotlin.math.pow

/**
 * WCAG 2.1 contrast calculation utility used to verify rendered SIS foreground/background pairs.
 */
object ContrastUtils {
    fun relativeLuminance(color: Color): Double {
        fun linear(channel: Float): Double {
            val c = channel.toDouble()
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        val r = linear(color.red)
        val g = linear(color.green)
        val b = linear(color.blue)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    fun contrastRatio(foreground: Color, background: Color): Double {
        val effectiveFg = if (foreground.alpha < 1f) foreground.compositeOver(background) else foreground
        val l1 = relativeLuminance(effectiveFg)
        val l2 = relativeLuminance(background)
        val bright = maxOf(l1, l2)
        val dark = minOf(l1, l2)
        return (bright + 0.05) / (dark + 0.05)
    }

    fun compositeOverCanvas(overlay: Color, canvas: Color): Color =
        overlay.compositeOver(canvas)
}
