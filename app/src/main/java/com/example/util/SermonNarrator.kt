package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ui.viewmodel.ActiveSermonState
import java.util.Locale

/**
 * Represents a discrete, readable section of a sermon for audio narration.
 */
data class SermonNarratorSection(
    val id: String,
    val label: String,
    val speechText: String,
    val type: SectionType
) {
    enum class SectionType {
        HEADER,
        TITLE_AND_SCRIPTURE,
        IDENTIFICATION,
        INTRODUCTION,
        TOPIC,
        CONCLUSION,
        APPEAL
    }
}

/**
 * Presets for narrator voice tone and cadence.
 */
enum class NarratorPreset(val label: String, val pitch: Float, val speed: Float, val description: String) {
    CALM_SOLEMN("Calmo & Solene", 0.85f, 0.88f, "Tom grave, pausado, reverente para pregação"),
    TEMPERATE("Temperado & Ponderado", 0.88f, 0.95f, "Cadência natural, equilibrada e acolhedora"),
    CLEAR_READ("Leitura Dinâmica", 0.92f, 1.05f, "Ritmo ágil para revisão rápida de conteúdo")
}

/**
 * Controller managing TextToSpeech with male narrator voice tuning,
 * sentence pacing, section-by-section sequencing, and reactive Compose state.
 */
