package com.danami.ui.model

import androidx.compose.ui.graphics.Color

val DEFAULT_SEED_CATEGORIES = listOf(
    "Komunikasi",
    "Kuliah & Tugas",
    "Utilitas",
    "Keuangan"
)

const val ALL_APPS_CATEGORY = "Semua Aplikasi"

data class AppItem(
    val label: String,
    val packageName: String
)

enum class AccentOption(
    val key: String,
    val label: String,
    val color: Color
) {
    ICE_BLUE("ice_blue", "Ice Blue", Color(0xFF8AB4F8)),
    SAGE_GREEN("sage_green", "Sage Green", Color(0xFF81C995)),
    WARM_SAND("warm_sand", "Warm Sand", Color(0xFFE6C99B)),
    SOFT_ROSE("soft_rose", "Soft Rose", Color(0xFFF28B82));

    companion object {
        fun fromKey(key: String?): AccentOption {
            return entries.firstOrNull { it.key == key } ?: ICE_BLUE
        }
    }
}

enum class FadeSpeed(
    val key: String,
    val label: String,
    val durationMillis: Int
) {
    FAST("fast", "Cepat (100ms)", 100),
    NORMAL("normal", "Normal (150ms)", 150),
    RELAXED("relaxed", "Santai (220ms)", 220);

    companion object {
        fun fromKey(key: String?): FadeSpeed {
            return entries.firstOrNull { it.key == key } ?: NORMAL
        }
    }
}

data class ThemePrefs(
    val accent: AccentOption = AccentOption.ICE_BLUE,
    val spaciousList: Boolean = false
)

data class UiPrefs(
    val theme: ThemePrefs = ThemePrefs(),
    val fadeEnabled: Boolean = true,
    val fadeSpeed: FadeSpeed = FadeSpeed.NORMAL,
    val useCustomWallpaper: Boolean = false,
    val wallpaperUri: String? = null,
    val scrimAlpha: Float = 0.55f
)
