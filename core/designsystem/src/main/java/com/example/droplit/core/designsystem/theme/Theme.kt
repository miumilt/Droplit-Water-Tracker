package com.example.droplit.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Ocean500,
    onPrimary = Color.White,
    primaryContainer = Ocean300,
    onPrimaryContainer = Ocean900,
    secondary = Mint300,
    onSecondary = Ocean900,
    tertiary = Coral300,
    onTertiary = Ocean900,
    background = Cloud50,
    onBackground = Ocean900,
    surface = Color.White,
    onSurface = Ocean900,
    surfaceVariant = Cloud100,
    onSurfaceVariant = Slate700,
    outline = Slate500,
)

private val DarkColors = darkColorScheme(
    primary = Ocean300,
    onPrimary = Ocean900,
    primaryContainer = Ocean700,
    onPrimaryContainer = Cloud50,
    secondary = Mint300,
    onSecondary = Ocean900,
    tertiary = Coral300,
    onTertiary = Ocean900,
    background = Ocean900,
    onBackground = Cloud50,
    surface = Ocean800,
    onSurface = Cloud50,
    surfaceVariant = Ocean700,
    onSurfaceVariant = Cloud100,
    outline = Ocean300,
)

@Composable
fun DroplitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = DroplitTypography,
        content = content,
    )
}
