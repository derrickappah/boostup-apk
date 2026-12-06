package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.ThemeMode
import com.example.ui.theme.LocalFintechColors
import com.example.ui.theme.PastelTileColors
import com.example.ui.theme.TabularMoneyStyle
import com.example.ui.theme.TabularMonoSmallStyle

@Composable
fun BoostUpLogoMark(
    size: Dp = 56.dp,
    inverted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val semantics = LocalFintechColors.current
    if (inverted) {
        Box(
            modifier = modifier
                .size(size)
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
                )
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(listOf(semantics.heroStart, semantics.heroEnd))
                ),
            contentAlignment = Alignment.Center
        ) {
            BoostUpLoopMonogram(color = Color.White, size = size * 0.62f)
        }
    } else {
        Box(
            modifier = modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            BoostUpLoopMonogram(
                color = MaterialTheme.colorScheme.primary,
                size = size * 0.82f
            )
        }
    }
}

/**
 * Tactile Loop-styled input field with clean label above, soft light fill unfocused,
 * and crisp electric-violet border + pure-white lift on focus.
 */
@Composable
fun LoopInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    fieldTestTag: String? = null
) {
    val semantics = LocalFintechColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp, start = 2.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            placeholder = {
                if (placeholder.isNotBlank()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            leadingIcon = leadingIcon?.let { icon ->
                {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            trailingIcon = trailingContent,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = semantics.inputFill,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = semantics.cardBorder,
                cursorColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fieldTestTag != null) Modifier.testTag(fieldTestTag) else Modifier)
        )
    }
}

/**
 * Tactile electric-violet full-pill CTA button with soft purple glow shadow matching the design sheet.
 */
@Composable
fun LoopPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    showArrowBadge: Boolean = false
) {
    val glowColor = MaterialTheme.colorScheme.primary
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.42f),
            disabledContentColor = Color.White.copy(alpha = 0.85f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .then(
                if (enabled && !loading) {
                    Modifier.shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(999.dp),
                        ambientColor = glowColor.copy(alpha = 0.28f),
                        spotColor = glowColor.copy(alpha = 0.42f)
                    )
                } else {
                    Modifier
                }
            )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(10.dp))
        } else if (showArrowBadge) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

/**
 * Pure floating tactile card with soft diffused indigo-tinted shadow (exact Loop Row 3/4 feel).
 */
@Composable
fun FloatingWhiteCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    cornerRadius: Dp = 20.dp,
    shadowDp: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val semantics = LocalFintechColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val shadowModifier = modifier.shadow(
        elevation = shadowDp,
        shape = shape,
        ambientColor = Color(0x166C4DF6),
        spotColor = Color(0x1E6C4DF6)
    )
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = shadowModifier,
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.75.dp, semantics.cardBorder)
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            modifier = shadowModifier,
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.75.dp, semantics.cardBorder)
        ) {
            Column(content = content)
        }
    }
}

/**
 * Soft grouped container for secondary panels.
 */
