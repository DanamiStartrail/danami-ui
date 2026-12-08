package com.danami.ui.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danami.ui.model.UiPrefs
import com.danami.ui.ui.theme.TextAppItem
import com.danami.ui.ui.theme.TextCategory
import com.danami.ui.ui.theme.TextMuted
import com.danami.ui.ui.theme.TextSubtle

@Composable
fun UiSettingsDialog(
    uiPrefs: UiPrefs,
    accentColor: Color,
    onOpenThemeSettings: () -> Unit,
    onOpenAnimationSettings: () -> Unit,
    onOpenWallpaperSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val animationSummary = if (uiPrefs.fadeEnabled) {
        "Fade · ${uiPrefs.fadeSpeed.label}"
    } else {
        "Nonaktif"
    }
    val wallpaperSummary = if (uiPrefs.useCustomWallpaper && !uiPrefs.wallpaperUri.isNullOrBlank()) {
        "Gambar kustom · Scrim ${(uiPrefs.scrimAlpha * 100).toInt()}%"
    } else {
        "Latar gelap bawaan"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1D24),
        titleContentColor = TextAppItem,
        textContentColor = TextCategory,
        title = {
            Text(
                text = "Pengaturan UI",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                UiHubItem(
                    title = "Tema & Kepadatan",
                    subtitle = "${uiPrefs.theme.accent.label} ·${if (uiPrefs.theme.spaciousList) "Spacious" else "Compact"}",
                    titleColor = accentColor,
                    onClick = onOpenThemeSettings
                )
                UiHubItem(
                    title = "Animasi",
                    subtitle = animationSummary,
                    titleColor = TextCategory,
                    onClick = onOpenAnimationSettings
                )
                UiHubItem(
                    title = "Wallpaper",
                    subtitle = wallpaperSummary,
                    titleColor = TextCategory,
                    onClick = onOpenWallpaperSettings
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = TextMuted)
            }
        }
    )
}

@Composable
private fun UiHubItem(
    title: String,
    subtitle: String,
    titleColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
    ) {
        Text(
            text = title,
            color = titleColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = subtitle,
            color = TextSubtle,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
