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

private val StudyMissionLightColors = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = AtlasTeal,
    onTertiary = Color.White,
    tertiaryContainer = AtlasTealContainer,
    onTertiaryContainer = OnAtlasTealContainer,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = PureWhiteSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftSlateSurface,
    onSurfaceVariant = InkSecondary,
    outline = SlateBorder,
    outlineVariant = Color(0xFFE2E9F2),
    error = StudyError,
    onError = Color.White,
    errorContainer = StudyErrorContainer,
    onErrorContainer = Color(0xFF410002)
)

private val StudyMissionDarkColors = darkColorScheme(
    primary = LightBluePrimaryDark,
    onPrimary = OnLightBlueDark,
    primaryContainer = NavyContainerDark,
    onPrimaryContainer = OnNavyContainerDark,
    secondary = GoldBright,
    onSecondary = Color(0xFF3E2200),
    secondaryContainer = Color(0xFF563400),
    onSecondaryContainer = GoldContainer,
    tertiary = Color(0xFF63D4C5),
    onTertiary = Color(0xFF003730),
    tertiaryContainer = Color(0xFF005046),
    onTertiaryContainer = AtlasTealContainer,
    background = MidnightBackground,
    onBackground = CloudTextDark,
    surface = MidnightSurface,
    onSurface = CloudTextDark,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = MutedTextDark,
    outline = MidnightBorder,
    outlineVariant = Color(0xFF1D3352),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = StudyErrorContainer
)

val StudyMissionShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun StudyMissionTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (useDark) StudyMissionDarkColors else StudyMissionLightColors,
        typography = StudyMissionTypography,
        shapes = StudyMissionShapes,
        content = content
    )
}
