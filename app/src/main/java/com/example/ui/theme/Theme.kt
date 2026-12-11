package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalGamePalette = staticCompositionLocalOf { CosmeticThemes.CosmicPulse }
val LocalVisualEffect = staticCompositionLocalOf { "effect_spark" }

private val BrainBattleShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun BrainBattleTheme(
    darkTheme: Boolean = true,
    activeThemeId: String = CosmeticThemes.CosmicPulse.id,
    activeEffectId: String = "effect_spark",
    content: @Composable () -> Unit
) {
    val palette = CosmeticThemes.resolve(activeThemeId, darkTheme)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.primaryAccent,
            onPrimary = IndigoDeep,
            primaryContainer = palette.primaryAccent.copy(alpha = 0.22f),
            onPrimaryContainer = DarkOnSurface,
            secondary = palette.secondaryAccent,
            onSecondary = Color.White,
            secondaryContainer = palette.secondaryAccent.copy(alpha = 0.22f),
            onSecondaryContainer = DarkOnSurface,
            tertiary = SolarAmber,
            onTertiary = IndigoDeep,
            background = palette.bgBottom,
            onBackground = DarkOnSurface,
            surface = palette.cardTint,
            onSurface = DarkOnSurface,
            surfaceVariant = IndigoSurfaceVariant,
            onSurfaceVariant = DarkOnSurfaceMuted,
            outline = Color.White.copy(alpha = 0.16f),
            error = ErrorCoral,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = palette.primaryAccent,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE0DAFF),
            onPrimaryContainer = LightOnSurface,
            secondary = palette.secondaryAccent,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFFFD9E1),
            onSecondaryContainer = LightOnSurface,
            tertiary = Color(0xFFD97706),
            onTertiary = Color.White,
            background = LightCanvas,
            onBackground = LightOnSurface,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightOnSurfaceMuted,
            outline = Color(0xFFCACCE8),
            error = ErrorCoral,
            onError = Color.White
        )
    }

    CompositionLocalProvider(
        LocalGamePalette provides palette,
        LocalVisualEffect provides activeEffectId
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BrainBattleTypography,
            shapes = BrainBattleShapes,
            content = content
        )
    }
}
