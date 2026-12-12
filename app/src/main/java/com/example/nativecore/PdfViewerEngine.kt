package com.example.nativecore

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.OpenableColumns
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.Closeable
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

data class PdfPageMetadata(
    val index: Int,
    val widthPts: Int,
    val heightPts: Int
) {
    val aspectRatio: Float
        get() = if (heightPts > 0) widthPts.toFloat() / heightPts.toFloat() else (595f / 842f)
}

/**
 * Thread-safe local PDF rendering session backed by Android PdfRenderer + bounded LRU Bitmap cache.
 */
class PdfDocumentSession private constructor(
    private val pfd: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
    val pageCount: Int,
    val firstPageMeta: PdfPageMetadata?
) : Closeable {

    private val renderMutex = Mutex()
    private var isClosed = false

    // Bounded 24 MB memory cache so budget devices stay smooth and lag-free
    private val bitmapCache = object : LruCache<String, Bitmap>(24 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    suspend fun getPageAspectRatio(pageIndex: Int): Float = withContext(Dispatchers.IO) {
        renderMutex.withLock {
            if (isClosed || pageIndex < 0 || pageIndex >= pageCount) return@withLock (595f / 842f)
            try {
                renderer.openPage(pageIndex).use { page ->
                    if (page.height > 0) page.width.toFloat() / page.height.toFloat() else (595f / 842f)
                }
            } catch (e: Exception) {
                595f / 842f
            }
        }
    }

    suspend fun renderPage(pageIndex: Int, targetWidth: Int): Bitmap? = withContext(Dispatchers.IO) {
        if (pageIndex < 0 || pageIndex >= pageCount) return@withContext null
        val safeWidth = targetWidth.coerceIn(140, 2200)
        val cacheKey = "${pageIndex}_$safeWidth"
        bitmapCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { return@withContext it }

        renderMutex.withLock {
            if (isClosed) return@withLock null
            bitmapCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { return@withLock it }
            try {
                renderer.openPage(pageIndex).use { page ->
                    val ratio = safeWidth.toFloat() / page.width.coerceAtLeast(1).toFloat()
                    val targetHeight = (page.height * ratio).toInt().coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(safeWidth, targetHeight, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    canvas.drawColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmapCache.put(cacheKey, bitmap)
                    bitmap
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    override fun close() {
        if (isClosed) return
        isClosed = true
        try {
            bitmapCache.evictAll()
        } catch (_: Exception) {
        }
        try {
            renderer.close()
        } catch (_: Exception) {
        }
        try {
            pfd.close()
        } catch (_: Exception) {
        }
    }

    companion object {
        suspend fun open(file: File): Result<PdfDocumentSession> = withContext(Dispatchers.IO) {
            try {
                if (!file.exists() || file.length() == 0L) {
                    return@withContext Result.failure(IllegalArgumentException("PDF file is missing or empty."))
                }
                val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = try {
                    PdfRenderer(pfd)
                } catch (e: SecurityException) {
                    pfd.close()
                    return@withContext Result.failure(
                        IllegalStateException("This PDF is password-protected. Use 'Unlock PDF' first to read it.")
                    )
                } catch (e: Exception) {
                    pfd.close()
                    return@withContext Result.failure(e)
                }
                val count = renderer.pageCount
                val firstMeta = if (count > 0) {
                    renderer.openPage(0).use { p ->
                        PdfPageMetadata(0, p.width, p.height)
                    }
                } else null
                Result.success(PdfDocumentSession(pfd, renderer, count, firstMeta))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}

object PdfViewerEngine {

    fun resolveDisplayName(context: Context, uri: Uri): String {
        var name: String? = null
        if (uri.scheme == "content") {
            try {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) name = cursor.getString(idx)
                    }
                }
            } catch (_: Exception) {
            }
        }
        if (name.isNullOrBlank()) {
            name = uri.lastPathSegment?.substringAfterLast('/')
        }
        val clean = (name ?: "Document_${System.currentTimeMillis()}.pdf")
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
        return if (clean.endsWith(".pdf", ignoreCase = true)) clean else "$clean.pdf"
    }

    suspend fun copyUriToViewerCache(context: Context, uri: Uri): Pair<File, String> = withContext(Dispatchers.IO) {
        val displayName = resolveDisplayName(context, uri)
        val viewerDir = File(context.cacheDir, "viewer_docs").apply {
            if (!exists()) mkdirs()
        }
        val targetFile = File(viewerDir, "${System.currentTimeMillis()}_$displayName")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                input.copyTo(output)
            }
        } ?: throw IllegalStateException("Unable to read selected PDF from storage.")

        val sizeLimit = 150 * 1024 * 1024L
        if (targetFile.length() > sizeLimit) {
            val mb = targetFile.length() / (1024 * 1024)
            targetFile.delete()
            throw IllegalArgumentException("File size (${mb}MB) exceeds the 150MB safety limit.")
        }
        targetFile to displayName
    }

    fun sharePdfFile(context: Context, file: File): Boolean {
        return try {
            val uri = PdfEngineUtils.getShareableUri(context, file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, file.name)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share PDF Document"))
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun printPdfFile(context: Context, file: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(jobName)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, newAttributes != oldAttributes)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            val buffer = ByteArray(8192)
                            var bytesRead: Int
                            while (input.read(buffer).also { bytesRead = it } >= 0) {
                                if (cancellationSignal?.isCanceled == true) {
                                    callback.onWriteCancelled()
                                    return
                                }
                                output.write(buffer, 0, bytesRead)
                            }
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage)
                }
            }
        }
        try {
            printManager.print(jobName, adapter, PrintAttributes.Builder().build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Stamps ONLY a crisp green checkmark (tick) watermark at the specified relative position on a PDF page.
     * Ideal for placing directly beneath a signature or seal (mohr).
     */
    suspend fun stampGreenTickWatermark(
        context: Context,
        inputFile: File,
        targetPageIndex: Int,
        xPercent: Float,
        yPercent: Float,
        sizePercent: Float = 0.14f,
        opacity: Float = 0.85f
    ): File = withContext(Dispatchers.Default) {
        val outputFile = PdfEngineUtils.getOutputFile(context, "signed_green_tick", "pdf")
        val document = PdfDocument()

        ParcelFileDescriptor.open(inputFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                val totalPages = renderer.pageCount
                for (i in 0 until totalPages) {
                    val bitmap = PdfEngineUtils.renderPage(renderer, i, 1500) ?: continue
                    val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, i + 1).create()
                    val page = document.startPage(pageInfo)
                    val canvas = page.canvas
                    canvas.drawBitmap(bitmap, 0f, 0f, null)

                    if (i == targetPageIndex) {
                        val cx = (xPercent.coerceIn(0.03f, 0.97f)) * bitmap.width
                        val cy = (yPercent.coerceIn(0.03f, 0.97f)) * bitmap.height
                        val tickWidth = (bitmap.width * sizePercent.coerceIn(0.05f, 0.45f))

                        val tickPath = Path().apply {
                            moveTo(cx - 0.42f * tickWidth, cy + 0.04f * tickWidth)
                            lineTo(cx - 0.10f * tickWidth, cy + 0.34f * tickWidth)
                            lineTo(cx + 0.44f * tickWidth, cy - 0.34f * tickWidth)
                        }

                        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.STROKE
                            strokeCap = Paint.Cap.ROUND
                            strokeJoin = Paint.Join.ROUND
                            strokeWidth = (tickWidth * 0.18f).coerceAtLeast(6f)
                            color = Color.rgb(22, 163, 74) // Crisp emerald green tick (#16A34A)
                            alpha = (opacity.coerceIn(0.2f, 1f) * 255).toInt()
                        }

                        canvas.drawPath(tickPath, tickPaint)
                    }

                    document.finishPage(page)
                    bitmap.recycle()
                }
            }
        }

        FileOutputStream(outputFile).use { out ->
            document.writeTo(out)
        }
        document.close()
        DeviceMemoryGuard.optimizeMemory()
        outputFile
    }
}
