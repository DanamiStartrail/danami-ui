package com.danami.ui.data

import android.content.Context
import com.danami.ui.model.ALL_APPS_CATEGORY
import com.danami.ui.model.AccentOption
import com.danami.ui.model.DEFAULT_SEED_CATEGORIES
import com.danami.ui.model.FadeSpeed
import com.danami.ui.model.ThemePrefs
import com.danami.ui.model.UiPrefs

private const val PREFS_NAME = "danami_category_prefs"
private const val KEY_CUSTOM_MAP = "custom_category_map"
private const val KEY_CATEGORIES_LIST = "custom_categories_list"
private const val KEY_CATEGORIES_INITIALIZED = "categories_initialized"
private const val KEY_THEME_ACCENT = "theme_accent"
private const val KEY_THEME_SPACIOUS = "theme_spacious"

private const val KEY_UI_FADE_ENABLED = "ui_fade_enabled"
private const val KEY_UI_FADE_SPEED = "ui_fade_speed"
private const val KEY_UI_USE_CUSTOM_WALLPAPER = "ui_use_custom_wallpaper"
private const val KEY_UI_WALLPAPER_URI = "ui_wallpaper_uri"
private const val KEY_UI_SCRIM_ALPHA = "ui_scrim_alpha"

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

    fun loadUiPrefs(context: Context): UiPrefs {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val theme = loadThemePrefs(context)
        val fadeEnabled = prefs.getBoolean(KEY_UI_FADE_ENABLED, true)
        val fadeSpeed = FadeSpeed.fromKey(prefs.getString(KEY_UI_FADE_SPEED, null))
        val useCustomWallpaper = prefs.getBoolean(KEY_UI_USE_CUSTOM_WALLPAPER, false)
        val wallpaperUri = prefs.getString(KEY_UI_WALLPAPER_URI, null)
        val scrimAlpha = prefs.getFloat(KEY_UI_SCRIM_ALPHA, 0.55f).coerceIn(0f, 0.9f)

        return UiPrefs(
            theme = theme,
            fadeEnabled = fadeEnabled,
            fadeSpeed = fadeSpeed,
            useCustomWallpaper = useCustomWallpaper,
            wallpaperUri = wallpaperUri,
            scrimAlpha = scrimAlpha
        )
    }

    fun saveUiPrefs(context: Context, uiPrefs: UiPrefs) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_ACCENT, uiPrefs.theme.accent.key)
            .putBoolean(KEY_THEME_SPACIOUS, uiPrefs.theme.spaciousList)
            .putBoolean(KEY_UI_FADE_ENABLED, uiPrefs.fadeEnabled)
            .putString(KEY_UI_FADE_SPEED, uiPrefs.fadeSpeed.key)
            .putBoolean(KEY_UI_USE_CUSTOM_WALLPAPER, uiPrefs.useCustomWallpaper)
            .putString(KEY_UI_WALLPAPER_URI, uiPrefs.wallpaperUri)
            .putFloat(KEY_UI_SCRIM_ALPHA, uiPrefs.scrimAlpha)
            .apply()
    }
}
