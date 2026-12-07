package com.example

import com.example.data.bible.BibleCuriositiesData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BibleCuriositiesDataTest {

    @Test
    fun containsAllEightyNumberedCuriositiesCleanly() {
        val items = BibleCuriositiesData.curiosities
        assertEquals(80, items.size)
        assertEquals((1..80).toList(), items.map { it.number })

        items.forEach { item ->
            assertTrue("Curiosity ${item.number} text must not be blank", item.text.isNotBlank())
            assertTrue(
                "Curiosity ${item.number} category must be listed",
                BibleCuriositiesData.categories.contains(item.category)
            )
            assertFalse(
                "Curiosity ${item.number} should not contain trailing 'Livros Cristãos' paste artifact",
                item.text.contains("Livros Cristãos")
            )
        }
    }
}
