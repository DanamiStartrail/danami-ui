package com.danami.ui.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DanamiColorScheme = darkColorScheme(
    primary = AccentBlue,
    background = BackgroundDark,
    surface = SurfaceDialogDark,
    onPrimary = BackgroundDark,
    onBackground = TextPrimary,
    onSurface = TextAppItem
)

@Composable
fun DanamiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DanamiColorScheme,
        content = content
    )
}
