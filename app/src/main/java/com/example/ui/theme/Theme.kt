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

private val LightLoopColorScheme = lightColorScheme(
    primary = LoopViolet,
    onPrimary = Color.White,
    primaryContainer = LoopVioletSoft,
    onPrimaryContainer = LoopVioletOnSoft,
    secondary = Color(0xFF10B981),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8FBF3),
    onSecondaryContainer = Color(0xFF065F46),
    background = LoopLightBg,
    onBackground = LoopLightInk,
    surface = LoopLightSurface,
    onSurface = LoopLightInk,
    surfaceVariant = LoopLightSurfaceSubtle,
    onSurfaceVariant = LoopLightInkMuted,
    outline = LoopLightOutline,
    outlineVariant = LoopLightDivider,
    error = Color(0xFFF43F5E),
    onError = Color.White,
    errorContainer = Color(0xFFFFEEF1),
    onErrorContainer = Color(0xFFBE123C)
)

private val DarkLoopColorScheme = darkColorScheme(
    primary = LoopDarkViolet,
    onPrimary = Color.White,
    primaryContainer = LoopDarkVioletSoft,
    onPrimaryContainer = Color(0xFFDCD4FF),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF123027),
    onSecondaryContainer = Color(0xFFA7F3D0),
    background = LoopDarkBg,
    onBackground = LoopDarkInk,
    surface = LoopDarkSurface,
    onSurface = LoopDarkInk,
    surfaceVariant = LoopDarkSurfaceSubtle,
    onSurfaceVariant = LoopDarkInkMuted,
    outline = LoopDarkOutline,
    outlineVariant = LoopDarkDivider,
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519),
    errorContainer = Color(0xFF3A1522),
    onErrorContainer = Color(0xFFFDA4AF)
)

private val LoopShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
    val colorScheme = if (isDark) DarkLoopColorScheme else LightLoopColorScheme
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
            shapes = LoopShapes,
            content = content
        )
    }
}
