package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ChiliCoral,
    onPrimary = Color.White,
    primaryContainer = ChiliContainer,
    onPrimaryContainer = OnChiliContainer,
    secondary = EmeraldLeaf,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = OnEmeraldContainer,
    tertiary = TurmericGold,
    onTertiary = Color.White,
    tertiaryContainer = TurmericContainer,
    onTertiaryContainer = OnTurmericContainer,
    background = CreamBackground,
    onBackground = InkPrimary,
    surface = CreamSurface,
    onSurface = InkPrimary,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAF3ED),
    surfaceContainer = CreamSurfaceVariant,
    surfaceContainerHigh = Color(0xFFEEE3DA),
    surfaceContainerHighest = Color(0xFFE5D7CC),
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = Color(0xFFBA1A1A),
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = ChiliCoralLight,
    onPrimary = Color(0xFF680014),
    primaryContainer = ChiliContainerDark,
    onPrimaryContainer = OnChiliContainerDark,
    secondary = EmeraldLeafLight,
    onSecondary = Color(0xFF003824),
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = OnEmeraldContainerDark,
    tertiary = TurmericGoldLight,
    onTertiary = Color(0xFF472500),
    tertiaryContainer = TurmericContainerDark,
    onTertiaryContainer = OnTurmericContainerDark,
    background = EspressoBackground,
    onBackground = CreamTextDark,
    surface = EspressoSurface,
    onSurface = CreamTextDark,
    surfaceVariant = EspressoSurfaceVariant,
    onSurfaceVariant = MutedTextDark,
    surfaceContainerLowest = Color(0xFF0E0B0A),
    surfaceContainerLow = Color(0xFF1A1413),
    surfaceContainer = EspressoSurfaceVariant,
    surfaceContainerHigh = Color(0xFF362C28),
    surfaceContainerHighest = Color(0xFF423632),
    outline = EspressoOutline,
    outlineVariant = EspressoOutlineVariant,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

val DeshiFoodShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun DeshiFoodTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DeshiFoodTypography,
        shapes = DeshiFoodShapes,
        content = content,
    )
}
