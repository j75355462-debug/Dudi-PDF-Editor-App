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

object PdfDeletePagesEngine {

    suspend fun removePages(
        context: Context,
        pdfUri: Uri,
        pagesToDelete: Set<Int>, // 0-indexed pages to delete
        onProgress: (current: Int, total: Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val tempFile = PdfEngineUtils.createTempFileFromUri(context, pdfUri, prefix = "delete_in_")
        val pdfDocument = PdfDocument()

        var totalPages = 1
        ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { r -> totalPages = r.pageCount }
        }

        var newPageNum = 1
        ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                for (pageIndex in 0 until renderer.pageCount) {
                    if (!pagesToDelete.contains(pageIndex)) {
                        renderer.openPage(pageIndex).use { page ->
                            val pageInfo = PdfDocument.PageInfo.Builder(page.width, page.height, newPageNum).create()
                            val docPage = pdfDocument.startPage(pageInfo)

                            val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                            val canvas = Canvas(bitmap)
                            canvas.drawColor(Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                            docPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                            pdfDocument.finishPage(docPage)
                            bitmap.recycle()
                            newPageNum++
                        }
                    }
                    onProgress(pageIndex + 1, totalPages)
                }
            }
        }

        val outputFile = PdfEngineUtils.getOutputFile(context, "DudiTrimmed", "pdf")
        FileOutputStream(outputFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        tempFile.delete()

        outputFile
    }
}
