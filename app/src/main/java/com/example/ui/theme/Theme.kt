package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PageProDarkScheme = darkColorScheme(
    primary = VioletPrimary,
    onPrimary = TextPrimary,
    primaryContainer = VioletContainer,
    onPrimaryContainer = VioletBright,
    secondary = GuideCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = Color(0xFF0E3342),
    onSecondaryContainer = Color(0xFF67E8F9),
    tertiary = SnapMagenta,
    onTertiary = TextPrimary,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceElevated,
    surfaceContainerHigh = StudioSurfaceHighest,
    surfaceContainerHighest = Color(0xFF2B304D),
    outline = StudioBorder,
    outlineVariant = Color(0xFF22263D),
    error = RestrictionRed,
    onError = TextPrimary,
)

private fun Color(argb: Long) = androidx.compose.ui.graphics.Color(argb)

@Composable
fun PageProTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = PageProDarkScheme,
        typography = StudioTypography,
        content = content,
    )
}
