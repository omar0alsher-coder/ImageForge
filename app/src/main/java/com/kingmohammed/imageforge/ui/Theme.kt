package com.kingmohammed.imageforge.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Obsidian = Color(0xFF07070C)
val DeepViolet = Color(0xFF1A0B2E)
val NeonMagenta = Color(0xFFFF2E93)
val NeonCyan = Color(0xFF00E5FF)
val GoldGlow = Color(0xFFFFD54A)
val GlassWhite = Color(0x22FFFFFF)

private val ForgeColors = darkColorScheme(
    primary = NeonMagenta,
    onPrimary = Color.White,
    secondary = NeonCyan,
    onSecondary = Obsidian,
    tertiary = GoldGlow,
    onTertiary = Obsidian,
    background = Obsidian,
    onBackground = Color.White,
    surface = DeepViolet,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF241436),
    onSurfaceVariant = Color(0xFFD0C4E0),
    outline = Color(0x55FFFFFF)
)

@Composable
fun Theme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ForgeColors, content = content)
}
