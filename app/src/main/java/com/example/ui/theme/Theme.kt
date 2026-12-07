package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.ThemeMode

private val LightLedgerColorScheme = lightColorScheme(
    primary = ForestEmerald,
    onPrimary = Color.White,
    primaryContainer = ForestEmeraldSoft,
    onPrimaryContainer = ForestEmeraldOnSoft,
    secondary = BurnishedGold,
    onSecondary = Color.White,
    secondaryContainer = BurnishedGoldSoft,
    onSecondaryContainer = BurnishedGoldOnSoft,
    background = LedgerLightBg,
    onBackground = LedgerLightInk,
    surface = LedgerLightSurface,
    onSurface = LedgerLightInk,
    surfaceVariant = LedgerLightSurfaceSubtle,
    onSurfaceVariant = LedgerLightInkMuted,
    outline = LedgerLightOutline,
    outlineVariant = LedgerLightDivider,
    error = Color(0xFFC83745),
    onError = Color.White,
    errorContainer = Color(0xFFFDECEE),
    onErrorContainer = Color(0xFF8F1D28)
)

private val DarkLedgerColorScheme = darkColorScheme(
    primary = MintEmerald,
    onPrimary = Color(0xFF072119),
    primaryContainer = MintEmeraldSoft,
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = WarmAmberGold,
    onSecondary = Color(0xFF261A04),
    secondaryContainer = WarmAmberGoldSoft,
    onSecondaryContainer = Color(0xFFFCE0A2),
    background = LedgerDarkBg,
    onBackground = LedgerDarkInk,
    surface = LedgerDarkSurface,
    onSurface = LedgerDarkInk,
    surfaceVariant = LedgerDarkSurfaceSubtle,
    onSurfaceVariant = LedgerDarkInkMuted,
    outline = LedgerDarkOutline,
    outlineVariant = LedgerDarkDivider,
    error = Color(0xFFF46A76),
    onError = Color(0xFF3A0910),
    errorContainer = Color(0xFF331518),
    onErrorContainer = Color(0xFFFFB4BC)
)

private val LedgerShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun BoostUpTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) DarkLedgerColorScheme else LightLedgerColorScheme
    val semantics = if (isDark) DarkFintechSemantics else LightFintechSemantics

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(LocalFintechColors provides semantics) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = LedgerShapes,
            content = content
        )
    }
}
