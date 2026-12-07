package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Church
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.ParchmentBackground
import com.example.ui.components.PulpitAudioNarratorCard
import com.example.ui.components.PulpitTimerCard
import com.example.ui.theme.ScriptureGold
import com.example.ui.theme.SepiaPrimary
import com.example.ui.viewmodel.ActiveSermonState
import com.example.ui.viewmodel.PulpitTimerState
import com.example.util.SermonNarrator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SermonPreviewDialog(
    sermon: ActiveSermonState,
    onDismiss: () -> Unit,
    onExportPdf: () -> Unit,
    onShare: () -> Unit,
    timerState: PulpitTimerState = PulpitTimerState(),
    onToggleTimer: () -> Unit = {},
    onResetTimer: () -> Unit = {},
    onSetTimerMinutes: (Int) -> Unit = {},
    onAdjustTimerMinutes: (Int) -> Unit = {},
    onStopAlerts: () -> Unit = {},
    onTestAlert: () -> Unit = {}
) {
    // Font scale for comfortable reading at the pulpit or on mobile: 1.0f (Normal), 1.25f (Grande), 1.5f (Púlpito)
    var fontScale by remember { mutableFloatStateOf(1.15f) }

    val context = LocalContext.current
    val narrator = remember { SermonNarrator(context) }

    // Synchronize sermon reading content with narrator
    LaunchedEffect(sermon) {
        narrator.updateSermonContent(sermon)
    }

    // Release TTS resources safely when preview dialog is dismissed
    DisposableEffect(Unit) {
        onDispose {
            narrator.shutdown()
        }
    }

    val hasAnyContent = sermon.title.isNotBlank() ||
            sermon.scriptureText.isNotBlank() ||
            sermon.church.isNotBlank() ||
            sermon.introduction.isNotBlank() ||
            sermon.topics.any { it.title.isNotBlank() || it.content.isNotBlank() } ||
            sermon.conclusion.isNotBlank() ||
            sermon.appeal.isNotBlank()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        ParchmentBackground(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("sermon_preview_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top App Bar
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Visualização no Celular",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "Modo Púlpito & Leitura Limpa",
                                style = MaterialTheme.typography.labelSmall,
                                color = ScriptureGold
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_preview_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar ao Editor"
                            )
                        }
                    },
                    actions = {
                        // Font Size Toggle Buttons
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (fontScale > 0.9f) fontScale -= 0.15f
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Text(
                                    text = "A-",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Text(
                                text = when {
                                    fontScale <= 1.05f -> "Padrão"
                                    fontScale <= 1.3f -> "Grande"
                                    else -> "Púlpito"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            IconButton(
                                onClick = {
                                    if (fontScale < 1.6f) fontScale += 0.15f
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Text(
                                    text = "A+",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Audio Narrator Action (Leitura Automática com Voz Masculina)
                        IconButton(
                            onClick = {
                                if (narrator.isPlaying) {
                                    narrator.pause()
                                } else if (narrator.isPaused) {
                                    narrator.resume()
                                } else {
                                    narrator.play()
                                }
                            },
                            modifier = Modifier.testTag("preview_audio_narrator_button")
                        ) {
                            Icon(
                                imageVector = if (narrator.isPlaying) Icons.Default.GraphicEq else Icons.Default.Headphones,
                                contentDescription = if (narrator.isPlaying) "Pausar Narração em Áudio" else "Iniciar Leitura em Áudio",
                                tint = if (narrator.isPlaying) ScriptureGold else MaterialTheme.colorScheme.primary
                            )
                        }

                        // PDF Action
                        IconButton(
                            onClick = onExportPdf,
                            modifier = Modifier.testTag("preview_export_pdf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "Gerar PDF",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Share Action
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("preview_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Compartilhar",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )

                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // Pulpit Chronometer for Preaching Time
                PulpitTimerCard(
                    timerState = timerState,
                    onToggle = onToggleTimer,
                    onReset = onResetTimer,
                    onSetMinutes = onSetTimerMinutes,
                    onAdjustMinutes = onAdjustTimerMinutes,
                    onStopAlerts = onStopAlerts,
                    onTestAlert = onTestAlert,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )

                // Pulpit Audio Narrator Card (Leitura Automática com Voz Masculina Temperada e Calma)
                if (hasAnyContent) {
                    PulpitAudioNarratorCard(
                        narrator = narrator,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    if (!hasAnyContent) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = ScriptureGold,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Sermão Vazio",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Preencha o título, texto bíblico e tópicos no editor para visualizá-los formatados para o celular.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        // 1. Pastoral Emblem & Header
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                            ),
                            border = BorderStroke(1.dp, ScriptureGold.copy(alpha = 0.6f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "PREGUE A PALAVRA",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp
                                    ),
                                    color = SepiaPrimary,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = "2ª TIMÓTEO 4.2",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = ScriptureGold,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(
                                    modifier = Modifier.width(120.dp),
                                    thickness = 1.dp,
                                    color = ScriptureGold.copy(alpha = 0.5f)
                                )

                                // Identification Fields (Igreja, Data, Horário, Local)
                                val hasIdentification = sermon.church.isNotBlank() ||
                                        sermon.date.isNotBlank() ||
                                        sermon.time.isNotBlank() ||
                                        sermon.location.isNotBlank()

                                if (hasIdentification) {
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (sermon.church.isNotBlank()) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.Church,
                                                        contentDescription = null,
                                                        tint = ScriptureGold,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = sermon.church,
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = FontWeight.SemiBold
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }

                                            val dateTimeList = listOfNotNull(
                                                if (sermon.date.isNotBlank()) sermon.date else null,
                                                if (sermon.time.isNotBlank()) sermon.time else null
                                            )
                                            if (dateTimeList.isNotEmpty()) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.DateRange,
                                                        contentDescription = null,
                                                        tint = ScriptureGold,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = dateTimeList.joinToString(" • "),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            if (sermon.location.isNotBlank()) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.LocationOn,
                                                        contentDescription = null,
                                                        tint = ScriptureGold,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = sermon.location,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 2. Título do Sermão & Texto Base
                        val isTitleNarrating = (narrator.isPlaying || narrator.isPaused) &&
                                narrator.sections.getOrNull(narrator.currentSectionIndex)?.id == "title_scripture"

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isTitleNarrating) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                if (isTitleNarrating) 2.dp else 1.dp,
                                if (isTitleNarrating) ScriptureGold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isTitleNarrating) 3.dp else 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isTitleNarrating) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = ScriptureGold.copy(alpha = 0.25f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.GraphicEq,
                                                    contentDescription = null,
                                                    tint = SepiaPrimary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Lendo agora",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SepiaPrimary
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }

                                    IconButton(
                                        onClick = { narrator.playSectionById("title_scripture") },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isTitleNarrating) Icons.Default.GraphicEq else Icons.Default.VolumeUp,
                                            contentDescription = "Ouvir Título e Texto",
                                            tint = if (isTitleNarrating) ScriptureGold else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = if (sermon.title.isNotBlank()) sermon.title else "Sermão Sem Título",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (22 * fontScale).sp,
                                        lineHeight = (28 * fontScale).sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )

                                if (sermon.scriptureText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, ScriptureGold)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MenuBook,
                                                contentDescription = null,
                                                tint = ScriptureGold,
                                                modifier = Modifier.size((18 * fontScale).dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Texto: ${sermon.scriptureText}",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = FontFamily.Serif,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = (15 * fontScale).sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Introdução
                        if (sermon.introduction.isNotBlank()) {
                            val isIntroNarrating = (narrator.isPlaying || narrator.isPaused) &&
                                    narrator.sections.getOrNull(narrator.currentSectionIndex)?.id == "introduction"

                            Spacer(modifier = Modifier.height(14.dp))
                            SectionCard(
                                sectionTag = "INTRODUÇÃO",
                                content = sermon.introduction,
                                fontScale = fontScale,
                                accentColor = MaterialTheme.colorScheme.primary,
                                isNarrating = isIntroNarrating,
                                onPlayAudio = { narrator.playSectionById("introduction") }
                            )
                        }

                        // 4. Tópicos do Sermão
                        val activeTopics = sermon.topics.filter { it.title.isNotBlank() || it.content.isNotBlank() }
                        if (activeTopics.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "TÓPICOS DA MENSAGEM",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                ),
                                color = ScriptureGold,
                                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                            )

                            activeTopics.forEachIndexed { index, topic ->
                                val topicSectionId = "topic_${topic.id.ifBlank { index.toString() }}"
                                val isTopicNarrating = (narrator.isPlaying || narrator.isPaused) &&
                                        narrator.sections.getOrNull(narrator.currentSectionIndex)?.id == topicSectionId

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isTopicNarrating) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    ),
                                    border = BorderStroke(
                                        if (isTopicNarrating) 2.dp else 1.dp,
                                        if (isTopicNarrating) ScriptureGold else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = if (isTopicNarrating) 3.dp else 1.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (isTopicNarrating) ScriptureGold else MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = "${index + 1}",
                                                            color = if (isTopicNarrating) Color(0xFF2C1802) else MaterialTheme.colorScheme.onPrimary,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.width(10.dp))

                                                Text(
                                                    text = if (topic.title.isNotBlank()) topic.title else "Tópico ${index + 1}",
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontFamily = FontFamily.Serif,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = (16 * fontScale).sp,
                                                        lineHeight = (22 * fontScale).sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (isTopicNarrating) {
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = ScriptureGold.copy(alpha = 0.25f)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Icon(Icons.Default.GraphicEq, contentDescription = null, tint = SepiaPrimary, modifier = Modifier.size(12.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Lendo", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SepiaPrimary)
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                }

                                                IconButton(
                                                    onClick = { narrator.playSectionById(topicSectionId) },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isTopicNarrating) Icons.Default.GraphicEq else Icons.Default.VolumeUp,
                                                        contentDescription = "Ouvir este tópico",
                                                        tint = if (isTopicNarrating) ScriptureGold else MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }

                                        if (topic.content.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            HorizontalDivider(
                                                thickness = 0.5.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = topic.content,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontSize = (15 * fontScale).sp,
                                                    lineHeight = (23 * fontScale).sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 5. Conclusão
                        if (sermon.conclusion.isNotBlank()) {
                            val isConclNarrating = (narrator.isPlaying || narrator.isPaused) &&
                                    narrator.sections.getOrNull(narrator.currentSectionIndex)?.id == "conclusion"

                            Spacer(modifier = Modifier.height(14.dp))
                            SectionCard(
                                sectionTag = "CONCLUSÃO",
                                content = sermon.conclusion,
                                fontScale = fontScale,
                                accentColor = MaterialTheme.colorScheme.primary,
                                isNarrating = isConclNarrating,
                                onPlayAudio = { narrator.playSectionById("conclusion") }
                            )
                        }

                        // 6. Apelo
                        if (sermon.appeal.isNotBlank()) {
                            val isAppealNarrating = (narrator.isPlaying || narrator.isPaused) &&
                                    narrator.sections.getOrNull(narrator.currentSectionIndex)?.id == "appeal"

                            Spacer(modifier = Modifier.height(14.dp))
                            SectionCard(
                                sectionTag = "APELO MINISTERIAL",
                                content = sermon.appeal,
                                fontScale = fontScale,
                                accentColor = ScriptureGold,
                                isSpecialAppeal = true,
                                isNarrating = isAppealNarrating,
                                onPlayAudio = { narrator.playSectionById("appeal") }
                            )
                        }

                        // 7. Pastoral Footer
                        Spacer(modifier = Modifier.height(20.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            border = BorderStroke(1.dp, ScriptureGold.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Pr Jean Paulo da Silva",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = SepiaPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "«Que pregues a palavra, instes a tempo e fora de tempo»",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Serif
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // Bottom Action Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Fechar", fontWeight = FontWeight.SemiBold)
                        }

                        FilledTonalButton(
                            onClick = onShare,
                            modifier = Modifier.weight(1.1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Compartilhar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onExportPdf,
                            modifier = Modifier.weight(1.1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Gerar PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    sectionTag: String,
    content: String,
    fontScale: Float,
    accentColor: Color,
    isSpecialAppeal: Boolean = false,
    isNarrating: Boolean = false,
    onPlayAudio: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isNarrating) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else if (isSpecialAppeal) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            if (isNarrating) 2.dp else 1.dp,
            if (isNarrating || isSpecialAppeal) ScriptureGold else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isNarrating) 3.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = accentColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = sectionTag,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            ),
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    if (isNarrating) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = ScriptureGold.copy(alpha = 0.25f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = SepiaPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Lendo agora",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SepiaPrimary
                                )
                            }
                        }
                    }
                }

                if (onPlayAudio != null) {
                    IconButton(
                        onClick = onPlayAudio,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isNarrating) Icons.Default.GraphicEq else Icons.Default.VolumeUp,
                            contentDescription = "Ouvir $sectionTag",
                            tint = if (isNarrating) ScriptureGold else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (15 * fontScale).sp,
                    lineHeight = (23 * fontScale).sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
