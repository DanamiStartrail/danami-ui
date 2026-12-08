package com.danami.ui.model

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
