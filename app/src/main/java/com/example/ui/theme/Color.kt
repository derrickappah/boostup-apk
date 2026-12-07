package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Accra Kinetic Ledger — Light Palette (Warm Alabaster + Deep Forest Emerald + Burnished Gold)
val LedgerLightBg = Color(0xFFF7F5F0)
val LedgerLightSurface = Color(0xFFFFFFFF)
val LedgerLightSurfaceSubtle = Color(0xFFEFECE4)
val LedgerLightInputFill = Color(0xFFFBF9F5)
val LedgerLightDivider = Color(0xFFEBE7DD)
val LedgerLightOutline = Color(0xFFE0DACD)
val LedgerLightInk = Color(0xFF141311)
val LedgerLightInkMuted = Color(0xFF6B665E)

val ForestEmerald = Color(0xFF0D5C46)
val ForestEmeraldDeep = Color(0xFF093E30)
val ForestEmeraldLight = Color(0xFF157A5E)
val ForestEmeraldSoft = Color(0xFFE6F4EF)
val ForestEmeraldOnSoft = Color(0xFF094232)

val BurnishedGold = Color(0xFFD48C17)
val BurnishedGoldSoft = Color(0xFFFDF3E1)
val BurnishedGoldOnSoft = Color(0xFF7D4F06)

// Accra Kinetic Ledger — Dark Palette (Obsidian Charcoal + Mint Emerald + Warm Amber Gold)
val LedgerDarkBg = Color(0xFF0E0F0E)
val LedgerDarkSurface = Color(0xFF161816)
val LedgerDarkSurfaceSubtle = Color(0xFF1F221F)
val LedgerDarkInputFill = Color(0xFF1A1D1A)
val LedgerDarkDivider = Color(0xFF252925)
val LedgerDarkOutline = Color(0xFF2E332E)
val LedgerDarkInk = Color(0xFFF5F3EE)
val LedgerDarkInkMuted = Color(0xFF9A968E)

val MintEmerald = Color(0xFF2DD4A0)
val MintEmeraldSoft = Color(0xFF102D24)
val WarmAmberGold = Color(0xFFF2B23E)
val WarmAmberGoldSoft = Color(0xFF2E2310)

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
    success = Color(0xFF0D7A56),
    successContainer = Color(0xFFE6F5EE),
    warning = Color(0xFFC27B0E),
    warningContainer = Color(0xFFFDF3E1),
    info = Color(0xFF245EA8),
    infoContainer = Color(0xFFEBF2FC),
    danger = Color(0xFFC83745),
    dangerContainer = Color(0xFFFDECEE),
    cardBorder = Color(0xFFE6E1D6),
    divider = LedgerLightDivider,
    subtleSurface = LedgerLightSurfaceSubtle,
    inputFill = LedgerLightInputFill,
    heroStart = Color(0xFF116B52),
    heroMid = Color(0xFF0D5C46),
    heroEnd = Color(0xFF08392B),
    heroAccent = BurnishedGold,
    pastelViolet = PastelTileColors(Color(0xFFE6F4EF), Color(0xFF0D5C46)),
    pastelMint = PastelTileColors(Color(0xFFE6F5EE), Color(0xFF0D7A56)),
    pastelSky = PastelTileColors(Color(0xFFEBF2FC), Color(0xFF245EA8)),
    pastelPeach = PastelTileColors(Color(0xFFFDF3E1), Color(0xFFC27B0E)),
    pastelRose = PastelTileColors(Color(0xFFFDECEE), Color(0xFFC83745)),
    pastelCyan = PastelTileColors(Color(0xFFE7F5F4), Color(0xFF0F766E))
)

val DarkFintechSemantics = FintechSemanticColors(
    success = Color(0xFF2DD4A0),
    successContainer = Color(0xFF102D24),
    warning = Color(0xFFF2B23E),
    warningContainer = Color(0xFF2E2310),
    info = Color(0xFF6BA6F2),
    infoContainer = Color(0xFF13243B),
    danger = Color(0xFFF46A76),
    dangerContainer = Color(0xFF331518),
    cardBorder = Color(0xFF262A26),
    divider = LedgerDarkDivider,
    subtleSurface = LedgerDarkSurfaceSubtle,
    inputFill = LedgerDarkInputFill,
    heroStart = Color(0xFF135240),
    heroMid = Color(0xFF0E3F31),
    heroEnd = Color(0xFF08271E),
    heroAccent = WarmAmberGold,
    pastelViolet = PastelTileColors(Color(0xFF102D24), Color(0xFF2DD4A0)),
    pastelMint = PastelTileColors(Color(0xFF102D24), Color(0xFF2DD4A0)),
    pastelSky = PastelTileColors(Color(0xFF13243B), Color(0xFF6BA6F2)),
    pastelPeach = PastelTileColors(Color(0xFF2E2310), Color(0xFFF2B23E)),
    pastelRose = PastelTileColors(Color(0xFF331518), Color(0xFFF46A76)),
    pastelCyan = PastelTileColors(Color(0xFF0F2B2A), Color(0xFF2DD4BF))
)

val LocalFintechColors = staticCompositionLocalOf { LightFintechSemantics }
