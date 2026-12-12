package com.example.nativecore

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object PdfRotateEngine {

    suspend fun rotatePdf(
        context: Context,
        pdfUri: Uri,
        degrees: Float, // 90, 180, 270
        targetPages: List<Int>? = null, // null means all pages
        onProgress: (current: Int, total: Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val tempFile = PdfEngineUtils.createTempFileFromUri(context, pdfUri, prefix = "rotate_in_")
        val pdfDocument = PdfDocument()

        var total = 1
        ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { r -> total = r.pageCount }
        }

        ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                for (pageIndex in 0 until renderer.pageCount) {
                    renderer.openPage(pageIndex).use { page ->
                        val shouldRotate = targetPages == null || targetPages.contains(pageIndex)
                        val angle = if (shouldRotate) degrees % 360f else 0f

                        val isQuarterTurn = angle == 90f || angle == 270f
                        val newWidth = if (isQuarterTurn) page.height else page.width
                        val newHeight = if (isQuarterTurn) page.width else page.height

                        val pageInfo = PdfDocument.PageInfo.Builder(newWidth, newHeight, pageIndex + 1).create()
                        val docPage = pdfDocument.startPage(pageInfo)

                        val rawBitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                        val rawCanvas = Canvas(rawBitmap)
                        rawCanvas.drawColor(Color.WHITE)
                        page.render(rawBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                        if (angle != 0f) {
                            val matrix = Matrix()
                            matrix.postRotate(angle)
                            val rotatedBmp = Bitmap.createBitmap(
                                rawBitmap,
                                0,
                                0,
                                rawBitmap.width,
                                rawBitmap.height,
                                matrix,
                                true
                            )
                            docPage.canvas.drawBitmap(rotatedBmp, 0f, 0f, null)
                            rotatedBmp.recycle()
                        } else {
                            docPage.canvas.drawBitmap(rawBitmap, 0f, 0f, null)
                        }

                        rawBitmap.recycle()
                        pdfDocument.finishPage(docPage)

                        onProgress(pageIndex + 1, total)
                    }
                }
            }
        }

        val outputFile = PdfEngineUtils.getOutputFile(context, "DudiRotated", "pdf")
        FileOutputStream(outputFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        tempFile.delete()

        outputFile
    }
}
