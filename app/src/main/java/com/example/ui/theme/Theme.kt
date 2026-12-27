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

private val LightCivicScheme = lightColorScheme(
    primary = CivicNavy,
    onPrimary = Color.White,
    primaryContainer = CivicNavyContainer,
    onPrimaryContainer = OnCivicNavyContainer,
    secondary = SaffronPrimary,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = EmeraldVerified,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = WarmAlabaster,
    onBackground = InkPrimary,
    surface = PureCard,
    onSurface = InkPrimary,
    surfaceVariant = SoftTintSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureCard,
    surfaceContainerLow = Color(0xFFFAF9F5),
    surfaceContainer = SoftTintSurface,
    surfaceContainerHigh = HighSurface,
    outline = StrongOutline,
    outlineVariant = SubtleOutline,
    error = UrgentCrimson,
    onError = Color.White,
    errorContainer = UrgentContainer,
    onErrorContainer = OnUrgentContainer,
)

private val DarkCivicScheme = darkColorScheme(
    primary = DarkNavyPrimary,
    onPrimary = Color(0xFF06203B),
    primaryContainer = CivicNavy,
    onPrimaryContainer = Color(0xFFD6E4F5),
    secondary = DarkSaffron,
    onSecondary = Color(0xFF471A00),
    secondaryContainer = Color(0xFF6B2D05),
    onSecondaryContainer = Color(0xFFFFE5D3),
    tertiary = DarkEmerald,
    onTertiary = Color(0xFF053826),
    tertiaryContainer = Color(0xFF0B5239),
    onTertiaryContainer = EmeraldContainer,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkCard,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkInkMuted,
    surfaceContainerLowest = DarkCanvas,
    surfaceContainerLow = DarkCard,
    surfaceContainer = DarkSurfaceHigh,
    surfaceContainerHigh = Color(0xFF223752),
    outline = DarkOutline,
    outlineVariant = Color(0xFF1F334D),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = UrgentContainer,
)

val SarkariShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun SarkariKaamTheme(
    useHindi: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkCivicScheme else LightCivicScheme
    val typography = buildAppTypography(useDevanagari = useHindi)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = SarkariShapes,
        content = content,
    )
}
