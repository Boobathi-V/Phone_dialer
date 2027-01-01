package com.scalablesis.dialer.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Consistent Lucide-style 24x24 outline icons with rounded caps and joins,
 * matching lucide-react used in the Scalable SIS portal.
 */
object SisIcons {
    private fun lucide(
        name: String,
        strokeWidth: Float = 2.0f,
        block: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

    private val lineStroke = SolidColor(Color.Black)

    val Phone: ImageVector by lazy {
        lucide("Phone") {
            path(
                stroke = lineStroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(22f, 16.92f)
                verticalLineToRelative(3f)
                arcToRelative(2f, 2f, 0f, false, true, -2.18f, 2f)
                arcToRelative(19.79f, 19.79f, 0f, false, true, -8.63f, -3.07f)
                arcToRelative(19.5f, 19.5f, 0f, false, true, -6f, -6f)
                arcToRelative(19.79f, 19.79f, 0f, false, true, -3.07f, -8.67f)
                arcTo(2f, 2f, 0f, false, true, 4.11f, 2f)
                horizontalLineToRelative(3f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 1.72f)
                arcToRelative(12.84f, 12.84f, 0f, false, false, 0.7f, 2.81f)
                arcToRelative(2f, 2f, 0f, false, true, -0.45f, 2.11f)
                lineTo(8.09f, 9.91f)
                arcToRelative(16f, 16f, 0f, false, false, 6f, 6f)
                lineToRelative(1.27f, -1.27f)
                arcToRelative(2f, 2f, 0f, false, true, 2.11f, -0.45f)
                arcToRelative(12.84f, 12.84f, 0f, false, false, 2.81f, 0.7f)
                arcTo(2f, 2f, 0f, false, true, 22f, 16.92f)
                close()
            }
        }
    }

    val PhoneIncoming: ImageVector by lazy {
        lucide("PhoneIncoming") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(16f, 2f); verticalLineToRelative(6f); horizontalLineToRelative(6f)
                moveTo(22f, 2f); lineToRelative(-6f, 6f)
                moveTo(22f, 16.92f); verticalLineToRelative(3f)
                arcToRelative(2f, 2f, 0f, false, true, -2.18f, 2f)
                arcToRelative(19.79f, 19.79f, 0f, false, true, -8.63f, -3.07f)
                arcToRelative(19.5f, 19.5f, 0f, false, true, -6f, -6f)
                arcToRelative(19.79f, 19.79f, 0f, false, true, -3.07f, -8.67f)
                arcTo(2f, 2f, 0f, false, true, 4.11f, 2f); horizontalLineToRelative(3f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 1.72f)
                arcToRelative(12.84f, 12.84f, 0f, false, false, 0.7f, 2.81f)
                arcToRelative(2f, 2f, 0f, false, true, -0.45f, 2.11f)
                lineTo(8.09f, 9.91f); arcToRelative(16f, 16f, 0f, false, false, 6f, 6f)
                lineToRelative(1.27f, -1.27f)
                arcToRelative(2f, 2f, 0f, false, true, 2.11f, -0.45f)
                arcToRelative(12.84f, 12.84f, 0f, false, false, 2.81f, 0.7f)
                arcTo(2f, 2f, 0f, false, true, 22f, 16.92f); close()
            }
        }
    }

    val PhoneOutgoing: ImageVector by lazy {
        lucide("PhoneOutgoing") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(22f, 8f); verticalLineTo(2f); horizontalLineToRelative(-6f)
                moveTo(16f, 8f); lineToRelative(6f, -6f)
                moveTo(22f, 16.92f); verticalLineToRelative(3f)
                arcToRelative(2f, 2f, 0f, false, true, -2.18f, 2f)
                arcToRelative(19.79f, 19.79f, 0f, false, true, -8.63f, -3.07f)
                arcToRelative(19.5f, 19.5f, 0f, false, true, -6f, -6f)
                arcToRelative(19.79f, 19.79f, 0f, false, true, -3.07f, -8.67f)
                arcTo(2f, 2f, 0f, false, true, 4.11f, 2f); horizontalLineToRelative(3f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 1.72f)
                arcToRelative(12.84f, 12.84f, 0f, false, false, 0.7f, 2.81f)
                arcToRelative(2f, 2f, 0f, false, true, -0.45f, 2.11f)
                lineTo(8.09f, 9.91f); arcToRelative(16f, 16f, 0f, false, false, 6f, 6f)
                lineToRelative(1.27f, -1.27f)
                arcToRelative(2f, 2f, 0f, false, true, 2.11f, -0.45f)
                arcToRelative(12.84f, 12.84f, 0f, false, false, 2.81f, 0.7f)
                arcTo(2f, 2f, 0f, false, true, 22f, 16.92f); close()
            }
        }
    }

    val PhoneMissed: ImageVector by lazy {
        lucide("PhoneMissed") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(22f, 2f); lineToRelative(-6f, 6f)
                moveTo(16f, 2f); lineToRelative(6f, 6f)
                moveTo(22f, 16.92f); verticalLineToRelative(3f)
                arcToRelative(2f, 2f, 0f, false, true, -2.18f, 2f)
                arcToRelative(19.79f, 19.79f, 0f, false, true, -8.63f, -3.07f)
                arcToRelative(19.5f, 19.5f, 0f, false, true, -6f, -6f)
                arcToRelative(19.79f, 19.79f, 0f, false, true, -3.07f, -8.67f)
                arcTo(2f, 2f, 0f, false, true, 4.11f, 2f); horizontalLineToRelative(3f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 1.72f)
                arcToRelative(12.84f, 12.84f, 0f, false, false, 0.7f, 2.81f)
                arcToRelative(2f, 2f, 0f, false, true, -0.45f, 2.11f)
                lineTo(8.09f, 9.91f); arcToRelative(16f, 16f, 0f, false, false, 6f, 6f)
                lineToRelative(1.27f, -1.27f)
                arcToRelative(2f, 2f, 0f, false, true, 2.11f, -0.45f)
                arcToRelative(12.84f, 12.84f, 0f, false, false, 2.81f, 0.7f)
                arcTo(2f, 2f, 0f, false, true, 22f, 16.92f); close()
            }
        }
    }

    val PhoneOff: ImageVector by lazy {
        lucide("PhoneOff") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(10.68f, 13.31f)
                arcToRelative(16f, 16f, 0f, false, false, 3.41f, 2.6f)
                lineToRelative(1.27f, -1.27f)
                arcToRelative(2f, 2f, 0f, false, true, 2.11f, -0.45f)
                arcToRelative(12.84f, 12.84f, 0f, false, false, 2.81f, 0.7f)
                arcTo(2f, 2f, 0f, false, true, 22f, 16.92f)
                verticalLineToRelative(3f)
                arcToRelative(2f, 2f, 0f, false, true, -2.18f, 2f)
                arcToRelative(19.79f, 19.79f, 0f, false, true, -8.63f, -3.07f)
                arcToRelative(19.42f, 19.42f, 0f, false, true, -3.33f, -2.67f)
                moveTo(5.16f, 13.34f)
                arcToRelative(19.79f, 19.79f, 0f, false, true, -3.07f, -8.67f)
                arcTo(2f, 2f, 0f, false, true, 4.11f, 2f)
                horizontalLineToRelative(3f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 1.72f)
                arcToRelative(12.84f, 12.84f, 0f, false, false, 0.7f, 2.81f)
                arcToRelative(2f, 2f, 0f, false, true, -0.45f, 2.11f)
                lineTo(8.09f, 9.91f)
                moveTo(2f, 2f); lineToRelative(20f, 20f)
            }
        }
    }

    val Menu: ImageVector by lazy {
        lucide("Menu") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 6f); horizontalLineToRelative(16f)
                moveTo(4f, 12f); horizontalLineToRelative(16f)
                moveTo(4f, 18f); horizontalLineToRelative(16f)
            }
        }
    }

    val Sun: ImageVector by lazy {
        lucide("Sun") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 8f); arcToRelative(4f, 4f, 0f, true, false, 0f, 8f)
                arcToRelative(4f, 4f, 0f, true, false, 0f, -8f); close()
                moveTo(12f, 2f); verticalLineToRelative(2f)
                moveTo(12f, 20f); verticalLineToRelative(2f)
                moveTo(4.93f, 4.93f); lineToRelative(1.41f, 1.41f)
                moveTo(17.66f, 17.66f); lineToRelative(1.41f, 1.41f)
                moveTo(2f, 12f); horizontalLineToRelative(2f)
                moveTo(20f, 12f); horizontalLineToRelative(2f)
                moveTo(6.34f, 17.66f); lineToRelative(-1.41f, 1.41f)
                moveTo(19.07f, 4.93f); lineToRelative(-1.41f, 1.41f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        lucide("Moon") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f)
                arcToRelative(6f, 6f, 0f, false, false, 9f, 9f)
                arcToRelative(9f, 9f, 0f, true, true, -9f, -9f)
                close()
            }
        }
    }

    val Search: ImageVector by lazy {
        lucide("Search") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(11f, 3f); arcToRelative(8f, 8f, 0f, true, false, 0f, 16f)
                arcToRelative(8f, 8f, 0f, true, false, 0f, -16f); close()
                moveTo(21f, 21f); lineToRelative(-4.35f, -4.35f)
            }
        }
    }

    val Mic: ImageVector by lazy {
        lucide("Mic") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 2f); arcToRelative(3f, 3f, 0f, false, false, -3f, 3f)
                verticalLineToRelative(7f); arcToRelative(3f, 3f, 0f, false, false, 6f, 0f)
                verticalLineTo(5f); arcToRelative(3f, 3f, 0f, false, false, -3f, -3f); close()
                moveTo(19f, 10f); verticalLineToRelative(2f)
                arcToRelative(7f, 7f, 0f, false, true, -14f, 0f); verticalLineToRelative(-2f)
                moveTo(12f, 19f); verticalLineToRelative(3f)
            }
        }
    }

    val MicOff: ImageVector by lazy {
        lucide("MicOff") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(2f, 2f); lineToRelative(20f, 20f)
                moveTo(18.89f, 13.23f); arcTo(7.12f, 7.12f, 0f, false, false, 19f, 12f); verticalLineToRelative(-2f)
                moveTo(5f, 10f); verticalLineToRelative(2f); arcToRelative(7f, 7f, 0f, false, false, 12f, 5f)
                moveTo(15f, 9.34f); verticalLineTo(5f); arcToRelative(3f, 3f, 0f, false, false, -5.68f, -1.33f)
                moveTo(9f, 9f); verticalLineToRelative(3f); arcToRelative(3f, 3f, 0f, false, false, 5.12f, 2.12f)
                moveTo(12f, 19f); verticalLineToRelative(3f)
            }
        }
    }

    val Home: ImageVector by lazy {
        lucide("Home") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15f, 21f); verticalLineToRelative(-8f)
                arcToRelative(1f, 1f, 0f, false, false, -1f, -1f)
                horizontalLineToRelative(-4f)
                arcToRelative(1f, 1f, 0f, false, false, -1f, 1f)
                verticalLineToRelative(8f)
                moveTo(3f, 10f); arcToRelative(2f, 2f, 0f, false, true, 0.71f, -1.53f)
                lineToRelative(7f, -6f); arcToRelative(2f, 2f, 0f, false, true, 2.58f, 0f)
                lineToRelative(7f, 6f); arcTo(2f, 2f, 0f, false, true, 21f, 10f)
                verticalLineToRelative(9f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); close()
            }
        }
    }

    val Keypad: ImageVector by lazy {
        lucide("Keypad") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                val xs = listOf(6f, 12f, 18f)
                val ys = listOf(5f, 11f, 17f)
                for (y in ys) {
                    for (x in xs) {
                        moveTo(x - 1f, y)
                        arcToRelative(1f, 1f, 0f, true, false, 2f, 0f)
                        arcToRelative(1f, 1f, 0f, true, false, -2f, 0f)
                    }
                }
                moveTo(11f, 21.5f); arcToRelative(1f, 1f, 0f, true, false, 2f, 0f)
                arcToRelative(1f, 1f, 0f, true, false, -2f, 0f)
            }
        }
    }

    val Users: ImageVector by lazy {
        lucide("Users") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(16f, 21f); verticalLineToRelative(-2f); arcToRelative(4f, 4f, 0f, false, false, -4f, -4f)
                horizontalLineTo(6f); arcToRelative(4f, 4f, 0f, false, false, -4f, 4f); verticalLineToRelative(2f)
                moveTo(9f, 3f); arcToRelative(4f, 4f, 0f, true, false, 0f, 8f)
                arcToRelative(4f, 4f, 0f, true, false, 0f, -8f); close()
                moveTo(22f, 21f); verticalLineToRelative(-2f); arcToRelative(4f, 4f, 0f, false, false, -3f, -3.87f)
                moveTo(16f, 3.13f); arcToRelative(4f, 4f, 0f, false, true, 0f, 7.75f)
            }
        }
    }

    val UserPlus: ImageVector by lazy {
        lucide("UserPlus") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(16f, 21f); verticalLineToRelative(-2f); arcToRelative(4f, 4f, 0f, false, false, -4f, -4f)
                horizontalLineTo(6f); arcToRelative(4f, 4f, 0f, false, false, -4f, 4f); verticalLineToRelative(2f)
                moveTo(9f, 3f); arcToRelative(4f, 4f, 0f, true, false, 0f, 8f)
                arcToRelative(4f, 4f, 0f, true, false, 0f, -8f); close()
                moveTo(19f, 8f); verticalLineToRelative(6f)
                moveTo(22f, 11f); horizontalLineToRelative(-6f)
            }
        }
    }

    val Ban: ImageVector by lazy {
        lucide("Ban") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 2f); arcToRelative(10f, 10f, 0f, true, false, 0f, 20f)
                arcToRelative(10f, 10f, 0f, true, false, 0f, -20f); close()
                moveTo(4.93f, 4.93f); lineToRelative(14.14f, 14.14f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        lucide("Settings") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12.22f, 2f); horizontalLineToRelative(-0.44f); arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                verticalLineToRelative(0.18f); arcToRelative(2f, 2f, 0f, false, true, -1f, 1.73f)
                lineToRelative(-0.43f, 0.25f); arcToRelative(2f, 2f, 0f, false, true, -2f, 0f)
                lineToRelative(-0.15f, -0.08f); arcToRelative(2f, 2f, 0f, false, false, -2.73f, 0.73f)
                lineToRelative(-0.22f, 0.38f); arcToRelative(2f, 2f, 0f, false, false, 0.73f, 2.73f)
                lineToRelative(0.15f, 0.1f); arcToRelative(2f, 2f, 0f, false, true, 1f, 1.72f)
                verticalLineToRelative(0.51f); arcToRelative(2f, 2f, 0f, false, true, -1f, 1.74f)
                lineToRelative(-0.15f, 0.09f); arcToRelative(2f, 2f, 0f, false, false, -0.73f, 2.73f)
                lineToRelative(0.22f, 0.38f); arcToRelative(2f, 2f, 0f, false, false, 2.73f, 0.73f)
                lineToRelative(0.15f, -0.08f); arcToRelative(2f, 2f, 0f, false, true, 2f, 0f)
                lineToRelative(0.43f, 0.25f); arcToRelative(2f, 2f, 0f, false, true, 1f, 1.73f)
                verticalLineTo(20f); arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                horizontalLineToRelative(0.44f); arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                verticalLineToRelative(-0.18f); arcToRelative(2f, 2f, 0f, false, true, 1f, -1.73f)
                lineToRelative(0.43f, -0.25f); arcToRelative(2f, 2f, 0f, false, true, 2f, 0f)
                lineToRelative(0.15f, 0.08f); arcToRelative(2f, 2f, 0f, false, false, 2.73f, -0.73f)
                lineToRelative(0.22f, -0.39f); arcToRelative(2f, 2f, 0f, false, false, -0.73f, -2.73f)
                lineToRelative(-0.15f, -0.08f); arcToRelative(2f, 2f, 0f, false, true, -1f, -1.74f)
                verticalLineToRelative(-0.5f); arcToRelative(2f, 2f, 0f, false, true, 1f, -1.74f)
                lineToRelative(0.15f, -0.09f); arcToRelative(2f, 2f, 0f, false, false, 0.73f, -2.73f)
                lineToRelative(-0.22f, -0.38f); arcToRelative(2f, 2f, 0f, false, false, -2.73f, -0.73f)
                lineToRelative(-0.15f, 0.08f); arcToRelative(2f, 2f, 0f, false, true, -2f, 0f)
                lineToRelative(-0.43f, -0.25f); arcToRelative(2f, 2f, 0f, false, true, -1f, -1.73f)
                verticalLineTo(4f); arcToRelative(2f, 2f, 0f, false, false, -2f, -2f); close()
                moveTo(12f, 9f); arcToRelative(3f, 3f, 0f, true, false, 0f, 6f)
                arcToRelative(3f, 3f, 0f, true, false, 0f, -6f); close()
            }
        }
    }

    val Plus: ImageVector by lazy {
        lucide("Plus") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 5f); verticalLineToRelative(14f)
                moveTo(5f, 12f); horizontalLineToRelative(14f)
            }
        }
    }

    val X: ImageVector by lazy {
        lucide("X") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18f, 6f); lineToRelative(-12f, 12f)
                moveTo(6f, 6f); lineToRelative(12f, 12f)
            }
        }
    }

    val Delete: ImageVector by lazy {
        lucide("Delete") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(10f, 5f); horizontalLineToRelative(9f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                verticalLineToRelative(10f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineToRelative(-9f); lineToRelative(-7f, -7f); close()
                moveTo(12f, 9f); lineToRelative(6f, 6f)
                moveTo(18f, 9f); lineToRelative(-6f, 6f)
            }
        }
    }

    val ArrowLeft: ImageVector by lazy {
        lucide("ArrowLeft") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19f, 12f); horizontalLineTo(5f)
                moveTo(12f, 19f); lineToRelative(-7f, -7f); lineToRelative(7f, -7f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        lucide("ChevronRight") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 18f); lineToRelative(6f, -6f); lineToRelative(-6f, -6f)
            }
        }
    }

    val Star: ImageVector by lazy {
        lucide("Star") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 2f); lineToRelative(3.09f, 6.26f); lineTo(22f, 9.27f)
                lineToRelative(-5f, 4.87f); lineToRelative(1.18f, 6.88f)
                lineTo(12f, 17.77f); lineToRelative(-6.18f, 3.25f)
                lineTo(7f, 14.14f); lineTo(2f, 9.27f)
                lineToRelative(6.91f, -1.01f); close()
            }
        }
    }

    val StarFilled: ImageVector by lazy {
        lucide("StarFilled") {
            path(
                fill = lineStroke,
                stroke = lineStroke,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 2f); lineToRelative(3.09f, 6.26f); lineTo(22f, 9.27f)
                lineToRelative(-5f, 4.87f); lineToRelative(1.18f, 6.88f)
                lineTo(12f, 17.77f); lineToRelative(-6.18f, 3.25f)
                lineTo(7f, 14.14f); lineTo(2f, 9.27f)
                lineToRelative(6.91f, -1.01f); close()
            }
        }
    }

    val MessageSquare: ImageVector by lazy {
        lucide("MessageSquare") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 15f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(7f); lineToRelative(-4f, 4f); verticalLineTo(5f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                horizontalLineToRelative(14f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f); close()
            }
        }
    }

    val Copy: ImageVector by lazy {
        lucide("Copy") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(10f, 8f); horizontalLineToRelative(10f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                verticalLineToRelative(10f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(10f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineTo(10f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); close()
                moveTo(4f, 16f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineTo(4f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                horizontalLineToRelative(10f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
            }
        }
    }

    val ClipboardPaste: ImageVector by lazy {
        lucide("ClipboardPaste") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15f, 2f); horizontalLineTo(9f); arcToRelative(1f, 1f, 0f, false, false, -1f, 1f)
                verticalLineToRelative(2f); arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                horizontalLineToRelative(6f); arcToRelative(1f, 1f, 0f, false, false, 1f, -1f)
                verticalLineTo(3f); arcToRelative(1f, 1f, 0f, false, false, -1f, -1f); close()
                moveTo(16f, 4f); horizontalLineToRelative(2f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                verticalLineToRelative(14f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(6f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineTo(6f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); horizontalLineToRelative(2f)
            }
        }
    }

    val Share: ImageVector by lazy {
        lucide("Share") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18f, 2f); arcToRelative(3f, 3f, 0f, true, false, 0f, 6f)
                arcToRelative(3f, 3f, 0f, true, false, 0f, -6f); close()
                moveTo(6f, 9f); arcToRelative(3f, 3f, 0f, true, false, 0f, 6f)
                arcToRelative(3f, 3f, 0f, true, false, 0f, -6f); close()
                moveTo(18f, 16f); arcToRelative(3f, 3f, 0f, true, false, 0f, 6f)
                arcToRelative(3f, 3f, 0f, true, false, 0f, -6f); close()
                moveTo(8.59f, 13.51f); lineToRelative(6.83f, 3.98f)
                moveTo(15.41f, 6.51f); lineToRelative(-6.82f, 3.98f)
            }
        }
    }

    val Pencil: ImageVector by lazy {
        lucide("Pencil") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(17f, 3f); arcToRelative(2.85f, 2.83f, 0f, true, true, 4f, 4f)
                lineTo(7.5f, 20.5f); lineTo(2f, 22f); lineToRelative(1.5f, -5.5f); close()
            }
        }
    }

    val Trash: ImageVector by lazy {
        lucide("Trash") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 6f); horizontalLineToRelative(18f)
                moveTo(19f, 6f); verticalLineToRelative(14f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(7f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(6f)
                moveTo(8f, 6f); verticalLineTo(4f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                horizontalLineToRelative(4f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f); verticalLineToRelative(2f)
                moveTo(10f, 11f); verticalLineToRelative(6f)
                moveTo(14f, 11f); verticalLineToRelative(6f)
            }
        }
    }

    val Volume2: ImageVector by lazy {
        lucide("Volume2") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(11f, 5f); lineTo(6f, 9f); horizontalLineTo(2f); verticalLineToRelative(6f)
                horizontalLineToRelative(4f); lineToRelative(5f, 4f); close()
                moveTo(15.54f, 8.46f); arcToRelative(5f, 5f, 0f, false, true, 0f, 7.07f)
                moveTo(19.07f, 4.93f); arcToRelative(10f, 10f, 0f, false, true, 0f, 14.14f)
            }
        }
    }

    val Bluetooth: ImageVector by lazy {
        lucide("Bluetooth") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(7f, 7f); lineToRelative(10f, 10f); lineToRelative(-5f, 5f)
                verticalLineTo(2f); lineToRelative(5f, 5f); lineTo(7f, 17f)
            }
        }
    }

    val Headphones: ImageVector by lazy {
        lucide("Headphones") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 14f); horizontalLineToRelative(3f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                verticalLineToRelative(3f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineToRelative(-7f); arcToRelative(9f, 9f, 0f, false, true, 18f, 0f)
                verticalLineToRelative(7f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineToRelative(-1f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineToRelative(-3f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); horizontalLineToRelative(3f)
            }
        }
    }

    val Pause: ImageVector by lazy {
        lucide("Pause") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 4f); horizontalLineToRelative(4f); verticalLineToRelative(16f); horizontalLineTo(6f); close()
                moveTo(14f, 4f); horizontalLineToRelative(4f); verticalLineToRelative(16f); horizontalLineToRelative(-4f); close()
            }
        }
    }

    val Play: ImageVector by lazy {
        lucide("Play") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 3f); lineToRelative(14f, 9f); lineToRelative(-14f, 9f); close()
            }
        }
    }

    val Swap: ImageVector by lazy {
        lucide("Swap") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(8f, 3f); lineTo(4f, 7f); lineToRelative(4f, 4f)
                moveTo(4f, 7f); horizontalLineToRelative(16f)
                moveTo(16f, 21f); lineToRelative(4f, -4f); lineToRelative(-4f, -4f)
                moveTo(20f, 17f); horizontalLineTo(4f)
            }
        }
    }

    val Merge: ImageVector by lazy {
        lucide("Merge") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(8f, 6f); lineToRelative(4f, -4f); lineToRelative(4f, 4f)
                moveTo(12f, 2f); verticalLineToRelative(10.3f)
                arcToRelative(4f, 4f, 0f, false, true, -1.17f, 2.83f)
                lineTo(4f, 22f)
                moveTo(20f, 22f); lineToRelative(-5f, -5f)
            }
        }
    }

    val Clock: ImageVector by lazy {
        lucide("Clock") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 2f); arcToRelative(10f, 10f, 0f, true, false, 0f, 20f)
                arcToRelative(10f, 10f, 0f, true, false, 0f, -20f); close()
                moveTo(12f, 6f); verticalLineToRelative(6f); lineToRelative(4f, 2f)
            }
        }
    }

    val SimCard: ImageVector by lazy {
        lucide("SimCard") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 2f); horizontalLineToRelative(8f); lineToRelative(6f, 6f)
                verticalLineToRelative(12f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(6f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineTo(4f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); close()
                moveTo(9f, 13f); horizontalLineToRelative(6f); verticalLineToRelative(5f); horizontalLineTo(9f); close()
            }
        }
    }

    val Voicemail: ImageVector by lazy {
        lucide("Voicemail") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 8f); arcToRelative(4f, 4f, 0f, true, false, 0f, 8f)
                arcToRelative(4f, 4f, 0f, true, false, 0f, -8f); close()
                moveTo(18f, 8f); arcToRelative(4f, 4f, 0f, true, false, 0f, 8f)
                arcToRelative(4f, 4f, 0f, true, false, 0f, -8f); close()
                moveTo(6f, 16f); horizontalLineToRelative(12f)
            }
        }
    }

    val ShieldCheck: ImageVector by lazy {
        lucide("ShieldCheck") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(20f, 13f); curveToRelative(0f, 5f, -3.5f, 7.5f, -7.66f, 8.95f)
                arcToRelative(1f, 1f, 0f, false, true, -0.67f, -0.01f)
                curveTo(7.5f, 20.5f, 4f, 18f, 4f, 13f); verticalLineTo(6f)
                arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                curveToRelative(2f, 0f, 4.5f, -1.2f, 6.24f, -2.72f)
                arcToRelative(1.17f, 1.17f, 0f, false, true, 1.52f, 0f)
                curveTo(14.51f, 3.81f, 17f, 5f, 19f, 5f)
                arcToRelative(1f, 1f, 0f, false, true, 1f, 1f); close()
                moveTo(9f, 12f); lineToRelative(2f, 2f); lineToRelative(4f, -4f)
            }
        }
    }

    val AlertTriangle: ImageVector by lazy {
        lucide("AlertTriangle") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(21.73f, 18f); lineToRelative(-8f, -14f); arcToRelative(2f, 2f, 0f, false, false, -3.48f, 0f)
                lineToRelative(-8f, 14f); arcTo(2f, 2f, 0f, false, false, 4f, 21f)
                horizontalLineToRelative(16f); arcToRelative(2f, 2f, 0f, false, false, 1.73f, -3f); close()
                moveTo(12f, 9f); verticalLineToRelative(4f)
                moveTo(12f, 17f); horizontalLineToRelative(0.01f)
            }
        }
    }

    val Info: ImageVector by lazy {
        lucide("Info") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 2f); arcToRelative(10f, 10f, 0f, true, false, 0f, 20f)
                arcToRelative(10f, 10f, 0f, true, false, 0f, -20f); close()
                moveTo(12f, 16f); verticalLineToRelative(-4f)
                moveTo(12f, 8f); horizontalLineToRelative(0.01f)
            }
        }
    }

    val Check: ImageVector by lazy {
        lucide("Check") {
            path(stroke = lineStroke, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(20f, 6f); lineTo(9f, 17f); lineToRelative(-5f, -5f)
            }
        }
    }

    val Lock: ImageVector by lazy {
        lucide("Lock") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 11f); horizontalLineToRelative(14f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                verticalLineToRelative(7f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(5f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineToRelative(-7f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); close()
                moveTo(7f, 11f); verticalLineTo(7f); arcToRelative(5f, 5f, 0f, false, true, 10f, 0f); verticalLineToRelative(4f)
            }
        }
    }

    val VolumeX: ImageVector by lazy {
        lucide("VolumeX") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(11f, 5f); lineTo(6f, 9f); horizontalLineTo(2f); verticalLineToRelative(6f)
                horizontalLineToRelative(4f); lineToRelative(5f, 4f); close()
                moveTo(22f, 9f); lineToRelative(-6f, 6f)
                moveTo(16f, 9f); lineToRelative(6f, 6f)
            }
        }
    }

    val Vibrate: ImageVector by lazy {
        lucide("Vibrate") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(2f, 8f); lineToRelative(2f, 2f); lineToRelative(-2f, 2f); lineToRelative(2f, 2f); lineToRelative(-2f, 2f)
                moveTo(22f, 8f); lineToRelative(-2f, 2f); lineToRelative(2f, 2f); lineToRelative(-2f, 2f); lineToRelative(2f, 2f)
                moveTo(9f, 5f); horizontalLineToRelative(6f); arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
                verticalLineToRelative(12f); arcToRelative(1f, 1f, 0f, false, true, -1f, 1f)
                horizontalLineTo(9f); arcToRelative(1f, 1f, 0f, false, true, -1f, -1f)
                verticalLineTo(6f); arcToRelative(1f, 1f, 0f, false, true, 1f, -1f); close()
            }
        }
    }

    val Palette: ImageVector by lazy {
        lucide("Palette") {
            path(stroke = lineStroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 2f); arcToRelative(10f, 10f, 0f, false, false, 0f, 20f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, -2f); horizontalLineToRelative(2f)
                arcToRelative(4f, 4f, 0f, false, false, 4f, -4f)
                arcTo(10f, 10f, 0f, false, false, 12f, 2f); close()
                moveTo(7.5f, 10.5f); horizontalLineToRelative(0.01f)
                moveTo(10.5f, 6.5f); horizontalLineToRelative(0.01f)
                moveTo(15.5f, 6.5f); horizontalLineToRelative(0.01f)
                moveTo(17.5f, 11.5f); horizontalLineToRelative(0.01f)
            }
        }
    }
}
