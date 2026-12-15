package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = KhataMaroon,
    onPrimary = PaperWhite,
    primaryContainer = KhataMaroonSoft,
    onPrimaryContainer = KhataOnMaroonSoft,
    secondary = StudioGold,
    onSecondary = PaperWhite,
    secondaryContainer = StudioGoldSoft,
    onSecondaryContainer = StudioOnGoldSoft,
    background = PaperIvory,
    onBackground = InkCharcoal,
    surface = PaperWhite,
    onSurface = InkCharcoal,
    surfaceVariant = PaperSand,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = PaperIvory,
    surfaceContainer = PaperSand,
    surfaceContainerHigh = PaperSandHigh,
    outline = HairlineWarm,
    outlineVariant = HairlineWarm,
    error = LightKhataSemanticColors.dueRed,
    onError = PaperWhite,
    errorContainer = LightKhataSemanticColors.dueRedContainer,
    onErrorContainer = LightKhataSemanticColors.dueRed
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkMaroonPrimary,
    onPrimary = DarkOnMaroonPrimary,
    primaryContainer = DarkMaroonContainer,
    onPrimaryContainer = DarkOnMaroonContainer,
    secondary = DarkGoldSecondary,
    onSecondary = DarkOnGoldSecondary,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = DarkOnGoldContainer,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkInkMuted,
    surfaceContainerLow = DarkCanvas,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    outline = DarkHairline,
    outlineVariant = DarkHairline,
    error = DarkKhataSemanticColors.dueRed,
    onError = DarkCanvas,
    errorContainer = DarkKhataSemanticColors.dueRedContainer,
    onErrorContainer = DarkKhataSemanticColors.dueRed
)

val StudioKhataShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun StudioKhataTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkKhataSemanticColors else LightKhataSemanticColors

    CompositionLocalProvider(LocalKhataSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = StudioKhataTypography,
            shapes = StudioKhataShapes,
            content = content
        )
    }
}
