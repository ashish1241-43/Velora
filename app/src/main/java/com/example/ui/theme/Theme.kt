package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VeloraDarkColorScheme = darkColorScheme(
    primary = VeloraNeonGreen,
    onPrimary = VeloraBgMain,
    primaryContainer = VeloraDeepGreen,
    onPrimaryContainer = VeloraNeonGreen,
    secondary = VeloraGold,
    onSecondary = VeloraBgMain,
    secondaryContainer = Color(0xFF2B2210),
    onSecondaryContainer = VeloraGold,
    tertiary = VeloraPrimaryGreen,
    onTertiary = VeloraBgMain,
    background = VeloraBgMain,
    onBackground = VeloraWhite,
    surface = VeloraBgSecondary,
    onSurface = VeloraWhite,
    surfaceVariant = VeloraCardBg,
    onSurfaceVariant = VeloraTextSecondary,
    surfaceContainerLow = VeloraBgSecondary,
    surfaceContainer = VeloraCardBg,
    surfaceContainerHigh = VeloraCardElevated,
    outline = VeloraSurfaceOutline,
    outlineVariant = Color(0xFF1A2A21),
    error = VeloraError,
    onError = VeloraWhite
)

private val VeloraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VeloraTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VeloraDarkColorScheme,
        typography = VeloraTypography,
        shapes = VeloraShapes,
        content = content
    )
}
