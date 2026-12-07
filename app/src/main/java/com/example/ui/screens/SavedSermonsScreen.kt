package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.dialogs.SermonPreviewDialog
import com.example.ui.dialogs.ShareApkDialog
import com.example.ui.theme.ScriptureGold
import com.example.ui.viewmodel.ActiveSermonState
import com.example.ui.viewmodel.PulpitTimerState
import com.example.ui.viewmodel.SermonViewModel
import com.example.util.PdfExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedSermonsScreen(
    sermons: List<CloudSermon>,
    currentSermonId: String,
    onSelectSermon: (String) -> Unit,
    onNewSermon: () -> Unit,
    onDuplicateSermon: (CloudSermon) -> Unit,
    onDeleteSermon: (String) -> Unit,
    viewModel: SermonViewModel? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var sermonToDelete by remember { mutableStateOf<CloudSermon?>(null) }
    var previewSermon by remember { mutableStateOf<CloudSermon?>(null) }
    var showShareApkDialog by remember { mutableStateOf(false) }

    val filteredSermons = remember(sermons, searchQuery) {
        if (searchQuery.isBlank()) sermons
        else {
            val q = searchQuery.trim().lowercase()
            sermons.filter {
                it.title.lowercase().contains(q) ||
                    it.scriptureText.lowercase().contains(q) ||
                    it.church.lowercase().contains(q) ||
                    it.date.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("saved_sermons_screen")
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("saved_sermons_search_input"),
            placeholder = { Text("Pesquisar sermões salvos...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filteredSermons.size} sermões na nuvem",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = { showShareApkDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("saved_sermons_share_apk_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Android,
                        contentDescription = "Compartilhar Aplicativo (APK)",
                        tint = ScriptureGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("APK", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(8.dp))

                FilledTonalButton(
                    onClick = onNewSermon,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Novo Sermão", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredSermons.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (searchQuery.isBlank()) "Nenhum sermão salvo." else "Nenhum resultado encontrado.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("saved_sermons_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredSermons, key = { it.id }) { sermon ->
                    val isSelected = sermon.id == currentSermonId
                    val topics = sermon.domainTopics()
                    val dateFormatted = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                        .format(Date(sermon.updatedAtMillis()))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSermon(sermon.id) }
                            .testTag("saved_sermon_card_${sermon.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (sermon.title.isNotBlank()) sermon.title else "Sem título",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                if (isSelected) {
                                    Text(
                                        text = "EM EDIÇÃO",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }

                            if (sermon.scriptureText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Texto Base: ${sermon.scriptureText}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ScriptureGold
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (sermon.church.isNotBlank()) "${sermon.church} • " else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = "${topics.size} tópicos • $dateFormatted",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { previewSermon = sermon },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Smartphone,
                                        contentDescription = "Visualizar no celular",
                                        tint = ScriptureGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                TextButton(
                                    onClick = { onSelectSermon(sermon.id) },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Editar", fontSize = 12.sp)
                                }

                                IconButton(
                                    onClick = {
                                        val cachedFile = PdfExporter.exportToCacheFile(
                                            context = context,
                                            sermon = sermon.toSermonEntity(),
                                            topics = topics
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
                                                    putExtra(Intent.EXTRA_SUBJECT, sermon.title)
                                                    putExtra(
                                                        Intent.EXTRA_TEXT,
                                                        "Esboço de Sermão: ${sermon.title} - Pregue a Palavra (Pr Jean Paulo da Silva)"
                                                    )
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, "Compartilhar Sermão em PDF"))
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Erro ao compartilhar: ${e.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Compartilhar PDF",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { onDuplicateSermon(sermon) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Duplicar",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { sermonToDelete = sermon },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Excluir",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }

    sermonToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { sermonToDelete = null },
            title = {
                Text(
                    text = "Excluir Sermão?",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif)
                )
            },
            text = {
                Text(
                    text = "Tem certeza que deseja excluir o sermão «${target.title}»?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSermon(target.id)
                        sermonToDelete = null
                        Toast.makeText(context, "Sermão excluído.", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { sermonToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    previewSermon?.let { target ->
        val topics = remember(target.topics) { target.domainTopics() }
        val previewState = remember(target) {
            ActiveSermonState(
                id = target.id,
                title = target.title,
                church = target.church,
                date = target.date,
                time = target.time,
                location = target.location,
                scriptureText = target.scriptureText,
                introduction = target.introduction,
                topics = topics,
                conclusion = target.conclusion,
                appeal = target.appeal
            )
        }

        val currentTimerState = viewModel?.timerState?.collectAsStateWithLifecycle()?.value ?: PulpitTimerState()

        SermonPreviewDialog(
            sermon = previewState,
            onDismiss = { previewSermon = null },
            onExportPdf = {
                val cachedFile = PdfExporter.exportToCacheFile(
                    context = context,
                    sermon = target.toSermonEntity(),
                    topics = topics
                )
                if (cachedFile != null && cachedFile.exists()) {
                    Toast.makeText(context, "Sermão pronto em: ${cachedFile.name}", Toast.LENGTH_SHORT).show()
                }
            },
            onShare = {
                val cachedFile = PdfExporter.exportToCacheFile(
                    context = context,
                    sermon = target.toSermonEntity(),
                    topics = topics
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
                            putExtra(Intent.EXTRA_SUBJECT, target.title)
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Esboço de Sermão: ${target.title} - Pregue a Palavra (Pr Jean Paulo da Silva)"
                            )
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Compartilhar Sermão em PDF"))
                    } catch (e: Exception) {
                        Toast.makeText(context, "Erro ao compartilhar: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            timerState = currentTimerState,
            onToggleTimer = { viewModel?.toggleTimer() },
            onResetTimer = { viewModel?.resetTimer() },
            onSetTimerMinutes = { mins -> viewModel?.setTimerMinutes(mins) },
            onAdjustTimerMinutes = { delta -> viewModel?.adjustTimerMinutes(delta) },
            onStopAlerts = { viewModel?.stopAlerts() },
            onTestAlert = { viewModel?.testAlert() }
        )
    }

    if (showShareApkDialog) {
        ShareApkDialog(
            onDismiss = { showShareApkDialog = false }
        )
    }
}
