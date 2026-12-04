package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MatchIqDarkColorScheme = darkColorScheme(
    primary = EmeraldSignal,
    onPrimary = BackgroundDeepNavy,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = TextPrimary,
    secondary = ElectricCyan,
    onSecondary = BackgroundDeepNavy,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = AmberCaution,
    onTertiary = BackgroundDeepNavy,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = TextPrimary,
    error = CoralAlert,
    onError = TextPrimary,
    errorContainer = CoralContainer,
    onErrorContainer = TextPrimary,
    background = BackgroundDeepNavy,
    onBackground = TextPrimary,
    surface = SurfaceCharcoal,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = SurfaceCharcoal,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceHigh,
    outline = BorderSubtle,
    outlineVariant = BorderSubtle
)

val MatchIqShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun MatchIqTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MatchIqDarkColorScheme,
        typography = MatchIqTypography,
        shapes = MatchIqShapes,
        content = content
    )
}
