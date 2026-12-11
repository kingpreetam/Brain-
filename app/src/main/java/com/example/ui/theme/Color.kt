package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brain Battle Electric Arcade Palette
val IndigoDeep = Color(0xFF0E0B24)
val IndigoSurface = Color(0xFF171338)
val IndigoSurfaceVariant = Color(0xFF231D4F)
val IndigoCard = Color(0xFF1D1745)

val ElectricCyan = Color(0xFF00E5FF)
val ElectricCyanDark = Color(0xFF0099B8)
val VividCoral = Color(0xFFFF5A79)
val SolarAmber = Color(0xFFFFC107)
val EmeraldSpark = Color(0xFF10E09A)
val RoyalViolet = Color(0xFF8B5CF6)
val MagentaPulse = Color(0xFFEC4899)
val SkyBurst = Color(0xFF38BDF8)

// Light Theme Surfaces
val LightCanvas = Color(0xFFF5F6FF)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE9ECFF)
val LightOnSurface = Color(0xFF14112E)
val LightOnSurfaceMuted = Color(0xFF535075)

// Dark Theme Text
val DarkOnSurface = Color(0xFFF6F7FF)
val DarkOnSurfaceMuted = Color(0xFFB3B0D4)

// Semantic Game Feedback Colors
val SuccessGreen = Color(0xFF16C784)
val ErrorCoral = Color(0xFFFF4D6D)
val WarningAmber = Color(0xFFFFB703)
val CoinGold = Color(0xFFFFC83D)

// Mode-specific signature accents
val ModeLogicColor = Color(0xFF7C4DFF)
val ModeMathColor = Color(0xFF00C2FF)
val ModeMemoryColor = Color(0xFFFF5A79)
val ModeObservationColor = Color(0xFF10D998)
val ModeSpeedColor = Color(0xFFFF9500)
val ModeOddOneOutColor = Color(0xFFEC4899)
val ModeWordColor = Color(0xFF3B82F6)
val ModePatternColor = Color(0xFFA855F7)

// Cosmetic Shop Theme Palettes
data class GameThemePalette(
    val id: String,
    val name: String,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val cardTint: Color
)

object CosmeticThemes {
    val CosmicPulse = GameThemePalette(
        id = "theme_cosmic",
        name = "Cosmic Pulse",
        bgTop = Color(0xFF120C33),
        bgMid = Color(0xFF1D134D),
        bgBottom = Color(0xFF0D0A24),
        primaryAccent = ElectricCyan,
        secondaryAccent = VividCoral,
        cardTint = Color(0xFF211B52)
    )

    val SolarBurst = GameThemePalette(
        id = "theme_solar",
        name = "Solar Flare",
        bgTop = Color(0xFF29132E),
        bgMid = Color(0xFF421933),
        bgBottom = Color(0xFF1A0E22),
        primaryAccent = Color(0xFFFFB703),
        secondaryAccent = Color(0xFFFF5D8F),
        cardTint = Color(0xFF3A1D3D)
    )

    val EmeraldMatrix = GameThemePalette(
        id = "theme_emerald",
        name = "Emerald Lab",
        bgTop = Color(0xFF092229),
        bgMid = Color(0xFF0E343B),
        bgBottom = Color(0xFF06161C),
        primaryAccent = Color(0xFF10E09A),
        secondaryAccent = Color(0xFF38BDF8),
        cardTint = Color(0xFF133B42)
    )

    val RoyalGold = GameThemePalette(
        id = "theme_royal",
        name = "Royal Arena",
        bgTop = Color(0xFF1B1538),
        bgMid = Color(0xFF2D1E59),
        bgBottom = Color(0xFF130E29),
        primaryAccent = Color(0xFFFFD166),
        secondaryAccent = Color(0xFF9B5DE5),
        cardTint = Color(0xFF2B2054)
    )

    val LightCosmic = GameThemePalette(
        id = "theme_light",
        name = "Daylight Studio",
        bgTop = Color(0xFFEEF2FF),
        bgMid = Color(0xFFF6F7FF),
        bgBottom = Color(0xFFE6ECFF),
        primaryAccent = Color(0xFF5B3DF5),
        secondaryAccent = Color(0xFFFF4D6D),
        cardTint = Color(0xFFFFFFFF)
    )

    fun resolve(themeId: String, darkMode: Boolean): GameThemePalette {
        if (!darkMode) return LightCosmic
        return when (themeId) {
            SolarBurst.id -> SolarBurst
            EmeraldMatrix.id -> EmeraldMatrix
            RoyalGold.id -> RoyalGold
            else -> CosmicPulse
        }
    }
}
