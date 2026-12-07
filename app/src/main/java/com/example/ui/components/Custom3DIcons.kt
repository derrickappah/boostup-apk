package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.getValue
import com.example.ui.theme.BoostUpMotion
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.BoostUpTab

/**
 * Custom 3D glossy clay/beveled squircle container inspired by tactile 3D app icons:
 * - Soft squircle silhouette with top-to-bottom depth gradient
 * - Specular top-edge rim highlight
 * - Subtle bottom inner shadow bevel
 */
@Composable
fun Clay3DSquircle(
    topColor: Color,
    bottomColor: Color,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
    drawGlyph: DrawScope.(w: Float, h: Float) -> Unit
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cr = CornerRadius(w * 0.30f, h * 0.30f)

            // 1. Subtle ground contact shadow
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.22f),
                topLeft = Offset(w * 0.04f, h * 0.08f),
                size = Size(w * 0.92f, h * 0.92f),
                cornerRadius = cr
            )

            // 2. Main 3D clay body gradient
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topColor, bottomColor)
                ),
                topLeft = Offset(w * 0.03f, h * 0.03f),
                size = Size(w * 0.94f, h * 0.92f),
                cornerRadius = cr
            )

            // 3. Soft glossy top specular highlight
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.White.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    startY = h * 0.03f,
                    endY = h * 0.46f
                ),
                topLeft = Offset(w * 0.05f, h * 0.04f),
                size = Size(w * 0.90f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.27f, h * 0.27f)
            )

            // 4. Inner bevel rim stroke
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.38f),
                        Color.Black.copy(alpha = 0.24f)
                    )
                ),
                topLeft = Offset(w * 0.035f, h * 0.035f),
                size = Size(w * 0.93f, h * 0.91f),
                cornerRadius = cr,
                style = Stroke(width = w * 0.032f)
            )

            // 5. Custom embossed glyph
            drawGlyph(w, h)
        }
    }
}

/**
 * Custom 3D beveled squircle navigation icons for every BoostUpTab.
 */
