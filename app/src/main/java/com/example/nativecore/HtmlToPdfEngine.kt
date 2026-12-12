package com.example.nativecore

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.text.Html
import android.text.Layout
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object HtmlToPdfEngine {

    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842
    const val MARGIN = 40

    fun getSampleTemplates(): Map<String, String> {
        return mapOf(
            "Commercial Invoice" to """
                <h1 style="color: #D32F2F;">INVOICE #INV-2026-089</h1>
                <p><b>Dudi Document Technologies</b><br>Official Portal: dudipdfeditor.in<br>Date: September 23, 2026</p>
                <hr>
                <h3>Billed To:</h3>
                <p><b>Acme Global Enterprises</b><br>Client ID: CL-99201<br>Attn: Procurement Department</p>
                <hr>
                <h3>Services & Deliverables:</h3>
                <p><b>1. Enterprise PDF Processing Engine Setup</b> - 1x - $1,250.00<br>
                <i>Native on-device offline document conversion pipeline.</i></p>
                <p><b>2. Security & AES-256 Encryption Module</b> - 1x - $750.00<br>
                <i>Device-memory cryptographic protection with permission flags.</i></p>
                <p><b>3. OCR Machine Integration</b> - 1x - $500.00<br>
                <i>High-speed offline optical character recognition.</i></p>
                <hr>
                <h2>Total Amount Due: $2,500.00 USD</h2>
                <p style="color: #666666;">Payment Terms: Net 30 Days. Processed 100% locally via Dudi PDF Editor.</p>
            """.trimIndent(),

            "Professional Resume" to """
                <h1 style="color: #D32F2F;">ALEXANDER M. DUDI</h1>
                <p><b>Senior Android & Document Systems Engineer</b><br>
                Email: contact@dudipdfeditor.in | Portfolio: dudipdfeditor.in</p>
                <hr>
                <h3>EXECUTIVE SUMMARY</h3>
                <p>Accomplished mobile software architect specializing in <b>zero-cloud offline native computing</b>, high-performance C++/Kotlin memory management, and modern Jetpack Compose graphical applications.</p>
                <hr>
                <h3>CORE COMPETENCIES</h3>
                <p>• <b>Native PDF & Graphics:</b> PdfDocument, PdfRenderer, Skia, Image Processing<br>
                • <b>On-Device AI & OCR:</b> Pattern recognition, Otsu binarization, projection profiling<br>
                • <b>Security Architecture:</b> AES-256 GCM/CBC, PKCS5, cryptographic envelopes</p>
                <hr>
                <h3>PROFESSIONAL EXPERIENCE</h3>
                <p><b>Lead Architect — Dudi Document Technologies</b> (2023 - Present)<br>
                Engineered the flagship 12-tool offline Android application servicing thousands of local PDF processing jobs with 100% user privacy.</p>
            """.trimIndent(),

            "Non-Disclosure Agreement" to """
                <h1 style="color: #D32F2F;">MUTUAL CONFIDENTIALITY AGREEMENT</h1>
                <p>This Mutual Non-Disclosure Agreement ("Agreement") is made effective as of the date of signing, by and between the Disclosing Party and Receiving Party.</p>
                <hr>
                <h3>1. Confidential Information</h3>
                <p>The term "Confidential Information" shall mean all non-public, proprietary information disclosed directly or indirectly, in document, digital, or code form, specifically including algorithms and local document processing engines.</p>
                <hr>
                <h3>2. Obligations of Receiving Party</h3>
                <p>The Receiving Party agrees to hold all Confidential Information in strict confidence and shall not disclose or publish such information without prior written consent.</p>
                <hr>
                <h3>3. Governing Law & Jurisdiction</h3>
                <p>This agreement shall be governed by and construed in accordance with applicable laws.</p>
                <br><br>
                <p><b>Authorized Signature:</b> ___________________________<br>Date: September 23, 2026</p>
            """.trimIndent()
        )
    }

    suspend fun convertHtmlStringToPdf(
        context: Context,
        htmlString: String,
        documentTitle: String = "HTML Document",
        onProgress: (page: Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val pdfDocument = PdfDocument()

        val spanned: Spanned = Html.fromHtml(htmlString, Html.FROM_HTML_MODE_LEGACY)

        val textPaint = TextPaint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 13f
            isAntiAlias = true
        }

        val contentWidth = PAGE_WIDTH - (MARGIN * 2)
        val staticLayout = StaticLayout.Builder.obtain(spanned, 0, spanned.length, textPaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, 1.25f)
            .build()

        val totalLines = staticLayout.lineCount
        val linesPerPage = 44
        val totalPages = ((totalLines + linesPerPage - 1) / linesPerPage).coerceAtLeast(1)

        val headerPaint = Paint().apply {
            color = Color.rgb(211, 47, 47)
            strokeWidth = 2f
        }
        val metaPaint = TextPaint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 9f
            isAntiAlias = true
        }

        var startLine = 0
        var pageNum = 1

        while (startLine < totalLines) {
            val endLine = minOf(startLine + linesPerPage, totalLines)

            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
            val docPage = pdfDocument.startPage(pageInfo)
            val canvas = docPage.canvas
            canvas.drawColor(Color.WHITE)

            // Running Top Header
            canvas.drawText(documentTitle, MARGIN.toFloat(), (MARGIN - 10).toFloat(), metaPaint)
            val domainPaint = Paint(metaPaint).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText("dudipdfeditor.in • Offline Engine", (PAGE_WIDTH - MARGIN).toFloat(), (MARGIN - 10).toFloat(), domainPaint)
            canvas.drawLine(MARGIN.toFloat(), (MARGIN - 5).toFloat(), (PAGE_WIDTH - MARGIN).toFloat(), (MARGIN - 5).toFloat(), headerPaint)

            // Translate canvas to draw the slice of static layout
            canvas.save()
            val yOffset = staticLayout.getLineTop(startLine)
            canvas.translate(MARGIN.toFloat(), MARGIN.toFloat() - yOffset)
            // Clip to avoid bleeding
            canvas.clipRect(
                0f,
                yOffset.toFloat(),
                contentWidth.toFloat(),
                staticLayout.getLineBottom(endLine - 1).toFloat()
            )
            staticLayout.draw(canvas)
            canvas.restore()

            // Footer
            val footerLine = "Page $pageNum of $totalPages"
            val footerPaint = Paint(metaPaint).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText(footerLine, (PAGE_WIDTH - MARGIN).toFloat(), (PAGE_HEIGHT - MARGIN + 16).toFloat(), footerPaint)

            val privacyPaint = Paint(metaPaint).apply { textAlign = Paint.Align.LEFT }
            canvas.drawText("100% Native Render • Zero Cloud Dependency", MARGIN.toFloat(), (PAGE_HEIGHT - MARGIN + 16).toFloat(), privacyPaint)

            pdfDocument.finishPage(docPage)
            onProgress(pageNum)

            startLine = endLine
            pageNum++
        }

        val outputFile = PdfEngineUtils.getOutputFile(context, "DudiHtmlDoc", "pdf")
        FileOutputStream(outputFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        outputFile
    }
}
