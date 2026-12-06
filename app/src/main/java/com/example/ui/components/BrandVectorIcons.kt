package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Bespoke BoostUp GH vertical loop/spark monogram inspired by the sleek geometric emblem
 * in the attached design sheet (crisp intertwined loops + upward boost silhouette).
 */
@Composable
fun BoostUpLoopMonogram(
    color: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.145f
        val rTop = w * 0.21f
        val rBot = w * 0.25f

        // Upper sleek loop
        drawCircle(
            color = color,
            radius = rTop,
            center = Offset(w * 0.50f, h * 0.31f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // Lower fuller loop with subtle vertical offset
        drawCircle(
            color = color,
            radius = rBot,
            center = Offset(w * 0.50f, h * 0.67f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // Subtle diagonal speed accent spark on top-right
        drawCircle(
            color = color.copy(alpha = 0.9f),
            radius = stroke * 0.42f,
            center = Offset(w * 0.78f, h * 0.20f)
        )
    }
}

/**
 * Authentic custom Canvas brand glyphs for social media platforms (replaces generic Material icons).
 */
@Composable
fun PlatformBrandGlyph(
    platform: String,
    size: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    val p = platform.lowercase()
    val onSurface = MaterialTheme.colorScheme.onSurface
    val primary = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        when {
            "tiktok" in p -> {
                fun drawNote(offsetX: Float, offsetY: Float, color: Color) {
                    val strokeW = w * 0.14f
                    val path = Path().apply {
                        moveTo(w * 0.58f + offsetX, h * 0.14f + offsetY)
                        lineTo(w * 0.58f + offsetX, h * 0.68f + offsetY)
                        cubicTo(
                            w * 0.58f + offsetX, h * 0.84f + offsetY,
                            w * 0.36f + offsetX, h * 0.88f + offsetY,
                            w * 0.28f + offsetX, h * 0.76f + offsetY
                        )
                        cubicTo(
                            w * 0.20f + offsetX, h * 0.64f + offsetY,
                            w * 0.34f + offsetX, h * 0.49f + offsetY,
                            w * 0.47f + offsetX, h * 0.56f + offsetY
                        )
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    val flag = Path().apply {
                        moveTo(w * 0.58f + offsetX, h * 0.18f + offsetY)
                        cubicTo(
                            w * 0.62f + offsetX, h * 0.31f + offsetY,
                            w * 0.72f + offsetX, h * 0.36f + offsetY,
                            w * 0.82f + offsetX, h * 0.36f + offsetY
                        )
                    }
                    drawPath(
                        path = flag,
                        color = color,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                drawNote(-w * 0.04f, -h * 0.03f, Color(0xFF00E5D4))
                drawNote(w * 0.04f, h * 0.03f, Color(0xFFFF0050))
                drawNote(0f, 0f, onSurface)
            }

            "insta" in p -> {
                val igBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFD5949), Color(0xFFD6249F), Color(0xFF6C4DF6))
                )
                val strokeW = w * 0.105f
                drawRoundRect(
                    brush = igBrush,
                    topLeft = Offset(w * 0.12f, h * 0.12f),
                    size = Size(w * 0.76f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
                    style = Stroke(width = strokeW)
                )
                drawCircle(
                    brush = igBrush,
                    radius = w * 0.19f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = Stroke(width = strokeW)
                )
                drawCircle(
                    color = Color(0xFFD6249F),
                    radius = w * 0.055f,
                    center = Offset(w * 0.72f, h * 0.28f)
                )
            }

            "youtube" in p || "yt" in p -> {
                drawRoundRect(
                    color = Color(0xFFFF1A1A),
                    topLeft = Offset(w * 0.06f, h * 0.18f),
                    size = Size(w * 0.88f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
                )
                val playPath = Path().apply {
                    moveTo(w * 0.41f, h * 0.34f)
                    lineTo(w * 0.68f, h * 0.50f)
                    lineTo(w * 0.41f, h * 0.66f)
                    close()
                }
                drawPath(path = playPath, color = Color.White)
            }

            "face" in p || "fb" in p -> {
                drawCircle(
                    color = Color(0xFF1877F2),
                    radius = w * 0.45f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                val strokeW = w * 0.13f
                val fPath = Path().apply {
                    moveTo(w * 0.54f, h * 0.86f)
                    lineTo(w * 0.54f, h * 0.40f)
                    cubicTo(w * 0.54f, h * 0.26f, w * 0.62f, h * 0.24f, w * 0.70f, h * 0.25f)
                }
                drawPath(
                    path = fPath,
                    color = Color.White,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.39f, h * 0.53f),
                    end = Offset(w * 0.67f, h * 0.53f),
                    strokeWidth = strokeW * 0.9f,
                    cap = StrokeCap.Round
                )
            }

            "tele" in p || "tg" in p -> {
                drawCircle(
                    color = Color(0xFF229ED9),
                    radius = w * 0.45f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                val plane = Path().apply {
                    moveTo(w * 0.23f, h * 0.49f)
                    lineTo(w * 0.74f, h * 0.28f)
                    lineTo(w * 0.64f, h * 0.73f)
                    lineTo(w * 0.47f, h * 0.59f)
                    lineTo(w * 0.38f, h * 0.66f)
                    lineTo(w * 0.40f, h * 0.54f)
                    close()
                }
                drawPath(path = plane, color = Color.White)
            }

            "twitter" in p || p == "x" || "x " in p -> {
                val strokeW = w * 0.13f
                drawLine(
                    color = onSurface,
                    start = Offset(w * 0.20f, h * 0.18f),
                    end = Offset(w * 0.80f, h * 0.82f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = onSurface,
                    start = Offset(w * 0.78f, h * 0.18f),
                    end = Offset(w * 0.22f, h * 0.82f),
                    strokeWidth = strokeW * 0.72f,
                    cap = StrokeCap.Round
                )
            }

            else -> {
                val strokeW = w * 0.10f
                drawCircle(
                    color = primary,
                    radius = w * 0.36f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = Stroke(width = strokeW)
                )
                drawLine(
                    color = primary,
                    start = Offset(w * 0.14f, h * 0.50f),
                    end = Offset(w * 0.86f, h * 0.50f),
                    strokeWidth = strokeW * 0.8f
                )
                drawLine(
                    color = primary,
                    start = Offset(w * 0.50f, h * 0.14f),
                    end = Offset(w * 0.50f, h * 0.86f),
                    strokeWidth = strokeW * 0.8f
                )
            }
        }
    }
}
