package com.example.nativecore

import android.content.Context
import android.graphics.Bitmap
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
import java.io.File
import java.io.FileOutputStream

object PdfMergeEngine {

    suspend fun mergePdfs(
        context: Context,
        pdfUris: List<Uri>,
        onProgress: (current: Int, total: Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val tempFiles = pdfUris.map { uri ->
            PdfEngineUtils.createTempFileFromUri(context, uri, prefix = "merge_in_")
        }

        val pdfDocument = PdfDocument()
        var totalPages = 0

        // Calculate total pages for progress
        for (file in tempFiles) {
            totalPages += PdfEngineUtils.getPdfPageCount(file)
        }
        if (totalPages == 0) totalPages = 1

        var processedPages = 0

        for (file in tempFiles) {
            try {
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        for (i in 0 until renderer.pageCount) {
                            renderer.openPage(i).use { page ->
                                val pageInfo = PdfDocument.PageInfo.Builder(page.width, page.height, processedPages + 1).create()
                                val docPage = pdfDocument.startPage(pageInfo)

                                val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                                val bmpCanvas = Canvas(bitmap)
                                bmpCanvas.drawColor(Color.WHITE)
                                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                                docPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                                pdfDocument.finishPage(docPage)
                                bitmap.recycle()

                                processedPages++
                                onProgress(processedPages, totalPages)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val outputFile = PdfEngineUtils.getOutputFile(context, "DudiMerge", "pdf")
        FileOutputStream(outputFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        // Clean temp files
        tempFiles.forEach { it.delete() }

        outputFile
    }
}
