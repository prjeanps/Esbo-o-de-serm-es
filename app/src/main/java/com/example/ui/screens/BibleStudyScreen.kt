package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.bible.BibleData
import com.example.data.model.BibleBook
import com.example.data.model.BibleVerse
import com.example.data.model.Testament
import com.example.ui.dialogs.InsertVerseDialog
import com.example.ui.theme.ScriptureGold
import com.example.ui.viewmodel.InsertTarget

@Composable
fun BibleStudyScreen(
    onInsertVerseIntoSermon: (String, InsertTarget) -> Unit,
    modifier: Modifier = Modifier,
    syncedTab: Int? = null,
    onTabChange: ((Int) -> Unit)? = null,
    syncedSearchQuery: String? = null,
    onSearchQueryChange: ((String) -> Unit)? = null,
    syncedTheme: String? = null,
    onThemeChange: ((String) -> Unit)? = null,
    syncedBookId: String = "",
    syncedChapter: Int = 0,
    onBookChapterChange: ((String, Int) -> Unit)? = null
) {
    val context = LocalContext.current
    var localTab by remember { mutableIntStateOf(0) } // 0: Versículos & Temas, 1: Livros da Bíblia, 2: Curiosidades Bíblicas, 3: Cânon
    var localSearchQuery by remember { mutableStateOf("") }
    var localTheme by remember { mutableStateOf("Todos") }
    var selectedVerseForInsert by remember { mutableStateOf<BibleVerse?>(null) }

    val selectedTab = (syncedTab ?: localTab).coerceIn(0, 3)
    val searchQuery = syncedSearchQuery ?: localSearchQuery
    val selectedTheme = syncedTheme ?: localTheme

    fun setTab(tab: Int) {
        if (onTabChange != null) onTabChange(tab) else localTab = tab
    }

    fun setSearch(query: String) {
        if (onSearchQueryChange != null) onSearchQueryChange(query) else localSearchQuery = query
    }

    fun setTheme(theme: String) {
        if (onThemeChange != null) onThemeChange(theme) else localTheme = theme
    }

    val filteredVerses = remember(searchQuery, selectedTheme) {
        val baseList = if (selectedTheme == "Todos") BibleData.keyVerses else BibleData.keyVerses.filter { it.theme == selectedTheme }
        if (searchQuery.isBlank()) {
            baseList
        } else {
            val q = searchQuery.trim().lowercase()
            baseList.filter {
                it.text.lowercase().contains(q) ||
                it.book.lowercase().contains(q) ||
                it.theme.lowercase().contains(q) ||
                it.reference.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("bible_study_screen")
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Tab Selector
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 0.dp,
            divider = {}
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { setTab(0) },
                text = {
                    Text(
                        "Versículos & Temas",
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { setTab(1) },
                text = {
                    Text(
                        "Livros da Bíblia (66)",
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                    )
                },
                modifier = Modifier.testTag("bible_tab_books")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { setTab(2) },
                text = {
                    Text(
                        "Curiosidades Bíblicas",
                        fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal
                    )
                },
                modifier = Modifier.testTag("bible_tab_curiosities")
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { setTab(3) },
                text = {
                    Text(
                        "Cânon, Septuaginta & Vulgata",
                        fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Normal
                    )
                },
                modifier = Modifier.testTag("bible_tab_canon")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { setSearch(it) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bible_search_input"),
            placeholder = {
                Text(
                    when (selectedTab) {
                        0 -> "Pesquisar palavra, tema ou versículo..."
                        1 -> "Pesquisar livro bíblico ou abreviação..."
                        2 -> "Pesquisar curiosidade por palavra ou número..."
                        else -> "Pesquisar no Cânon, Septuaginta ou Vulgata..."
                    }
                )
            },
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

        when (selectedTab) {
            0 -> {
                // Theme Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BibleData.availableThemes.forEach { theme ->
                        val isSelected = selectedTheme == theme
                        FilterChip(
                            selected = isSelected,
                            onClick = { setTheme(theme) },
                            label = { Text(theme, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Verses List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("bible_verse_list"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredVerses) { verse ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AutoStories,
                                            contentDescription = null,
                                            tint = ScriptureGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = verse.reference,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = FontFamily.Serif,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    ) {
                                        Text(
                                            text = verse.theme,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "«${verse.text}»",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = FontFamily.Serif,
                                        lineHeight = 22.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Action buttons: Copy & Insert into Sermon
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("Versículo", verse.fullFormatted)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Versículo copiado!", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copiar", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Copiar", fontSize = 12.sp)
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    OutlinedButton(
                                        onClick = { selectedVerseForInsert = verse },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                                            contentColor = MaterialTheme.colorScheme.primary
                                        ),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                                    ) {
                                        Icon(Icons.Default.FormatQuote, contentDescription = "Inserir no Sermão", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Inserir no Sermão", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
            1 -> {
                // Books of the Bible Browser (Hierarchical: Books -> Chapters -> Verses)
                BibleBooksBrowser(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { setSearch(it) },
                    onSelectVerseForInsert = { verse -> selectedVerseForInsert = verse },
                    onQuickInsertSermonText = onInsertVerseIntoSermon,
                    syncedBookId = syncedBookId,
                    syncedChapter = syncedChapter,
                    onBookChapterChange = onBookChapterChange
                )
            }
            2 -> {
                // 80 Curiosidades Bíblicas
                BibleCuriositiesView(
                    searchQuery = searchQuery,
                    onInsertSnippetIntoSermon = onInsertVerseIntoSermon
                )
            }
            3 -> {
                // Canon, Septuagint & Vulgate Historical Hub
                CanonHistoryView(
                    searchQuery = searchQuery,
                    onInsertSnippetIntoSermon = onInsertVerseIntoSermon
                )
            }
        }
    }

    // Insert verse dialog
    selectedVerseForInsert?.let { verse ->
        InsertVerseDialog(
            verse = verse,
            onInsert = { target ->
                onInsertVerseIntoSermon(verse.fullFormatted, target)
                Toast.makeText(context, "Inserido no sermão com sucesso!", Toast.LENGTH_SHORT).show()
                selectedVerseForInsert = null
            },
            onDismiss = { selectedVerseForInsert = null }
        )
    }
}
