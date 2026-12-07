package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.bible.BibleData
import com.example.data.bible.BibleVerseProvider
import com.example.data.model.BibleBook
import com.example.data.model.BibleVerse
import com.example.data.model.Testament
import com.example.ui.theme.ScriptureGold
import com.example.ui.viewmodel.InsertTarget
import kotlinx.coroutines.launch

/**
 * Navegador hierárquico intuitivo da Bíblia Sagrada (66 livros).
 * Permite navegar: Livros (66) -> Capítulos -> Versículos,
 * com opções de escolha, retorno intuitivo (voltar) e inserção direta no sermão.
 */
@Composable
fun BibleBooksBrowser(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectVerseForInsert: (BibleVerse) -> Unit,
    onQuickInsertSermonText: (String, InsertTarget) -> Unit,
    modifier: Modifier = Modifier,
    syncedBookId: String = "",
    syncedChapter: Int = 0,
    onBookChapterChange: ((String, Int) -> Unit)? = null
) {
    val context = LocalContext.current
    var selectedBook by remember {
        mutableStateOf(
            syncedBookId.takeIf { it.isNotBlank() }?.let { id ->
                BibleData.books.firstOrNull { it.id == id }
            }
        )
    }
    var selectedChapter by remember {
        mutableStateOf(syncedChapter.takeIf { it > 0 })
    }
    var testamentFilter by remember { mutableStateOf("Todos") } // "Todos", "Antigo Testamento", "Novo Testamento"
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        BibleVerseProvider.init(context)
    }

    LaunchedEffect(syncedBookId, syncedChapter) {
        if (onBookChapterChange != null) {
            val remoteBook = syncedBookId.takeIf { it.isNotBlank() }?.let { id ->
                BibleData.books.firstOrNull { it.id == id }
            }
            val remoteChapter = syncedChapter.takeIf { it > 0 && remoteBook != null }
            if (selectedBook?.id != remoteBook?.id || selectedChapter != remoteChapter) {
                selectedBook = remoteBook
                selectedChapter = remoteChapter
            }
        }
    }

    fun updateSelection(book: BibleBook?, chapter: Int?) {
        selectedBook = book
        selectedChapter = chapter
        onBookChapterChange?.invoke(book?.id ?: "", chapter ?: 0)
    }

    // Suporte nativo ao botão Voltar do Android (Sistema / Gesto)
    BackHandler(enabled = selectedChapter != null || selectedBook != null) {
        if (selectedChapter != null) {
            updateSelection(selectedBook, null)
        } else if (selectedBook != null) {
            updateSelection(null, null)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {

        // Barra de Trilha de Navegação (Breadcrumbs) e Voltar Intuitivo
        BreadcrumbNavigationBar(
            selectedBook = selectedBook,
            selectedChapter = selectedChapter,
            onBackToBooks = {
                updateSelection(null, null)
            },
            onBackToChapters = {
                updateSelection(selectedBook, null)
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Conteúdo conforme o nível de navegação atual
        AnimatedContent(
            targetState = Triple(selectedBook, selectedChapter, testamentFilter),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "bible_browser_navigation"
        ) { (book, chapter, _) ->
            when {
                // Nível 2: Leitor e Seletor de Versículos do Capítulo
                book != null && chapter != null -> {
                    ChapterVersesView(
                        book = book,
                        chapter = chapter,
                        onBackToChapters = { updateSelection(book, null) },
                        onSelectChapter = { newChap -> updateSelection(book, newChap) },
                        onSelectVerseForInsert = onSelectVerseForInsert,
                        onQuickInsertSermonText = onQuickInsertSermonText
                    )
                }

                // Nível 1: Seletor de Capítulos do Livro
                book != null && chapter == null -> {
                    BookChaptersView(
                        book = book,
                        onSelectChapter = { chap -> updateSelection(book, chap) },
                        onBackToBooks = { updateSelection(null, null) },
                        onQuickInsertSermonText = onQuickInsertSermonText
                    )
                }

                // Nível 0: Lista dos 66 Livros da Bíblia
                else -> {
                    BooksListView(
                        searchQuery = searchQuery,
                        testamentFilter = testamentFilter,
                        onTestamentFilterChange = { testamentFilter = it },
                        onSelectBook = { chosenBook -> updateSelection(chosenBook, null) },
                        onQuickInsertSermonText = onQuickInsertSermonText
                    )
                }
            }
        }
    }
}

/**
 * Trilha de Navegação (Breadcrumb) visual com botões intuitivos para voltar a qualquer nível.
 */
@Composable
private fun BreadcrumbNavigationBar(
    selectedBook: BibleBook?,
    selectedChapter: Int?,
    onBackToBooks: () -> Unit,
    onBackToChapters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bible_breadcrumbs_bar"),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Nível Raiz: Livros da Bíblia (66)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onBackToBooks() }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("breadcrumb_books_root")
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = if (selectedBook == null) ScriptureGold else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Bíblia (66)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selectedBook == null) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (selectedBook == null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
                )
            }

            // Nível Livro
            if (selectedBook != null) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onBackToChapters() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("breadcrumb_book_item")
                ) {
                    Text(
                        text = selectedBook.name,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selectedChapter == null) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (selectedChapter == null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Nível Capítulo
            if (selectedBook != null && selectedChapter != null) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.testTag("breadcrumb_chapter_item")
                ) {
                    Text(
                        text = "Capítulo $selectedChapter",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Nível 0: Lista dos 66 Livros da Bíblia com filtros e abertura rápida.
 */
@Composable
private fun BooksListView(
    searchQuery: String,
    testamentFilter: String,
    onTestamentFilterChange: (String) -> Unit,
    onSelectBook: (BibleBook) -> Unit,
    onQuickInsertSermonText: (String, InsertTarget) -> Unit
) {
    val context = LocalContext.current

    // Filtros de Testamento
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf("Todos (66)", "Antigo Testamento (39)", "Novo Testamento (27)").forEach { label ->
            val filterKey = when {
                label.startsWith("Todos") -> "Todos"
                label.startsWith("Antigo") -> "Antigo Testamento"
                else -> "Novo Testamento"
            }
            val isSelected = testamentFilter == filterKey
            FilterChip(
                selected = isSelected,
                onClick = { onTestamentFilterChange(filterKey) },
                label = { Text(label, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("filter_testament_${filterKey.take(3)}")
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Livros Filtrados
    val books = remember(searchQuery, testamentFilter) {
        BibleData.books.filter { book ->
            val matchesTestament = when (testamentFilter) {
                "Antigo Testamento" -> book.testament == Testament.OLD
                "Novo Testamento" -> book.testament == Testament.NEW
                else -> true
            }
            val matchesQuery = if (searchQuery.isBlank()) true else {
                val q = searchQuery.trim().lowercase()
                book.name.lowercase().contains(q) ||
                book.abbreviation.lowercase().contains(q) ||
                book.category.lowercase().contains(q)
            }
            matchesTestament && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("bible_books_list"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        items(books, key = { it.id }) { book ->
            OutlinedCard(
                onClick = { onSelectBook(book) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("book_card_${book.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Badge da abreviação bíblica
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (book.testament == Testament.OLD) ScriptureGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            border = BorderStroke(0.5.dp, if (book.testament == Testament.OLD) ScriptureGold else MaterialTheme.colorScheme.primary),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = book.abbreviation,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = book.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${book.testament.displayName} • ${book.category} • ${book.chapterCount} cap.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Ação de abrir capítulos
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { onSelectBook(book) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("btn_open_book_${book.id}")
                        ) {
                            Text("Capítulos", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Nível 1: Seletor intuitivo de Capítulos de um Livro selecionado.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookChaptersView(
    book: BibleBook,
    onSelectChapter: (Int) -> Unit,
    onBackToBooks: () -> Unit,
    onQuickInsertSermonText: (String, InsertTarget) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("book_chapters_view")
    ) {
        // Botão proeminente de Voltar aos Livros
        OutlinedButton(
            onClick = onBackToBooks,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("btn_back_to_books"),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                contentColor = MaterialTheme.colorScheme.primary
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar aos Livros",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("← Voltar para Todos os Livros (66)", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Cabeçalho detalhado do Livro
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ScriptureGold.copy(alpha = 0.6f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                tint = ScriptureGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = book.name,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(${book.abbreviation})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "${book.testament.displayName} • ${book.category}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${book.chapterCount} Capítulos",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Ação rápida: Usar como texto base no sermão
                OutlinedButton(
                    onClick = {
                        onQuickInsertSermonText("${book.name} 1:1", InsertTarget.SCRIPTURE_TEXT)
                        Toast.makeText(context, "${book.name} inserido no Texto Base do sermão!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Usar Referência do Livro (${book.name} 1:1) no Sermão", fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Selecione o Capítulo para ler ou escolher versículos:",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Grade flexível de Capítulos (1 a N) com touch target acessível >= 48dp
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (chap in 1..book.chapterCount) {
                val verseCount = BibleVerseProvider.getVerseCount(book, chap, context)
                Surface(
                    onClick = { onSelectChapter(chap) },
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("chapter_button_$chap"),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "$chap",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${verseCount}v",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

/**
 * Nível 2: Seletor e Leitor de Versículos de um Capítulo específico.
 */
@Composable
private fun ChapterVersesView(
    book: BibleBook,
    chapter: Int,
    onBackToChapters: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSelectVerseForInsert: (BibleVerse) -> Unit,
    onQuickInsertSermonText: (String, InsertTarget) -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val verses = remember(book, chapter) {
        BibleVerseProvider.getChapterVerses(book, chapter, context)
    }

    val chapterSummary = remember(book, chapter) {
        BibleVerseProvider.getChapterSummary(book, chapter)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("chapter_verses_view"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 30.dp)
    ) {
        item {
            // Botão intuitivo Voltar aos Capítulos
            OutlinedButton(
                onClick = onBackToChapters,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_back_to_chapters"),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar aos Capítulos",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("← Voltar aos Capítulos de ${book.name}", fontWeight = FontWeight.Bold)
            }
        }

        item {
            // Cartão de Cabeçalho do Capítulo
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ScriptureGold),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${book.name} $chapter",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = chapterSummary,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Almeida Corrigida Fiel (ACF) • ${verses.size} versículos",
                                style = MaterialTheme.typography.bodySmall,
                                color = ScriptureGold,
                                fontSize = 11.sp
                            )
                        }

                        // Botões Anterior / Próximo Capítulo
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (chapter > 1) {
                                        onSelectChapter(chapter - 1)
                                        scope.launch { listState.scrollToItem(0) }
                                    }
                                },
                                enabled = chapter > 1,
                                modifier = Modifier.testTag("btn_prev_chapter")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                                    contentDescription = "Capítulo anterior"
                                )
                            }

                            IconButton(
                                onClick = {
                                    if (chapter < book.chapterCount) {
                                        onSelectChapter(chapter + 1)
                                        scope.launch { listState.scrollToItem(0) }
                                    }
                                },
                                enabled = chapter < book.chapterCount,
                                modifier = Modifier.testTag("btn_next_chapter")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                                    contentDescription = "Próximo capítulo"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Ação rápida: Inserir leitura completa do capítulo no sermão
                    Button(
                        onClick = {
                            val readingRef = "${book.name} $chapter:1-${verses.size}"
                            onQuickInsertSermonText(readingRef, InsertTarget.SCRIPTURE_TEXT)
                            Toast.makeText(context, "$readingRef adicionado ao Texto Base!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Usar Capítulo Inteiro (${book.name} $chapter:1-${verses.size})",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            // Tira de acesso rápido aos versículos
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ir ao v.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 4.dp)
                )
                verses.forEach { v ->
                    Surface(
                        onClick = {
                            scope.launch {
                                // Rola até o item correspondente (offset pelos 3 primeiros itens)
                                val index = 3 + (v.verse - 1)
                                listState.animateScrollToItem(index)
                            }
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${v.verse}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Lista de Versículos Individuais
        items(verses, key = { it.verse }) { verse ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("verse_item_${verse.verse}"),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Badge número do versículo
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ScriptureGold.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, ScriptureGold)
                            ) {
                                Text(
                                    text = "v. ${verse.verse}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "${verse.book} ${verse.chapter}:${verse.verse}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Botão Copiar versículo
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Versículo", verse.fullFormatted)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "${verse.reference} copiado!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copiar versículo",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Texto Bíblico em Fonte Serifada (ACF)
                    Text(
                        text = "«${verse.text}»",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = FontFamily.Serif,
                            lineHeight = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Botões de Ação para o Sermão
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Inserir diretamente como Texto Base
                        OutlinedButton(
                            onClick = {
                                onQuickInsertSermonText(verse.fullFormatted, InsertTarget.SCRIPTURE_TEXT)
                                Toast.makeText(context, "${verse.reference} inserido no Texto Base!", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text("Texto Base", fontSize = 11.sp)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Inserir escolhendo o destino (Texto Base, Introdução, Tópico ou Apelo)
                        Button(
                            onClick = { onSelectVerseForInsert(verse) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("btn_insert_verse_${verse.verse}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FormatQuote,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Inserir no Sermão", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
