package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = AcademicIndigo,
    onPrimary = Color.White,
    primaryContainer = AcademicIndigoContainer,
    onPrimaryContainer = OnAcademicIndigoContainer,
    secondary = WarmAmber,
    onSecondary = Color.White,
    secondaryContainer = WarmAmberContainer,
    onSecondaryContainer = OnWarmAmberContainer,
    tertiary = EmeraldSage,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = WarmPaperBackground,
    onBackground = InkText,
    surface = CrispPaperSurface,
    onSurface = InkText,
    surfaceVariant = SoftPaperVariant,
    onSurfaceVariant = MutedSlateText,
    outline = PaperOutline,
    error = CrimsonError,
    errorContainer = CrimsonContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = LuminousPeriwinkle,
    onPrimary = Color(0xFF0A1947),
    primaryContainer = DeepIndigoContainer,
    onPrimaryContainer = OnDeepIndigoContainer,
    secondary = GoldenLamp,
    onSecondary = Color(0xFF3E2600),
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = OnDarkAmberContainer,
    tertiary = MintSage,
    onTertiary = Color(0xFF003731),
    tertiaryContainer = DarkEmeraldContainer,
    onTertiaryContainer = OnDarkEmeraldContainer,
    background = MidnightSlateBackground,
    onBackground = IvoryText,
    surface = ElevatedInkSurface,
    onSurface = IvoryText,
    surfaceVariant = MidnightVariant,
    onSurfaceVariant = SoftSilverText,
    outline = SlateOutline,
    error = DarkCrimsonError,
    errorContainer = DarkCrimsonContainer
)

val ScholarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ScholarHubTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = ScholarTypography,
        shapes = ScholarShapes,
        content = content
    )
}
