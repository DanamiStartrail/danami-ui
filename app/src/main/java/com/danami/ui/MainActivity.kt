package com.danami.ui

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val PREFS_NAME = "danami_category_prefs"
private const val KEY_CUSTOM_MAP = "custom_category_map"

private val CUSTOMIZABLE_CATEGORIES = listOf(
    "Komunikasi",
    "Kuliah & Tugas",
    "Utilitas",
    "Keuangan"
)

private val HOME_CATEGORIES = CUSTOMIZABLE_CATEGORIES + "Semua Aplikasi"

data class AppItem(
    val label: String,
    val packageName: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        clearActivityTransitions()
        super.onCreate(savedInstanceState)
        setContent {
            LauncherHomeScreen(isHomeLauncher = isHomeIntent())
        }
    }

    override fun onResume() {
        super.onResume()
        clearActivityTransitions()
    }

    private fun isHomeIntent(): Boolean {
        return intent?.categories?.contains(Intent.CATEGORY_HOME) == true ||
                intent?.hasCategory(Intent.CATEGORY_HOME) == true
    }

    @Suppress("DEPRECATION")
    private fun clearActivityTransitions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            overridePendingTransition(0, 0)
        }
    }
}

private fun loadInstalledApps(context: Context): List<AppItem> {
    val intent = Intent(Intent.ACTION_MAIN, null).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }
    val resolveInfoList = context.packageManager.queryIntentActivities(intent, 0)
    return resolveInfoList
        .mapNotNull { info ->
            val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == context.packageName) return@mapNotNull null
            val name = info.loadLabel(context.packageManager)?.toString()?.trim().orEmpty()
            if (name.isEmpty()) return@mapNotNull null
            AppItem(label = name, packageName = pkg)
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase(Locale.getDefault()) }
}

private fun launchApp(context: Context, packageName: String) {
    val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(launchIntent)
}

private fun loadCustomAssignments(context: Context): Map<String, String> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val raw = prefs.getString(KEY_CUSTOM_MAP, "") ?: ""
    if (raw.isBlank()) return emptyMap()

    return raw.split(";")
        .mapNotNull { entry ->
            val parts = entry.split("=", limit = 2)
            if (parts.size == 2 && parts[0].isNotBlank() && parts[1] in CUSTOMIZABLE_CATEGORIES) {
                parts[0] to parts[1]
            } else {
                null
            }
        }
        .toMap()
}

private fun saveCustomAssignments(context: Context, assignments: Map<String, String>) {
    val serialized = assignments.entries.joinToString(";") { "${it.key}=${it.value}" }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_CUSTOM_MAP, serialized)
        .apply()
}

