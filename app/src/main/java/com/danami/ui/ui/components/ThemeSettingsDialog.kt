package com.danami.ui.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danami.ui.model.AccentOption
import com.danami.ui.model.ThemePrefs
import com.danami.ui.ui.theme.SurfaceDialogDark
import com.danami.ui.ui.theme.TextCategory
import com.danami.ui.ui.theme.TextMuted
import com.danami.ui.ui.theme.TextPrimary

@Composable
fun ThemeSettingsDialog(
    themePrefs: ThemePrefs,
    onSelectAccent: (AccentOption) -> Unit,
    onToggleSpacious: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val activeAccent = themePrefs.accent.color

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDialogDark,
        titleContentColor = TextPrimary,
        textContentColor = TextCategory,
        title = {
            Text(
                text = "Kustomisasi Tema",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column {
                Text(
                    text = "Warna Aksen",
                    fontSize = 13.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                AccentOption.entries.forEach { option ->
                    val selected = themePrefs.accent == option
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectAccent(option) }
                            .padding(vertical = 8.dp)
                    ) {
                        Spacer(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(option.color)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (selected) "${option.label} (aktif)" else option.label,
                            color = if (selected) activeAccent else TextCategory,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Kepadatan Daftar",
                    fontSize = 13.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                listOf(
                    false to "Compact (rapat & ringkas)",
                    true to "Spacious (lebih lega)"
                ).forEach { (isSpaciousOption, label) ->
                    val selected = themePrefs.spaciousList == isSpaciousOption
                    Text(
                        text = if (selected) "• $label" else label,
                        color = if (selected) activeAccent else TextCategory,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleSpacious(isSpaciousOption) }
                            .padding(vertical = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Selesai", color = activeAccent)
            }
        }
    )
}
