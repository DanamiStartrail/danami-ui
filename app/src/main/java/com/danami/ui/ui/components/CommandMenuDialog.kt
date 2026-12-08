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
import com.danami.ui.ui.theme.SurfaceDialogDark
import com.danami.ui.ui.theme.TextCategory
import com.danami.ui.ui.theme.TextMuted
import com.danami.ui.ui.theme.TextPrimary

@Composable
fun CommandMenuDialog(
    accentColor: Color,
    onOpenThemeSettings: () -> Unit,
    onOpenCategoryManager: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDialogDark,
        titleContentColor = TextPrimary,
        textContentColor = TextCategory,
        title = {
            Text(
                text = "Pintasan & Pengaturan",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column {
                Text(
                    text = "Pengaturan Tema",
                    color = accentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .clickable {
                            onDismiss()
                            onOpenThemeSettings()
                        }
                )
                Text(
                    text = "Kelola Kategori",
                    color = TextCategory,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .clickable {
                            onDismiss()
                            onOpenCategoryManager()
                        }
                )
                Text(
                    text = "Cari Aplikasi",
                    color = TextCategory,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .clickable {
                            onDismiss()
                            onOpenSearch()
                        }
                )
                Text(
                    text = "Pengaturan Sistem HP",
                    color = TextCategory,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .clickable {
                            onDismiss()
                            onOpenSystemSettings()
                        }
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
