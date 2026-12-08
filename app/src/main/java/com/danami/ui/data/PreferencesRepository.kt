package com.danami.ui.data

import android.content.Context
import com.danami.ui.model.CUSTOMIZABLE_CATEGORIES

private const val PREFS_NAME = "danami_category_prefs"
private const val KEY_CUSTOM_MAP = "custom_category_map"

object PreferencesRepository {
    fun loadCustomAssignments(context: Context): Map<String, String> {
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

    fun saveCustomAssignments(context: Context, assignments: Map<String, String>) {
        val serialized = assignments.entries.joinToString(";") { "${it.key}=${it.value}" }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM_MAP, serialized)
            .apply()
    }
}
