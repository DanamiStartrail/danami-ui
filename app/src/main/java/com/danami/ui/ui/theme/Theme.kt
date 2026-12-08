package com.danami.ui.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import com.danami.ui.model.AccentOption

@Composable
fun DanamiTheme(
    accent: AccentOption = AccentOption.ICE_BLUE,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = accent.color,
        background = BackgroundDark,
        surface = SurfaceDialogDark,
        onPrimary = BackgroundDark,
        onBackground = TextPrimary,
        onSurface = TextAppItem
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
