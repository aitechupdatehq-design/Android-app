package com.aitechupdate.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import com.aitechupdate.app.ui.theme.BrandPalette

val Navy = Color(BrandPalette.NAVY)
val NavySurface = Color(BrandPalette.NAVY_SURFACE)
val NavySurfaceHigh = Color(BrandPalette.NAVY_SURFACE_HIGH)
val Lime = Color(BrandPalette.LIME)
val Amber = Color(BrandPalette.AMBER)
val OnNavy = Color(BrandPalette.ON_NAVY)
val OnNavyMuted = Color(BrandPalette.ON_NAVY_MUTED)

private val TvBrandColorScheme = darkColorScheme(
    primary = Lime,
    onPrimary = Navy,
    primaryContainer = NavySurfaceHigh,
    onPrimaryContainer = Lime,
    secondary = Amber,
    onSecondary = Navy,
    background = Navy,
    onBackground = OnNavy,
    surface = NavySurface,
    onSurface = OnNavy,
    surfaceVariant = NavySurfaceHigh,
    onSurfaceVariant = OnNavyMuted,
    border = Lime
)

@Composable
fun AITechUpdateTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TvBrandColorScheme,
        content = content
    )
}