private fun defaultCategoryForApp(app: AppItem): String? {
    val n = app.label.lowercase(Locale.getDefault())
    return when {
        n.contains("whatsapp") || n.contains("telegram") || n.contains("message") ||
                n.contains("phone") || n.contains("dialer") || n.contains("mail") || n.contains("gmail") -> "Komunikasi"

        n.contains("drive") || n.contains("docs") || n.contains("pdf") ||
                n.contains("note") || n.contains("calendar") || n.contains("classroom") -> "Kuliah & Tugas"

        n.contains("settings") || n.contains("camera") || n.contains("gallery") ||
                n.contains("clock") || n.contains("calculator") || n.contains("files") || n.contains("browser") -> "Utilitas"

        n.contains("bank") || n.contains("gopay") || n.contains("ovo") ||
                n.contains("dana") || n.contains("wallet") || n.contains("pay") -> "Keuangan"

        else -> null
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherHomeScreen(isHomeLauncher: Boolean = true) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val allApps = remember { loadInstalledApps(context) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var customAssignments by remember { mutableStateOf(loadCustomAssignments(context)) }
    var appBeingEdited by remember { mutableStateOf<AppItem?>(null) }

    val isSearching = searchQuery.isNotBlank()

    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            val cal = Calendar.getInstance()
            val millisUntilNextMinute =
                ((60 - cal.get(Calendar.SECOND)) * 1000L) - cal.get(Calendar.MILLISECOND)
            delay(millisUntilNextMinute.coerceAtLeast(1000L))
        }
    }

    // Prioritas 1: Jika sedang mengetik pencarian, bersihkan query terlebih dahulu
    BackHandler(enabled = isSearching) {
        searchQuery = ""
        keyboardController?.hide()
    }

    // Prioritas 2: Jika tidak mencari dan sedang di dalam kategori, kembali ke layar utama
    BackHandler(enabled = !isSearching && selectedCategory != null) {
        selectedCategory = null
    }

    // Prioritas 3: Serap gestur back di Home utama jika berjalan sebagai Home launcher
    BackHandler(enabled = !isSearching && selectedCategory == null && isHomeLauncher) {
        // Sengaja dikosongkan agar tidak memicu animasi berulang di Home
    }

    val timeText = remember(now) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
    }
    val dateText = remember(now) {
        SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(now)
    }

    val filteredApps = remember(searchQuery, selectedCategory, allApps, customAssignments) {
        val trimmed = searchQuery.trim().lowercase(Locale.getDefault())
        if (trimmed.isNotEmpty()) {
            allApps.filter { app ->
                app.label.lowercase(Locale.getDefault()).contains(trimmed) ||
                        app.packageName.lowercase(Locale.getDefault()).contains(trimmed)
            }
        } else {
            when (selectedCategory) {
                null -> emptyList()
                "Semua Aplikasi" -> allApps
                else -> {
                    val targetCategory = selectedCategory
                    allApps.filter { app ->
                        val effectiveCategory = customAssignments[app.packageName] ?: defaultCategoryForApp(app)
                        effectiveCategory == targetCategory
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111116))
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 36.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = timeText,
                color = Color.White,
                fontSize = 44.sp,
                fontWeight = FontWeight.Light
            )
            Text(
                text = dateText,
                color = Color(0xFF9EA3AE),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (isSearching) {
                Text(
                    text = "Pencarian",
                    color = Color(0xFF9EA3AE),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (filteredApps.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aplikasi tidak ditemukan",
                            color = Color(0xFF6E737D),
                            fontSize = 15.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        items(filteredApps, key = { it.packageName }) { app ->
                            Text(
                                text = app.label,
                                color = Color(0xFFD8DCE3),
                                fontSize = 17.sp,
                                modifier = Modifier
                                    .padding(vertical = 10.dp)
                                    .combinedClickable(
                                        onClick = {
                                            keyboardController?.hide()
                                            launchApp(context, app.packageName)
                                        },
                                        onLongClick = { appBeingEdited = app }
                                    )
                            )
                        }
                    }
                }
            } else if (selectedCategory == null) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HOME_CATEGORIES.forEach { category ->
                        Text(
                            text = category,
                            color = Color(0xFFE6E8EC),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .padding(vertical = 12.dp)
                                .clickable { selectedCategory = category }
                        )
                    }
                }
            } else {
                Text(
                    text = selectedCategory ?: "",
                    color = Color(0xFF9EA3AE),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        Text(
                            text = app.label,
                            color = Color(0xFFD8DCE3),
                            fontSize = 17.sp,
                            modifier = Modifier
                                .padding(vertical = 10.dp)
                                .combinedClickable(
                                    onClick = { launchApp(context, app.packageName) },
                                    onLongClick = { appBeingEdited = app }
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bilah pencarian minimalis di bagian bawah
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Cari aplikasi...",
                                color = Color(0xFF6E737D),
                                fontSize = 15.sp
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 15.sp
                            ),
                            cursorBrush = SolidColor(Color(0xFF8AB4F8)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (filteredApps.size == 1) {
                                        keyboardController?.hide()
                                        launchApp(context, filteredApps.first().packageName)
                                    } else {
                                        keyboardController?.hide()
                                    }
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (searchQuery.isNotEmpty()) {
                        Text(
                            text = "Hapus",
                            color = Color(0xFF8AB4F8),
                            fontSize = 13.sp,
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                }
                HorizontalDivider(
                    thickness = 1.dp,
                    color = if (isSearching) Color(0xFF8AB4F8) else Color(0xFF282A33)
                )
            }
        }
    }

    appBeingEdited?.let { targetApp ->
        val currentAssigned = customAssignments[targetApp.packageName]

        AlertDialog(
            onDismissRequest = { appBeingEdited = null },
            containerColor = Color(0xFF1A1B22),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFD8DCE3),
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
                        color = Color(0xFF9EA3AE),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    CUSTOMIZABLE_CATEGORIES.forEach { cat ->
                        val isSelected = currentAssigned == cat
                        Text(
                            text = if (isSelected) "• $cat (aktif)" else cat,
                            color = if (isSelected) Color(0xFF8AB4F8) else Color(0xFFE6E8EC),
                            fontSize = 16.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable {
                                    val updated = customAssignments.toMutableMap().apply {
                                        put(targetApp.packageName, cat)
                                    }
                                    customAssignments = updated
                                    saveCustomAssignments(context, updated)
                                    appBeingEdited = null
                                }
                        )
                    }
                    if (currentAssigned != null) {
                        Text(
                            text = "Reset ke aturan bawaan",
                            color = Color(0xFFF28B82),
                            fontSize = 15.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp, bottom = 4.dp)
                                .clickable {
                                    val updated = customAssignments.toMutableMap().apply {
                                        remove(targetApp.packageName)
                                    }
                                    customAssignments = updated
                                    saveCustomAssignments(context, updated)
                                    appBeingEdited = null
                                }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { appBeingEdited = null }) {
                    Text("Tutup", color = Color(0xFF9EA3AE))
                }
            }
        )
    }
}