@Composable
fun CustomNav3DIcon(
    tab: BoostUpTab,
    selected: Boolean,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val (topColor, bottomColor, glyphColor) = when {
        selected && tab == BoostUpTab.ORDER -> Triple(Color(0xFFF5B638), Color(0xFFC97B0C), Color(0xFF2B1902))
        selected -> Triple(Color(0xFF157A5E), Color(0xFF08392B), Color(0xFFFFFFFF))
        else -> Triple(Color(0xFF45423D), Color(0xFF282623), Color(0xFFEBE7DD))
    }

    Clay3DSquircle(
        topColor = topColor,
        bottomColor = bottomColor,
        size = size,
        modifier = modifier
    ) { w, h ->
        val shadowOffset = Offset(0f, h * 0.035f)
        val shadowColor = Color.Black.copy(alpha = 0.28f)

        when (tab) {
            BoostUpTab.HOME -> {
                fun housePath(offset: Offset) = Path().apply {
                    moveTo(w * 0.50f + offset.x, h * 0.24f + offset.y)
                    lineTo(w * 0.76f + offset.x, h * 0.47f + offset.y)
                    lineTo(w * 0.70f + offset.x, h * 0.47f + offset.y)
                    lineTo(w * 0.70f + offset.x, h * 0.73f + offset.y)
                    lineTo(w * 0.56f + offset.x, h * 0.73f + offset.y)
                    lineTo(w * 0.56f + offset.x, h * 0.56f + offset.y)
                    lineTo(w * 0.44f + offset.x, h * 0.56f + offset.y)
                    lineTo(w * 0.44f + offset.x, h * 0.73f + offset.y)
                    lineTo(w * 0.30f + offset.x, h * 0.73f + offset.y)
                    lineTo(w * 0.30f + offset.x, h * 0.47f + offset.y)
                    lineTo(w * 0.24f + offset.x, h * 0.47f + offset.y)
                    close()
                }
                drawPath(housePath(shadowOffset), shadowColor)
                drawPath(housePath(Offset.Zero), glyphColor)
            }

            BoostUpTab.HISTORY -> {
                val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
                listOf(0.35f to 0.68f, 0.50f to 0.72f, 0.65f to 0.56f).forEach { (yFrac, xEnd) ->
                    drawLine(shadowColor, Offset(w * 0.28f, h * yFrac + shadowOffset.y), Offset(w * xEnd, h * yFrac + shadowOffset.y), stroke.width, StrokeCap.Round)
                    drawLine(glyphColor, Offset(w * 0.28f, h * yFrac), Offset(w * xEnd, h * yFrac), stroke.width, StrokeCap.Round)
                }
            }

            BoostUpTab.ORDER -> {
                fun boltPath(offset: Offset) = Path().apply {
                    moveTo(w * 0.55f + offset.x, h * 0.20f + offset.y)
                    lineTo(w * 0.28f + offset.x, h * 0.54f + offset.y)
                    lineTo(w * 0.48f + offset.x, h * 0.54f + offset.y)
                    lineTo(w * 0.43f + offset.x, h * 0.80f + offset.y)
                    lineTo(w * 0.72f + offset.x, h * 0.45f + offset.y)
                    lineTo(w * 0.52f + offset.x, h * 0.45f + offset.y)
                    close()
                }
                drawPath(boltPath(shadowOffset), shadowColor)
                drawPath(boltPath(Offset.Zero), glyphColor)
            }

            BoostUpTab.WALLET -> {
                val cr = CornerRadius(w * 0.09f, h * 0.09f)
                drawRoundRect(shadowColor, Offset(w * 0.24f, h * 0.31f + shadowOffset.y), Size(w * 0.52f, h * 0.38f), cr)
                drawRoundRect(glyphColor, Offset(w * 0.24f, h * 0.31f), Size(w * 0.52f, h * 0.38f), cr)
                drawCircle(bottomColor, radius = w * 0.055f, center = Offset(w * 0.64f, h * 0.50f))
            }

            BoostUpTab.SUPPORT -> {
                fun bubblePath(offset: Offset) = Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            left = w * 0.24f + offset.x,
                            top = h * 0.26f + offset.y,
                            right = w * 0.76f + offset.x,
                            bottom = h * 0.64f + offset.y,
                            cornerRadius = CornerRadius(w * 0.14f, h * 0.14f)
                        )
                    )
                    moveTo(w * 0.36f + offset.x, h * 0.62f + offset.y)
                    lineTo(w * 0.28f + offset.x, h * 0.76f + offset.y)
                    lineTo(w * 0.48f + offset.x, h * 0.62f + offset.y)
                    close()
                }
                drawPath(bubblePath(shadowOffset), shadowColor)
                drawPath(bubblePath(Offset.Zero), glyphColor)
            }

            BoostUpTab.ADMIN -> {
                fun shieldPath(offset: Offset) = Path().apply {
                    moveTo(w * 0.50f + offset.x, h * 0.22f + offset.y)
                    lineTo(w * 0.74f + offset.x, h * 0.32f + offset.y)
                    lineTo(w * 0.70f + offset.x, h * 0.60f + offset.y)
                    lineTo(w * 0.50f + offset.x, h * 0.77f + offset.y)
                    lineTo(w * 0.30f + offset.x, h * 0.60f + offset.y)
                    lineTo(w * 0.26f + offset.x, h * 0.32f + offset.y)
                    close()
                }
                drawPath(shieldPath(shadowOffset), shadowColor)
                drawPath(shieldPath(Offset.Zero), glyphColor)
            }
        }
    }
}

/**
 * Custom 3D beveled squircle platform icons for TikTok, Instagram, YouTube, Facebook, X, Telegram.
 */
