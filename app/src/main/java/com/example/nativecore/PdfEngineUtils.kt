package com.example.nativecore

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfEngineUtils {

    fun createTempFileFromUri(context: Context, uri: Uri, prefix: String = "doc_", suffix: String = ".pdf"): File {
        val tempFile = File(context.cacheDir, "${prefix}${System.currentTimeMillis()}$suffix")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        // Safety Limit Check: 150MB Max to prevent low memory crashes on budget phones!
        val sizeLimit = 150 * 1024 * 1024L
        if (tempFile.length() > sizeLimit) {
            val length = tempFile.length()
            tempFile.delete() // Clean up right away
            throw IllegalArgumentException("File size (${length / (1024 * 1024)}MB) exceeds the 150MB maximum safety limit to prevent mobile lag. 🛡️")
        }
        return tempFile
    }

    fun getOutputFile(context: Context, prefix: String, extension: String): File {
        val dir = File(context.filesDir, "dudi_documents")
        if (!dir.exists()) dir.mkdirs()
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        return File(dir, "${prefix}_$timestamp.$extension")
    }

    fun getShareableUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun getPdfPageCount(file: File): Int {
        return try {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount
                }
            }
        } catch (e: Exception) {
            0
        }
    }

    fun renderPage(renderer: PdfRenderer, pageIndex: Int, targetWidth: Int = 1080): Bitmap? {
        if (pageIndex < 0 || pageIndex >= renderer.pageCount) return null
        return try {
            renderer.openPage(pageIndex).use { page ->
                val ratio = targetWidth.toFloat() / page.width.toFloat()
                val targetHeight = (page.height * ratio).toInt().coerceAtLeast(1)
                val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bitmap)
                canvas.drawColor(android.graphics.Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmap
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun renderPdfPageToBitmap(file: File, pageIndex: Int, targetWidth: Int = 1080): Bitmap? {
        return try {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderPage(renderer, pageIndex, targetWidth)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val exp = (Math.log(bytes.toDouble()) / Math.log(1024.0)).toInt()
        val pre = "KMGTPE"[exp - 1]
        return String.format(Locale.getDefault(), "%.1f %sB", bytes / Math.pow(1024.0, exp.toDouble()), pre)
    }
}
