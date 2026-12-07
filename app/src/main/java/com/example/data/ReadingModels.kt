package com.example.data

data class YasinAyah(
    val number: Int,
    val arabic: String,
    val latin: String,
    val translation: String
)

enum class TahlilSectionType(val label: String) {
    PEMBUKA("Pembuka & Tawasul"),
    SURAH_PENDEK("Surah Pilihan"),
    AYAT_ALQURAN("Ayat Al-Qur'an"),
    DZIKIR("Dzikir & Tahlil"),
    DOA("Doa Tahlil & Penutup")
}

data class TahlilItem(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val subtitle: String = "",
    val sectionType: TahlilSectionType,
    val arabic: String,
    val latin: String,
    val translation: String,
    val repeatCount: Int = 1,
    val instruction: String? = null
)

data class DoaItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val arabic: String,
    val latin: String,
    val translation: String
)
