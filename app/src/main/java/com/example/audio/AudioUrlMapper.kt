package com.example.audio

import com.example.data.DoaItem
import com.example.data.TahlilItem
import com.example.data.YasinAyah

object AudioUrlMapper {
    private const val BASE_URL = "https://everyayah.com/data"

    fun ayahUrl(qari: QariOption, surah: Int, ayah: Int): String {
        val sss = surah.toString().padStart(3, '0')
        val aaa = ayah.toString().padStart(3, '0')
        return "$BASE_URL/${qari.folderName}/$sss$aaa.mp3"
    }

    fun yasinAyahUrl(qari: QariOption, ayahNumber: Int): String =
        ayahUrl(qari, surah = 36, ayah = ayahNumber)

    fun buildYasinQueue(ayahs: List<YasinAyah>, qari: QariOption): List<AudioTrackItem> {
        return ayahs.map { ayah ->
            AudioTrackItem(
                id = "yasin_${ayah.number}",
                category = AudioCategory.YASIN,
                title = "Surah Yasin • Ayat ${ayah.number}",
                subtitle = qari.displayName,
                yasinAyahNumber = ayah.number,
                source = AudioSourceType.Murottal(listOf(yasinAyahUrl(qari, ayah.number)))
            )
        }
    }

    fun buildTahlilQueue(items: List<TahlilItem>, qari: QariOption): List<AudioTrackItem> {
        return items.map { item ->
            val quranUrls = tahlilQuranicUrls(item.id, qari)
            val source = if (quranUrls != null) {
                AudioSourceType.Murottal(quranUrls)
            } else {
                AudioSourceType.Speech(
                    arabicText = item.arabic,
                    indonesianText = item.translation
                )
            }
            AudioTrackItem(
                id = item.id,
                category = AudioCategory.TAHLIL,
                title = "${item.stepNumber}. ${item.title}",
                subtitle = if (quranUrls != null) qari.displayName else "Pembacaan Audio (Teks)",
                tahlilStepNumber = item.stepNumber,
                source = source
            )
        }
    }

    fun buildDoaTrack(doa: DoaItem): AudioTrackItem {
        return AudioTrackItem(
            id = doa.id,
            category = AudioCategory.DOA,
            title = doa.title,
            subtitle = "Pembacaan Doa",
            doaId = doa.id,
            source = AudioSourceType.Speech(
                arabicText = doa.arabic,
                indonesianText = doa.translation
            )
        )
    }

    fun hasQuranicMurottal(tahlilId: String, qari: QariOption = QariOption.ALAFASY): Boolean =
        tahlilQuranicUrls(tahlilId, qari) != null

    private fun tahlilQuranicUrls(tahlilId: String, qari: QariOption): List<String>? {
        return when (tahlilId) {
            "tahlil_2" -> (1..7).map { ayahUrl(qari, 1, it) } // Al-Fatihah
            "tahlil_3" -> (1..4).map { ayahUrl(qari, 112, it) } // Al-Ikhlas
            "tahlil_4" -> (1..5).map { ayahUrl(qari, 113, it) } // Al-Falaq
            "tahlil_5" -> (1..6).map { ayahUrl(qari, 114, it) } // An-Nas
            "tahlil_6" -> (1..5).map { ayahUrl(qari, 2, it) } // Al-Baqarah 1-5
            "tahlil_7" -> listOf(ayahUrl(qari, 2, 163)) // Al-Baqarah 163
            "tahlil_8" -> listOf(ayahUrl(qari, 2, 255)) // Ayat Kursi
            "tahlil_9" -> (284..286).map { ayahUrl(qari, 2, it) } // Al-Baqarah 284-286
            else -> null
        }
    }
}
