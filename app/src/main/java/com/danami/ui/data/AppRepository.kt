package com.danami.ui.data

import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.danami.ui.model.AppItem
import java.util.Locale

object AppRepository {
    fun loadInstalledApps(context: Context): List<AppItem> {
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

    fun launchApp(context: Context, packageName: String) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
    }

    fun openSystemSettings(context: Context) {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun defaultCategoryForApp(app: AppItem): String? {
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
}
