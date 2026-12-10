package com.composemediafeed.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = Coral,
    onPrimary = Ink,
    secondary = Amber,
    onSecondary = Ink,
    tertiary = Teal,
    onTertiary = Ink,
    background = Ink,
    onBackground = Mist,
    surface = Ink,
    onSurface = Mist,
    surfaceVariant = InkRaised,
    onSurfaceVariant = MistMuted,
    surfaceContainerLow = InkRaised,
    surfaceContainer = InkRaised,
    surfaceContainerHigh = InkRaised,
    secondaryContainer = InkOutline,
    onSecondaryContainer = Mist,
    outline = InkOutline,
    outlineVariant = InkOutline,
)

private val LightColors = lightColorScheme(
    primary = CoralDeep,
    onPrimary = Paper,
    secondary = AmberDeep,
    onSecondary = Paper,
    tertiary = TealDeep,
    onTertiary = Paper,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = PaperRaised,
    onSurfaceVariant = Slate,
    surfaceContainerLow = PaperRaised,
    surfaceContainer = PaperRaised,
    surfaceContainerHigh = PaperRaised,
    secondaryContainer = PaperOutline,
    onSecondaryContainer = Ink,
    outline = PaperOutline,
    outlineVariant = PaperOutline,
)

@Composable
fun CmfTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = CmfTypography,
        content = content,
    )
}
