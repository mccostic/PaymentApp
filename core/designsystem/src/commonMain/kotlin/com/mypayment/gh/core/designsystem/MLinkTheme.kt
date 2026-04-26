package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

@Composable
fun MLinkTheme(
    preference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (preference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (isDark) darkMLinkColorScheme() else lightMLinkColorScheme(),
        content = content
    )
}

fun darkMLinkColorScheme() = darkColorScheme(
    primary = MLinkColors.Green500,
    onPrimary = MLinkColors.White,
    primaryContainer = MLinkColors.Green800,
    secondary = MLinkColors.Green400,
    background = MLinkColors.Dark900,
    surface = MLinkColors.Dark800,
    surfaceVariant = MLinkColors.Dark700,
    onBackground = MLinkColors.DarkTextPrimary,
    onSurface = MLinkColors.DarkTextPrimary,
    onSurfaceVariant = MLinkColors.DarkTextSecondary,
    outline = MLinkColors.Dark600,
    outlineVariant = MLinkColors.Dark700,
    error = MLinkColors.Red500,
    onError = MLinkColors.White,
)

fun lightMLinkColorScheme() = lightColorScheme(
    primary = MLinkColors.Green500,
    onPrimary = MLinkColors.White,
    primaryContainer = MLinkColors.Green100,
    secondary = MLinkColors.Green400,
    background = MLinkColors.Gray50,
    surface = MLinkColors.White,
    surfaceVariant = MLinkColors.Gray100,
    onBackground = MLinkColors.Gray900,
    onSurface = MLinkColors.Gray900,
    onSurfaceVariant = MLinkColors.Gray600,
    outline = MLinkColors.Gray200,
    outlineVariant = MLinkColors.Gray100,
    error = MLinkColors.Red500,
    onError = MLinkColors.White,
)
