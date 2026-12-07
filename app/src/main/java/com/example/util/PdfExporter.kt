package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.data.model.SermonEntity
import com.example.data.model.SermonTopic
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object PdfExporter {

    private const val PAGE_WIDTH = 595 // Standard A4 width at 72dpi
    private const val PAGE_HEIGHT = 842 // Standard A4 height at 72dpi
    private const val MARGIN_LEFT = 40f
    private const val MARGIN_RIGHT = 555f
    private const val MARGIN_TOP = 50f
    private const val MARGIN_BOTTOM = 790f
    private const val CONTENT_WIDTH = MARGIN_RIGHT - MARGIN_LEFT

    fun generatePdf(
        context: Context,
        sermon: SermonEntity,
        topics: List<SermonTopic>,
        outputStream: OutputStream
    ): Boolean {
        return try {
            val document = PdfDocument()

            // Paint configurations
            val headerPaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 12f
                color = Color.rgb(92, 56, 30) // Deep Sepia
                textAlign = Paint.Align.CENTER
            }

            val footerPaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
                textSize = 10f
                color = Color.rgb(100, 75, 55)
                textAlign = Paint.Align.CENTER
            }

            val titlePaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 18f
                color = Color.rgb(50, 30, 15)
                textAlign = Paint.Align.LEFT
            }

            val sectionHeaderPaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 13f
                color = Color.rgb(92, 56, 30)
            }

            val topicTitlePaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 12f
                color = Color.rgb(65, 40, 20)
            }

            val bodyPaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 10.5f
                color = Color.rgb(35, 30, 25)
            }

            val labelPaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 9.5f
                color = Color.rgb(120, 85, 55)
            }

            val valuePaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 9.5f
                color = Color.rgb(40, 35, 30)
            }

            val linePaint = Paint().apply {
                isAntiAlias = true
                strokeWidth = 0.8f
                color = Color.rgb(200, 175, 140)
            }

            val boxBgPaint = Paint().apply {
                isAntiAlias = true
                color = Color.rgb(248, 243, 232)
                style = Paint.Style.FILL
            }

            val boxBorderPaint = Paint().apply {
                isAntiAlias = true
                color = Color.rgb(215, 195, 170)
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }

            // We prepare pages dynamically
            var currentPageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNumber).create()
            var page = document.startPage(pageInfo)
            var canvas: Canvas = page.canvas

            var cursorY = MARGIN_TOP

            fun drawHeaderAndFooter(pageNum: Int) {
                // Background subtle tone
                val bgPaint = Paint().apply {
                    color = Color.rgb(254, 252, 247)
                    style = Paint.Style.FILL
                }
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

                // Header
                canvas.drawText("Pregue a Palavra — 2ª Timóteo 4.2", PAGE_WIDTH / 2f, 32f, headerPaint)
                canvas.drawLine(MARGIN_LEFT, 40f, MARGIN_RIGHT, 40f, linePaint)

                // Footer
                canvas.drawLine(MARGIN_LEFT, MARGIN_BOTTOM + 15f, MARGIN_RIGHT, MARGIN_BOTTOM + 15f, linePaint)
                canvas.drawText("Pr Jean Paulo da Silva", PAGE_WIDTH / 2f, MARGIN_BOTTOM + 30f, footerPaint)
            }

            fun checkPageBreak(requiredHeight: Float) {
                if (cursorY + requiredHeight > MARGIN_BOTTOM) {
                    document.finishPage(page)
                    currentPageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNumber).create()
                    page = document.startPage(pageInfo)
                    canvas = page.canvas
                    drawHeaderAndFooter(currentPageNumber)
                    cursorY = MARGIN_TOP + 10f
                }
            }

            // Draw initial page header and footer
            drawHeaderAndFooter(currentPageNumber)
            cursorY += 10f

            // 1. Sermon Title
            val titleText = if (sermon.title.isNotBlank()) sermon.title else "Esboço de Sermão"
            val titleLines = wrapText(titleText, titlePaint, CONTENT_WIDTH)
            for (line in titleLines) {
                checkPageBreak(24f)
                canvas.drawText(line, MARGIN_LEFT, cursorY + 16f, titlePaint)
                cursorY += 22f
            }
            cursorY += 6f

            // 2. Base Scripture Text
            if (sermon.scriptureText.isNotBlank()) {
                checkPageBreak(30f)
                val scriptureBoxY = cursorY
                val scriptureText = "Texto Base: ${sermon.scriptureText}"
                val scriptureLines = wrapText(scriptureText, sectionHeaderPaint, CONTENT_WIDTH - 20f)
                val boxH = (scriptureLines.size * 18f) + 16f

                val rect = RectF(MARGIN_LEFT, scriptureBoxY, MARGIN_RIGHT, scriptureBoxY + boxH)
                canvas.drawRoundRect(rect, 4f, 4f, boxBgPaint)
                canvas.drawRoundRect(rect, 4f, 4f, boxBorderPaint)

                var textY = scriptureBoxY + 16f
                for (line in scriptureLines) {
                    canvas.drawText(line, MARGIN_LEFT + 10f, textY, sectionHeaderPaint)
                    textY += 18f
                }
                cursorY += boxH + 12f
            }

            // 3. Info Box: Igreja, Data, Horário, Local
            val hasInfo = sermon.church.isNotBlank() || sermon.date.isNotBlank() ||
                    sermon.time.isNotBlank() || sermon.location.isNotBlank()

            if (hasInfo) {
                checkPageBreak(50f)
                val infoBoxY = cursorY
                val boxHeight = 44f
                val rect = RectF(MARGIN_LEFT, infoBoxY, MARGIN_RIGHT, infoBoxY + boxHeight)
                canvas.drawRoundRect(rect, 4f, 4f, boxBgPaint)
                canvas.drawRoundRect(rect, 4f, 4f, boxBorderPaint)

                val colWidth = CONTENT_WIDTH / 2f
                val row1Y = infoBoxY + 16f
                val row2Y = infoBoxY + 34f

                // Row 1
                val churchStr = if (sermon.church.isNotBlank()) sermon.church else "—"
                val dateStr = if (sermon.date.isNotBlank()) sermon.date else "—"
                canvas.drawText("Igreja: ", MARGIN_LEFT + 10f, row1Y, labelPaint)
                val churchLabelW = labelPaint.measureText("Igreja: ")
                canvas.drawText(churchStr, MARGIN_LEFT + 10f + churchLabelW, row1Y, valuePaint)

                canvas.drawText("Data: ", MARGIN_LEFT + colWidth + 10f, row1Y, labelPaint)
                val dateLabelW = labelPaint.measureText("Data: ")
                canvas.drawText(dateStr, MARGIN_LEFT + colWidth + 10f + dateLabelW, row1Y, valuePaint)

                // Row 2
                val timeStr = if (sermon.time.isNotBlank()) sermon.time else "—"
                val locStr = if (sermon.location.isNotBlank()) sermon.location else "—"
                canvas.drawText("Horário: ", MARGIN_LEFT + 10f, row2Y, labelPaint)
                val timeLabelW = labelPaint.measureText("Horário: ")
                canvas.drawText(timeStr, MARGIN_LEFT + 10f + timeLabelW, row2Y, valuePaint)

                canvas.drawText("Local: ", MARGIN_LEFT + colWidth + 10f, row2Y, labelPaint)
                val locLabelW = labelPaint.measureText("Local: ")
                canvas.drawText(locStr, MARGIN_LEFT + colWidth + 10f + locLabelW, row2Y, valuePaint)

                cursorY += boxHeight + 14f
            }

            // Divider
            checkPageBreak(10f)
            canvas.drawLine(MARGIN_LEFT, cursorY, MARGIN_RIGHT, cursorY, linePaint)
            cursorY += 16f

            // 4. Introdução
            if (sermon.introduction.isNotBlank()) {
                checkPageBreak(30f)
                canvas.drawText("INTRODUÇÃO", MARGIN_LEFT, cursorY + 12f, sectionHeaderPaint)
                cursorY += 20f

                val introLines = wrapText(sermon.introduction, bodyPaint, CONTENT_WIDTH)
                for (line in introLines) {
                    checkPageBreak(16f)
                    canvas.drawText(line, MARGIN_LEFT, cursorY + 12f, bodyPaint)
                    cursorY += 15f
                }
                cursorY += 12f
            }

            // 5. Dynamic Topics
            if (topics.isNotEmpty()) {
                topics.forEachIndexed { index, topic ->
                    val topicNum = index + 1
                    val topicHeader = if (topic.title.isNotBlank()) {
                        "TÓPICO $topicNum: ${topic.title}"
                    } else {
                        "TÓPICO $topicNum"
                    }

                    checkPageBreak(30f)
                    canvas.drawText(topicHeader, MARGIN_LEFT, cursorY + 12f, topicTitlePaint)
                    cursorY += 18f

                    if (topic.content.isNotBlank()) {
                        val contentLines = wrapText(topic.content, bodyPaint, CONTENT_WIDTH - 15f)
                        for (line in contentLines) {
                            checkPageBreak(16f)
                            canvas.drawText(line, MARGIN_LEFT + 10f, cursorY + 12f, bodyPaint)
                            cursorY += 15f
                        }
                    }
                    cursorY += 10f
                }
            }

            // 6. Conclusão
            if (sermon.conclusion.isNotBlank()) {
                checkPageBreak(30f)
                canvas.drawText("CONCLUSÃO", MARGIN_LEFT, cursorY + 12f, sectionHeaderPaint)
                cursorY += 20f

                val concLines = wrapText(sermon.conclusion, bodyPaint, CONTENT_WIDTH)
                for (line in concLines) {
                    checkPageBreak(16f)
                    canvas.drawText(line, MARGIN_LEFT, cursorY + 12f, bodyPaint)
                    cursorY += 15f
                }
                cursorY += 12f
            }

            // 7. Apelo
            if (sermon.appeal.isNotBlank()) {
                checkPageBreak(30f)
                canvas.drawText("APELO", MARGIN_LEFT, cursorY + 12f, sectionHeaderPaint)
                cursorY += 20f

                val appealLines = wrapText(sermon.appeal, bodyPaint, CONTENT_WIDTH)
                for (line in appealLines) {
                    checkPageBreak(16f)
                    canvas.drawText(line, MARGIN_LEFT, cursorY + 12f, bodyPaint)
                    cursorY += 15f
                }
                cursorY += 12f
            }

            // Finish the last page
            document.finishPage(page)

            // Write to output stream
            document.writeTo(outputStream)
            document.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun exportToCacheFile(
        context: Context,
        sermon: SermonEntity,
        topics: List<SermonTopic>
    ): File? {
        return try {
            val safeTitle = sermon.title.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(30)
            val fileName = if (safeTitle.isNotBlank()) "Sermao_$safeTitle.pdf" else "Sermao_${System.currentTimeMillis()}.pdf"
            val file = File(context.cacheDir, fileName)
            FileOutputStream(file).use { out ->
                generatePdf(context, sermon, topics, out)
            }
            file
        } catch (e: Exception) {
            null
        }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val result = mutableListOf<String>()
        val paragraphs = text.split("\n")
        for (paragraph in paragraphs) {
            if (paragraph.isBlank()) {
                result.add("")
                continue
            }
            val words = paragraph.split(" ")
            var currentLine = StringBuilder()
            for (word in words) {
                val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
                val width = paint.measureText(candidate)
                if (width <= maxWidth) {
                    currentLine = StringBuilder(candidate)
                } else {
                    if (currentLine.isNotEmpty()) {
                        result.add(currentLine.toString())
                    }
                    currentLine = StringBuilder(word)
                }
            }
            if (currentLine.isNotEmpty()) {
                result.add(currentLine.toString())
            }
        }
        return result
    }
}
