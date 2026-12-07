package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = SepiaPrimary,
    onPrimary = ParchmentLight,
    primaryContainer = ParchmentWarm,
    onPrimaryContainer = SepiaPrimaryDark,
    secondary = SepiaSecondary,
    onSecondary = ParchmentLight,
    secondaryContainer = ParchmentDark,
    onSecondaryContainer = SepiaPrimaryDark,
    tertiary = ScriptureGold,
    onTertiary = ParchmentLight,
    tertiaryContainer = ParchmentWarm,
    onTertiaryContainer = ScriptureGoldDark,
    background = ParchmentBase,
    onBackground = TextPrimaryDark,
    surface = CardBackground,
    onSurface = TextPrimaryDark,
    surfaceVariant = ParchmentWarm,
    onSurfaceVariant = TextSecondaryDark,
    outline = ParchmentBorder,
    outlineVariant = CardBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkSepiaPrimary,
    onPrimary = DarkParchmentBackground,
    primaryContainer = DarkParchmentSurface,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkSepiaSecondary,
    onSecondary = DarkParchmentBackground,
    secondaryContainer = DarkParchmentSurface,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = ScriptureGold,
    onTertiary = DarkParchmentBackground,
    tertiaryContainer = DarkParchmentSurface,
    onTertiaryContainer = DarkTextPrimary,
    background = DarkParchmentBackground,
    onBackground = DarkTextPrimary,
    surface = DarkParchmentSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkParchmentBorder,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkParchmentBorder,
    outlineVariant = DarkParchmentSurface
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
