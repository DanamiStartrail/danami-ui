package com.danami.ui.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danami.ui.ui.theme.BackgroundDark
import com.danami.ui.ui.theme.TextAppItem
import com.danami.ui.ui.theme.TextCategory
import com.danami.ui.ui.theme.TextMuted
import com.danami.ui.ui.theme.TextSubtle

@Composable
fun WallpaperSettingsDialog(
    useCustomWallpaper: Boolean,
    wallpaperUri: String?,
    scrimAlpha: Float,
    accentColor: Color,
    onPickImage: () -> Unit,
    onUsePlainDark: () -> Unit,
    onClearCustomWallpaper: () -> Unit,
    onScrimChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1D24),
        titleContentColor = TextAppItem,
        textContentColor = TextCategory,
        title = {
            Text(
                text = "Pengaturan Wallpaper",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (useCustomWallpaper && !wallpaperUri.isNullOrBlank()) {
                        "Status: Gambar kustom aktif"
                    } else {
                        "Status: Latar gelap bawaan"
                    },
                    color = TextCategory,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onPickImage,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = BackgroundDark
                        )
                    ) {
                        Text("Pilih Gambar", fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = onUsePlainDark,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Latar Polos", color = TextCategory, fontSize = 13.sp)
                    }
                }

                if (!wallpaperUri.isNullOrBlank()) {
                    TextButton(onClick = onClearCustomWallpaper) {
                        Text("Hapus Gambar Kustom", color = TextMuted, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Kegelapan Lapisan Scrim: ${(scrimAlpha * 100).toInt()}%",
                    color = TextSubtle,
                    fontSize = 12.sp
                )
                Slider(
                    value = scrimAlpha,
                    onValueChange = onScrimChange,
                    valueRange = 0.1f..0.85f
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Kembali", color = accentColor)
            }
        }
    )
}
