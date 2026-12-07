package com.example

import com.example.audio.AudioSourceType
import com.example.audio.AudioUrlMapper
import com.example.audio.QariOption
import com.example.data.YasinRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioUrlMapperTest {
    private val repository = YasinRepository()

    @Test
    fun yasinQueueHas83ValidMurottalUrls() {
        val queue = AudioUrlMapper.buildYasinQueue(repository.yasinAyahs, QariOption.ALAFASY)
        assertEquals(83, queue.size)
        val first = queue.first().source as AudioSourceType.Murottal
        val last = queue.last().source as AudioSourceType.Murottal
        assertEquals("https://everyayah.com/data/Alafasy_128kbps/036001.mp3", first.urls.first())
        assertEquals("https://everyayah.com/data/Alafasy_128kbps/036083.mp3", last.urls.first())
    }

    @Test
    fun tahlilQueueMapsQuranicAndSpeechItems() {
        val queue = AudioUrlMapper.buildTahlilQueue(repository.tahlilItems, QariOption.GHAMDI)
        assertEquals(19, queue.size)

        val ayatKursi = queue.first { it.id == "tahlil_8" }.source as AudioSourceType.Murottal
        assertEquals(
            "https://everyayah.com/data/Ghamadi_40kbps/002255.mp3",
            ayatKursi.urls.first()
        )

        val doaTahlil = queue.first { it.id == "tahlil_19" }.source as AudioSourceType.Speech
        assertTrue(doaTahlil.arabicText.isNotBlank())
        assertTrue(doaTahlil.indonesianText.isNotBlank())
    }
}
