package com.example.nativecore

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class PageMargin(val title: String, val padding: Int) {
    NONE("No Margin", 0),
    SMALL("Compact (16pt)", 16),
    NORMAL("Standard (32pt)", 32)
}

enum class ImageFitMode(val title: String) {
    FIT_PAGE("Fit to Page"),
    STRETCH("Stretch"),
    CENTER("Original Size")
}

object ImageToPdfEngine {

    // Standard A4 dimensions in PostScript points (72 points per inch)
    const val A4_WIDTH = 595
    const val A4_HEIGHT = 842

    suspend fun convertImagesToPdf(
        context: Context,
        imageUris: List<Uri>,
        margin: PageMargin = PageMargin.SMALL,
        fitMode: ImageFitMode = ImageFitMode.FIT_PAGE,
        onProgress: (current: Int, total: Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val pdfDocument = PdfDocument()
        val total = imageUris.size.coerceAtLeast(1)
        var addedPages = 0

        try {
            for ((index, uri) in imageUris.withIndex()) {
                var bitmap: Bitmap? = null
                try {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        bitmap = BitmapFactory.decodeStream(stream)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                val bmp = bitmap
                if (bmp != null && bmp.width > 0 && bmp.height > 0) {
                    addedPages++
                    val isLandscape = bmp.width > bmp.height
                    val pageWidth = if (isLandscape) A4_HEIGHT else A4_WIDTH
                    val pageHeight = if (isLandscape) A4_WIDTH else A4_HEIGHT

                    val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, addedPages).create()
                    val docPage = pdfDocument.startPage(pageInfo)
                    val canvas = docPage.canvas

                    // Fill clean white background
                    canvas.drawColor(Color.WHITE)

                    val pad = margin.padding.toFloat()
                    val targetArea = RectF(pad, pad, pageWidth - pad, pageHeight - pad)

                    val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)

                    when (fitMode) {
                        ImageFitMode.FIT_PAGE -> {
                            val imgRatio = bmp.width.toFloat() / bmp.height.toFloat()
                            val areaRatio = targetArea.width() / targetArea.height()

                            val dstRect = if (imgRatio > areaRatio) {
                                val h = targetArea.width() / imgRatio
                                val top = targetArea.top + (targetArea.height() - h) / 2
                                RectF(targetArea.left, top, targetArea.right, top + h)
                            } else {
                                val w = targetArea.height() * imgRatio
                                val left = targetArea.left + (targetArea.width() - w) / 2
                                RectF(left, targetArea.top, left + w, targetArea.bottom)
                            }
                            canvas.drawBitmap(bmp, null, dstRect, paint)
                        }
                        ImageFitMode.STRETCH -> {
                            canvas.drawBitmap(bmp, null, targetArea, paint)
                        }
                        ImageFitMode.CENTER -> {
                            val left = (pageWidth - bmp.width) / 2f
                            val top = (pageHeight - bmp.height) / 2f
                            canvas.drawBitmap(bmp, left, top, paint)
                        }
                    }

                    pdfDocument.finishPage(docPage)
                    bmp.recycle()
                }

                onProgress(index + 1, total)
            }

            if (addedPages == 0) {
                throw IllegalStateException("Unable to decode selected images into PDF pages.")
            }

            val outputFile = PdfEngineUtils.getOutputFile(context, "DudiImageDoc", "pdf")
            FileOutputStream(outputFile).use { out ->
                pdfDocument.writeTo(out)
            }
            outputFile
        } finally {
            pdfDocument.close()
        }
    }
}
