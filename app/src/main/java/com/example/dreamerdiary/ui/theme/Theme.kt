package com.example.dreamerdiary.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = darkColorScheme(
    primary = PurpleMuted,
    onPrimary = GreyDark,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = OnPurpleDim,
    secondary = GreyVariant,
    onSecondary = OnPurple,
    secondaryContainer = GreyElevated,
    onSecondaryContainer = GreyLight,
    background = GreyDark,
    onBackground = OnPurple,
    surface = GreySurface,
    onSurface = OnPurple,
    surfaceVariant = GreyElevated,
    onSurfaceVariant = GreyLight,
    outline = GreyVariant,
)

@Composable
fun DreamerDiaryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}
