package com.danami.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppItem(
    val label: String,
    val packageName: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LauncherHomeScreen()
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

@Composable
fun LauncherHomeScreen() {
    val context = LocalContext.current
    val allApps = remember { loadInstalledApps(context) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val timeText = remember {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }
    val dateText = remember {
        SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())
    }

    val categories = listOf(
        "Komunikasi",
        "Kuliah & Tugas",
        "Utilitas",
        "Keuangan",
        "Semua Aplikasi"
    )

    val filteredApps = remember(selectedCategory, allApps) {
        when (selectedCategory) {
            null -> emptyList()
            "Semua Aplikasi" -> allApps
            "Komunikasi" -> allApps.filter {
                val n = it.label.lowercase()
                n.contains("whatsapp") || n.contains("telegram") || n.contains("message") ||
                    n.contains("phone") || n.contains("dialer") || n.contains("mail") || n.contains("gmail")
            }
            "Kuliah & Tugas" -> allApps.filter {
                val n = it.label.lowercase()
                n.contains("drive") || n.contains("docs") || n.contains("pdf") ||
                    n.contains("note") || n.contains("calendar") || n.contains("classroom")
            }
            "Utilitas" -> allApps.filter {
                val n = it.label.lowercase()
                n.contains("settings") || n.contains("camera") || n.contains("gallery") ||
                    n.contains("clock") || n.contains("calculator") || n.contains("files") || n.contains("browser")
            }
            "Keuangan" -> allApps.filter {
                val n = it.label.lowercase()
                n.contains("bank") || n.contains("gopay") || n.contains("ovo") ||
                    n.contains("dana") || n.contains("wallet") || n.contains("pay")
            }
            else -> allApps
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111116))
            .padding(horizontal = 24.dp, vertical = 48.dp)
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

            Spacer(modifier = Modifier.height(48.dp))

            if (selectedCategory == null) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    categories.forEach { category ->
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "← Kembali",
                        color = Color(0xFF8AB4F8),
                        fontSize = 16.sp,
                        modifier = Modifier.clickable { selectedCategory = null }
                    )
                    Text(
                        text = selectedCategory ?: "",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        Text(
                            text = app.label,
                            color = Color(0xFFD8DCE3),
                            fontSize = 17.sp,
                            modifier = Modifier
                                .padding(vertical = 10.dp)
                                .clickable { launchApp(context, app.packageName) }
                        )
                    }
                }
            }
        }
    }
}
