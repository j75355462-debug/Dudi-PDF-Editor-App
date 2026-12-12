package com.example.nativecore

import android.content.Context
import java.io.File
import java.io.FileWriter

object PdfToPptEngine {
    /**
     * Extracts text segments from PDF pages and builds a structured PPT/Slides outline format outline file offline.
     */
    fun convertPdfToPptOutline(context: Context, pdfFile: File): File {
        DeviceMemoryGuard.optimizeMemory()
        val extractedText = PdfToWordEngine.extractTextFromPdfFile(pdfFile)
        
        val pptOutlineFile = File(context.cacheDir, "DudiPresentationOutline_${System.currentTimeMillis()}.txt")
        
        FileWriter(pptOutlineFile).use { writer ->
            writer.write("Dudi Presentation Slides Compiler Outline\n")
            writer.write("=========================================\n\n")
            
            val lines = extractedText.lines()
                .map { it.trim() }
                .filter { it.isNotBlank() }
            
            if (lines.isEmpty()) {
                writer.write("Slide 1: Welcome Slide\n")
                writer.write("• No presentation text layers found in input PDF\n")
                writer.write("• Please type custom bullet points\n")
            } else {
                // Group lines into slides of 4 lines each
                val chunkedLines = lines.chunked(4)
                chunkedLines.forEachIndexed { sIndex, slideLines ->
                    if (sIndex > 0) {
                        writer.write("\n---\n\n")
                    }
                    writer.write("Slide ${sIndex + 1}: ${slideLines.first().take(40)}\n")
                    slideLines.drop(1).forEach { bLine ->
                        writer.write("• ${bLine.take(65)}\n")
                    }
                }
            }
        }
        
        DeviceMemoryGuard.optimizeMemory()
        return pptOutlineFile
    }
}
