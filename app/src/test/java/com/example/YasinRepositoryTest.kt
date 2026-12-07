package com.example

import com.example.data.YasinRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class YasinRepositoryTest {
    private val repository = YasinRepository()

    @Test
    fun yasinHasAll83AyahsInOrder() {
        val ayahs = repository.yasinAyahs
        assertEquals(83, ayahs.size)
        ayahs.forEachIndexed { index, ayah ->
            assertEquals(index + 1, ayah.number)
            assertTrue("Arabic blank at ayah ${ayah.number}", ayah.arabic.isNotBlank())
            assertTrue("Latin blank at ayah ${ayah.number}", ayah.latin.isNotBlank())
            assertTrue("Translation blank at ayah ${ayah.number}", ayah.translation.isNotBlank())
        }
    }

    @Test
    fun tahlilHasAll19StepsInOrder() {
        val items = repository.tahlilItems
        assertEquals(19, items.size)
        items.forEachIndexed { index, item ->
            assertEquals(index + 1, item.stepNumber)
            assertTrue("Title blank at step ${item.stepNumber}", item.title.isNotBlank())
            assertTrue("Arabic blank at step ${item.stepNumber}", item.arabic.isNotBlank())
            assertTrue("Latin blank at step ${item.stepNumber}", item.latin.isNotBlank())
            assertTrue("Translation blank at step ${item.stepNumber}", item.translation.isNotBlank())
        }
    }

    @Test
    fun doaCollectionIsComplete() {
        val doas = repository.doaItems
        assertEquals(3, doas.size)
        doas.forEach { doa ->
            assertTrue(doa.title.isNotBlank())
            assertTrue(doa.arabic.isNotBlank())
            assertTrue(doa.latin.isNotBlank())
            assertTrue(doa.translation.isNotBlank())
        }
    }
}
