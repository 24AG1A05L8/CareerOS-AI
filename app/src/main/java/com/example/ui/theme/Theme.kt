package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CareerExtraColors(
    val bgPrimary: Color,
    val bgSecondary: Color,
    val cardBg: Color,
    val cardElevated: Color,
    val cardBorder: Color,
    val violet: Color,
    val cyan: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean
)

private val DarkExtraColors = CareerExtraColors(
    bgPrimary = ObsidianBg,
    bgSecondary = MidnightSurface,
    cardBg = CardSlate,
    cardElevated = CardElevated,
    cardBorder = SubtleBorderDark,
    violet = VioletPrimary,
    cyan = CyanSecondary,
    success = EmeraldSuccess,
    warning = AmberWarning,
    error = CoralError,
    textPrimary = TextMainDark,
    textSecondary = TextMutedDark,
    isDark = true
)

private val LightExtraColors = CareerExtraColors(
    bgPrimary = LightBg,
    bgSecondary = LightSurface,
    cardBg = LightCard,
    cardElevated = LightCardAlt,
    cardBorder = SubtleBorderLight,
    violet = VioletPrimaryLight,
    cyan = CyanSecondaryLight,
    success = Color(0xFF16A34A),
    warning = Color(0xFFD97706),
    error = Color(0xFFDC2626),
    textPrimary = TextMainLight,
    textSecondary = TextMutedLight,
    isDark = false
)

val LocalCareerColors = staticCompositionLocalOf { DarkExtraColors }

private val CareerDarkColorScheme = darkColorScheme(
    primary = VioletPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF281F56),
    onPrimaryContainer = Color(0xFFE5DEFF),
    secondary = CyanSecondary,
    onSecondary = Color(0xFF042630),
    secondaryContainer = Color(0xFF0B3544),
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = EmeraldSuccess,
    onTertiary = Color(0xFF052E16),
    background = ObsidianBg,
    onBackground = TextMainDark,
    surface = MidnightSurface,
    onSurface = TextMainDark,
    surfaceVariant = CardSlate,
    onSurfaceVariant = TextMutedDark,
    outline = SubtleBorderDark,
    error = CoralError,
    onError = Color.White
)

private val CareerLightColorScheme = lightColorScheme(
    primary = VioletPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = CyanSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF083344),
    tertiary = Color(0xFF16A34A),
    onTertiary = Color.White,
    background = LightBg,
    onBackground = TextMainLight,
    surface = LightSurface,
    onSurface = TextMainLight,
    surfaceVariant = LightCardAlt,
    onSurfaceVariant = TextMutedLight,
    outline = SubtleBorderLight,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val CareerShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object CareerTheme {
    val colors: CareerExtraColors
        @Composable
        get() = LocalCareerColors.current
}

@Composable
fun CareerOSTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CareerDarkColorScheme else CareerLightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalCareerColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CareerTypography,
            shapes = CareerShapes,
            content = content
        )
    }
}
