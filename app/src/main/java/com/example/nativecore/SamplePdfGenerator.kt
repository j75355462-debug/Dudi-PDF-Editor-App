package com.example.nativecore

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object SamplePdfGenerator {

    /**
     * Generates a realistic multi-page PDF document for immediate testing
     * of Merge, Split, Compress, Rotate, Delete Pages, Protect, and PDF to Word.
     */
    fun createSamplePdf(context: Context, docName: String = "Sample_Dudi_Doc.pdf", pageCount: Int = 4): Uri {
        val file = File(context.cacheDir, docName)
        val pdfDocument = PdfDocument()

        val titlePaint = Paint().apply {
            color = Color.rgb(211, 47, 47) // Dudi Red
            textSize = 22f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 13f
            isAntiAlias = true
        }

        val metaPaint = Paint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 10f
            isAntiAlias = true
        }

        val linePaint = Paint().apply {
            color = Color.rgb(211, 47, 47)
            strokeWidth = 2f
        }

        for (i in 1..pageCount) {
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, i).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            // Page Background
            canvas.drawColor(Color.WHITE)

            // Header Banner
            canvas.drawText("DUDI PDF EDITOR • OFFICIAL SAMPLE DOCUMENT", 48f, 54f, metaPaint)
            canvas.drawLine(48f, 62f, 595f - 48f, 62f, linePaint)

            // Title
            canvas.drawText("Test Document — Page $i of $pageCount", 48f, 100f, titlePaint)

            // Body Paragraphs
            val paragraphs = listOf(
                "This is an official test document generated natively on-device by Dudi PDF Editor.",
                "Platform: dudipdfeditor.in | Package: com.dudipdf.editor",
                "100% Offline Processing Guarantee: Zero cloud servers, zero external uploads.",
                "",
                "Section $i.1: Offline Native Architecture",
                "All operations on this document (including Merging, Splitting, Compression, Encryption,",
                "Rotation, Text Extraction, and Page Deletion) are executed locally using your phone's",
                "hardware CPU and local RAM memory.",
                "",
                "Section $i.2: Complete Privacy Assured",
                "Your confidential data never leaves this device. No telemetry, no background tracking,",
                "and no remote telemetry is collected or transmitted."
            )

            var y = 140f
            for (para in paragraphs) {
                if (para.startsWith("Section")) {
                    val sectionPaint = Paint(textPaint).apply { isFakeBoldText = true }
                    canvas.drawText(para, 48f, y, sectionPaint)
                } else {
                    canvas.drawText(para, 48f, y, textPaint)
                }
                y += 24f
            }

            // Red Decorative Box
            val boxPaint = Paint().apply {
                color = Color.argb(20, 211, 47, 47)
                style = Paint.Style.FILL
            }
            val boxBorder = Paint().apply {
                color = Color.rgb(211, 47, 47)
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
            canvas.drawRoundRect(48f, y + 20f, 595f - 48f, y + 100f, 8f, 8f, boxPaint)
            canvas.drawRoundRect(48f, y + 20f, 595f - 48f, y + 100f, 8f, 8f, boxBorder)

            canvas.drawText("🔒 100% Native Security & Offline Verification Verified", 64f, y + 55f, titlePaint.apply { textSize = 13f })
            canvas.drawText("Page Hash: SHA-256 Verified Local • Dudi Engine V1", 64f, y + 80f, metaPaint)

            // Footer
            canvas.drawLine(48f, 800f, 595f - 48f, 800f, Paint().apply { color = Color.rgb(226, 232, 240); strokeWidth = 1f })
            canvas.drawText("dudipdfeditor.in • Privacy Guaranteed", 48f, 818f, metaPaint)
            val rightAlignMeta = Paint(metaPaint).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText("Page $i of $pageCount", 595f - 48f, 818f, rightAlignMeta)

            pdfDocument.finishPage(page)
        }

        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun generateInvoiceBitmap(): Bitmap = createSampleOcrBitmap()

    /**
     * Generates a sample invoice document bitmap for immediate OCR & Photo Editor testing.
     */
    fun createSampleOcrBitmap(): Bitmap {
        val width = 800
        val height = 1000
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(Color.WHITE)

        val headerPaint = Paint().apply {
            color = Color.rgb(211, 47, 47)
            textSize = 34f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 24f
            isAntiAlias = true
        }

        val boldPaint = Paint(textPaint).apply { isFakeBoldText = true }

        val linePaint = Paint().apply {
            color = Color.rgb(211, 47, 47)
            strokeWidth = 3f
        }

        canvas.drawText("DUDI PDF EDITOR INVOICE", 50f, 80f, headerPaint)
        canvas.drawLine(50f, 100f, 750f, 100f, linePaint)

        canvas.drawText("Invoice Number: INV-98214", 50f, 150f, boldPaint)
        canvas.drawText("Date: September 23, 2026", 50f, 190f, textPaint)
        canvas.drawText("Website: dudipdfeditor.in", 50f, 230f, textPaint)
        canvas.drawText("Customer: Official Offline User", 50f, 270f, textPaint)

        canvas.drawLine(50f, 310f, 750f, 310f, Paint().apply { color = Color.GRAY; strokeWidth = 1f })

        canvas.drawText("Description                           Qty     Price", 50f, 360f, boldPaint)
        canvas.drawText("1. Native PDF Merge & Split           1       $150.00", 50f, 420f, textPaint)
        canvas.drawText("2. On-Device OCR Engine               1       $250.00", 50f, 480f, textPaint)
        canvas.drawText("3. Offline AES-256 Encryption         1       $200.00", 50f, 540f, textPaint)
        canvas.drawText("4. Local Document Compression         1       $100.00", 50f, 600f, textPaint)

        canvas.drawLine(50f, 650f, 750f, 650f, linePaint)
        canvas.drawText("TOTAL AMOUNT: $700.00 USD", 50f, 710f, headerPaint)

        canvas.drawText("Processed 100% Offline with Zero Cloud Tracking", 50f, 780f, boldPaint)
        canvas.drawText("All data remains securely on your local device.", 50f, 820f, textPaint)

        return bitmap
    }

    /**
     * Generates a realistic Hindi Devanagari document bitmap for ML Kit Hindi OCR verification.
     */
    fun createSampleHindiOcrBitmap(): Bitmap {
        val width = 800
        val height = 1000
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val headerPaint = Paint().apply {
            color = Color.rgb(211, 47, 47)
            textSize = 30f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 22f
            isAntiAlias = true
        }
        val boldPaint = Paint(textPaint).apply { isFakeBoldText = true }
        val linePaint = Paint().apply {
            color = Color.rgb(211, 47, 47)
            strokeWidth = 3f
        }

        canvas.drawText("डूडी पीडीएफ संपादक • आधिकारिक प्रमाण पत्र", 50f, 80f, headerPaint)
        canvas.drawLine(50f, 100f, 750f, 100f, linePaint)

        canvas.drawText("दस्तावेज़ संख्या: DOC-2026-HI", 50f, 150f, boldPaint)
        canvas.drawText("दिनांक: २४ सितंबर २०२६", 50f, 190f, textPaint)
        canvas.drawText("सत्यापन वेबसाइट: dudipdfeditor.in", 50f, 230f, textPaint)
        canvas.drawText("उपयोगकर्ता: स्थानीय ऑफलाइन उपयोगकर्ता", 50f, 270f, textPaint)

        canvas.drawLine(50f, 310f, 750f, 310f, Paint().apply { color = Color.GRAY; strokeWidth = 1f })

        canvas.drawText("विवरण                                मात्रा    मूल्य", 50f, 360f, boldPaint)
        canvas.drawText("१. सुरक्षित पीडीएफ मर्ज व स्प्लिट        १       ₹५००", 50f, 420f, textPaint)
        canvas.drawText("२. देवनागरी हिंदी ओसीआर इंजन         १       ₹८००", 50f, 480f, textPaint)
        canvas.drawText("३. १००% ऑफलाइन डेटा गोपनीयता       १       ₹६००", 50f, 540f, textPaint)
        canvas.drawText("४. फोन मेमोरी रैम अनुकूलन             १       ₹३००", 50f, 600f, textPaint)

        canvas.drawLine(50f, 650f, 750f, 650f, linePaint)
        canvas.drawText("कुल राशि: ₹२,२०० (पूर्ण भुगतान)", 50f, 710f, headerPaint)
        canvas.drawText("यह दस्तावेज़ ऑन-डिवाइस सुरक्षित रूप से संसाधित किया गया है।", 50f, 780f, boldPaint)
        canvas.drawText("सभी फाइलें आपके डिवाइस पर सुरक्षित रहती हैं।", 50f, 820f, textPaint)

        return bitmap
    }
}
