package com.danami.ui.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danami.ui.model.ALL_APPS_CATEGORY
import com.danami.ui.ui.theme.DestructiveRed
import com.danami.ui.ui.theme.DividerIdle
import com.danami.ui.ui.theme.SurfaceDialogDark
import com.danami.ui.ui.theme.TextCategory
import com.danami.ui.ui.theme.TextMuted
import com.danami.ui.ui.theme.TextPrimary
import com.danami.ui.ui.theme.TextSubtle

@Composable
fun CategoryManagerDialog(
    categories: List<String>,
    accentColor: Color,
    onAddCategory: (String) -> Unit,
    onRenameCategory: (oldName: String, newName: String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newCategoryInput by remember { mutableStateOf("") }
    var editingTarget by remember { mutableStateOf<String?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun validateName(candidate: String, ignoreExisting: String? = null): String? {
        val trimmed = candidate.trim()
        if (trimmed.isEmpty()) return "Nama kategori tidak boleh kosong"
        if (trimmed.equals(ALL_APPS_CATEGORY, ignoreCase = true)) {
            return "Nama \"$ALL_APPS_CATEGORY\" sudah dipakai"
        }
        val duplicate = categories.any {
            it.equals(trimmed, ignoreCase = true) &&
                    (ignoreExisting == null || !it.equals(ignoreExisting, ignoreCase = true))
        }
        if (duplicate) return "Kategori sudah ada"
        return null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDialogDark,
        titleContentColor = TextPrimary,
        textContentColor = TextCategory,
        title = {
            Text(
                text = "Kelola Kategori",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.padding(vertical = 6.dp)) {
                            if (newCategoryInput.isEmpty()) {
                                Text(
                                    text = "Nama kategori baru...",
                                    color = TextSubtle,
                                    fontSize = 14.sp
                                )
                            }
                            BasicTextField(
                                value = newCategoryInput,
                                onValueChange = {
                                    newCategoryInput = it
                                    errorMessage = null
                                },
                                singleLine = true,
                                textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                                cursorBrush = SolidColor(accentColor),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = DividerIdle)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Tambah",
                        color = accentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clickable {
                                val err = validateName(newCategoryInput)
                                if (err != null) {
                                    errorMessage = err
                                } else {
                                    onAddCategory(newCategoryInput.trim())
                                    newCategoryInput = ""
                                    errorMessage = null
                                }
                            }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                    )
                }

                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        color = DestructiveRed,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                ) {
                    items(categories, key = { it }) { category ->
                        if (editingTarget == category) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                Box(modifier = Modifier.padding(vertical = 4.dp)) {
                                    BasicTextField(
                                        value = renameInput,
                                        onValueChange = {
                                            renameInput = it
                                            errorMessage = null
                                        },
                                        singleLine = true,
                                        textStyle = TextStyle(color = TextPrimary, fontSize = 15.sp),
                                        cursorBrush = SolidColor(accentColor),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                HorizontalDivider(thickness = 1.dp, color = accentColor)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = "Batal",
                                        color = TextMuted,
                                        fontSize = 13.sp,
                                        modifier = Modifier
                                            .clickable {
                                                editingTarget = null
                                                errorMessage = null
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                    Text(
                                        text = "Simpan",
                                        color = accentColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                            .clickable {
                                                val err = validateName(
                                                    renameInput,
                                                    ignoreExisting = category
                                                )
                                                if (err != null) {
                                                    errorMessage = err
                                                } else {
                                                    onRenameCategory(category, renameInput.trim())
                                                    editingTarget = null
                                                    errorMessage = null
                                                }
                                            }
                                            .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = category,
                                    color = TextCategory,
                                    fontSize = 15.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Row {
                                    Text(
                                        text = "Ubah",
                                        color = accentColor,
                                        fontSize = 13.sp,
                                        modifier = Modifier
                                            .clickable {
                                                editingTarget = category
                                                renameInput = category
                                                errorMessage = null
                                            }
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                    Text(
                                        text = "Hapus",
                                        color = DestructiveRed,
                                        fontSize = 13.sp,
                                        modifier = Modifier
                                            .clickable {
                                                if (editingTarget == category) editingTarget = null
                                                errorMessage = null
                                                onDeleteCategory(category)
                                            }
                                            .padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Selesai", color = accentColor)
            }
        }
    )
}
