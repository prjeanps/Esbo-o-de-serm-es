package com.example.data.model

data class CanonTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val era: String,
    val originalLanguage: String,
    val keyFigures: String,
    val summary: String,
    val keyFacts: List<CanonFact>,
    val theologicalSignificance: String,
    val quotes: List<HistoricalQuote> = emptyList(),
    val practicalApplication: String
)

data class CanonFact(
    val title: String,
    val description: String
)

data class HistoricalQuote(
    val author: String,
    val source: String,
    val text: String
)

data class CanonTimelineEvent(
    val year: String,
    val title: String,
    val description: String,
    val tag: String
)

data class CanonTextComparison(
    val passage: String,
    val title: String,
    val context: String,
    val hebrewText: String,
    val hebrewMeaning: String,
    val septuagintText: String,
    val septuagintMeaning: String,
    val vulgateText: String,
    val vulgateMeaning: String,
    val pastoralInsight: String
)