@Composable
fun CustomPlatform3DIcon(
    platform: String,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val p = platform.lowercase()
    val (topColor, bottomColor) = when {
        "tiktok" in p -> Color(0xFF2B2B30) to Color(0xFF101014)
        "insta" in p -> Color(0xFFF77737) to Color(0xFFC13584)
        "youtube" in p || "yt" in p -> Color(0xFFFF3B30) to Color(0xFFB80D0A)
        "face" in p || "fb" in p -> Color(0xFF3B82F6) to Color(0xFF164EC4)
        "twitter" in p || p == "x" || " x " in p -> Color(0xFF2D2E32) to Color(0xFF0E0F12)
        "tele" in p || "tg" in p -> Color(0xFF38BDF8) to Color(0xFF0284C7)
        else -> Color(0xFF157A5E) to Color(0xFF08392B)
    }

    Clay3DSquircle(
        topColor = topColor,
        bottomColor = bottomColor,
        size = size,
        modifier = modifier
    ) { w, h ->
        val shadow = Color.Black.copy(alpha = 0.28f)
        val dy = h * 0.03f

        when {
            "tiktok" in p -> {
                // Embossed 3D TikTok musical note with cyan/coral offset
                val stroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                fun drawNote(color: Color, ox: Float, oy: Float) {
                    val path = Path().apply {
                        moveTo(w * 0.56f + ox, h * 0.24f + oy)
                        lineTo(w * 0.56f + ox, h * 0.62f + oy)
                        cubicTo(w * 0.56f + ox, h * 0.74f + oy, w * 0.34f + ox, h * 0.76f + oy, w * 0.34f + ox, h * 0.62f + oy)
                        cubicTo(w * 0.34f + ox, h * 0.52f + oy, w * 0.45f + ox, h * 0.50f + oy, w * 0.48f + ox, h * 0.52f + oy)
                        moveTo(w * 0.56f + ox, h * 0.28f + oy)
                        cubicTo(w * 0.60f + ox, h * 0.38f + oy, w * 0.69f + ox, h * 0.41f + oy, w * 0.73f + ox, h * 0.41f + oy)
                    }
                    drawPath(path, color, style = stroke)
                }
                drawNote(Color(0xFF25F4EE), -w * 0.03f, -h * 0.02f)
                drawNote(Color(0xFFFE2C55), w * 0.03f, h * 0.02f)
                drawNote(Color.White, 0f, 0f)
            }

            "insta" in p -> {
                val stroke = Stroke(width = w * 0.075f)
                drawRoundRect(shadow, Offset(w * 0.25f, h * 0.25f + dy), Size(w * 0.50f, h * 0.50f), CornerRadius(w * 0.14f, h * 0.14f), style = stroke)
                drawRoundRect(Color.White, Offset(w * 0.25f, h * 0.25f), Size(w * 0.50f, h * 0.50f), CornerRadius(w * 0.14f, h * 0.14f), style = stroke)
                drawCircle(Color.White, radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawCircle(Color.White, radius = w * 0.042f, center = Offset(w * 0.64f, h * 0.36f))
            }

            "youtube" in p || "yt" in p -> {
                fun playPath(oy: Float) = Path().apply {
                    moveTo(w * 0.40f, h * 0.31f + oy)
                    lineTo(w * 0.68f, h * 0.50f + oy)
                    lineTo(w * 0.40f, h * 0.69f + oy)
                    close()
                }
                drawPath(playPath(dy), shadow)
                drawPath(playPath(0f), Color.White)
            }

            "face" in p || "fb" in p -> {
                val stroke = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                fun drawF(color: Color, oy: Float) {
                    val path = Path().apply {
                        moveTo(w * 0.63f, h * 0.26f + oy)
                        lineTo(w * 0.54f, h * 0.26f + oy)
                        cubicTo(w * 0.48f, h * 0.26f + oy, w * 0.46f, h * 0.30f + oy, w * 0.46f, h * 0.36f + oy)
                        lineTo(w * 0.46f, h * 0.74f + oy)
                        moveTo(w * 0.36f, h * 0.48f + oy)
                        lineTo(w * 0.60f, h * 0.48f + oy)
                    }
                    drawPath(path, color, style = stroke)
                }
                drawF(shadow, dy)
                drawF(Color.White, 0f)
            }

            "twitter" in p || p == "x" || " x " in p -> {
                val sw = w * 0.095f
                drawLine(shadow, Offset(w * 0.30f, h * 0.28f + dy), Offset(w * 0.70f, h * 0.72f + dy), sw, StrokeCap.Round)
                drawLine(shadow, Offset(w * 0.70f, h * 0.28f + dy), Offset(w * 0.30f, h * 0.72f + dy), sw, StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.30f, h * 0.28f), Offset(w * 0.70f, h * 0.72f), sw, StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.70f, h * 0.28f), Offset(w * 0.30f, h * 0.72f), sw, StrokeCap.Round)
            }

            "tele" in p || "tg" in p -> {
                fun planePath(oy: Float) = Path().apply {
                    moveTo(w * 0.74f, h * 0.28f + oy)
                    lineTo(w * 0.24f, h * 0.48f + oy)
                    lineTo(w * 0.44f, h * 0.56f + oy)
                    lineTo(w * 0.64f, h * 0.72f + oy)
                    close()
                }
                drawPath(planePath(dy), shadow)
                drawPath(planePath(0f), Color.White)
            }

            else -> {
                drawCircle(shadow, radius = w * 0.22f, center = Offset(w * 0.50f, h * 0.50f + dy), style = Stroke(w * 0.08f))
                drawCircle(Color.White, radius = w * 0.22f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(w * 0.08f))
            }
        }
    }
}

