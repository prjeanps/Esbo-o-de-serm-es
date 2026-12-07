package com.example

import com.example.data.local.TopicConverter
import com.example.data.model.SermonTopic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SermonLogicTest {

    @Test
    fun `topic converter converts list to json and back correctly`() {
        val topics = listOf(
            SermonTopic(id = "1", title = "Tópico 1", content = "Conteúdo 1"),
            SermonTopic(id = "2", title = "Tópico 2", content = "Conteúdo 2")
        )

        val json = TopicConverter.topicsToJson(topics)
        assertTrue(json.contains("Tópico 1"))
        assertTrue(json.contains("Conteúdo 2"))

        val parsed = TopicConverter.jsonToTopics(json)
        assertEquals(2, parsed.size)
        assertEquals("Tópico 1", parsed[0].title)
        assertEquals("Conteúdo 1", parsed[0].content)
        assertEquals("Tópico 2", parsed[1].title)
        assertEquals("Conteúdo 2", parsed[1].content)
    }

    @Test
    fun `topic converter handles empty or null json gracefully`() {
        val emptyList = TopicConverter.jsonToTopics("")
        assertTrue(emptyList.isEmpty())

        val nullList = TopicConverter.jsonToTopics(null)
        assertTrue(nullList.isEmpty())
    }

    @Test
    fun `pulpit timer state formats normal time correctly`() {
        val state = com.example.ui.viewmodel.PulpitTimerState(
            initialMinutes = 35,
            remainingSeconds = 35 * 60,
            isRunning = false,
            isExpired = false
        )
        assertEquals("35:00", state.formattedTime)
        assertEquals(1.0f, state.progressFraction, 0.01f)
    }

    @Test
    fun `pulpit timer state formats overtime and alerts correctly`() {
        val expiredState = com.example.ui.viewmodel.PulpitTimerState(
            initialMinutes = 35,
            remainingSeconds = 0,
            isRunning = true,
            isExpired = true,
            overtimeSeconds = 60,
            alertCount = 2,
            maxAlerts = 3
        )
        assertEquals("+01:00", expiredState.formattedTime)
        assertEquals(2, expiredState.alertCount)
        assertEquals(3, expiredState.maxAlerts)
    }
}
