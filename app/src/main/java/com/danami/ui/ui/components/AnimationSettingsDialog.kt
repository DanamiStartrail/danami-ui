package com.danami.ui.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danami.ui.model.FadeSpeed
import com.danami.ui.ui.theme.BackgroundDark
import com.danami.ui.ui.theme.TextAppItem
import com.danami.ui.ui.theme.TextCategory
import com.danami.ui.ui.theme.TextSubtle

@Composable
fun AnimationSettingsDialog(
    fadeEnabled: Boolean,
    fadeSpeed: FadeSpeed,
    accentColor: Color,
    onToggleFade: (Boolean) -> Unit,
    onSelectSpeed: (FadeSpeed) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1D24),
        titleContentColor = TextAppItem,
        textContentColor = TextCategory,
        title = {
            Text(
                text = "Pengaturan Animasi",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Efek Fade In / Out",
                            color = TextAppItem,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = if (fadeEnabled) "Transisi halus aktif" else "Transisi instan tanpa jeda",
                            color = TextSubtle,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = fadeEnabled,
                        onCheckedChange = onToggleFade,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = BackgroundDark,
                            checkedTrackColor = accentColor
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Kecepatan Durasi",
                    color = TextSubtle,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                FadeSpeed.entries.forEach { speed ->
                    val selected = speed == fadeSpeed
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = fadeEnabled) { onSelectSpeed(speed) }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = speed.label,
                            color = when {
                                !fadeEnabled -> TextSubtle
                                selected -> accentColor
                                else -> TextCategory
                            },
                            fontWeight = if (selected && fadeEnabled) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                        if (selected && fadeEnabled) {
                            Text("Aktif", color = accentColor, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Kembali", color = accentColor)
            }
        }
    )
}
