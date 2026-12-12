package com.example.nativecore

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

enum class CompressionLevel(
    val title: String,
    val scale: Float,
    val jpegQuality: Int,
    val desc: String,
    val estimatedReductionPct: Int
) {
    LOW("Low (Best Quality)", 0.95f, 90, "Minimal compression, highest clarity", 10),
    MEDIUM("Medium (Recommended)", 0.85f, 80, "Balanced clarity with optimal file reduction", 30),
    HIGH("High (Strong)", 0.70f, 65, "Small file size, ideal for WhatsApp/Email", 50),
    EXTREME("Extreme (Maximum)", 0.50f, 40, "Maximum compression for strict upload limits", 70)
}

data class CompressionResult(
    val outputFile: File,
    val originalSizeBytes: Long,
    val compressedSizeBytes: Long,
    val savedPercentage: Int,
    val pageCount: Int
)

object PdfCompressEngine {

    suspend fun compressPdf(
        context: Context,
        pdfUri: Uri,
        level: CompressionLevel,
        onProgress: (current: Int, total: Int) -> Unit
    ): CompressionResult = withContext(Dispatchers.IO) {
        val tempFile = PdfEngineUtils.createTempFileFromUri(context, pdfUri, prefix = "compress_in_")
        val originalSize = tempFile.length()
        val pdfDocument = PdfDocument()

        var totalPages = 0
        ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                totalPages = renderer.pageCount
            }
        }
        if (totalPages == 0) totalPages = 1

        ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                for (pageIndex in 0 until renderer.pageCount) {
                    renderer.openPage(pageIndex).use { page ->
                        // Target dimensions based on scale
                        val targetW = (page.width * level.scale).toInt().coerceAtLeast(400)
                        val targetH = (page.height * level.scale).toInt().coerceAtLeast(400)

                        // Render original page to bitmap
                        val renderedBmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(renderedBmp)
                        canvas.drawColor(Color.WHITE)
                        page.render(renderedBmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)

                        // Compress via JPEG stream in RAM
                        val baos = ByteArrayOutputStream()
                        renderedBmp.compress(Bitmap.CompressFormat.JPEG, level.jpegQuality, baos)
                        renderedBmp.recycle()

                        val compressedBmp = BitmapFactory.decodeStream(ByteArrayInputStream(baos.toByteArray()))

                        // Add to new compressed PDF document
                        val pageInfo = PdfDocument.PageInfo.Builder(page.width, page.height, pageIndex + 1).create()
                        val docPage = pdfDocument.startPage(pageInfo)
                        docPage.canvas.drawBitmap(
                            compressedBmp,
                            null,
                            Rect(0, 0, page.width, page.height),
                            Paint(Paint.FILTER_BITMAP_FLAG)
                        )
                        pdfDocument.finishPage(docPage)
                        compressedBmp.recycle()

                        onProgress(pageIndex + 1, totalPages)
                    }
                }
            }
        }

        val outputFile = PdfEngineUtils.getOutputFile(context, "DudiCompressed", "pdf")
        FileOutputStream(outputFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        tempFile.delete()

        val compressedSize = outputFile.length()
        val savedBytes = (originalSize - compressedSize).coerceAtLeast(0)
        val percent = if (originalSize > 0) ((savedBytes.toDouble() / originalSize.toDouble()) * 100).toInt() else 0

        CompressionResult(
            outputFile = outputFile,
            originalSizeBytes = originalSize,
            compressedSizeBytes = compressedSize,
            savedPercentage = percent,
            pageCount = totalPages
        )
    }
}