class SermonNarrator(
    private val context: Context,
    private val onStateChange: () -> Unit = {}
) {
    companion object {
        private const val TAG = "SermonNarrator"
        private const val UTTERANCE_PREFIX = "sermon_section_"
    }

    private var tts: TextToSpeech? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    var isInitialized by mutableStateOf(false)
        private set

    var isPlaying by mutableStateOf(false)
        private set

    var isPaused by mutableStateOf(false)
        private set

    var currentSectionIndex by mutableIntStateOf(-1)
        private set

    var selectedPreset by mutableStateOf(NarratorPreset.CALM_SOLEMN)
        private set

    var speed by mutableFloatStateOf(NarratorPreset.CALM_SOLEMN.speed)
        private set

    var pitch by mutableFloatStateOf(NarratorPreset.CALM_SOLEMN.pitch)
        private set

    var detectedVoiceName by mutableStateOf<String?>("Narrador Masculino Padrão")
        private set

    var sections by mutableStateOf<List<SermonNarratorSection>>(emptyList())
        private set

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                mainHandler.post {
                    if (status == TextToSpeech.SUCCESS) {
                        configureTts()
                        isInitialized = true
                        onStateChange()
                    } else {
                        Log.w(TAG, "TTS initialization failed with status $status")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing TextToSpeech", e)
        }
    }

    private fun configureTts() {
        val engine = tts ?: return
        try {
            // Set Portuguese (Brazil) or fallback to general Portuguese / default
            val ptBr = Locale("pt", "BR")
            val langResult = engine.setLanguage(ptBr)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.getDefault())
            }

            // Audio Attributes: Guidance/Speech
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val audioAttrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                engine.setAudioAttributes(audioAttrs)
            }

            // Detect and select a male voice with warm, deep tone
            findAndApplyMaleVoice(engine)

            // Apply calm, temperate pitch and rate
            applyPitchAndRate()

            // Setup UtteranceProgressListener for section progression
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    mainHandler.post {
                        isPlaying = true
                        isPaused = false
                        onStateChange()
                    }
                }

                override fun onDone(utteranceId: String?) {
                    mainHandler.post {
                        if (isPlaying && !isPaused) {
                            advanceToNextSection()
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    mainHandler.post {
                        Log.w(TAG, "TTS utterance error: $utteranceId")
                        if (isPlaying && !isPaused) {
                            advanceToNextSection()
                        }
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    mainHandler.post {
                        Log.w(TAG, "TTS utterance error code $errorCode on $utteranceId")
                        if (isPlaying && !isPaused) {
                            advanceToNextSection()
                        }
                    }
                }
            })
        } catch (e: Exception) {
            Log.e(TAG, "Error configuring TTS", e)
        }
    }

    /**
     * Finds and applies a Brazilian Portuguese male voice if available in the installed TTS engine.
     */
    private fun findAndApplyMaleVoice(engine: TextToSpeech) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            try {
                val availableVoices = engine.voices?.filter { voice ->
                    val lang = voice.locale?.language ?: ""
                    lang.equals("pt", ignoreCase = true)
                } ?: emptyList()

                // Look for known male identifiers in voice name or features
                val maleVoice = availableVoices.firstOrNull { voice ->
                    val name = voice.name.lowercase()
                    // Common male voice keywords and identifiers in Google/Android TTS
                    name.contains("male") ||
                            name.contains("#male") ||
                            name.contains("pt-br-x-afs") || // standard Google TTS male voice pt-BR
                            name.contains("pt-br-x-y") ||
                            name.contains("pt-br-x-ptd") ||
                            name.contains("pt-br-x-sfg")
                } ?: availableVoices.firstOrNull { voice ->
                    // fallback: any voice not explicitly marked female
                    val name = voice.name.lowercase()
                    !name.contains("female") && !name.contains("#female") && !name.contains("pt-br-x-jab")
                }

                if (maleVoice != null) {
                    engine.voice = maleVoice
                    detectedVoiceName = "Voz Masculina (${maleVoice.name.substringAfterLast("-").take(10)})"
                    Log.d(TAG, "Selected male voice: ${maleVoice.name}")
                } else {
                    detectedVoiceName = "Voz Calma & Temperada (Padrão)"
                }
            } catch (e: Exception) {
                Log.w(TAG, "Voice selection fallback", e)
                detectedVoiceName = "Voz Calma & Temperada"
            }
        }
    }

    private fun applyPitchAndRate() {
        val engine = tts ?: return
        try {
            // Calm, resonant, temperate male tone: pitch slightly below 1.0 (0.85f - 0.90f)
            engine.setPitch(pitch)
            // Deliberate, clear, solemn cadence: rate slightly below 1.0 (0.85f - 0.95f)
            engine.setSpeechRate(speed)
        } catch (e: Exception) {
            Log.e(TAG, "Error applying pitch and rate", e)
        }
    }

    /**
     * Builds the structured sequence of reading sections from the sermon state.
     */
    fun updateSermonContent(sermon: ActiveSermonState) {
        val list = mutableListOf<SermonNarratorSection>()

        // 1. Pastoral Header
        list.add(
            SermonNarratorSection(
                id = "header",
                label = "Pregue a Palavra",
                speechText = "Pregue a Palavra. Segunda a Timóteo, capítulo quatro, versículo dois.",
                type = SermonNarratorSection.SectionType.HEADER
            )
        )

        // 2. Title & Scripture
        val titleText = if (sermon.title.isNotBlank()) sermon.title else "Mensagem Pastoral"
        val scriptureText = if (sermon.scriptureText.isNotBlank()) "Texto Bíblico: ${sermon.scriptureText}." else ""
        list.add(
            SermonNarratorSection(
                id = "title_scripture",
                label = "Título & Texto Base",
                speechText = "Título da Mensagem: $titleText. $scriptureText",
                type = SermonNarratorSection.SectionType.TITLE_AND_SCRIPTURE
            )
        )

        // 3. Identification (Church, Date, Location)
        val idParts = mutableListOf<String>()
        if (sermon.church.isNotBlank()) idParts.add("Ministrado na ${sermon.church}")
        if (sermon.date.isNotBlank()) idParts.add("em ${sermon.date}")
        if (sermon.time.isNotBlank()) idParts.add("às ${sermon.time}")
        if (sermon.location.isNotBlank()) idParts.add("local: ${sermon.location}")
        if (idParts.isNotEmpty()) {
            list.add(
                SermonNarratorSection(
                    id = "identification",
                    label = "Identificação Pastoral",
                    speechText = idParts.joinToString(", ") + ".",
                    type = SermonNarratorSection.SectionType.IDENTIFICATION
                )
            )
        }

        // 4. Introduction
        if (sermon.introduction.isNotBlank()) {
            list.add(
                SermonNarratorSection(
                    id = "introduction",
                    label = "Introdução",
                    speechText = "Introdução. ${sermon.introduction}",
                    type = SermonNarratorSection.SectionType.INTRODUCTION
                )
            )
        }

        // 5. Topics
        val activeTopics = sermon.topics.filter { it.title.isNotBlank() || it.content.isNotBlank() }
        activeTopics.forEachIndexed { index, topic ->
            val topicNumberText = when (index + 1) {
                1 -> "Primeiro tópico"
                2 -> "Segundo tópico"
                3 -> "Terceiro tópico"
                4 -> "Quarto tópico"
                5 -> "Quinto tópico"
                6 -> "Sexto tópico"
                7 -> "Sétimo tópico"
                else -> "Tópico ${index + 1}"
            }
            val titlePart = if (topic.title.isNotBlank()) ": ${topic.title}." else "."
            val contentPart = if (topic.content.isNotBlank()) " ${topic.content}" else ""
            list.add(
                SermonNarratorSection(
                    id = "topic_${topic.id.ifBlank { index.toString() }}",
                    label = if (topic.title.isNotBlank()) "${index + 1}. ${topic.title}" else "Tópico ${index + 1}",
                    speechText = "$topicNumberText$titlePart$contentPart",
                    type = SermonNarratorSection.SectionType.TOPIC
                )
            )
        }

        // 6. Conclusion
        if (sermon.conclusion.isNotBlank()) {
            list.add(
                SermonNarratorSection(
                    id = "conclusion",
                    label = "Conclusão",
                    speechText = "Conclusão. ${sermon.conclusion}",
                    type = SermonNarratorSection.SectionType.CONCLUSION
                )
            )
        }

        // 7. Appeal
        if (sermon.appeal.isNotBlank()) {
            list.add(
                SermonNarratorSection(
                    id = "appeal",
                    label = "Apelo Ministerial",
                    speechText = "Apelo ministerial e oração. ${sermon.appeal}",
                    type = SermonNarratorSection.SectionType.APPEAL
                )
            )
        }

        sections = list
    }

    /**
     * Starts or resumes reading from the beginning or current index.
     */
    fun play() {
        if (sections.isEmpty()) return
        val targetIndex = if (currentSectionIndex in sections.indices) currentSectionIndex else 0
        speakSection(targetIndex)
    }

    /**
     * Plays a specific section by index.
     */
    fun playSection(index: Int) {
        if (index in sections.indices) {
            speakSection(index)
        }
    }

    /**
     * Plays a section by its ID.
     */
    fun playSectionById(id: String) {
        val index = sections.indexOfFirst { it.id == id }
        if (index != -1) {
            speakSection(index)
        }
    }

    private fun speakSection(index: Int) {
        val engine = tts ?: return
        if (index !in sections.indices) {
            stop()
            return
        }

        currentSectionIndex = index
        isPlaying = true
        isPaused = false
        onStateChange()

        val section = sections[index]
        applyPitchAndRate()

        val utteranceId = "$UTTERANCE_PREFIX$index"
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        }

        try {
            engine.speak(section.speechText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        } catch (e: Exception) {
            Log.e(TAG, "Error speaking section $index", e)
        }
    }

    /**
     * Pauses the reading.
     */
    fun pause() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping TTS for pause", e)
        }
        isPlaying = false
        isPaused = true
        onStateChange()
    }

    /**
     * Resumes reading from where it left off.
     */
    fun resume() {
        if (currentSectionIndex in sections.indices) {
            speakSection(currentSectionIndex)
        } else {
            play()
        }
    }

    /**
     * Stops the reading completely and resets section index.
     */
    fun stop() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping TTS", e)
        }
        isPlaying = false
        isPaused = false
        currentSectionIndex = -1
        onStateChange()
    }

    /**
     * Jumps to the next section.
     */
    fun next() {
        if (currentSectionIndex + 1 < sections.size) {
            speakSection(currentSectionIndex + 1)
        } else {
            stop()
        }
    }

    /**
     * Jumps to the previous section.
     */
    fun previous() {
        if (currentSectionIndex - 1 >= 0) {
            speakSection(currentSectionIndex - 1)
        } else {
            speakSection(0)
        }
    }

    private fun advanceToNextSection() {
        val nextIndex = currentSectionIndex + 1
        if (nextIndex < sections.size) {
            speakSection(nextIndex)
        } else {
            stop()
        }
    }

    fun applyPreset(preset: NarratorPreset) {
        selectedPreset = preset
        pitch = preset.pitch
        speed = preset.speed
        applyPitchAndRate()
        onStateChange()
    }

    fun setCustomPitch(newPitch: Float) {
        pitch = newPitch.coerceIn(0.70f, 1.30f)
        applyPitchAndRate()
        onStateChange()
    }

    fun setCustomSpeed(newSpeed: Float) {
        speed = newSpeed.coerceIn(0.70f, 1.40f)
        applyPitchAndRate()
        onStateChange()
    }

    /**
     * Releases TTS resources.
     */
    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.e(TAG, "Error shutting down TTS", e)
        }
        tts = null
        isPlaying = false
        isPaused = false
        currentSectionIndex = -1
    }
}