/**
 * Custom 3D beveled squircle hamburger menu icon that smoothly morphs into an X when [isOpen] is true.
 */
@Composable
fun CustomMenu3DIcon(
    isOpen: Boolean = false,
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = BoostUpMotion.easeInOutTween(BoostUpMotion.DURATION_STANDARD_MS),
        label = "menu_to_x_morph"
    )
    Clay3DSquircle(
        topColor = Color(0xFF157A5E),
        bottomColor = Color(0xFF08392B),
        size = size,
        modifier = modifier
    ) { w, h ->
        val shadow = Color.Black.copy(alpha = 0.28f)
        val dy = h * 0.03f
        val strokeW = w * 0.085f

        val leftX = w * 0.28f
        val rightX = w * 0.72f
        val xLeft = w * 0.32f
        val xRight = w * 0.68f

        // Top bar -> diagonal \
        val topStartX = leftX + (xLeft - leftX) * progress
        val topStartY = h * 0.34f + (h * 0.32f - h * 0.34f) * progress
        val topEndX = rightX + (xRight - rightX) * progress
        val topEndY = h * 0.34f + (h * 0.68f - h * 0.34f) * progress

        // Bottom bar -> diagonal /
        val botStartX = leftX + (xLeft - leftX) * progress
        val botStartY = h * 0.66f + (h * 0.68f - h * 0.66f) * progress
        val botEndX = w * 0.58f + (xRight - w * 0.58f) * progress
        val botEndY = h * 0.66f + (h * 0.32f - h * 0.66f) * progress

        // Middle bar fades & contracts smoothly
        val midAlpha = (1f - progress * 1.4f).coerceIn(0f, 1f)
        if (midAlpha > 0.01f) {
            val midInset = w * 0.12f * progress
            drawLine(shadow.copy(alpha = 0.28f * midAlpha), Offset(leftX + midInset, h * 0.50f + dy), Offset(rightX - midInset, h * 0.50f + dy), strokeW, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = midAlpha), Offset(leftX + midInset, h * 0.50f), Offset(rightX - midInset, h * 0.50f), strokeW, StrokeCap.Round)
        }

        drawLine(shadow, Offset(topStartX, topStartY + dy), Offset(topEndX, topEndY + dy), strokeW, StrokeCap.Round)
        drawLine(Color.White, Offset(topStartX, topStartY), Offset(topEndX, topEndY), strokeW, StrokeCap.Round)

        drawLine(shadow, Offset(botStartX, botStartY + dy), Offset(botEndX, botEndY + dy), strokeW, StrokeCap.Round)
        drawLine(Color.White, Offset(botStartX, botStartY), Offset(botEndX, botEndY), strokeW, StrokeCap.Round)
    }
}
