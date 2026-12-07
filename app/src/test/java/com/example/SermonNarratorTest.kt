package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.SermonTopic
import com.example.ui.viewmodel.ActiveSermonState
import com.example.util.NarratorPreset
import com.example.util.SermonNarrator
import com.example.util.SermonNarratorSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SermonNarratorTest {

    private lateinit var context: Context
    private lateinit var narrator: SermonNarrator

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        narrator = SermonNarrator(context)
    }

    @Test
    fun `narrator defaults to calm and solemn preset with masculine pitch and rate`() {
        assertEquals(NarratorPreset.CALM_SOLEMN, narrator.selectedPreset)
        assertEquals(0.85f, narrator.pitch, 0.01f)
        assertEquals(0.88f, narrator.speed, 0.01f)
    }

    @Test
    fun `preset switches adjust pitch and cadence accurately`() {
        narrator.applyPreset(NarratorPreset.TEMPERATE)
        assertEquals(NarratorPreset.TEMPERATE, narrator.selectedPreset)
        assertEquals(0.88f, narrator.pitch, 0.01f)
        assertEquals(0.95f, narrator.speed, 0.01f)

        narrator.applyPreset(NarratorPreset.CLEAR_READ)
        assertEquals(NarratorPreset.CLEAR_READ, narrator.selectedPreset)
        assertEquals(0.92f, narrator.pitch, 0.01f)
        assertEquals(1.05f, narrator.speed, 0.01f)
    }

    @Test
    fun `updateSermonContent builds correct sequence of readable sections`() {
        val sermon = ActiveSermonState(
            title = "A Graça que Transforma",
            scriptureText = "Tito 2:11-14",
            church = "Igreja Batista Esperança",
            date = "08/09/2026",
            time = "19h30",
            location = "Templo Central",
            introduction = "A graça divina não é mera teoria, mas poder transformador.",
            topics = listOf(
                SermonTopic(id = "1", title = "O Alcance da Graça", content = "Ela se manifestou salvadora a todos os homens."),
                SermonTopic(id = "2", title = "A Pedagogia da Graça", content = "Ensinando-nos a renunciar a impiedade.")
            ),
            conclusion = "Portanto, aguardemos a bem-aventurada esperança.",
            appeal = "Venha hoje aos pés de Cristo e receba esta graça salvadora."
        )

        narrator.updateSermonContent(sermon)

        val sections = narrator.sections
        assertTrue(sections.isNotEmpty())

        // Header
        assertEquals(SermonNarratorSection.SectionType.HEADER, sections[0].type)
        assertTrue(sections[0].speechText.contains("Pregue a Palavra"))

        // Title & Scripture
        assertEquals(SermonNarratorSection.SectionType.TITLE_AND_SCRIPTURE, sections[1].type)
        assertTrue(sections[1].speechText.contains("A Graça que Transforma"))
        assertTrue(sections[1].speechText.contains("Tito 2:11-14"))

        // Identification
        assertEquals(SermonNarratorSection.SectionType.IDENTIFICATION, sections[2].type)
        assertTrue(sections[2].speechText.contains("Igreja Batista Esperança"))

        // Introduction
        assertEquals(SermonNarratorSection.SectionType.INTRODUCTION, sections[3].type)
        assertTrue(sections[3].speechText.contains("poder transformador"))

        // Topics
        assertEquals(SermonNarratorSection.SectionType.TOPIC, sections[4].type)
        assertTrue(sections[4].speechText.contains("Primeiro tópico"))
        assertTrue(sections[4].speechText.contains("O Alcance da Graça"))

        assertEquals(SermonNarratorSection.SectionType.TOPIC, sections[5].type)
        assertTrue(sections[5].speechText.contains("Segundo tópico"))
        assertTrue(sections[5].speechText.contains("A Pedagogia da Graça"))

        // Conclusion
        assertEquals(SermonNarratorSection.SectionType.CONCLUSION, sections[6].type)
        assertTrue(sections[6].speechText.contains("aguardemos a bem-aventurada esperança"))

        // Appeal
        assertEquals(SermonNarratorSection.SectionType.APPEAL, sections[7].type)
        assertTrue(sections[7].speechText.contains("Venha hoje aos pés de Cristo"))
    }

    @Test
    fun `custom pitch and cadence remain within valid bounds`() {
        narrator.setCustomPitch(0.50f)
        assertTrue(narrator.pitch >= 0.70f)

        narrator.setCustomSpeed(2.50f)
        assertTrue(narrator.speed <= 1.40f)
    }

    @Test
    fun `shutdown cleans up properly`() {
        narrator.shutdown()
        assertEquals(-1, narrator.currentSectionIndex)
        assertEquals(false, narrator.isPlaying)
        assertEquals(false, narrator.isPaused)
    }
}
