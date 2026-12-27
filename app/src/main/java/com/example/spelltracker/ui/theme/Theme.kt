package com.example.spelltracker.ui.theme

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.spelltracker.data.ThemeColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LocalPalette = staticCompositionLocalOf { Palette(ThemeColors.amethyst) }

internal val AppColors: Palette
    @Composable get() = LocalPalette.current

private fun scheme(colors: Palette) = darkColorScheme(
    primary           = colors.primary,
    onPrimary         = colors.text,
    primaryContainer  = colors.highlight,
    onPrimaryContainer= colors.bottom,

    secondary         = colors.accent,
    onSecondary       = colors.bottom,
    secondaryContainer= colors.accentEdge,
    onSecondaryContainer= colors.bottom,

    tertiary          = colors.highlight,
    onTertiary        = colors.bottom,

    background        = colors.bottom,
    onBackground      = colors.text,

    surface           = colors.card,
    onSurface         = colors.text,
    surfaceVariant    = colors.raised,
    onSurfaceVariant  = colors.secondaryText,

    error             = colors.error,
    onError           = colors.bottom,

    outline           = colors.outline,
    outlineVariant    = colors.top,
)

@Composable
fun SpellTrackerTheme(colors: ThemeColors, content: @Composable () -> Unit) {
    val palette = remember(colors) { Palette(colors) }
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(
            colorScheme = remember(palette) { scheme(palette) },
            typography = AppTypography,
            content = content,
        )
    }
}
