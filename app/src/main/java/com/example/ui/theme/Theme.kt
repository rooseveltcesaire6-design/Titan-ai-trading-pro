package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TitanDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = ObsidianNight,
    primaryContainer = TerminalSurfaceHighlight,
    onPrimaryContainer = NeonCyan,
    secondary = ElectricBlue,
    onSecondary = TextPrimary,
    secondaryContainer = TerminalSurfaceElevated,
    onSecondaryContainer = NeonBlueGlow,
    tertiary = SignalCallGreen,
    onTertiary = ObsidianNight,
    error = SignalPutRed,
    onError = TextPrimary,
    background = DeepNavyBg,
    onBackground = TextPrimary,
    surface = TerminalSurface,
    onSurface = TextPrimary,
    surfaceVariant = TerminalSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = SubtleBorderBlue,
    outlineVariant = DividerNavy
)

val TitanShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun TitanAiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TitanDarkColorScheme,
        typography = TitanTypography,
        shapes = TitanShapes,
        content = content
    )
}
