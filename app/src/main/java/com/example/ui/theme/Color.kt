package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Vibrant Academic Palette — Light Mode
val IndigoPrimary = Color(0xFF4338CA)
val IndigoOnPrimary = Color(0xFFFFFFFF)
val IndigoPrimaryContainer = Color(0xFFE0E7FF)
val IndigoOnPrimaryContainer = Color(0xFF1E1B4B)

val CoralSecondary = Color(0xFFF95738)
val CoralOnSecondary = Color(0xFFFFFFFF)
val CoralSecondaryContainer = Color(0xFFFFE4DE)
val CoralOnSecondaryContainer = Color(0xFF5C1507)

val TealTertiary = Color(0xFF0D9488)
val TealOnTertiary = Color(0xFFFFFFFF)
val TealTertiaryContainer = Color(0xFFCCFBF1)
val TealOnTertiaryContainer = Color(0xFF042F2E)

val CreamBackground = Color(0xFFFFFBF5)
val InkOnBackground = Color(0xFF13152A)
val WarmSurface = Color(0xFFFFFFFF)
val SoftSurfaceVariant = Color(0xFFF2EFFA)
val MutedOnSurfaceVariant = Color(0xFF4F5370)
val SubtleOutline = Color(0xFFD9D6EB)
val OutlineHairline = Color(0xFFEBE8F5)

// Dark Mode — Midnight Study Sanctuary
val DarkIndigoPrimary = Color(0xFFA5B4FC)
val DarkIndigoOnPrimary = Color(0xFF1E1B4B)
val DarkIndigoContainer = Color(0xFF312E81)
val DarkIndigoOnContainer = Color(0xFFE0E7FF)

val DarkCoralSecondary = Color(0xFFFF9A85)
val DarkCoralOnSecondary = Color(0xFF4A1003)
val DarkCoralContainer = Color(0xFF7A220F)
val DarkCoralOnContainer = Color(0xFFFFE4DE)

val DarkTealTertiary = Color(0xFF5EEAD4)
val DarkTealOnTertiary = Color(0xFF042F2E)
val DarkTealContainer = Color(0xFF115E59)
val DarkTealOnContainer = Color(0xFFCCFBF1)

val MidnightBackground = Color(0xFF0D1024)
val CloudOnBackground = Color(0xFFF1F5FF)
val MidnightSurface = Color(0xFF151936)
val MidnightSurfaceVariant = Color(0xFF1F254D)
val SoftLavenderText = Color(0xFFB5BCDE)
val MidnightOutline = Color(0xFF333B6B)

// Expressive Subject & Feature Colors
object StudyPalette {
    val PhysicsBlue = Color(0xFF2563EB)
    val PhysicsSoft = Color(0xFFDBEAFE)
    val ChemistryGreen = Color(0xFF059669)
    val ChemistrySoft = Color(0xFFD1FAE5)
    val MathsViolet = Color(0xFF7C3AED)
    val MathsSoft = Color(0xFFEDE9FE)
    val BiologyRose = Color(0xFFE11D48)
    val BiologySoft = Color(0xFFFFE4E6)
    val EnglishAmber = Color(0xFFD97706)
    val EnglishSoft = Color(0xFFFEF3C7)
    val GeneralCyan = Color(0xFF0891B2)
    val GeneralSoft = Color(0xFFCFFAFE)

    val SunGold = Color(0xFFFBBF24)
    val BrightCoral = Color(0xFFFF6B4A)
    val NeonMint = Color(0xFF2DD4BF)
    val VividPink = Color(0xFFEC4899)
    val DeepNavy = Color(0xFF18143B)
    val YoutubeRed = Color(0xFFE11D48)

    val ExamCardPalette = listOf(
        Color(0xFF4338CA), // Royal Indigo
        Color(0xFFE11D48), // Vivid Rose
        Color(0xFF0D9488), // Emerald Teal
        Color(0xFFD97706), // Amber Gold
        Color(0xFF7C3AED), // Electric Violet
        Color(0xFF2563EB), // Cobalt Blue
    )

    val HeroAuroraBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF312E81),
            Color(0xFF5B21B6),
            Color(0xFFD946EF),
            Color(0xFFF97316),
        )
    )

    val FocusZenBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0F172A),
            Color(0xFF1E1B4B),
            Color(0xFF0F766E),
        )
    )

    val FocusRingColors = listOf(
        Color(0xFF2DD4BF),
        Color(0xFF38BDF8),
        Color(0xFF818CF8),
        Color(0xFFFBBF24),
    )

    val StrategyHeaderBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF047857),
            Color(0xFF0D9488),
            Color(0xFF2563EB),
        )
    )

    val TestHeaderBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF7C3AED),
            Color(0xFFEC4899),
            Color(0xFFF97316),
        )
    )

    fun forSubject(subject: String): Color = when {
        subject.contains("Phys", ignoreCase = true) -> PhysicsBlue
        subject.contains("Chem", ignoreCase = true) -> ChemistryGreen
        subject.contains("Math", ignoreCase = true) -> MathsViolet
        subject.contains("Bio", ignoreCase = true) -> BiologyRose
        subject.contains("Assam", ignoreCase = true) -> Color(0xFFEA580C)
        subject.contains("Sci", ignoreCase = true) -> GeneralCyan
        subject.contains("Eng", ignoreCase = true) -> EnglishAmber
        subject.contains("Soc", ignoreCase = true) -> BrightCoral
        else -> IndigoPrimary
    }

    fun softForSubject(subject: String): Color = when {
        subject.contains("Phys", ignoreCase = true) -> PhysicsSoft
        subject.contains("Chem", ignoreCase = true) -> ChemistrySoft
        subject.contains("Math", ignoreCase = true) -> MathsSoft
        subject.contains("Bio", ignoreCase = true) -> BiologySoft
        subject.contains("Assam", ignoreCase = true) -> Color(0xFFFFEDD5)
        subject.contains("Sci", ignoreCase = true) -> GeneralSoft
        subject.contains("Eng", ignoreCase = true) -> EnglishSoft
        subject.contains("Soc", ignoreCase = true) -> CoralSecondaryContainer
        else -> IndigoPrimaryContainer
    }
}
