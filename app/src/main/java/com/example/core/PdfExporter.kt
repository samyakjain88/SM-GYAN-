package com.example.core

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

object PdfExporter {
    fun exportAndShareNotePdf(
        context: Context,
        title: String,
        subtitle: String,
        bodyText: String,
        footerNote: String = "SM GYAN • Learn Smart. Achieve More."
    ): Result<File> = runCatching {
        val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val safeName = title.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(40)
            .ifBlank { "sm_gyan_note" }
        val pdfFile = File(pdfDir, "${safeName}_${System.currentTimeMillis()}.pdf")

        val pageWidth = 595 // A4 portrait points
        val pageHeight = 842
        val margin = 44f
        val contentWidth = (pageWidth - margin * 2).toInt()

        val document = PdfDocument()
        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D4ED8")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6D28D9")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F1E3A")
            textSize = 11.5f
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 9.5f
        }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#DCE4F4")
            strokeWidth = 1f
        }

        val fullLines = bodyText.replace("\r\n", "\n").split("\n")
        val maxBodyHeight = pageHeight - 135f
        var lineIndex = 0
        var pageNum = 1

        while (lineIndex < fullLines.size || pageNum == 1) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            var y = margin + 6f
            if (pageNum == 1) {
                canvas.drawText(title.take(64), margin, y + 12f, headerPaint)
                y += 26f
                canvas.drawText(subtitle.take(90), margin, y + 6f, subPaint)
                y += 18f
                canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
                y += 16f
            } else {
                canvas.drawText("SM GYAN — ${title.take(45)} (p.$pageNum)", margin, y, footerPaint)
                y += 18f
            }

            while (lineIndex < fullLines.size) {
                val lineText = fullLines[lineIndex].ifBlank { " " }
                val layout = StaticLayout.Builder.obtain(
                    lineText,
                    0,
                    lineText.length,
                    bodyPaint,
                    contentWidth
                )
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2f, 1.2f)
                    .build()

                if (y + layout.height > maxBodyHeight && y > margin + 80f) {
                    break
                }

                canvas.save()
                canvas.translate(margin, y)
                layout.draw(canvas)
                canvas.restore()
                y += layout.height + 5f
                lineIndex++
            }

            canvas.drawLine(margin, pageHeight - 44f, pageWidth - margin, pageHeight - 44f, dividerPaint)
            canvas.drawText(footerNote, margin, pageHeight - 28f, footerPaint)
            canvas.drawText("Page $pageNum", pageWidth - margin - 40f, pageHeight - 28f, footerPaint)

            document.finishPage(page)
            pageNum++
            if (lineIndex >= fullLines.size) break
        }

        FileOutputStream(pdfFile).use { out -> document.writeTo(out) }
        document.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Export SM GYAN Note PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        pdfFile
    }

    fun sharePlainText(context: Context, title: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
