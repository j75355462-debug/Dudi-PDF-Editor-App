package com.example.nativecore

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class PhotoFilter(val title: String) {
    ORIGINAL("Original"),
    DOCUMENT_SCAN("Doc Scanner B&W"),
    GRAYSCALE("Grayscale"),
    SEPIA("Warm Sepia"),
    INVERT("Invert Colors"),
    BRIGHT_BOOST("Vivid Bright")
}

data class DrawnStroke(
    val path: Path,
    val color: Int,
    val strokeWidth: Float
)

data class TextAnnotation(
    val text: String,
    val xPercent: Float = 0.5f,
    val yPercent: Float = 0.85f,
    val color: Int = Color.RED,
    val textSize: Float = 36f
)

object PhotoEditorEngine {

    suspend fun applyEditsAndExport(
        context: Context,
        sourceBitmap: Bitmap,
        filter: PhotoFilter,
        strokes: List<DrawnStroke>,
        annotation: TextAnnotation?,
        rotationDegrees: Float = 0f,
        exportAsPdf: Boolean = true
    ): File = withContext(Dispatchers.IO) {
        // Base mutable bitmap
        var processed = sourceBitmap.copy(Bitmap.Config.ARGB_8888, true)

        // 1. Rotation if any
        if (rotationDegrees % 360f != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            val rotated = Bitmap.createBitmap(processed, 0, 0, processed.width, processed.height, matrix, true)
            processed.recycle()
            processed = rotated
        }

        // 2. Filter application
        if (filter != PhotoFilter.ORIGINAL) {
            val filtered = Bitmap.createBitmap(processed.width, processed.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(filtered)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            val colorMatrix = ColorMatrix()
            when (filter) {
                PhotoFilter.GRAYSCALE -> {
                    colorMatrix.setSaturation(0f)
                }
                PhotoFilter.DOCUMENT_SCAN -> {
                    // High-contrast document binarization filter
                    colorMatrix.set(floatArrayOf(
                        2.2f, 0f, 0f, 0f, -120f,
                        0f, 2.2f, 0f, 0f, -120f,
                        0f, 0f, 2.2f, 0f, -120f,
                        0f, 0f, 0f, 1f, 0f
                    ))
                }
                PhotoFilter.SEPIA -> {
                    val sepiaMatrix = ColorMatrix().apply {
                        setScale(1f, 0.95f, 0.82f, 1f)
                    }
                    val satMatrix = ColorMatrix().apply { setSaturation(0.6f) }
                    satMatrix.postConcat(sepiaMatrix)
                    colorMatrix.set(satMatrix)
                }
                PhotoFilter.INVERT -> {
                    colorMatrix.set(floatArrayOf(
                        -1f, 0f, 0f, 0f, 255f,
                        0f, -1f, 0f, 0f, 255f,
                        0f, 0f, -1f, 0f, 255f,
                        0f, 0f, 0f, 1f, 0f
                    ))
                }
                PhotoFilter.BRIGHT_BOOST -> {
                    colorMatrix.set(floatArrayOf(
                        1.25f, 0f, 0f, 0f, 25f,
                        0f, 1.25f, 0f, 0f, 25f,
                        0f, 0f, 1.25f, 0f, 25f,
                        0f, 0f, 0f, 1f, 0f
                    ))
                }
                else -> {}
            }

            paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
            canvas.drawBitmap(processed, 0f, 0f, paint)
            processed.recycle()
            processed = filtered
        }

        // 3. Draw strokes & annotations
        val canvas = Canvas(processed)
        for (stroke in strokes) {
            val strokePaint = Paint().apply {
                color = stroke.color
                strokeWidth = stroke.strokeWidth
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                isAntiAlias = true
            }
            canvas.drawPath(stroke.path, strokePaint)
        }

        // Text Annotation / Signature
        if (annotation != null && annotation.text.isNotBlank()) {
            val textPaint = Paint().apply {
                color = annotation.color
                textSize = annotation.textSize
                isAntiAlias = true
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }
            val posX = processed.width * annotation.xPercent
            val posY = processed.height * annotation.yPercent
            canvas.drawText(annotation.text, posX, posY, textPaint)
        }

        if (exportAsPdf) {
            val isLandscape = processed.width > processed.height
            val pageWidth = if (isLandscape) 842 else 595
            val pageHeight = if (isLandscape) 595 else 842

            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val docPage = pdfDocument.startPage(pageInfo)
            docPage.canvas.drawColor(Color.WHITE)

            val destRect = RectF(24f, 24f, pageWidth - 24f, pageHeight - 24f)
            val imgRatio = processed.width.toFloat() / processed.height.toFloat()
            val pageRatio = destRect.width() / destRect.height()

            val fitRect = if (imgRatio > pageRatio) {
                val h = destRect.width() / imgRatio
                val top = destRect.top + (destRect.height() - h) / 2
                RectF(destRect.left, top, destRect.right, top + h)
            } else {
                val w = destRect.height() * imgRatio
                val left = destRect.left + (destRect.width() - w) / 2
                RectF(left, destRect.top, left + w, destRect.bottom)
            }

            docPage.canvas.drawBitmap(processed, null, fitRect, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
            pdfDocument.finishPage(docPage)

            val outputFile = PdfEngineUtils.getOutputFile(context, "DudiEditedPhoto", "pdf")
            FileOutputStream(outputFile).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()
            processed.recycle()
            outputFile
        } else {
            val outputFile = PdfEngineUtils.getOutputFile(context, "DudiEditedPhoto", "jpg")
            FileOutputStream(outputFile).use { out ->
                processed.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            processed.recycle()
            outputFile
        }
    }
}
