package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class ThemePresetOption(
    val id: String,
    val name: String,
    val description: String,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewTertiary: Color,
)

val APP_THEME_PRESETS = listOf(
    ThemePresetOption(
        id = "indigo",
        name = "Aurora Indigo Glass",
        description = "Frosted royal indigo & coral glass widgets",
        previewPrimary = Color(0xFF4338CA),
        previewSecondary = Color(0xFFF95738),
        previewTertiary = Color(0xFF0D9488),
    ),
    ThemePresetOption(
        id = "emerald",
        name = "Emerald Glass",
        description = "Calm frosted emerald & warm gold glass",
        previewPrimary = Color(0xFF047857),
        previewSecondary = Color(0xFFD97706),
        previewTertiary = Color(0xFF0891B2),
    ),
    ThemePresetOption(
        id = "sunset",
        name = "Sunset Rose Glass",
        description = "Translucent crimson rose & amber glass",
        previewPrimary = Color(0xFFE11D48),
        previewSecondary = Color(0xFFEA580C),
        previewTertiary = Color(0xFF7C3AED),
    ),
    ThemePresetOption(
        id = "ocean",
        name = "Ocean Blue Glass",
        description = "Crisp sapphire & cyan frosted glass",
        previewPrimary = Color(0xFF1D4ED8),
        previewSecondary = Color(0xFF0891B2),
        previewTertiary = Color(0xFFD97706),
    ),
    ThemePresetOption(
        id = "violet",
        name = "Royal Violet Glass",
        description = "Luminous violet & vivid pink glass",
        previewPrimary = Color(0xFF7C3AED),
        previewSecondary = Color(0xFFEC4899),
        previewTertiary = Color(0xFF059669),
    ),
)

private fun lightSchemeFor(presetId: String): ColorScheme = when (presetId) {
    "emerald" -> lightColorScheme(
        primary = Color(0xFF047857),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD1FAE5),
        onPrimaryContainer = Color(0xFF064E3B),
        secondary = Color(0xFFD97706),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF78350F),
        tertiary = Color(0xFF0891B2),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFCFFAFE),
        onTertiaryContainer = Color(0xFF164E63),
        background = Color(0xFFE9FBF3),
        onBackground = Color(0xFF0F241D),
        surface = Color.White.copy(alpha = 0.72f),
        onSurface = Color(0xFF0F241D),
        surfaceVariant = Color(0xFFE7F3EE).copy(alpha = 0.68f),
        onSurfaceVariant = Color(0xFF345247),
        outline = Color.White.copy(alpha = 0.75f),
        outlineVariant = Color(0xFFC2DBD0).copy(alpha = 0.65f),
    )

    "sunset" -> lightColorScheme(
        primary = Color(0xFFE11D48),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE4E6),
        onPrimaryContainer = Color(0xFF881337),
        secondary = Color(0xFFEA580C),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFEDD5),
        onSecondaryContainer = Color(0xFF7C2D12),
        tertiary = Color(0xFF7C3AED),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFEDE9FE),
        onTertiaryContainer = Color(0xFF4C1D95),
        background = Color(0xFFFFEFF3),
        onBackground = Color(0xFF281217),
        surface = Color.White.copy(alpha = 0.72f),
        onSurface = Color(0xFF281217),
        surfaceVariant = Color(0xFFFAEAEF).copy(alpha = 0.68f),
        onSurfaceVariant = Color(0xFF5D3A44),
        outline = Color.White.copy(alpha = 0.75f),
        outlineVariant = Color(0xFFEACBD3).copy(alpha = 0.65f),
    )

    "ocean" -> lightColorScheme(
        primary = Color(0xFF1D4ED8),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF1E3A8A),
        secondary = Color(0xFF0891B2),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCFFAFE),
        onSecondaryContainer = Color(0xFF155E75),
        tertiary = Color(0xFFD97706),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFEF3C7),
        onTertiaryContainer = Color(0xFF78350F),
        background = Color(0xFFEAF3FF),
        onBackground = Color(0xFF101C36),
        surface = Color.White.copy(alpha = 0.72f),
        onSurface = Color(0xFF101C36),
        surfaceVariant = Color(0xFFE8F0FC).copy(alpha = 0.68f),
        onSurfaceVariant = Color(0xFF394A6B),
        outline = Color.White.copy(alpha = 0.75f),
        outlineVariant = Color(0xFFC9D8F0).copy(alpha = 0.65f),
    )

    "violet" -> lightColorScheme(
        primary = Color(0xFF7C3AED),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEDE9FE),
        onPrimaryContainer = Color(0xFF4C1D95),
        secondary = Color(0xFFEC4899),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFCE7F3),
        onSecondaryContainer = Color(0xFF831843),
        tertiary = Color(0xFF059669),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD1FAE5),
        onTertiaryContainer = Color(0xFF065F46),
        background = Color(0xFFF3ECFF),
        onBackground = Color(0xFF1E1333),
        surface = Color.White.copy(alpha = 0.72f),
        onSurface = Color(0xFF1E1333),
        surfaceVariant = Color(0xFFF1EBF9).copy(alpha = 0.68f),
        onSurfaceVariant = Color(0xFF4A3D64),
        outline = Color.White.copy(alpha = 0.75f),
        outlineVariant = Color(0xFFD9CEEC).copy(alpha = 0.65f),
    )

    else -> lightColorScheme(
        primary = IndigoPrimary,
        onPrimary = IndigoOnPrimary,
        primaryContainer = IndigoPrimaryContainer,
        onPrimaryContainer = IndigoOnPrimaryContainer,
        secondary = CoralSecondary,
        onSecondary = CoralOnSecondary,
        secondaryContainer = CoralSecondaryContainer,
        onSecondaryContainer = CoralOnSecondaryContainer,
        tertiary = TealTertiary,
        onTertiary = TealOnTertiary,
        tertiaryContainer = TealTertiaryContainer,
        onTertiaryContainer = TealOnTertiaryContainer,
        background = Color(0xFFEEF0FF),
        onBackground = InkOnBackground,
        surface = Color.White.copy(alpha = 0.72f),
        onSurface = InkOnBackground,
        surfaceVariant = SoftSurfaceVariant.copy(alpha = 0.68f),
        onSurfaceVariant = MutedOnSurfaceVariant,
        outline = Color.White.copy(alpha = 0.75f),
        outlineVariant = OutlineHairline.copy(alpha = 0.65f),
    )
}

