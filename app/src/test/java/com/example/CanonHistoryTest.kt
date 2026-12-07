package com.example

import com.example.data.bible.CanonHistoryData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CanonHistoryTest {

    @Test
    fun `canon history topics contain canon septuagint and vulgate`() {
        val topics = CanonHistoryData.topics
        assertEquals(3, topics.size)

        val canon = topics.find { it.id == "canon" }
        assertNotNull(canon)
        assertTrue(canon!!.title.contains("Cânon Bíblico"))
        assertTrue(canon.keyFacts.isNotEmpty())
        assertTrue(canon.quotes.isNotEmpty())

        val septuagint = topics.find { it.id == "septuagint" }
        assertNotNull(septuagint)
        assertTrue(septuagint!!.title.contains("Septuaginta"))
        assertTrue(septuagint.keyFacts.isNotEmpty())

        val vulgate = topics.find { it.id == "vulgate" }
        assertNotNull(vulgate)
        assertTrue(vulgate!!.title.contains("Vulgata"))
        assertTrue(vulgate.keyFacts.isNotEmpty())
    }

    @Test
    fun `canon timeline is chronologically rich and categorized`() {
        val timeline = CanonHistoryData.timeline
        assertTrue(timeline.size >= 10)

        val tags = timeline.map { it.tag }.toSet()
        assertTrue(tags.contains("Cânon"))
        assertTrue(tags.contains("Septuaginta"))
        assertTrue(tags.contains("Vulgata"))
    }

    @Test
    fun `textual comparisons provide hebrew greek and latin readings`() {
        val comparisons = CanonHistoryData.textualComparisons
        assertTrue(comparisons.isNotEmpty())

        comparisons.forEach { comp ->
            assertFalse(comp.passage.isBlank())
            assertFalse(comp.hebrewText.isBlank())
            assertFalse(comp.septuagintText.isBlank())
            assertFalse(comp.vulgateText.isBlank())
            assertFalse(comp.pastoralInsight.isBlank())
        }
    }
}
