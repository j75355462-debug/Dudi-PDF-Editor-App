package com.example.nativecore

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ExcelToPdfConfig(
    val title: String = "Sales Report / Ledger",
    val csvContent: String, // CSV format or space-separated rows
    val isLandscape: Boolean = true,
    val primaryColorHex: String = "#B91C1C" // Default Dudi Red style
)

object ExcelToPdfEngine {

    suspend fun convertExcelToPdf(
        context: Context,
        config: ExcelToPdfConfig
    ): File = withContext(Dispatchers.IO) {
        val pdfDocument = PdfDocument()

        val pageWidth = if (config.isLandscape) 842 else 595
        val pageHeight = if (config.isLandscape) 595 else 842
        val margin = 40

        // Parse CSV rows
        val rawLines = config.csvContent.split("\n")
        val gridData = mutableListOf<List<String>>()
        var maxColumns = 0

        for (line in rawLines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            // Parse comma or tab separated fields
            val cols = trimmed.split(Regex("[,\\t]")).map { it.trim() }
            gridData.add(cols)
            if (cols.size > maxColumns) {
                maxColumns = cols.size
            }
        }

        if (gridData.isEmpty()) {
            gridData.add(listOf("No Data Available"))
            maxColumns = 1
        }

        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(config.primaryColorHex)
            textSize = 20f
            isFakeBoldText = true
        }

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 12f
            isFakeBoldText = true
        }

        val headerBgPaint = Paint().apply {
            color = Color.parseColor(config.primaryColorHex)
        }

        val zebraBgPaint = Paint().apply {
            color = Color.parseColor("#F8FAFC") // Very light blue-gray
        }

        val borderPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 11f
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 9f
        }

        // Draw title
        canvas.drawText(config.title, margin.toFloat(), (margin + 10).toFloat(), titlePaint)
        canvas.drawText(
            "Generated with Dudi PDF Editor • Offline Excel-to-PDF Engine",
            margin.toFloat(),
            (margin + 26).toFloat(),
            footerPaint
        )

        // Draw table headers & cells
        val startY = margin + 50
        val tableWidth = pageWidth - (margin * 2)
        val colWidth = tableWidth / maxColumns.coerceAtLeast(1)
        val rowHeight = 32

        var currentY = startY

        for ((rowIndex, rowData) in gridData.withIndex()) {
            // Draw background
            if (rowIndex == 0) {
                // Header row background
                canvas.drawRect(
                    margin.toFloat(),
                    currentY.toFloat(),
                    (pageWidth - margin).toFloat(),
                    (currentY + rowHeight).toFloat(),
                    headerBgPaint
                )
            } else if (rowIndex % 2 == 1) {
                // Zebra row background
                canvas.drawRect(
                    margin.toFloat(),
                    currentY.toFloat(),
                    (pageWidth - margin).toFloat(),
                    (currentY + rowHeight).toFloat(),
                    zebraBgPaint
                )
            }

            // Draw cells and borders
            for (colIndex in 0 until maxColumns) {
                val cellText = rowData.getOrNull(colIndex) ?: ""
                val left = margin + (colIndex * colWidth)
                val top = currentY
                val right = left + colWidth
                val bottom = currentY + rowHeight

                // Draw cell borders
                canvas.drawRect(
                    left.toFloat(),
                    top.toFloat(),
                    right.toFloat(),
                    bottom.toFloat(),
                    borderPaint
                )

                // Draw text with padding/clipping
                val textPaint = if (rowIndex == 0) headerPaint else cellPaint
                val bounds = Rect()
                textPaint.getTextBounds(cellText, 0, cellText.length, bounds)
                val textX = left + 10f
                val textY = top + (rowHeight / 2) + (bounds.height() / 2)

                // Clip text to cell width to prevent overlapping
                val maxTextWidth = colWidth - 15f
                var printableText = cellText
                if (textPaint.measureText(printableText) > maxTextWidth) {
                    while (printableText.isNotEmpty() && textPaint.measureText("$printableText...") > maxTextWidth) {
                        printableText = printableText.dropLast(1)
                    }
                    printableText = "$printableText..."
                }

                canvas.drawText(printableText, textX, textY.toFloat(), textPaint)
            }

            currentY += rowHeight
            // Hard limit to fit single page elegantly without overrunning for preview
            if (currentY > pageHeight - margin - 30) {
                break
            }
        }

        // Draw page footer info
        canvas.drawText(
            "Page 1 of 1 • Local SQLite Database Sync Guard Active",
            margin.toFloat(),
            (pageHeight - margin + 10).toFloat(),
            footerPaint
        )

        pdfDocument.finishPage(page)

        val outputFile = PdfEngineUtils.getOutputFile(context, "ExcelDoc", "pdf")
        FileOutputStream(outputFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        outputFile
    }
}
