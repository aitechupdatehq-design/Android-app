package com.aitechupdate.wear.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import com.aitechupdate.app.ui.theme.BrandPalette

val Navy = Color(BrandPalette.NAVY)
val NavySurface = Color(BrandPalette.NAVY_SURFACE)
val NavySurfaceHigh = Color(BrandPalette.NAVY_SURFACE_HIGH)
val Lime = Color(BrandPalette.LIME)
val Amber = Color(BrandPalette.AMBER)
val OnNavy = Color(BrandPalette.ON_NAVY)
val OnNavyMuted = Color(BrandPalette.ON_NAVY_MUTED)

private val WearBrandColorScheme = ColorScheme(
    primary = Lime,
    onPrimary = Navy,
    primaryContainer = NavySurfaceHigh,
    onPrimaryContainer = Lime,
    secondary = Amber,
    onSecondary = Navy,
    background = Navy,
    onBackground = OnNavy,
    surfaceContainer = NavySurface,
    surfaceContainerLow = Navy,
    surfaceContainerHigh = NavySurfaceHigh,
    onSurface = OnNavy,
    onSurfaceVariant = OnNavyMuted,
    outline = Lime
)

@Composable
fun AITechUpdateWearTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WearBrandColorScheme,
        content = content
    )
}
