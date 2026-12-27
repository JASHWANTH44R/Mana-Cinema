package com.manacinema.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ManaDarkColorScheme = darkColorScheme(
    primary = ManaPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3A0A12),
    onPrimaryContainer = Color(0xFFFFD9DE),
    secondary = ManaSecondary,
    onSecondary = Color.White,
    secondaryContainer = ManaSurfaceElevated,
    onSecondaryContainer = ManaTextPrimary,
    tertiary = ManaHighlightCyan,
    onTertiary = Color(0xFF002023),
    tertiaryContainer = Color(0xFF003238),
    onTertiaryContainer = ManaHighlightCyan,
    background = ManaBackground,
    onBackground = ManaTextPrimary,
    surface = ManaSurface,
    onSurface = ManaTextPrimary,
    surfaceVariant = ManaSurfaceVariant,
    onSurfaceVariant = ManaTextSecondary,
    surfaceContainerLowest = ManaBackground,
    surfaceContainerLow = Color(0xFF0F0F12),
    surfaceContainer = ManaSurface,
    surfaceContainerHigh = ManaSurfaceVariant,
    surfaceContainerHighest = ManaSurfaceElevated,
    outline = ManaBorder,
    outlineVariant = Color(0xFF22222A),
    error = ManaError,
    onError = Color.White,
    errorContainer = ManaErrorContainer,
    onErrorContainer = Color(0xFFFFDAD6),
)

val ManaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun ManaCinemaTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ManaDarkColorScheme,
        typography = ManaTypography,
        shapes = ManaShapes,
        content = content,
    )
}
