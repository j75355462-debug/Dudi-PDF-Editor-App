package com.example.nativecore

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object PdfSplitEngine {

    // Parses string like "1, 3-5, 8" into 0-indexed page indices
    fun parsePageRanges(rangeStr: String, maxPages: Int): List<Int> {
        val result = mutableSetOf<Int>()
        val parts = rangeStr.split(",")
        for (part in parts) {
            val trimmed = part.trim()
            if (trimmed.isEmpty()) continue
            if (trimmed.contains("-")) {
                val bounds = trimmed.split("-")
                val start = (bounds.getOrNull(0)?.trim()?.toIntOrNull() ?: 1) - 1
                val end = (bounds.getOrNull(1)?.trim()?.toIntOrNull() ?: maxPages) - 1
                val boundedStart = start.coerceIn(0, maxPages - 1)
                val boundedEnd = end.coerceIn(0, maxPages - 1)
                for (p in minOf(boundedStart, boundedEnd)..maxOf(boundedStart, boundedEnd)) {
                    result.add(p)
                }
            } else {
                val single = trimmed.toIntOrNull()
                if (single != null) {
                    val index = single - 1
                    if (index in 0 until maxPages) {
                        result.add(index)
                    }
                }
            }
        }
        return result.sorted()
    }

    suspend fun extractPages(
        context: Context,
        pdfUri: Uri,
        pageIndices: List<Int>,
        onProgress: (current: Int, total: Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val tempFile = PdfEngineUtils.createTempFileFromUri(context, pdfUri, prefix = "split_in_")
        val pdfDocument = PdfDocument()

        val total = pageIndices.size.coerceAtLeast(1)
        var current = 0

        ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                for ((outPageNumber, pageIndex) in pageIndices.withIndex()) {
                    if (pageIndex in 0 until renderer.pageCount) {
                        renderer.openPage(pageIndex).use { page ->
                            val pageInfo = PdfDocument.PageInfo.Builder(page.width, page.height, outPageNumber + 1).create()
                            val docPage = pdfDocument.startPage(pageInfo)

                            val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                            val canvas = Canvas(bitmap)
                            canvas.drawColor(Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                            docPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                            pdfDocument.finishPage(docPage)
                            bitmap.recycle()

                            current++
                            onProgress(current, total)
                        }
                    }
                }
            }
        }

        val outputFile = PdfEngineUtils.getOutputFile(context, "DudiSplit", "pdf")
        FileOutputStream(outputFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        tempFile.delete()

        outputFile
    }
}
