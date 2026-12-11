package com.aitechupdate.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Dark-first, matching the iOS app's look: deep navy surfaces, lime accent.
private val BrandColorScheme = darkColorScheme(
    primary = Lime,
    onPrimary = Navy,
    secondary = Amber,
    onSecondary = Navy,
    background = Navy,
    onBackground = OnNavy,
    surface = NavySurface,
    onSurface = OnNavy,
    surfaceVariant = NavySurfaceHigh,
    onSurfaceVariant = OnNavyMuted,
    outline = Lime
)

@Composable
fun AITechUpdateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BrandColorScheme,
        content = content
    )
}
