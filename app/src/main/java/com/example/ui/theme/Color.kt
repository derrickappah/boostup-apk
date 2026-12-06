package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Design-Sheet Palette (Pure Crisp White + Electric Violet #6C4DF6)
val LoopLightBg = Color(0xFFFFFFFF)
val LoopLightSurface = Color(0xFFFFFFFF)
val LoopLightSurfaceSubtle = Color(0xFFF6F7FB)
val LoopLightInputFill = Color(0xFFF5F6FA)
val LoopLightDivider = Color(0xFFF0F1F6)
val LoopLightOutline = Color(0xFFE6E8F0)
val LoopLightInk = Color(0xFF1A1D29)
val LoopLightInkMuted = Color(0xFF8C93A3)

val LoopViolet = Color(0xFF6C4DF6)
val LoopVioletDeep = Color(0xFF5638E3)
val LoopVioletLight = Color(0xFF866BFF)
val LoopVioletSoft = Color(0xFFF1EDFF)
val LoopVioletOnSoft = Color(0xFF4F34D4)

// Dark Optional Mode (Deep Obsidian + Luminous Violet)
val LoopDarkBg = Color(0xFF0C0E16)
val LoopDarkSurface = Color(0xFF141824)
val LoopDarkSurfaceSubtle = Color(0xFF1B2030)
val LoopDarkInputFill = Color(0xFF1A1F2E)
val LoopDarkDivider = Color(0xFF23293B)
val LoopDarkOutline = Color(0xFF2B3247)
val LoopDarkInk = Color(0xFFF8FAFC)
val LoopDarkInkMuted = Color(0xFF94A0B8)
val LoopDarkViolet = Color(0xFF7C5CFF)
val LoopDarkVioletSoft = Color(0xFF251E4A)

@Immutable
data class PastelTileColors(
    val bg: Color,
    val fg: Color
)

@Immutable
data class FintechSemanticColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val cardBorder: Color,
    val divider: Color,
    val subtleSurface: Color,
    val inputFill: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val heroAccent: Color,
    val pastelViolet: PastelTileColors,
    val pastelMint: PastelTileColors,
    val pastelSky: PastelTileColors,
    val pastelPeach: PastelTileColors,
    val pastelRose: PastelTileColors,
    val pastelCyan: PastelTileColors
)

val LightFintechSemantics = FintechSemanticColors(
    success = Color(0xFF10B981),
    successContainer = Color(0xFFE8FBF3),
    warning = Color(0xFFF59E0B),
    warningContainer = Color(0xFFFFF4E5),
    info = Color(0xFF3B82F6),
    infoContainer = Color(0xFFEAF4FF),
    danger = Color(0xFFF43F5E),
    dangerContainer = Color(0xFFFFEEF1),
    cardBorder = Color(0xFFECEEF5),
    divider = LoopLightDivider,
    subtleSurface = LoopLightSurfaceSubtle,
    inputFill = LoopLightInputFill,
    heroStart = Color(0xFF8163FF),
    heroMid = Color(0xFF6C4DF6),
    heroEnd = Color(0xFF5334DF),
    heroAccent = Color(0xFF34D399),
    pastelViolet = PastelTileColors(Color(0xFFF1EDFF), Color(0xFF6C4DF6)),
    pastelMint = PastelTileColors(Color(0xFFE8FBF3), Color(0xFF10B981)),
    pastelSky = PastelTileColors(Color(0xFFEAF4FF), Color(0xFF2563EB)),
    pastelPeach = PastelTileColors(Color(0xFFFFF3E6), Color(0xFFF97316)),
    pastelRose = PastelTileColors(Color(0xFFFFEBF0), Color(0xFFEC4899)),
    pastelCyan = PastelTileColors(Color(0xFFE6F8FA), Color(0xFF06B6D4))
)

val DarkFintechSemantics = FintechSemanticColors(
    success = Color(0xFF34D399),
    successContainer = Color(0xFF102E26),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF33260F),
    info = Color(0xFF60A5FA),
    infoContainer = Color(0xFF132540),
    danger = Color(0xFFFB7185),
    dangerContainer = Color(0xFF3A1522),
    cardBorder = Color(0xFF242B3D),
    divider = LoopDarkDivider,
    subtleSurface = LoopDarkSurfaceSubtle,
    inputFill = LoopDarkInputFill,
    heroStart = Color(0xFF7B5CFF),
    heroMid = Color(0xFF6142EB),
    heroEnd = Color(0xFF472AC7),
    heroAccent = Color(0xFF34D399),
    pastelViolet = PastelTileColors(Color(0xFF251E4A), Color(0xFFA78BFA)),
    pastelMint = PastelTileColors(Color(0xFF123027), Color(0xFF34D399)),
    pastelSky = PastelTileColors(Color(0xFF142742), Color(0xFF60A5FA)),
    pastelPeach = PastelTileColors(Color(0xFF362213), Color(0xFFFB923C)),
    pastelRose = PastelTileColors(Color(0xFF381629), Color(0xFFF472B6)),
    pastelCyan = PastelTileColors(Color(0xFF102D35), Color(0xFF22D3EE))
)

val LocalFintechColors = staticCompositionLocalOf { LightFintechSemantics }
