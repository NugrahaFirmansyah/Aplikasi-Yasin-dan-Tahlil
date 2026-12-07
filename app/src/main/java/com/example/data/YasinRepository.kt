package com.example.data

class YasinRepository {
    val yasinAyahs: List<YasinAyah> by lazy {
        YasinDataPart1.ayahs + YasinDataPart2.ayahs + YasinDataPart3.ayahs
    }

    val tahlilItems: List<TahlilItem> by lazy {
        TahlilDataPart1.items + TahlilDataPart2.items
    }

    val doaItems: List<DoaItem> by lazy {
        DoaData.allDoa
    }

    val bismillahArabic: String = YasinDataPart1.BISMILLAH_ARABIC
    val bismillahLatin: String = YasinDataPart1.BISMILLAH_LATIN
    val bismillahTranslation: String = YasinDataPart1.BISMILLAH_TRANSLATION
}