@Composable
fun FintechCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = LocalFintechColors.current.subtleSurface,
    content: @Composable ColumnScope.() -> Unit
) {
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    } else {
        Card(
            modifier = modifier,
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}

/**
 * Signature glowing diagonal gradient fintech Balance Card with realistic sweeping glass waves,
 * metallic EMV chip accent, and diffused color shadow matching Row 3 Col 2 of the design sheet.
 */
@Composable
fun PurpleBalanceCard(
    modifier: Modifier = Modifier,
    gradientColors: List<Color>? = null,
    glowColor: Color? = null,
    showChip: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val semantics = LocalFintechColors.current
    val colors = gradientColors ?: listOf(semantics.heroStart, semantics.heroMid, semantics.heroEnd)
    val shadowSpot = glowColor ?: semantics.heroMid
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = shape,
                ambientColor = shadowSpot.copy(alpha = 0.28f),
                spotColor = shadowSpot.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = colors,
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 700f)
                )
            )
            .drawBehind {
                // Sweeping translucent ribbon curves (authentic premium virtual card aesthetic)
                val wave1 = Path().apply {
                    moveTo(size.width * 0.42f, 0f)
                    cubicTo(
                        size.width * 0.56f, size.height * 0.48f,
                        size.width * 0.80f, size.height * 0.35f,
                        size.width, size.height * 0.72f
                    )
                    lineTo(size.width, 0f)
                    close()
                }
                drawPath(wave1, color = Color.White.copy(alpha = 0.11f))

                val wave2 = Path().apply {
                    moveTo(0f, size.height * 0.68f)
                    cubicTo(
                        size.width * 0.25f, size.height * 0.46f,
                        size.width * 0.52f, size.height * 0.94f,
                        size.width * 0.84f, size.height
                    )
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(wave2, color = Color.White.copy(alpha = 0.08f))

                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = size.height * 0.44f,
                    center = Offset(size.width * 0.90f, size.height * 0.16f)
                )

                // Sleek metallic translucent EMV chip mark in top-right area
                if (showChip) {
                    val chipW = 34.dp.toPx()
                    val chipH = 24.dp.toPx()
                    val chipX = size.width - chipW - 22.dp.toPx()
                    val chipY = size.height * 0.44f
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.22f),
                        topLeft = Offset(chipX, chipY),
                        size = Size(chipW, chipH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.42f),
                        topLeft = Offset(chipX, chipY),
                        size = Size(chipW, chipH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.38f),
                        start = Offset(chipX + chipW * 0.35f, chipY),
                        end = Offset(chipX + chipW * 0.35f, chipY + chipH),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.38f),
                        start = Offset(chipX, chipY + chipH * 0.5f),
                        end = Offset(chipX + chipW, chipY + chipH * 0.5f),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            .padding(22.dp)
    ) {
        Column(content = content)
    }
}

@Composable
fun PastelIconBox(
    icon: ImageVector,
    colors: PastelTileColors,
    size: Dp = 46.dp,
    cornerRadius: Dp = 14.dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(colors.bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.fg,
            modifier = Modifier.size(size * 0.48f)
        )
    }
}

/**
 * Pure-white floating operation tile with soft ambient shadow + pastel icon inside,
 * directly reproducing Row 3 Col 2 "Operations" tiles on the design sheet.
 */
@Composable
fun OperationPastelTile(
    label: String,
    icon: ImageVector,
    colors: PastelTileColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantics = LocalFintechColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.75.dp, semantics.cardBorder),
            modifier = Modifier
                .size(58.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = Color(0x146C4DF6),
                    spotColor = Color(0x1C6C4DF6)
                )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(colors.bg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = colors.fg,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun platformVisuals(platform: String): Pair<ImageVector, PastelTileColors> {
    val s = LocalFintechColors.current
    val p = platform.lowercase()
    return when {
        "tiktok" in p -> Icons.Rounded.MusicNote to s.pastelViolet
        "insta" in p -> Icons.Rounded.CameraAlt to s.pastelRose
        "youtube" in p || "yt" in p -> Icons.Rounded.PlayArrow to s.pastelPeach
        "face" in p || "fb" in p -> Icons.Rounded.ThumbUp to s.pastelSky
        "tele" in p || "tg" in p -> Icons.Rounded.Send to s.pastelCyan
        "twitter" in p || p == "x" || "x " in p -> Icons.Rounded.Tag to s.pastelMint
        else -> Icons.Rounded.Public to s.pastelViolet
    }
}

@Composable
fun PlatformIconBadge(
    platform: String,
    size: Dp = 46.dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val (_, pastel) = platformVisuals(platform)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(pastel.bg),
        contentAlignment = Alignment.Center
    ) {
        PlatformBrandGlyph(
            platform = platform,
            size = size * 0.56f
        )
    }
}

@Composable
fun AmountPill(
    text: String,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val semantics = LocalFintechColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = if (isPositive) semantics.successContainer else semantics.dangerContainer
    ) {
        Text(
            text = text,
            style = TabularMoneyStyle,
            color = if (isPositive) semantics.success else semantics.danger,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            maxLines = 1
        )
    }
}

