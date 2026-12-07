package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Church
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.remote.CloudSermon
import com.example.ui.components.PulpitTimerCard
import com.example.ui.dialogs.SermonPreviewDialog
import com.example.ui.dialogs.SermonSelectorDialog
import com.example.ui.dialogs.ShareApkDialog
import com.example.ui.theme.ScriptureGold
import com.example.ui.theme.SepiaPrimary
import com.example.ui.viewmodel.ActiveSermonState
import com.example.ui.viewmodel.SermonViewModel
import com.example.util.PdfExporter

@Composable
fun SermonEditorScreen(
    viewModel: SermonViewModel,
    activeSermon: ActiveSermonState,
    allSermons: List<CloudSermon>,
    onNavigateToBibleStudy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSermonSelector by remember { mutableStateOf(false) }
    var showSermonPreview by remember { mutableStateOf(false) }
    var showShareApkDialog by remember { mutableStateOf(false) }
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val undoCount by viewModel.undoCount.collectAsStateWithLifecycle()

    // Launcher to save PDF to user-chosen location via Storage Access Framework
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    val success = PdfExporter.generatePdf(
                        context = context,
                        sermon = viewModel.getCurrentSermonEntity(),
                        topics = activeSermon.topics,
                        outputStream = outputStream
                    )
                    if (success) {
                        Toast.makeText(context, "PDF salvo no local escolhido com sucesso!", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Erro ao gerar PDF.", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Falha ao salvar PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
                .verticalScroll(rememberScrollState())
                .testTag("sermon_editor_screen")
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // 1. Top Action Bar (Novo Sermão, Selecionar Sermão, Exportar PDF)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Selector Button
                    OutlinedButton(
                        onClick = { showSermonSelector = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("select_sermon_dropdown_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = null,
                                    tint = ScriptureGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (activeSermon.title.isNotBlank()) activeSermon.title else "Selecionar um Sermão",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Abrir lista")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Desfazer / Refazer Row (Ativo até fechar o app)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Botão Desfazer
                        OutlinedButton(
                            onClick = {
                                val undone = viewModel.undo()
                                if (undone) {
                                    Toast.makeText(context, "Alteração anterior desfeita", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = canUndo,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("undo_top_button"),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (canUndo) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else Color.Transparent,
                                contentColor = MaterialTheme.colorScheme.primary,
                                disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (canUndo) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Desfazer alteração anterior",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (undoCount > 0) "Desfazer ($undoCount)" else "Desfazer",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Botão Refazer
                        OutlinedButton(
                            onClick = {
                                val redone = viewModel.redo()
                                if (redone) {
                                    Toast.makeText(context, "Alteração refeita", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = canRedo,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("redo_top_button"),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (canRedo) ScriptureGold.copy(alpha = 0.15f) else Color.Transparent,
                                contentColor = ScriptureGold,
                                disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (canRedo) ScriptureGold.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Redo,
                                contentDescription = "Refazer alteração",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Refazer",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons Row 1: Novo Sermão e Compartilhar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Novo Sermão
                    FilledTonalButton(
                        onClick = { viewModel.createNewSermon() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_sermon_top_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Novo Sermão", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Compartilhar
                    OutlinedButton(
                        onClick = {
                            val cachedFile = PdfExporter.exportToCacheFile(
                                context = context,
                                sermon = viewModel.getCurrentSermonEntity(),
                                topics = activeSermon.topics
                            )
                            if (cachedFile != null && cachedFile.exists()) {
                                try {
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        cachedFile
                                    )
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        putExtra(Intent.EXTRA_SUBJECT, activeSermon.title)
                                        putExtra(Intent.EXTRA_TEXT, "Esboço de Sermão: ${activeSermon.title} - Pregue a Palavra (Pr Jean Paulo da Silva)")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Compartilhar Sermão em PDF"))
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Erro ao compartilhar PDF: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "Erro ao preparar arquivo PDF.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_sermon_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Compartilhar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action Buttons Row 2: Gerar PDF e Botão ao lado de Gerar PDF para Visualização no Celular
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Gerar PDF (Salvar no local escolhido)
                    Button(
                        onClick = {
                            val safeTitle = activeSermon.title.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(30)
                            val suggestedName = if (safeTitle.isNotBlank()) "Sermao_$safeTitle.pdf" else "Sermao.pdf"
                            createDocumentLauncher.launch(suggestedName)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_pdf_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gerar PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Botão ao lado de Gerar PDF para abrir tudo o que foi preenchido com visualização adequada no celular
                    Button(
                        onClick = { showSermonPreview = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preview_sermon_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScriptureGold,
                            contentColor = Color(0xFF2C1802)
                        )
                    ) {
                        Icon(Icons.Default.Smartphone, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Visualizar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))

                // Botão para Compartilhar o Aplicativo em APK para outro celular
                OutlinedButton(
                    onClick = { showShareApkDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_app_apk_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    border = BorderStroke(1.dp, ScriptureGold.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Android,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = ScriptureGold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Compartilhar App (APK para outro celular)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Cronômetro para Ajuste do Tempo da Pregação (com alertas sonoro e vibração ao término)
        PulpitTimerCard(
            timerState = timerState,
            onToggle = { viewModel.toggleTimer() },
            onReset = { viewModel.resetTimer() },
            onSetMinutes = { mins -> viewModel.setTimerMinutes(mins) },
            onAdjustMinutes = { delta -> viewModel.adjustTimerMinutes(delta) },
            onStopAlerts = { viewModel.stopAlerts() },
            onTestAlert = { viewModel.testAlert() }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Identification Fields (Igreja, Data, Horário, Local)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Church,
                        contentDescription = null,
                        tint = ScriptureGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Identificação Ministerial",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Igreja Field
                OutlinedTextField(
                    value = activeSermon.church,
                    onValueChange = { viewModel.updateChurch(it) },
                    label = { Text("Igreja") },
                    placeholder = { Text("Ex: Assembleia de Deus Central") },
                    leadingIcon = { Icon(Icons.Default.Church, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sermon_church_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Data e Horário
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = activeSermon.date,
                        onValueChange = { viewModel.updateDate(it) },
                        label = { Text("Data") },
                        placeholder = { Text("DD/MM/AAAA") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sermon_date_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    OutlinedTextField(
                        value = activeSermon.time,
                        onValueChange = { viewModel.updateTime(it) },
                        label = { Text("Horário") },
                        placeholder = { Text("19:30") },
                        leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sermon_time_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Local Field
                OutlinedTextField(
                    value = activeSermon.location,
                    onValueChange = { viewModel.updateLocation(it) },
                    label = { Text("Local") },
                    placeholder = { Text("Ex: Templo Sede / Auditório") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sermon_location_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Título do Sermão e Texto Bíblico
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Título do Sermão
                OutlinedTextField(
                    value = activeSermon.title,
                    onValueChange = { viewModel.updateTitle(it) },
                    label = { Text("Título do Sermão", fontWeight = FontWeight.Bold) },
                    placeholder = { Text("Ex: A Excelência da Palavra de Deus") },
                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sermon_title_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Texto (Abaixo do Título do Sermão)
                OutlinedTextField(
                    value = activeSermon.scriptureText,
                    onValueChange = { viewModel.updateScriptureText(it) },
                    label = { Text("Texto (Referência Bíblica Base)", fontWeight = FontWeight.Bold) },
                    placeholder = { Text("Ex: 2 Timóteo 4:1-5; João 3:16") },
                    leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null, tint = ScriptureGold, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        IconButton(onClick = onNavigateToBibleStudy) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "Consultar Bíblia",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sermon_scripture_text_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. MEU SERMÃO - Introdução
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Introdução",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Meu Sermão",
                        style = MaterialTheme.typography.labelSmall,
                        color = ScriptureGold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = activeSermon.introduction,
                    onValueChange = { viewModel.updateIntroduction(it) },
                    placeholder = { Text("Insira a introdução do sermão, gancho inicial, contexto bíblico e apresentação do tema...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .testTag("sermon_introduction_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 5. MEU SERMÃO - Tópicos Dinâmicos (com campo de conteúdo abaixo de cada tópico)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FormatListNumbered,
                            contentDescription = null,
                            tint = ScriptureGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tópicos do Sermão (${activeSermon.topics.size})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    FilledTonalButton(
                        onClick = { viewModel.addTopic() },
                        modifier = Modifier.testTag("add_topic_button"),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ Adicionar Tópico", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // List of topics
                activeSermon.topics.forEachIndexed { index, topic ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("topic_card_$index"),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tópico ${index + 1}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )

                                IconButton(
                                    onClick = { viewModel.removeTopic(index) },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("delete_topic_button_$index")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remover tópico",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Campo: Título do Tópico
                            OutlinedTextField(
                                value = topic.title,
                                onValueChange = { viewModel.updateTopicTitle(index, it) },
                                label = { Text("Título do Tópico") },
                                placeholder = { Text("Ex: I. O Chamado Divino na Vida do Pregador") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("topic_title_input_$index"),
                                singleLine = true,
                                shape = RoundedCornerShape(6.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Campo: Conteúdo do Tópico (Abaixo do Tópico)
                            OutlinedTextField(
                                value = topic.content,
                                onValueChange = { viewModel.updateTopicContent(index, it) },
                                label = { Text("Conteúdo do Tópico ${index + 1}") },
                                placeholder = { Text("Explicação bíblica, versículos de apoio, ilustrações e aplicações práticas deste ponto...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .testTag("topic_content_input_$index"),
                                shape = RoundedCornerShape(6.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom Add Topic Button
                OutlinedButton(
                    onClick = { viewModel.addTopic() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_topic_bottom_button"),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Adicionar Outro Tópico", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 6. MEU SERMÃO - Conclusão
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Conclusão",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = activeSermon.conclusion,
                    onValueChange = { viewModel.updateConclusion(it) },
                    placeholder = { Text("Recapitulação dos pontos centrais, síntese da verdade bíblica e encerramento da mensagem...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("sermon_conclusion_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 7. MEU SERMÃO - Apelo
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Apelo",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = activeSermon.appeal,
                    onValueChange = { viewModel.updateAppeal(it) },
                    placeholder = { Text("Convite à decisão, oração de entrega, renovação espiritual, batismo ou consagração da igreja...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("sermon_appeal_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Floating Quick Undo/Redo pill for instant undo while editing or scrolling through the sermon
    if (canUndo || canRedo) {
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 14.dp)
                .testTag("floating_undo_redo_pill"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            border = BorderStroke(1.5.dp, ScriptureGold)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val undone = viewModel.undo()
                        if (undone) {
                            Toast.makeText(context, "Alteração anterior desfeita", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = canUndo,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("floating_undo_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Desfazer alteração",
                        tint = if (canUndo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (canRedo) {
                    IconButton(
                        onClick = {
                            val redone = viewModel.redo()
                            if (redone) {
                                Toast.makeText(context, "Alteração refeita", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = canRedo,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("floating_redo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Redo,
                            contentDescription = "Refazer alteração",
                            tint = ScriptureGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

    // Modal / Dialog for selecting saved sermons
    if (showSermonSelector) {
        SermonSelectorDialog(
            sermons = allSermons,
            currentSermonId = activeSermon.id,
            onSelectSermon = { id -> viewModel.loadSermon(id) },
            onNewSermon = { viewModel.createNewSermon() },
            onDuplicateSermon = { entity -> viewModel.duplicateSermon(entity) },
            onDeleteSermon = { id -> viewModel.deleteSermon(id) },
            onDismiss = { showSermonSelector = false }
        )
    }

    // Modal / Dialog for full mobile preview of the sermon
    if (showSermonPreview) {
        SermonPreviewDialog(
            sermon = activeSermon,
            onDismiss = { showSermonPreview = false },
            onExportPdf = {
                val safeTitle = activeSermon.title.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(30)
                val suggestedName = if (safeTitle.isNotBlank()) "Sermao_$safeTitle.pdf" else "Sermao.pdf"
                createDocumentLauncher.launch(suggestedName)
            },
            onShare = {
                val cachedFile = PdfExporter.exportToCacheFile(
                    context = context,
                    sermon = viewModel.getCurrentSermonEntity(),
                    topics = activeSermon.topics
                )
                if (cachedFile != null && cachedFile.exists()) {
                    try {
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            cachedFile
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_SUBJECT, activeSermon.title)
                            putExtra(Intent.EXTRA_TEXT, "Esboço de Sermão: ${activeSermon.title} - Pregue a Palavra (Pr Jean Paulo da Silva)")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Compartilhar Sermão em PDF"))
                    } catch (e: Exception) {
                        Toast.makeText(context, "Erro ao compartilhar PDF: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Erro ao preparar arquivo PDF.", Toast.LENGTH_SHORT).show()
                }
            },
            timerState = timerState,
            onToggleTimer = { viewModel.toggleTimer() },
            onResetTimer = { viewModel.resetTimer() },
            onSetTimerMinutes = { mins -> viewModel.setTimerMinutes(mins) },
            onAdjustTimerMinutes = { delta -> viewModel.adjustTimerMinutes(delta) },
            onStopAlerts = { viewModel.stopAlerts() },
            onTestAlert = { viewModel.testAlert() }
        )
    }

    if (showShareApkDialog) {
        ShareApkDialog(
            onDismiss = { showShareApkDialog = false }
        )
    }
}
