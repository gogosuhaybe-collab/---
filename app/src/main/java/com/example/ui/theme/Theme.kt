package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ShinobiDarkColorScheme = darkColorScheme(
    primary = SharinganCrimson,
    onPrimary = Color.White,
    primaryContainer = DarkCrimson,
    onPrimaryContainer = Color(0xFFFFD9DC),
    secondary = ChakraAmber,
    onSecondary = Color(0xFF1A1000),
    secondaryContainer = Color(0xFF3D2500),
    onSecondaryContainer = Color(0xFFFFE0B2),
    tertiary = LightningCyan,
    onTertiary = Color(0xFF001E2B),
    tertiaryContainer = Color(0xFF0A2E40),
    onTertiaryContainer = Color(0xFFBAE6FD),
    background = ObsidianNight,
    onBackground = IvoryText,
    surface = CharcoalSurface,
    onSurface = IvoryText,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = MistSecondary,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = SlateElevated,
    surfaceContainerHigh = Color(0xFF22293A),
    outline = SteelBorder,
    outlineVariant = Color(0xFF202636),
    error = Color(0xFFFF5252),
    onError = Color.White,
)

private val ShinobiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ShinobiAcademyTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ShinobiDarkColorScheme,
        typography = ShinobiTypography,
        shapes = ShinobiShapes,
        content = content,
    )
}
