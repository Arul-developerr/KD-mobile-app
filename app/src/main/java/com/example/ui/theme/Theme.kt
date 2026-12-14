package com.example.ui.theme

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

@Immutable
data class ThulirExtendedColors(
    val canvas: Color,
    val warmSurface: Color,
    val card: Color,
    val cardBorder: Color,
    val selectedCard: Color,
    val forest: Color,
    val deepGreen: Color,
    val lime: Color,
    val limeSoft: Color,
    val harvest: Color,
    val harvestSoft: Color,
    val harvestText: Color,
    val soil: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val error: Color,
    val errorSoft: Color,
    val glassDock: Color,
    val glassDockBorder: Color,
    val shadowColor: Color,
    val isDark: Boolean
)

val LightThulirColors = ThulirExtendedColors(
    canvas = CanvasWhite,
    warmSurface = WarmSurface,
    card = CanvasWhite,
    cardBorder = BorderHairline,
    selectedCard = SelectedGreenTint,
    forest = ForestGreen,
    deepGreen = DeepGreen,
    lime = LimeAccent,
    limeSoft = LimeSoft,
    harvest = HarvestYellow,
    harvestSoft = HarvestSoft,
    harvestText = HarvestText,
    soil = SoilBrown,
    textPrimary = TextCharcoal,
    textSecondary = TextSecondary,
    error = ErrorRed,
    errorSoft = ErrorSoft,
    glassDock = GlassDockLight,
    glassDockBorder = GlassDockBorderLight,
    shadowColor = NaturalShadowLight,
    isDark = false
)

val DarkThulirColors = ThulirExtendedColors(
    canvas = DarkCanvas,
    warmSurface = DarkWarmSurface,
    card = DarkCardSurface,
    cardBorder = DarkBorder,
    selectedCard = DarkSelectedTint,
    forest = ForestGreen,
    deepGreen = DeepGreen,
    lime = LimeAccent,
    limeSoft = Color(0xFF283A21),
    harvest = HarvestYellow,
    harvestSoft = DarkHarvestSoft,
    harvestText = DarkHarvestText,
    soil = SoilBrown,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    error = Color(0xFFE0655E),
    errorSoft = DarkErrorSoft,
    glassDock = GlassDockDark,
    glassDockBorder = GlassDockBorderDark,
    shadowColor = NaturalShadowDark,
    isDark = true
)

val LocalThulirColors = staticCompositionLocalOf { LightThulirColors }
val LocalLanguage = staticCompositionLocalOf { "en" }
val LocalTtsSpeaker = staticCompositionLocalOf<(String) -> Unit> { {} }

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = CanvasWhite,
    primaryContainer = SelectedGreenTint,
    onPrimaryContainer = DeepGreen,
    secondary = LimeAccent,
    onSecondary = TextCharcoal,
    secondaryContainer = LimeSoft,
    onSecondaryContainer = TextCharcoal,
    tertiary = HarvestYellow,
    onTertiary = TextCharcoal,
    tertiaryContainer = HarvestSoft,
    onTertiaryContainer = HarvestText,
    background = WarmSurface,
    onBackground = TextCharcoal,
    surface = CanvasWhite,
    onSurface = TextCharcoal,
    surfaceVariant = WarmSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderHairline,
    error = ErrorRed,
    onError = CanvasWhite,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorRed
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestGreen,
    onPrimary = CanvasWhite,
    primaryContainer = DarkSelectedTint,
    onPrimaryContainer = LimeAccent,
    secondary = LimeAccent,
    onSecondary = TextCharcoal,
    secondaryContainer = Color(0xFF283A21),
    onSecondaryContainer = LimeAccent,
    tertiary = HarvestYellow,
    onTertiary = TextCharcoal,
    tertiaryContainer = DarkHarvestSoft,
    onTertiaryContainer = DarkHarvestText,
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkWarmSurface,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    error = Color(0xFFE0655E),
    onError = DarkCanvas,
    errorContainer = DarkErrorSoft,
    onErrorContainer = Color(0xFFFFB4AE)
)

private val ThulirShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ThulirTheme(
    darkTheme: Boolean = false,
    language: String = "en",
    onSpeak: (String) -> Unit = {},
    content: @Composable () -> Unit
) {
    val extendedColors = if (darkTheme) DarkThulirColors else LightThulirColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = buildThulirTypography(language)

    CompositionLocalProvider(
        LocalThulirColors provides extendedColors,
        LocalLanguage provides language,
        LocalTtsSpeaker provides onSpeak
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = ThulirShapes,
            content = content
        )
    }
}
