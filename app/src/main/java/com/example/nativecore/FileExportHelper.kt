package com.example.nativecore

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object FileExportHelper {

    /**
     * Saves an image file directly to the device Gallery / Pictures folder.
     * Instantly scans it so it shows up in Gallery / Photos apps.
     */
    suspend fun saveImageToGallery(context: Context, imageFile: File): Uri? = withContext(Dispatchers.IO) {
        try {
            val fileName = "Dudi_${System.currentTimeMillis()}_${imageFile.name}"
            val mimeType = if (imageFile.name.endsWith(".png", ignoreCase = true)) "image/png" else "image/jpeg"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/DudiPDF")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }

                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(imageFile).use { input ->
                            input.copyTo(out)
                        }
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    context.contentResolver.update(uri, values, null, null)
                    return@withContext uri
                }
            } else {
                val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val dudiDir = File(picturesDir, "DudiPDF").apply { if (!exists()) mkdirs() }
                val targetFile = File(dudiDir, fileName)
                FileInputStream(imageFile).use { input ->
                    FileOutputStream(targetFile).use { out ->
                        input.copyTo(out)
                    }
                }
                MediaScannerConnection.scanFile(context, arrayOf(targetFile.absolutePath), arrayOf(mimeType), null)
                return@withContext Uri.fromFile(targetFile)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        null
    }

    suspend fun exportFileToDownloads(context: Context, file: File): Uri? = saveFileToDownloads(context, file)

    /**
     * Saves any document (PDF, DOCX, TXT) to the public Downloads folder.
     */
    suspend fun saveFileToDownloads(context: Context, file: File): Uri? = withContext(Dispatchers.IO) {
        try {
            val fileName = "Dudi_${file.name}"
            val mimeType = when {
                file.name.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
                file.name.endsWith(".docx", ignoreCase = true) -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                file.name.endsWith(".txt", ignoreCase = true) -> "text/plain"
                file.name.endsWith(".jpg", ignoreCase = true) -> "image/jpeg"
                file.name.endsWith(".png", ignoreCase = true) -> "image/png"
                else -> "application/octet-stream"
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/DudiPDF")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }

                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(file).use { input ->
                            input.copyTo(out)
                        }
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    context.contentResolver.update(uri, values, null, null)
                    return@withContext uri
                }
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val dudiDir = File(downloadsDir, "DudiPDF").apply { if (!exists()) mkdirs() }
                val targetFile = File(dudiDir, fileName)
                FileInputStream(file).use { input ->
                    FileOutputStream(targetFile).use { out ->
                        input.copyTo(out)
                    }
                }
                MediaScannerConnection.scanFile(context, arrayOf(targetFile.absolutePath), arrayOf(mimeType), null)
                return@withContext Uri.fromFile(targetFile)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        null
    }
}
