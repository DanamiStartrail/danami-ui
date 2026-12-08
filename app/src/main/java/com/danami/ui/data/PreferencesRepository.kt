package com.danami.ui.data

import android.content.Context
import com.danami.ui.model.ALL_APPS_CATEGORY
import com.danami.ui.model.AccentOption
import com.danami.ui.model.DEFAULT_SEED_CATEGORIES
import com.danami.ui.model.ThemePrefs

private const val PREFS_NAME = "danami_category_prefs"
private const val KEY_CUSTOM_MAP = "custom_category_map"
private const val KEY_CATEGORIES_LIST = "custom_categories_list"
private const val KEY_CATEGORIES_INITIALIZED = "categories_initialized"
private const val KEY_THEME_ACCENT = "theme_accent"
private const val KEY_THEME_SPACIOUS = "theme_spacious"

object PreferencesRepository {
    fun loadCategories(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val initialized = prefs.getBoolean(KEY_CATEGORIES_INITIALIZED, false)
        if (!initialized) {
            saveCategories(context, DEFAULT_SEED_CATEGORIES)
            return DEFAULT_SEED_CATEGORIES
        }

        val raw = prefs.getString(KEY_CATEGORIES_LIST, "") ?: ""
        if (raw.isBlank()) return emptyList()

        return raw.split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals(ALL_APPS_CATEGORY, ignoreCase = true) }
            .distinct()
    }

    fun saveCategories(context: Context, categories: List<String>) {
        val sanitized = categories
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals(ALL_APPS_CATEGORY, ignoreCase = true) }
            .distinct()
        val serialized = sanitized.joinToString("|")
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_CATEGORIES_INITIALIZED, true)
            .putString(KEY_CATEGORIES_LIST, serialized)
            .apply()
    }

    fun loadCustomAssignments(context: Context, validCategories: List<String>): Map<String, String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_CUSTOM_MAP, "") ?: ""
        if (raw.isBlank()) return emptyMap()

        return raw.split(";")
            .mapNotNull { entry ->
                val parts = entry.split("=", limit = 2)
                if (parts.size == 2 && parts[0].isNotBlank() && parts[1] in validCategories) {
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

    fun loadThemePrefs(context: Context): ThemePrefs {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val accent = AccentOption.fromKey(prefs.getString(KEY_THEME_ACCENT, null))
        val spacious = prefs.getBoolean(KEY_THEME_SPACIOUS, false)
        return ThemePrefs(accent = accent, spaciousList = spacious)
    }

    fun saveThemePrefs(context: Context, themePrefs: ThemePrefs) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_ACCENT, themePrefs.accent.key)
            .putBoolean(KEY_THEME_SPACIOUS, themePrefs.spaciousList)
            .apply()
    }
}
