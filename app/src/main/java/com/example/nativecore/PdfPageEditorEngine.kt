package com.example.nativecore

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class EditableTextItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    var text: String,
    var xPercent: Float, // 0.0 .. 1.0 relative to page width
    var yPercent: Float, // 0.0 .. 1.0 relative to page height
    var fontSize: Float = 24f,
    var color: Int = Color.BLACK,
    var isBold: Boolean = false,
    var hasHighlightBg: Boolean = false,
    var highlightColor: Int = Color.YELLOW
)

data class WhiteoutBox(
    val id: String = java.util.UUID.randomUUID().toString(),
    var leftPercent: Float,
    var topPercent: Float,
    var rightPercent: Float,
    var bottomPercent: Float,
    var boxColor: Int = Color.WHITE
)

data class PageEditState(
    val pageIndex: Int,
    val textItems: MutableList<EditableTextItem> = mutableListOf(),
    val whiteouts: MutableList<WhiteoutBox> = mutableListOf(),
    val drawnStrokes: MutableList<DrawnStroke> = mutableListOf()
)

object PdfPageEditorEngine {

    /**
     * Renders a specific PDF page to high-res Bitmap for interactive canvas editing
     */
    fun loadPageForEditing(pdfFile: File, pageIndex: Int, targetWidth: Int = 1200): Bitmap? {
        return PdfEngineUtils.renderPdfPageToBitmap(pdfFile, pageIndex, targetWidth)
    }

    /**
     * Flattens the edited text items, whiteout boxes, and strokes onto the PDF
     * and produces a clean, high-resolution updated PDF document on-device.
     */
    suspend fun savePdfWithEdits(
        context: Context,
        originalPdfFile: File,
        pageEdits: Map<Int, PageEditState>,
        onProgress: (current: Int, total: Int) -> Unit = { _, _ -> }
    ): File = withContext(Dispatchers.Default) {
        val outputFile = PdfEngineUtils.getOutputFile(context, "Dudi_Edited", "pdf")
        val document = PdfDocument()

        ParcelFileDescriptor.open(originalPdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                val totalPages = renderer.pageCount

                for (i in 0 until totalPages) {
                    val edits = pageEdits[i]
                    val bitmap = PdfEngineUtils.renderPage(renderer, i, 1200) ?: continue
                    val w = bitmap.width
                    val h = bitmap.height

                    val pageInfo = PdfDocument.PageInfo.Builder(w, h, i + 1).create()
                    val page = document.startPage(pageInfo)
                    val canvas = page.canvas

                    // 1. Draw base page bitmap
                    canvas.drawBitmap(bitmap, 0f, 0f, null)

                    // 2. Apply Whiteout Redaction Boxes
                    if (edits != null) {
                        val whiteoutPaint = Paint().apply {
                            style = Paint.Style.FILL
                        }
                        for (box in edits.whiteouts) {
                            whiteoutPaint.color = box.boxColor
                            val rect = RectF(
                                box.leftPercent * w,
                                box.topPercent * h,
                                box.rightPercent * w,
                                box.bottomPercent * h
                            )
                            canvas.drawRect(rect, whiteoutPaint)
                        }

                        // 3. Apply Hand-drawn Strokes
                        for (stroke in edits.drawnStrokes) {
                            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = stroke.color
                                style = Paint.Style.STROKE
                                strokeWidth = stroke.strokeWidth
                                strokeCap = Paint.Cap.ROUND
                                strokeJoin = Paint.Join.ROUND
                            }
                            canvas.drawPath(stroke.path, strokePaint)
                        }

                        // 4. Apply Text Items
                        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
                        val bgPaint = Paint().apply { style = Paint.Style.FILL }

                        for (item in edits.textItems) {
                            textPaint.color = item.color
                            textPaint.textSize = item.fontSize
                            textPaint.isFakeBoldText = item.isBold

                            val px = item.xPercent * w
                            val py = item.yPercent * h

                            if (item.hasHighlightBg) {
                                val textWidth = textPaint.measureText(item.text)
                                bgPaint.color = item.highlightColor
                                canvas.drawRect(
                                    px - 4f,
                                    py - item.fontSize - 4f,
                                    px + textWidth + 4f,
                                    py + 6f,
                                    bgPaint
                                )
                            }

                            canvas.drawText(item.text, px, py, textPaint)
                        }
                    }

                    document.finishPage(page)
                    bitmap.recycle()
                    onProgress(i + 1, totalPages)
                }
            }
        }

        FileOutputStream(outputFile).use { out -> document.writeTo(out) }
        document.close()
        DeviceMemoryGuard.optimizeMemory()
        outputFile
    }
}
