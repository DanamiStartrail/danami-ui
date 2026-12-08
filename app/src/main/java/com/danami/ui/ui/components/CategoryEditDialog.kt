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
import com.danami.ui.model.AppItem
import com.danami.ui.ui.theme.DestructiveRed
import com.danami.ui.ui.theme.SurfaceDialogDark
import com.danami.ui.ui.theme.TextAppItem
import com.danami.ui.ui.theme.TextCategory
import com.danami.ui.ui.theme.TextMuted
import com.danami.ui.ui.theme.TextPrimary
import com.danami.ui.ui.theme.TextSubtle

@Composable
fun CategoryEditDialog(
    targetApp: AppItem,
    categories: List<String>,
    currentAssignedCategory: String?,
    accentColor: Color,
    onSelectCategory: (String) -> Unit,
    onResetCategory: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDialogDark,
        titleContentColor = TextPrimary,
        textContentColor = TextAppItem,
        title = {
            Text(
                text = targetApp.label,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column {
                Text(
                    text = "Pilih kategori:",
                    fontSize = 14.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                if (categories.isEmpty()) {
                    Text(
                        text = "Belum ada kategori kustom. Tambah lewat Menu > Kelola Kategori.",
                        fontSize = 13.sp,
                        color = TextSubtle,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    categories.forEach { cat ->
                        val isSelected = currentAssignedCategory == cat
                        Text(
                            text = if (isSelected) "• $cat (aktif)" else cat,
                            color = if (isSelected) accentColor else TextCategory,
                            fontSize = 16.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable { onSelectCategory(cat) }
                        )
                    }
                }
                if (currentAssignedCategory != null) {
                    Text(
                        text = "Reset ke aturan bawaan",
                        color = DestructiveRed,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 4.dp)
                            .clickable { onResetCategory() }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = TextMuted)
            }
        }
    )
}