@Composable
fun StatusPill(
    status: String,
    modifier: Modifier = Modifier
) {
    val semantics = LocalFintechColors.current
    val normalized = status.lowercase().trim()
    val (bg, fg) = when {
        normalized in setOf("completed", "approved", "success", "paid", "active", "answered", "resolved") ->
            semantics.successContainer to semantics.success
        normalized in setOf("pending", "processing", "partial", "open", "awaiting") ->
            semantics.warningContainer to semantics.warning
        normalized in setOf("in progress", "in_progress", "running") ->
            semantics.infoContainer to semantics.info
        normalized in setOf("canceled", "cancelled", "failed", "rejected", "refunded", "closed", "banned") ->
            semantics.dangerContainer to semantics.danger
        else ->
            semantics.subtleSurface to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Text(
                text = status.replace("_", " ").replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PlatformTag(
    platform: String,
    modifier: Modifier = Modifier
) {
    val (_, pastel) = platformVisuals(platform)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = pastel.bg
    ) {
        Text(
            text = platform.ifBlank { "SMM" },
            style = MaterialTheme.typography.labelSmall,
            color = pastel.fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                onClick = onAction,
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/**
 * Centered white "Done!" Completion Modal featuring bespoke editorial illustration,
 * modeled directly on Row 3 Col 4 & Row 4 Col 4 of the design sheet.
 */
@Composable
fun CompletionModalDialog(
    title: String,
    message: String,
    buttonLabel: String = "Back to Home",
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_loop_order_done_1796534768139),
                    contentDescription = "Order completed illustration",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(136.dp)
                        .clip(RoundedCornerShape(22.dp))
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Done!",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                LoopPrimaryButton(
                    text = buttonLabel,
                    onClick = onDismiss,
                    modifier = Modifier.testTag("completion_modal_done_button")
                )
            }
        }
    }
}

data class DonutSegment(
    val value: Float,
    val color: Color
)

/**
 * Clean multi-segment Donut Chart modeled on Row 5 Col 4 of the design sheet.
 */
@Composable
fun LoopDonutChart(
    centerValue: String,
    centerLabel: String,
    segments: List<DonutSegment>,
    modifier: Modifier = Modifier
) {
    val trackColor = LocalFintechColors.current.subtleSurface
    Box(
        modifier = modifier.size(188.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(180.dp)) {
            val strokeWidth = 25.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )

            val total = segments.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
            var startAngle = -90f
            segments.filter { it.value > 0f }.forEach { seg ->
                val sweep = (seg.value / total) * 360f
                drawArc(
                    color = seg.color,
                    startAngle = startAngle,
                    sweepAngle = (sweep - 2f).coerceAtLeast(4f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
                startAngle += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerValue,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val semantics = LocalFintechColors.current
    FloatingWhiteCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PastelIconBox(
                icon = icon,
                colors = semantics.pastelViolet,
                size = 58.dp,
                cornerRadius = 18.dp,
                contentDescription = title
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                LoopPrimaryButton(
                    text = actionLabel,
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(0.72f)
                )
            }
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val semantics = LocalFintechColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = semantics.dangerContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Error",
                tint = semantics.danger,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = semantics.danger,
                modifier = Modifier.weight(1f)
            )
            if (onRetry != null) {
                IconButton(
                    onClick = onRetry,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Retry",
                        tint = semantics.danger
                    )
                }
            }
        }
    }
}

@Composable
fun PresetPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantics = LocalFintechColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else semantics.pastelViolet.bg,
        border = if (selected) null else BorderStroke(0.dp, Color.Transparent)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ThemeCycleButton(
    themeMode: ThemeMode,
    onCycleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, label) = when (themeMode) {
        ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness to "Theme: System"
        ThemeMode.LIGHT -> Icons.Outlined.LightMode to "Theme: Light"
        ThemeMode.DARK -> Icons.Outlined.DarkMode to "Theme: Dark"
    }
    val semantics = LocalFintechColors.current
    Surface(
        onClick = onCycleTheme,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, semantics.cardBorder),
        modifier = modifier
            .size(40.dp)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = Color(0x146C4DF6),
                spotColor = Color(0x1A6C4DF6)
            )
            .testTag("theme_toggle_button")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
fun QuietRefCode(text: String) {
    Text(
        text = text,
        style = TabularMonoSmallStyle,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
