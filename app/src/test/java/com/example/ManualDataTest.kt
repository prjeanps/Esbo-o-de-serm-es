package com.example

import com.example.data.manual.ManualActionTarget
import com.example.data.manual.ManualData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ManualDataTest {

    @Test
    fun manualCoversAllCoreFeatures() {
        val sections = ManualData.sections
        assertTrue(sections.size >= 8)

        val ids = sections.map { it.id }.toSet()
        assertEquals(sections.size, ids.size)

        sections.forEach { section ->
            assertTrue("Title must not be blank", section.title.isNotBlank())
            assertTrue("Steps must not be empty", section.steps.isNotEmpty())
            assertTrue("Quick tip must not be blank", section.quickTip.isNotBlank())
            assertTrue("Action label must not be blank", section.actionLabel.isNotBlank())
        }

        val coveredTargets = sections.map { it.actionTarget }.toSet()
        assertEquals(ManualActionTarget.entries.toSet(), coveredTargets)
    }
}
