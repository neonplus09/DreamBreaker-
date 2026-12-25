package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.ThemeMode

private val DarkColors = darkColorScheme(
    primary = TealGlow,
    onPrimary = TealDeep,
    primaryContainer = TealContainer,
    onPrimaryContainer = TealOnContainer,
    secondary = WarmAmber,
    onSecondary = AmberDeep,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberOnContainer,
    tertiary = SleepLavender,
    onTertiary = SleepDeep,
    tertiaryContainer = SleepContainer,
    onTertiaryContainer = SleepOnContainer,
    background = NightCanvas,
    onBackground = NightTextPrimary,
    surface = NightSurface,
    onSurface = NightTextPrimary,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = NightTextSecondary,
    surfaceContainerLowest = NightCanvas,
    surfaceContainerLow = NightSurfaceLow,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = NightSurfaceHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = SoftErrorDark,
    errorContainer = SoftErrorContainerDark
)

private val LightColors = lightColorScheme(
    primary = DayTeal,
    onPrimary = DaySurface,
    primaryContainer = DayTealContainer,
    onPrimaryContainer = DayTealOnContainer,
    secondary = DayAmber,
    onSecondary = DaySurface,
    secondaryContainer = DayAmberContainer,
    onSecondaryContainer = DayAmberOnContainer,
    tertiary = DayLavender,
    onTertiary = DaySurface,
    tertiaryContainer = DayLavenderContainer,
    onTertiaryContainer = DayLavenderOnContainer,
    background = DayCanvas,
    onBackground = DayTextPrimary,
    surface = DaySurface,
    onSurface = DayTextPrimary,
    surfaceVariant = DaySurfaceHigh,
    onSurfaceVariant = DayTextSecondary,
    surfaceContainerLowest = DaySurface,
    surfaceContainerLow = DaySurfaceLow,
    surfaceContainer = DaySurface,
    surfaceContainerHigh = DaySurfaceHigh,
    surfaceContainerHighest = DaySurfaceHighest,
    outline = DayOutline,
    outlineVariant = DayOutlineVariant,
    error = SoftErrorLight,
    errorContainer = SoftErrorContainerLight
)

val DreamBreakerShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun DreamBreakerTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colors = if (isDark) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = DreamBreakerTypography,
        shapes = DreamBreakerShapes,
        content = content
    )
}
