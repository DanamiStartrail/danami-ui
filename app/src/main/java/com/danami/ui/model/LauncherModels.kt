package com.danami.ui.model

import androidx.compose.ui.graphics.Color

val CUSTOMIZABLE_CATEGORIES = listOf(
    "Komunikasi",
    "Kuliah & Tugas",
    "Utilitas",
    "Keuangan"
)

val HOME_CATEGORIES = CUSTOMIZABLE_CATEGORIES + "Semua Aplikasi"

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

data class ThemePrefs(
    val accent: AccentOption = AccentOption.ICE_BLUE,
    val spaciousList: Boolean = false
)
