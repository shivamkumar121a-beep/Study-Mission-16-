package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object PdfNoteExporter {

    fun exportAndShareNotePdf(context: Context, note: StudyNote): Result<File> {
        return try {
            val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val safeFileName = note.title
                .replace(Regex("[^a-zA-Z0-9\\u0900-\\u097F_\\-]"), "_")
                .take(40)
                .ifBlank { "study_note" }
            val outFile = File(pdfDir, "${safeFileName}_${System.currentTimeMillis()}.pdf")

            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 42
            val contentWidth = pageWidth - margin * 2

            val headerPaint = Paint().apply {
                color = Color.parseColor("#0E2947")
                style = Paint.Style.FILL
            }
            val headerTitlePaint = TextPaint().apply {
                color = Color.WHITE
                textSize = 16f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val titlePaint = TextPaint().apply {
                color = Color.parseColor("#0E2947")
                textSize = 18f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val metaPaint = TextPaint().apply {
                color = Color.parseColor("#4B5C73")
                textSize = 11f
                isAntiAlias = true
            }
            val bodyPaint = TextPaint().apply {
                color = Color.parseColor("#111B2B")
                textSize = 13f
                isAntiAlias = true
            }

            val fullText = buildString {
                if (note.importantPoints.isNotEmpty()) {
                    append("महत्वपूर्ण बिंदु (Key Revision Points):\n")
                    note.importantPoints.forEachIndexed { idx, pt ->
                        append("${idx + 1}. $pt\n")
                    }
                    append("\n────────────────────────\n\n")
                }
                append(note.content.ifBlank { "(कोई विवरण नहीं)" })
            }

            val bodyLayout = StaticLayout.Builder
                .obtain(fullText, 0, fullText.length, bodyPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(5f, 1.15f)
                .build()

            var pageNumber = 1
            var currentLine = 0
            val totalLines = bodyLayout.lineCount

            do {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas

                var yPos = margin.toFloat()

                if (pageNumber == 1) {
                    canvas.drawRect(0f, 0f, pageWidth.toFloat(), 64f, headerPaint)
                    canvas.drawText("Study Mission 16+ • व्यक्तिगत नोट्स", margin.toFloat(), 39f, headerTitlePaint)
                    yPos = 88f

                    val titleLayout = StaticLayout.Builder
                        .obtain(note.title, 0, note.title.length, titlePaint, contentWidth)
                        .build()
                    canvas.save()
                    canvas.translate(margin.toFloat(), yPos)
                    titleLayout.draw(canvas)
                    canvas.restore()
                    yPos += titleLayout.height + 8f

                    val metaLine = "फ़ोल्डर: ${note.folder}  |  विषय: ${note.topic.ifBlank { "सामान्य" }}  |  दिनांक: ${note.dateKey}"
                    canvas.drawText(metaLine, margin.toFloat(), yPos + 12f, metaPaint)
                    yPos += 30f
                }

                val maxBottom = (pageHeight - margin - 24).toFloat()
                while (currentLine < totalLines) {
                    val lineStart = bodyLayout.getLineStart(currentLine)
                    val lineEnd = bodyLayout.getLineEnd(currentLine)
                    val lineHeight = (bodyLayout.getLineBottom(currentLine) - bodyLayout.getLineTop(currentLine)).toFloat()
                    if (yPos + lineHeight > maxBottom) break
                    val lineText = fullText.substring(lineStart, lineEnd).trimEnd('\n')
                    canvas.drawText(lineText, margin.toFloat(), yPos + lineHeight - 3f, bodyPaint)
                    yPos += lineHeight
                    currentLine++
                }

                canvas.drawText(
                    "पृष्ठ $pageNumber • Study Mission 16+",
                    margin.toFloat(),
                    (pageHeight - 20).toFloat(),
                    metaPaint
                )
                document.finishPage(page)
                pageNumber++
            } while (currentLine < totalLines)

            FileOutputStream(outFile).use { fos ->
                document.writeTo(fos)
            }
            document.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Study Mission 16+ नोट्स: ${note.title}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "PDF नोट्स साझा या सेव करें").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)

            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportTestResultPdf(
        context: Context,
        test: MockTest,
        attempt: TestAttempt
    ): Result<File> {
        val body = buildString {
            append("परीक्षा श्रेणी: ${attempt.category} | विषय: ${attempt.subject}\n")
            append("स्कोर: ${attempt.score} / ${attempt.totalQuestions}\n")
            append("सटीकता: ${attempt.accuracyPercent}% | सही: ${attempt.correctCount} | गलत: ${attempt.incorrectCount} | अनुत्तरित: ${attempt.unansweredCount}\n")
            append("ऋणात्मक अंकन: -${attempt.negativeMarking}\n")
            if (attempt.weakTopics.isNotEmpty()) {
                append("कमज़ोर विषय: ${attempt.weakTopics.joinToString(", ")}\n")
            }
            append("\n──────── प्रश्न एवं व्याख्या ────────\n\n")
            test.questions.forEachIndexed { idx, q ->
                append("प्रश्न ${idx + 1} (${q.sourceLabel}): ${q.question}\n")
                append("सही उत्तर: ${q.options.getOrElse(q.correctIndex) { "" }}\n")
                append("व्याख्या: ${q.explanation}\n\n")
            }
        }
        return exportAndShareNotePdf(
            context = context,
            note = StudyNote(
                title = "टेस्ट रिपोर्ट: ${test.title}",
                content = body,
                folder = "टेस्ट परिणाम रिपोर्ट",
                topic = attempt.subject,
                dateKey = attempt.dateKey
            )
        )
    }

    fun exportTextBackupFile(
        context: Context,
        fileName: String,
        content: String
    ): Result<File> {
        return try {
            val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val outFile = File(dir, fileName)
            outFile.writeText(content)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Study Mission 16+ डेटा बैकअप")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "अपना Study Mission 16+ बैकअप सेव/साझा करें").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

