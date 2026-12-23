package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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

private val LightColors = lightColorScheme(
    primary = HearthTerracotta,
    onPrimary = HearthOnPrimary,
    primaryContainer = HearthPrimaryContainer,
    onPrimaryContainer = HearthOnPrimaryContainer,
    secondary = SaltTeal,
    onSecondary = SaltOnSecondary,
    secondaryContainer = SaltSecondaryContainer,
    onSecondaryContainer = SaltOnSecondaryContainer,
    tertiary = EmberAmber,
    onTertiary = EmberOnTertiary,
    tertiaryContainer = EmberTertiaryContainer,
    onTertiaryContainer = EmberOnTertiaryContainer,
    background = LinenBackground,
    onBackground = EspressoOnBackground,
    surface = LinenBackground,
    onSurface = EspressoOnBackground,
    surfaceVariant = WarmSandVariant,
    onSurfaceVariant = WarmUmberOnVariant,
    surfaceContainerLowest = LightContainerLowest,
    surfaceContainerLow = LightContainerLow,
    surfaceContainer = LightContainer,
    surfaceContainerHigh = LightContainerHigh,
    surfaceContainerHighest = LightContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = AlertRedLight,
    onError = Color.White,
    errorContainer = AlertRedContainerLight,
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColors = darkColorScheme(
    primary = HearthTerracottaLight,
    onPrimary = HearthDarkOnPrimary,
    primaryContainer = HearthDarkPrimaryContainer,
    onPrimaryContainer = HearthDarkOnPrimaryContainer,
    secondary = SaltTealLight,
    onSecondary = SaltDarkOnSecondary,
    secondaryContainer = SaltDarkSecondaryContainer,
    onSecondaryContainer = SaltDarkOnSecondaryContainer,
    tertiary = EmberAmberLight,
    onTertiary = EmberDarkOnTertiary,
    tertiaryContainer = EmberDarkTertiaryContainer,
    onTertiaryContainer = EmberDarkOnTertiaryContainer,
    background = NightHearthBg,
    onBackground = NightHearthOnBg,
    surface = NightHearthBg,
    onSurface = NightHearthOnBg,
    surfaceVariant = NightSandVariant,
    onSurfaceVariant = NightOnVariant,
    surfaceContainerLowest = NightHearthBg,
    surfaceContainerLow = DarkContainerLow,
    surfaceContainer = DarkContainer,
    surfaceContainerHigh = DarkContainerHigh,
    surfaceContainerHighest = DarkContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = AlertRedDark,
    onError = Color(0xFF601410),
    errorContainer = AlertRedContainerDark,
    onErrorContainer = Color(0xFFF9DEDC)
)

@Immutable
data class SemanticColors(
    val safe: Color,
    val safeContainer: Color,
    val caution: Color,
    val cautionContainer: Color
)

private val LightSemanticColors = SemanticColors(
    safe = SafeGreenLight,
    safeContainer = SafeGreenContainerLight,
    caution = EmberAmber,
    cautionContainer = EmberTertiaryContainer
)

private val DarkSemanticColors = SemanticColors(
    safe = SafeGreenDark,
    safeContainer = SafeGreenContainerDark,
    caution = EmberAmberLight,
    cautionContainer = EmberDarkTertiaryContainer
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

val TeploSilShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TeploSilTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = TeploSilShapes,
            content = content
        )
    }
}
