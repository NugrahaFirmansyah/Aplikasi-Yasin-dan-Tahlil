package com.example.audio

enum class QariOption(
    val displayName: String,
    val shortName: String,
    val folderName: String
) {
    ALAFASY("Syekh Mishary Rashid Alafasy", "Alafasy", "Alafasy_128kbps"),
    GHAMDI("Syekh Saad Al-Ghamdi", "Al-Ghamdi", "Ghamadi_40kbps"),
    HUSARY("Syekh Mahmoud Khalil Al-Husary", "Al-Husary", "Husary_128kbps"),
    SUDAIS("Syekh Abdurrahman As-Sudais", "As-Sudais", "Abdurrahmaan_As-Sudais_192kbps")
}

enum class AudioCategory(val label: String) {
    YASIN("Surah Yasin"),
    TAHLIL("Bacaan Tahlil"),
    DOA("Doa Pilihan")
}

sealed interface AudioSourceType {
    data class Murottal(val urls: List<String>) : AudioSourceType
    data class Speech(
        val arabicText: String,
        val indonesianText: String
    ) : AudioSourceType
}

data class AudioTrackItem(
    val id: String,
    val category: AudioCategory,
    val title: String,
    val subtitle: String,
    val yasinAyahNumber: Int? = null,
    val tahlilStepNumber: Int? = null,
    val doaId: String? = null,
    val source: AudioSourceType
)

data class AudioPlaybackState(
    val activeTrack: AudioTrackItem? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val isUsingTts: Boolean = false,
    val queueIndex: Int = 0,
    val queueSize: Int = 0,
    val errorMessage: String? = null,
    val downloadProgress: Float? = null,
    val cachedYasinCount: Int = 0
)