private fun darkSchemeFor(presetId: String): ColorScheme = when (presetId) {
    "emerald" -> darkColorScheme(
        primary = Color(0xFF6EE7B7),
        onPrimary = Color(0xFF064E3B),
        primaryContainer = Color(0xFF065F46),
        onPrimaryContainer = Color(0xFFD1FAE5),
        secondary = Color(0xFFFCD34D),
        onSecondary = Color(0xFF78350F),
        secondaryContainer = Color(0xFF92400E),
        onSecondaryContainer = Color(0xFFFEF3C7),
        tertiary = Color(0xFF67E8F9),
        onTertiary = Color(0xFF164E63),
        tertiaryContainer = Color(0xFF155E75),
        onTertiaryContainer = Color(0xFFCFFAFE),
        background = Color(0xFF04130F),
        onBackground = Color(0xFFEAF7F2),
        surface = Color(0xFF102A22).copy(alpha = 0.68f),
        onSurface = Color(0xFFEAF7F2),
        surfaceVariant = Color(0xFF183D32).copy(alpha = 0.56f),
        onSurfaceVariant = Color(0xFFB4D3C8),
        outline = Color.White.copy(alpha = 0.22f),
        outlineVariant = Color.White.copy(alpha = 0.12f),
    )

    "sunset" -> darkColorScheme(
        primary = Color(0xFFFDA4AF),
        onPrimary = Color(0xFF881337),
        primaryContainer = Color(0xFF9F1239),
        onPrimaryContainer = Color(0xFFFFE4E6),
        secondary = Color(0xFFFDBA74),
        onSecondary = Color(0xFF7C2D12),
        secondaryContainer = Color(0xFF9A3412),
        onSecondaryContainer = Color(0xFFFFEDD5),
        tertiary = Color(0xFFC4B5FD),
        onTertiary = Color(0xFF4C1D95),
        tertiaryContainer = Color(0xFF5B21B6),
        onTertiaryContainer = Color(0xFFEDE9FE),
        background = Color(0xFF17070D),
        onBackground = Color(0xFFFFEEF1),
        surface = Color(0xFF2D141C).copy(alpha = 0.68f),
        onSurface = Color(0xFFFFEEF1),
        surfaceVariant = Color(0xFF3E1D28).copy(alpha = 0.56f),
        onSurfaceVariant = Color(0xFFDFC0CA),
        outline = Color.White.copy(alpha = 0.22f),
        outlineVariant = Color.White.copy(alpha = 0.12f),
    )

    "ocean" -> darkColorScheme(
        primary = Color(0xFF93C5FD),
        onPrimary = Color(0xFF1E3A8A),
        primaryContainer = Color(0xFF1E40AF),
        onPrimaryContainer = Color(0xFFDBEAFE),
        secondary = Color(0xFF67E8F9),
        onSecondary = Color(0xFF155E75),
        secondaryContainer = Color(0xFF0E7490),
        onSecondaryContainer = Color(0xFFCFFAFE),
        tertiary = Color(0xFFFCD34D),
        onTertiary = Color(0xFF78350F),
        tertiaryContainer = Color(0xFF92400E),
        onTertiaryContainer = Color(0xFFFEF3C7),
        background = Color(0xFF050F21),
        onBackground = Color(0xFFECF3FF),
        surface = Color(0xFF112340).copy(alpha = 0.68f),
        onSurface = Color(0xFFECF3FF),
        surfaceVariant = Color(0xFF1B345C).copy(alpha = 0.56f),
        onSurfaceVariant = Color(0xFFB6C9E8),
        outline = Color.White.copy(alpha = 0.22f),
        outlineVariant = Color.White.copy(alpha = 0.12f),
    )

    "violet" -> darkColorScheme(
        primary = Color(0xFFC4B5FD),
        onPrimary = Color(0xFF4C1D95),
        primaryContainer = Color(0xFF5B21B6),
        onPrimaryContainer = Color(0xFFEDE9FE),
        secondary = Color(0xFFF9A8D4),
        onSecondary = Color(0xFF831843),
        secondaryContainer = Color(0xFF9D174D),
        onSecondaryContainer = Color(0xFFFCE7F3),
        tertiary = Color(0xFF6EE7B7),
        onTertiary = Color(0xFF065F46),
        tertiaryContainer = Color(0xFF047857),
        onTertiaryContainer = Color(0xFFD1FAE5),
        background = Color(0xFF0E0620),
        onBackground = Color(0xFFF4EEFF),
        surface = Color(0xFF21133B).copy(alpha = 0.68f),
        onSurface = Color(0xFFF4EEFF),
        surfaceVariant = Color(0xFF321E57).copy(alpha = 0.56f),
        onSurfaceVariant = Color(0xFFCDBFE6),
        outline = Color.White.copy(alpha = 0.22f),
        outlineVariant = Color.White.copy(alpha = 0.12f),
    )

    else -> darkColorScheme(
        primary = DarkIndigoPrimary,
        onPrimary = DarkIndigoOnPrimary,
        primaryContainer = DarkIndigoContainer,
        onPrimaryContainer = DarkIndigoOnContainer,
        secondary = DarkCoralSecondary,
        onSecondary = DarkCoralOnSecondary,
        secondaryContainer = DarkCoralContainer,
        onSecondaryContainer = DarkCoralOnContainer,
        tertiary = DarkTealTertiary,
        onTertiary = DarkTealOnTertiary,
        tertiaryContainer = DarkTealContainer,
        onTertiaryContainer = DarkTealOnContainer,
        background = Color(0xFF080D1F),
        onBackground = CloudOnBackground,
        surface = Color(0xFF131D38).copy(alpha = 0.68f),
        onSurface = CloudOnBackground,
        surfaceVariant = Color(0xFF1E2C52).copy(alpha = 0.56f),
        onSurfaceVariant = SoftLavenderText,
        outline = Color.White.copy(alpha = 0.22f),
        outlineVariant = Color.White.copy(alpha = 0.12f),
    )
}

val TopperShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun TopperFocusTheme(
    themePresetId: String = "indigo",
    themeMode: String = "system",
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    val colorScheme = if (useDark) darkSchemeFor(themePresetId) else lightSchemeFor(themePresetId)
    val glassTokens = buildGlassTokens(presetId = themePresetId, isDark = useDark)

    CompositionLocalProvider(LocalGlassTokens provides glassTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = TopperShapes,
            content = content,
        )
    }
}
