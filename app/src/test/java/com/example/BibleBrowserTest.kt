package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.bible.BibleData
import com.example.data.bible.BibleVerseProvider
import com.example.data.model.Testament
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
class BibleBrowserTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext<android.app.Application>()
        BibleVerseProvider.init(context)
    }

    @Test
    fun testAll66BooksPresent() {
        assertEquals(66, BibleData.books.size)
        val oldTestament = BibleData.books.filter { it.testament == Testament.OLD }
        val newTestament = BibleData.books.filter { it.testament == Testament.NEW }

        assertEquals(39, oldTestament.size)
        assertEquals(27, newTestament.size)
    }

    @Test
    fun testGenesisChaptersAndVersesContent() {
        val genesis = BibleData.books.first { it.name == "Gênesis" }
        assertEquals(50, genesis.chapterCount)

        // Chapter 1
        val ch1Verses = BibleVerseProvider.getChapterVerses(genesis, 1, context)
        assertEquals(31, ch1Verses.size)
        assertEquals("Gênesis", ch1Verses[0].book)
        assertEquals(1, ch1Verses[0].chapter)
        assertEquals(1, ch1Verses[0].verse)
        assertTrue(ch1Verses[0].text.contains("No princípio criou Deus os céus e a terra"))
        assertTrue(ch1Verses[1].text.contains("sem forma e vazia"))
        assertTrue(ch1Verses[30].text.contains("era muito bom"))
        assertEquals("«No princípio criou Deus os céus e a terra.» (Gênesis 1:1)", ch1Verses[0].fullFormatted)
    }

    @Test
    fun testJohnChapter3VersesContent() {
        val john = BibleData.books.first { it.name == "João" }
        assertEquals(21, john.chapterCount)

        val ch3Verses = BibleVerseProvider.getChapterVerses(john, 3, context)
        assertEquals(36, ch3Verses.size)

        // João 3:16
        val verse16 = ch3Verses.first { it.verse == 16 }
        assertTrue(verse16.text.contains("Porque Deus amou o mundo"))
        assertEquals("João 3:16", verse16.reference)
    }

    @Test
    fun testSingleChapterBooks() {
        val obadiah = BibleData.books.first { it.name == "Obadias" }
        assertEquals(1, obadiah.chapterCount)
        val obadiahVerses = BibleVerseProvider.getChapterVerses(obadiah, 1, context)
        assertEquals(21, obadiahVerses.size)
        assertTrue(obadiahVerses[0].text.isNotEmpty())

        val philemon = BibleData.books.first { it.name == "Filemom" }
        assertEquals(1, philemon.chapterCount)
        val philemonVerses = BibleVerseProvider.getChapterVerses(philemon, 1, context)
        assertEquals(25, philemonVerses.size)
        assertTrue(philemonVerses[0].text.isNotEmpty())

        val jude = BibleData.books.first { it.name == "Judas" }
        assertEquals(1, jude.chapterCount)
        val judeVerses = BibleVerseProvider.getChapterVerses(jude, 1, context)
        assertEquals(25, judeVerses.size)
        assertTrue(judeVerses[0].text.isNotEmpty())
    }

    @Test
    fun testPsalmsChapterCountsAndVerses() {
        val psalms = BibleData.books.first { it.name == "Salmos" }
        assertEquals(150, psalms.chapterCount)

        // Salmo 23
        val psalm23Verses = BibleVerseProvider.getChapterVerses(psalms, 23, context)
        assertEquals(6, psalm23Verses.size)
        assertTrue(psalm23Verses[0].text.contains("O Senhor é o meu pastor"))

        // Salmo 91
        val psalm91Verses = BibleVerseProvider.getChapterVerses(psalms, 91, context)
        assertEquals(16, psalm91Verses.size)
        assertTrue(psalm91Verses[0].text.contains("Aquele que habita no esconderijo do Altíssimo"))

        // Salmo 117 (mais curto: 2 versículos)
        val psalm117Count = BibleVerseProvider.getVerseCount(psalms, 117, context)
        assertEquals(2, psalm117Count)

        // Salmo 119 (mais longo: 176 versículos)
        val psalm119Count = BibleVerseProvider.getVerseCount(psalms, 119, context)
        assertEquals(176, psalm119Count)
        val psalm119Verses = BibleVerseProvider.getChapterVerses(psalms, 119, context)
        assertEquals(176, psalm119Verses.size)
        assertTrue(psalm119Verses[104].text.contains("Lâmpada para os meus pés"))
    }

    @Test
    fun testChapterSummary() {
        val genesis = BibleData.books.first { it.name == "Gênesis" }
        val summaryGen1 = BibleVerseProvider.getChapterSummary(genesis, 1)
        assertTrue(summaryGen1.contains("Criação"))

        val john = BibleData.books.first { it.name == "João" }
        val summaryJohn3 = BibleVerseProvider.getChapterSummary(john, 3)
        assertTrue(summaryJohn3.contains("Nicodemos") || summaryJohn3.contains("Amor"))
    }
}
