package com.example.nativecore

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class PptToPdfConfig(
    val mainTopic: String = "Project Presentation",
    val slidesInput: String, // Split slides by "---" delimiter
    val accentColorHex: String = "#B91C1C" // Default Dudi Red
)

object PptToPdfEngine {

    suspend fun convertPptToPdf(
        context: Context,
        config: PptToPdfConfig
    ): File = withContext(Dispatchers.IO) {
        val pdfDocument = PdfDocument()

        val pageWidth = 842 // Standard landscape page width (A4)
        val pageHeight = 595 // Standard landscape page height (A4)
        val margin = 50

        // Parse slide blocks
        val rawSlides = config.slidesInput.split("---")
        val slides = rawSlides.map { it.trim() }.filter { it.isNotEmpty() }

        val activeSlides = if (slides.isEmpty()) {
            listOf("Slide 1\n• Welcome to Dudi Slides Compiler\n• Add topics separated by '---'\n• Local 4GB optimization active")
        } else {
            slides
        }

        for ((index, slideText) in activeSlides.withIndex()) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            // Fill slide background
            canvas.drawColor(Color.parseColor("#0F172A")) // Modern Slate 900 background

            // Slide decorative gradient accent banner at top
            val accentPaint = Paint().apply {
                color = Color.parseColor(config.accentColorHex)
            }
            canvas.drawRect(
                0f,
                0f,
                pageWidth.toFloat(),
                12f,
                accentPaint
            )

            // Header line
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#94A3B8")
                textSize = 12f
            }
            canvas.drawText(config.mainTopic.uppercase(), margin.toFloat(), margin.toFloat(), headerPaint)

            // Parse lines of the slide
            val lines = slideText.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
            val slideTitle = lines.getOrNull(0) ?: "Slide Title"
            val bulletPoints = lines.drop(1)

            // Draw slide title
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 32f
                isFakeBoldText = true
            }
            canvas.drawText(slideTitle, margin.toFloat(), (margin + 60).toFloat(), titlePaint)

            // Draw neat line under title
            val linePaint = Paint().apply {
                color = Color.parseColor("#334155")
                strokeWidth = 2f
            }
            canvas.drawLine(
                margin.toFloat(),
                (margin + 80).toFloat(),
                (pageWidth - margin).toFloat(),
                (margin + 80).toFloat(),
                linePaint
            )

            // Draw bullet points
            var bulletY = margin + 130f
            val bulletPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E2E8F0") // Light text slate-200
                textSize = 18f
            }
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor(config.accentColorHex)
                textSize = 20f
                isFakeBoldText = true
            }

            for (bullet in bulletPoints) {
                val cleanBullet = if (bullet.startsWith("•") || bullet.startsWith("-")) {
                    bullet.substring(1).trim()
                } else {
                    bullet
                }

                // Draw bullet dot
                canvas.drawText("•", margin.toFloat(), bulletY, dotPaint)
                // Draw text
                canvas.drawText(cleanBullet, (margin + 25).toFloat(), bulletY, bulletPaint)

                bulletY += 40f
                if (bulletY > pageHeight - margin - 30) {
                    break
                }
            }

            // Draw slide number at footer
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#64748B")
                textSize = 11f
            }
            val slideNumberText = "Slide ${index + 1} of ${activeSlides.size}"
            canvas.drawText(
                slideNumberText,
                (pageWidth - margin - 80).toFloat(),
                (pageHeight - margin + 10).toFloat(),
                footerPaint
            )
            canvas.drawText(
                "Dudi Presentations Compiler (Offline 4GB RAM Optimized)",
                margin.toFloat(),
                (pageHeight - margin + 10).toFloat(),
                footerPaint
            )

            pdfDocument.finishPage(page)
        }

        val outputFile = PdfEngineUtils.getOutputFile(context, "PresentationDoc", "pdf")
        FileOutputStream(outputFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        outputFile
    }
}
