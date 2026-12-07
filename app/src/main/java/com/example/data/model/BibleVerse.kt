package com.example.data.model

data class BibleBook(
    val id: String,
    val name: String,
    val abbreviation: String,
    val testament: Testament,
    val chapterCount: Int,
    val category: String
)

enum class Testament(val displayName: String) {
    OLD("Antigo Testamento"),
    NEW("Novo Testamento")
}

data class BibleVerse(
    val book: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val theme: String = "Geral"
) {
    val reference: String get() = "$book $chapter:$verse"
    val fullFormatted: String get() = "«$text» ($book $chapter:$verse)"
}

data class HomileticGuide(
    val title: String,
    val category: String,
    val description: String,
    val outlineExample: List<String>
)
