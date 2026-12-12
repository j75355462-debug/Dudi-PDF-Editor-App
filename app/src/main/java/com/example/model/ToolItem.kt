package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Grading
import androidx.compose.material.icons.filled.Html
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

enum class ToolCategory(val title: String) {
    ALL("All Tools"),
    CONVERT("Convert"),
    ORGANIZE("Organize"),
    EDIT_SECURE("Edit & Security"),
    OPTIMIZE("Optimize"),
    UTILITIES("Utilities");

    fun getLocalizedTitle(lang: com.example.util.AppLanguage): String {
        return when (this) {
            ALL -> when (lang) { com.example.util.AppLanguage.EN -> "All Tools"; com.example.util.AppLanguage.HI -> "सभी टूल्स"; com.example.util.AppLanguage.RU -> "Все инструменты"; else -> "All Tools" }
            CONVERT -> when (lang) { com.example.util.AppLanguage.EN -> "Convert"; com.example.util.AppLanguage.HI -> "रूपांतरित करें"; com.example.util.AppLanguage.RU -> "Конвертировать"; else -> "Convert" }
            ORGANIZE -> when (lang) { com.example.util.AppLanguage.EN -> "Organize"; com.example.util.AppLanguage.HI -> "व्यवस्थित करें"; com.example.util.AppLanguage.RU -> "Организовать"; else -> "Organize" }
            EDIT_SECURE -> when (lang) { com.example.util.AppLanguage.EN -> "Edit & Security"; com.example.util.AppLanguage.HI -> "संपादित और सुरक्षा"; com.example.util.AppLanguage.RU -> "Правка и Защита"; else -> "Edit & Security" }
            OPTIMIZE -> when (lang) { com.example.util.AppLanguage.EN -> "Optimize"; com.example.util.AppLanguage.HI -> "अनुकूलित करें"; com.example.util.AppLanguage.RU -> "Оптимизация"; else -> "Optimize" }
            UTILITIES -> when (lang) { com.example.util.AppLanguage.EN -> "Utilities"; com.example.util.AppLanguage.HI -> "उपयोगिताएँ"; com.example.util.AppLanguage.RU -> "Утилиты"; else -> "Utilities" }
        }
    }
}

data class ToolItem(
    val id: String,
    val title: String,
    val shortDesc: String,
    val fullDesc: String,
    val icon: ImageVector,
    val category: ToolCategory,
    val badge: String = "Secure",
    val technicalNote: String,
    val accentTag: String = "Safe Guard"
)

object ToolRegistry {
    val TOOLS = listOf(
        // === #1 USER PRIORITY: AI MAGIC BACKGROUND REMOVER ===
        ToolItem(
            id = "bg_remover",
            title = "Magic Background Remover",
            shortDesc = "Instant on-device cutout & transparent PNG",
            fullDesc = "Isolate people, products, signatures, and documents. Remove background with magic orb animation and download transparent PNG offline.",
            icon = Icons.Default.AutoAwesome,
            category = ToolCategory.UTILITIES,
            badge = "AI Magic",
            technicalNote = "Chroma Distance & Alpha Masking"
        ),
        // === #2 VISUAL PDF & TEXT EDITOR ===
        ToolItem(
            id = "pdf_full_editor",
            title = "Visual PDF & Text Editor",
            shortDesc = "Add/edit text, whiteout & annotations",
            fullDesc = "Full-blown offline document editor: add custom movable text boxes, whiteout erase unwanted content, and stamp signatures directly on PDF canvas.",
            icon = Icons.Default.Edit,
            category = ToolCategory.EDIT_SECURE,
            badge = "Pro Editor",
            technicalNote = "Native Direct Canvas Compositor"
        ),

        // === PRIMARY HERO SCANNER TOOL ===
        ToolItem(
            id = "edge_scanner",
            title = "Smart Doc Scanner",
            shortDesc = "Edge-detect camera page scanner",
            fullDesc = "Scan physical documents using your device camera, apply edge crop bounds, and render crisp high-contrast scans using on-device color-magic filters.",
            icon = Icons.Default.DocumentScanner,
            category = ToolCategory.ORGANIZE,
            badge = "Scanner",
            technicalNote = "Real-time edge contrast filter"
        ),

        // === 12 CORE NATIVE TOOLS ===
        ToolItem(
            id = "pdf_to_word",
            title = "PDF to Word",
            shortDesc = "Extract formatted text & convert to DOCX/DOC",
            fullDesc = "Extract document text locally using native PDF stream parsing and export as editable DOCX or TXT files.",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            category = ToolCategory.CONVERT,
            badge = "DOCX",
            technicalNote = "Native Text Stream Parsing"
        ),
        ToolItem(
            id = "merge_pdf",
            title = "Merge PDF",
            shortDesc = "Combine multiple PDFs in device RAM",
            fullDesc = "Stitch two or more PDF files into a single unified document entirely within phone memory without uploads.",
            icon = Icons.Default.MergeType,
            category = ToolCategory.ORGANIZE,
            badge = "Multi-file",
            technicalNote = "In-Memory Page Stitching"
        ),
        ToolItem(
            id = "ocr_pdf",
            title = "OCR PDF",
            shortDesc = "On-device optical text recognition",
            fullDesc = "Scan scanned documents or photos to extract selectable text using an on-device offline recognition engine.",
            icon = Icons.Default.DocumentScanner,
            category = ToolCategory.CONVERT,
            badge = "Offline AI",
            technicalNote = "Device Optical Engine"
        ),
        ToolItem(
            id = "compress_pdf",
            title = "Compress PDF",
            shortDesc = "Internal file optimization via CPU",
            fullDesc = "Reduce PDF file size by optimizing page rasterization and stream compression using native processor cores.",
            icon = Icons.Default.Compress,
            category = ToolCategory.OPTIMIZE,
            badge = "Shrink Size",
            technicalNote = "Multi-core CPU Resampling"
        ),
        ToolItem(
            id = "split_pdf",
            title = "Split PDF",
            shortDesc = "Extract or separate pages offline",
            fullDesc = "Extract page ranges (e.g., 1-3, 5) or split an entire PDF into individual single-page documents instantly.",
            icon = Icons.Default.CallSplit,
            category = ToolCategory.ORGANIZE,
            badge = "Precision",
            technicalNote = "Native Page Extraction"
        ),
        ToolItem(
            id = "image_to_pdf",
            title = "Image to PDF",
            shortDesc = "Convert phone photos to clean PDF",
            fullDesc = "Assemble gallery photos or scanned snapshots into high-resolution multi-page PDF documents with custom margins.",
            icon = Icons.Default.Image,
            category = ToolCategory.CONVERT,
            badge = "Gallery",
            technicalNote = "Direct Bitmap to PDF"
        ),
        ToolItem(
            id = "protect_pdf",
            title = "Protect PDF",
            shortDesc = "Add native password encryption",
            fullDesc = "Secure confidential PDF documents with native password protection, access flags, and encrypted headers.",
            icon = Icons.Default.Lock,
            category = ToolCategory.EDIT_SECURE,
            badge = "Encrypted",
            technicalNote = "Local Cryptographic Security"
        ),
        ToolItem(
            id = "word_to_pdf",
            title = "Word to PDF",
            shortDesc = "Convert text/docs locally into PDF",
            fullDesc = "Typeset text notes, DOC text, or structured documents into formatted, paginated PDF documents with page numbers.",
            icon = Icons.Default.Description,
            category = ToolCategory.CONVERT,
            badge = "Formatted",
            technicalNote = "Native Canvas Typesetting"
        ),
        ToolItem(
            id = "rotate_pdf",
            title = "Rotate PDF",
            shortDesc = "Modify page orientation in memory",
            fullDesc = "Re-orient landscape or portrait pages by 90°, 180°, or 270° directly inside Android device memory.",
            icon = Icons.Default.RotateRight,
            category = ToolCategory.ORGANIZE,
            badge = "Orientation",
            technicalNote = "Memory Matrix Rotation"
        ),
        ToolItem(
            id = "delete_pages",
            title = "Delete Pages",
            shortDesc = "Remove specific PDF pages offline",
            fullDesc = "Preview all pages visually, select unwanted sheets, and export a clean PDF with unwanted pages removed.",
            icon = Icons.Default.DeleteSweep,
            category = ToolCategory.ORGANIZE,
            badge = "Page Trim",
            technicalNote = "RAM Page Exclusion"
        ),
        ToolItem(
            id = "excel_to_pdf",
            title = "Excel to PDF",
            shortDesc = "Render spreadsheets & tables to PDF",
            fullDesc = "Convert CSV records, ledgers, and expense tables into structured, bordered grid layouts in a landscape PDF.",
            icon = Icons.Default.GridOn,
            category = ToolCategory.CONVERT,
            badge = "Spreadsheet",
            technicalNote = "Offline CSV Grid Renderer"
        ),
        ToolItem(
            id = "ppt_to_pdf",
            title = "PPT Slides to PDF",
            shortDesc = "Compile slides into landscape PDF",
            fullDesc = "Generate presentation slides with titles, bullet points, and dark-theme templates instantly from structured text.",
            icon = Icons.Default.Slideshow,
            category = ToolCategory.CONVERT,
            badge = "Slideshow",
            technicalNote = "Direct Presentation Compiler"
        ),
        ToolItem(
            id = "pdf_tts",
            title = "PDF Voice Reader (TTS)",
            shortDesc = "Listen to PDF contents aloud offline",
            fullDesc = "Extract clear text streams from your PDF and read them aloud using Android's native offline Text-to-Speech system.",
            icon = Icons.Default.VolumeUp,
            category = ToolCategory.UTILITIES,
            badge = "Read Aloud",
            technicalNote = "TTS Voice Synthesis Engine"
        ),
        ToolItem(
            id = "pdf_to_excel",
            title = "PDF to Excel Converter",
            shortDesc = "Extract data tables into CSV/XLSX sheet",
            fullDesc = "Extract tabular information from PDF files and format it into a structured offline CSV/Excel sheet instantly.",
            icon = Icons.Default.GridOn,
            category = ToolCategory.CONVERT,
            badge = "Reverse",
            technicalNote = "Raw Matrix CSV Generator"
        ),
        ToolItem(
            id = "pdf_to_ppt",
            title = "PDF to PPT Slides Compiler",
            shortDesc = "Convert document sections into PPT outline",
            fullDesc = "Generate a structured slide presentation outline from PDF paragraphs, complete with bullet divisions offline.",
            icon = Icons.Default.Slideshow,
            category = ToolCategory.CONVERT,
            badge = "Reverse",
            technicalNote = "Slide Division Indexer"
        ),

        // === ADDITIONAL 20 EXPANDED NATIVE FEATURES (TOTAL 32) ===
        ToolItem(
            id = "pdf_watermark",
            title = "Watermark PDF",
            shortDesc = "Stamp custom confidential watermark",
            fullDesc = "Stamp custom text, copyright notices, or official stamps across document pages with controllable opacity and angle.",
            icon = Icons.Default.WaterDrop,
            category = ToolCategory.EDIT_SECURE,
            badge = "Security",
            technicalNote = "Canvas Matrix Overlay"
        ),
        ToolItem(
            id = "page_numbering",
            title = "Add Page Numbers",
            shortDesc = "Sequential header/footer numbering",
            fullDesc = "Insert clean sequential page numbers (e.g., Page 1 of N) at the bottom or top of your PDF pages.",
            icon = Icons.Default.FormatListNumbered,
            category = ToolCategory.ORGANIZE,
            badge = "Footer",
            technicalNote = "Direct Vector Numbering"
        ),
        ToolItem(
            id = "sign_pdf",
            title = "Sign Document",
            shortDesc = "Digital verification & signature stamp",
            fullDesc = "Add an authorized digital verification seal with timestamp and name signature directly onto the final page.",
            icon = Icons.Default.Draw,
            category = ToolCategory.EDIT_SECURE,
            badge = "Official",
            technicalNote = "Offline Signature Stamp"
        ),
        ToolItem(
            id = "pdf_to_images",
            title = "PDF to JPG/PNG",
            shortDesc = "Export pages as crisp photo gallery images",
            fullDesc = "Extract high-resolution JPG or PNG pictures from each page of your PDF without quality loss.",
            icon = Icons.Default.PhotoLibrary,
            category = ToolCategory.CONVERT,
            badge = "High-Res",
            technicalNote = "Hardware Raster Pipeline"
        ),
        ToolItem(
            id = "grayscale_pdf",
            title = "Grayscale PDF",
            shortDesc = "Convert color pages to Black & White",
            fullDesc = "Transform full-color PDFs into high-contrast monochrome grayscale to save printing ink and optimize readability.",
            icon = Icons.Default.Grading,
            category = ToolCategory.OPTIMIZE,
            badge = "Ink Saver",
            technicalNote = "Luminance Desaturation"
        ),
        ToolItem(
            id = "invert_colors",
            title = "Invert Colors",
            shortDesc = "Dark mode reader for eye comfort",
            fullDesc = "Invert PDF colors locally into a dark background with light text for comfortable night reading.",
            icon = Icons.Default.InvertColors,
            category = ToolCategory.UTILITIES,
            badge = "Night Mode",
            technicalNote = "Pixel Inversion Shader"
        ),
        ToolItem(
            id = "crop_pdf",
            title = "Crop Margins",
            shortDesc = "Trim unwanted white borders",
            fullDesc = "Remove excess white margins and scanning borders from PDF sheets for clean presentation.",
            icon = Icons.Default.Crop,
            category = ToolCategory.ORGANIZE,
            badge = "Trim",
            technicalNote = "Bounding Box Cropper"
        ),
        ToolItem(
            id = "flatten_pdf",
            title = "Flatten PDF",
            shortDesc = "Lock form fields & annotations into canvas",
            fullDesc = "Render all interactive form elements, comments, and text layers into a static secure document that cannot be altered.",
            icon = Icons.Default.LayersClear,
            category = ToolCategory.EDIT_SECURE,
            badge = "Tamper-Proof",
            technicalNote = "Direct Raster Flatten"
        ),
        ToolItem(
            id = "unlock_pdf",
            title = "Unlock PDF",
            shortDesc = "Remove printing and editing restrictions",
            fullDesc = "Strip owner permission locks and printing blocks locally to allow easy copying and annotation.",
            icon = Icons.Default.LockOpen,
            category = ToolCategory.EDIT_SECURE,
            badge = "Permission",
            technicalNote = "Stream Unlocking"
        ),
        ToolItem(
            id = "extract_text",
            title = "Extract Plain Text",
            shortDesc = "Export pure TXT file without formatting",
            fullDesc = "Rip all raw text strings from PDF documents into a compact plain text file for quick analysis or copying.",
            icon = Icons.Default.TextFields,
            category = ToolCategory.CONVERT,
            badge = ".TXT",
            technicalNote = "Raw Glyph Extractor"
        ),
        ToolItem(
            id = "notepad_to_pdf",
            title = "Notepad to PDF",
            shortDesc = "Instant quick typing to formatted PDF",
            fullDesc = "Type notes or paste clipboard text and render it into a beautifully styled PDF document with title headers.",
            icon = Icons.Default.Notes,
            category = ToolCategory.CONVERT,
            badge = "Quick Note",
            technicalNote = "Live Typesetter"
        ),
        ToolItem(
            id = "duplex_split",
            title = "Booklet & Duplex Split",
            shortDesc = "Split into Odd & Even pages for printing",
            fullDesc = "Separate odd and even pages for seamless double-sided manual printing on standard desktop printers.",
            icon = Icons.Default.Book,
            category = ToolCategory.ORGANIZE,
            badge = "Print Ready",
            technicalNote = "Parity Stream Filter"
        ),
        ToolItem(
            id = "reorder_pages",
            title = "Reorder Pages",
            shortDesc = "Reverse or rearrange document page flow",
            fullDesc = "Flip pages in reverse order or reorganize the sheet sequence to fix backwards scanned files.",
            icon = Icons.Default.SwapVert,
            category = ToolCategory.ORGANIZE,
            badge = "Sequence",
            technicalNote = "Index Matrix Reorder"
        ),
        ToolItem(
            id = "add_blank_page",
            title = "Insert Blank Page",
            shortDesc = "Add clean white pages inside PDF",
            fullDesc = "Insert empty formatted sheets or spacing dividers inside any existing PDF document offline.",
            icon = Icons.Default.Description,
            category = ToolCategory.ORGANIZE,
            badge = "Insert",
            technicalNote = "Index Sheet Spacer"
        ),
        ToolItem(
            id = "ram_cleaner",
            title = "4GB RAM Booster",
            shortDesc = "Optimize heap memory for budget phones",
            fullDesc = "Inspect current device RAM usage, trim background cached documents, and run garbage collection for peak speed.",
            icon = Icons.Default.Memory,
            category = ToolCategory.OPTIMIZE,
            badge = "4GB Shield",
            technicalNote = "Heap Optimizer & GC"
        ),
        ToolItem(
            id = "repair_pdf",
            title = "Repair Corrupted PDF",
            shortDesc = "Rebuild damaged xref streams locally",
            fullDesc = "Analyze partially damaged or unreadable PDF streams and regenerate a clean, readable output document.",
            icon = Icons.Default.Build,
            category = ToolCategory.UTILITIES,
            badge = "Recovery",
            technicalNote = "Stream Re-indexing"
        ),
        ToolItem(
            id = "compare_pdf",
            title = "Compare PDFs",
            shortDesc = "Side-by-side page count & size delta",
            fullDesc = "Examine two versions of a document side-by-side to compare page counts, file weights, and stream differences.",
            icon = Icons.Default.CompareArrows,
            category = ToolCategory.UTILITIES,
            badge = "Audit",
            technicalNote = "Differential Analyzer"
        ),
        ToolItem(
            id = "qr_stamp",
            title = "QR Code Stamp",
            shortDesc = "Embed verification QR watermark",
            fullDesc = "Stamp a scannable verification QR box on document headers for authenticity and quick link scanning.",
            icon = Icons.Default.QrCode,
            category = ToolCategory.EDIT_SECURE,
            badge = "QR Stamp",
            technicalNote = "Matrix Overlay"
        ),
        ToolItem(
            id = "hardware_benchmark",
            title = "Hardware Benchmark",
            shortDesc = "Test multi-core CPU & RAM processing speed",
            fullDesc = "Measure your Android device's native CPU cores and RAM speed during local document rendering tasks.",
            icon = Icons.Default.Speed,
            category = ToolCategory.OPTIMIZE,
            badge = "Benchmark",
            technicalNote = "Multi-thread Metric"
        ),
        ToolItem(
            id = "extract_images",
            title = "Extract Images",
            shortDesc = "Save embedded pictures from pages",
            fullDesc = "Scrape all embedded photos and graphical assets from the document and save them directly to phone storage.",
            icon = Icons.Default.Image,
            category = ToolCategory.CONVERT,
            badge = "Asset Rip",
            technicalNote = "Bitmap Stream Harvester"
        ),
        ToolItem(
            id = "pdf_viewer_native",
            title = "Native PDF Reader",
            shortDesc = "Hardware-accelerated local document reader",
            fullDesc = "Open any PDF instantly with high-speed multi-touch zoom and pinch without internet or external viewers.",
            icon = Icons.Default.PictureAsPdf,
            category = ToolCategory.UTILITIES,
            badge = "Viewer",
            technicalNote = "Hardware Texture Render"
        ),
        ToolItem(
            id = "pdf_metadata",
            title = "Metadata & Security Audit",
            shortDesc = "Inspect PDF version, encryption & SHA-256 hash",
            fullDesc = "Examine document internals, page count, header version, encryption status, and cryptographic SHA-256 hash on-device.",
            icon = Icons.Default.Grading,
            category = ToolCategory.UTILITIES,
            badge = "Audit",
            technicalNote = "Stream Byte Inspector"
        ),
        ToolItem(
            id = "word_counter",
            title = "Word Counter & Search",
            shortDesc = "Count words & calculate keyword frequency",
            fullDesc = "Count total words, lines, characters, estimated reading time, and search for specific keyword frequencies offline.",
            icon = Icons.Default.TextFields,
            category = ToolCategory.UTILITIES,
            badge = "Analysis",
            technicalNote = "Glyph Stream Lexer"
        ),
        ToolItem(
            id = "split_range",
            title = "Extract Page Range",
            shortDesc = "Extract custom pages (e.g. 1-3, 5)",
            fullDesc = "Specify custom comma-separated page ranges to extract and assemble a fresh PDF document offline.",
            icon = Icons.Default.CallSplit,
            category = ToolCategory.ORGANIZE,
            badge = "Range",
            technicalNote = "Discrete Range Slice"
        )
    )

    fun getToolById(id: String): ToolItem? = TOOLS.find { it.id == id }

    fun getLocalizedTitle(tool: ToolItem, lang: com.example.util.AppLanguage): String {
        val targetLang = when (lang) {
            com.example.util.AppLanguage.EN -> com.example.util.AppLanguage.EN
            com.example.util.AppLanguage.HI -> com.example.util.AppLanguage.HI
            com.example.util.AppLanguage.RU -> com.example.util.AppLanguage.RU
            else -> com.example.util.AppLanguage.EN
        }
        return when (tool.id) {
            "edge_scanner" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Smart Doc Scanner"; com.example.util.AppLanguage.HI -> "स्मार्ट दस्तावेज़ स्कैनर"; com.example.util.AppLanguage.RU -> "Умный Сканер Документов"; else -> "Умный Сканер Документов" }
            "pdf_to_word" -> when (targetLang) { com.example.util.AppLanguage.EN -> "PDF to Word"; com.example.util.AppLanguage.HI -> "पीडीएफ से वर्ड"; com.example.util.AppLanguage.RU -> "PDF в Word"; else -> "PDF в Word" }
            "merge_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Merge PDF"; com.example.util.AppLanguage.HI -> "पीडीएफ मर्ज करें"; com.example.util.AppLanguage.RU -> "Объединить PDF"; else -> "Объединить PDF" }
            "ocr_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "OCR Text Recognition"; com.example.util.AppLanguage.HI -> "ओसीआर टेक्स्ट पहचान"; com.example.util.AppLanguage.RU -> "Распознавание Текста (OCR)"; else -> "Распознавание Текста (OCR)" }
            "compress_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Compress PDF"; com.example.util.AppLanguage.HI -> "पीडीएफ कंप्रेस करें"; com.example.util.AppLanguage.RU -> "Сжать PDF"; else -> "Сжать PDF" }
            "split_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Split PDF"; com.example.util.AppLanguage.HI -> "पीडीएफ विभाजित करें"; com.example.util.AppLanguage.RU -> "Разделить PDF"; else -> "Разделить PDF" }
            "image_to_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Images to PDF"; com.example.util.AppLanguage.HI -> "तस्वीरों से पीडीएफ"; com.example.util.AppLanguage.RU -> "Изображения в PDF"; else -> "Изображения в PDF" }
            "protect_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Protect PDF"; com.example.util.AppLanguage.HI -> "पीडीएफ सुरक्षित करें"; com.example.util.AppLanguage.RU -> "Защитить PDF"; else -> "Защитить PDF" }
            "word_to_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Word to PDF"; com.example.util.AppLanguage.HI -> "वर्ड से पीडीएफ"; com.example.util.AppLanguage.RU -> "Word в PDF"; else -> "Word в PDF" }
            "rotate_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Rotate PDF"; com.example.util.AppLanguage.HI -> "पीडीएफ घुमाएं"; com.example.util.AppLanguage.RU -> "Повернуть PDF"; else -> "Повернуть PDF" }
            "delete_pages" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Delete Pages"; com.example.util.AppLanguage.HI -> "पृष्ठ हटाएं"; com.example.util.AppLanguage.RU -> "Удалить Страницы"; else -> "Удалить Страницы" }
            "excel_to_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Excel to PDF"; com.example.util.AppLanguage.HI -> "एक्सेल से पीडीएफ"; com.example.util.AppLanguage.RU -> "Excel в PDF"; else -> "Excel в PDF" }
            "ppt_to_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "PPT to PDF"; com.example.util.AppLanguage.HI -> "पीपीटी से पीडीएफ"; com.example.util.AppLanguage.RU -> "PPT в PDF"; else -> "PPT в PDF" }
            "pdf_tts" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Voice PDF Reader"; com.example.util.AppLanguage.HI -> "आवाज़ में पीडीएफ सुनें"; com.example.util.AppLanguage.RU -> "Голосовое Чтение PDF"; else -> "Голосовое Чтение PDF" }
            "pdf_to_excel" -> when (targetLang) { com.example.util.AppLanguage.EN -> "PDF to Excel"; com.example.util.AppLanguage.HI -> "पीडीएफ से एक्सेल"; com.example.util.AppLanguage.RU -> "PDF в Excel"; else -> "PDF в Excel" }
            "pdf_to_ppt" -> when (targetLang) { com.example.util.AppLanguage.EN -> "PDF to Slides"; com.example.util.AppLanguage.HI -> "पीडीएफ से प्रेजेंटेशन"; com.example.util.AppLanguage.RU -> "PDF в Презентацию"; else -> "PDF в Презентацию" }
            "pdf_watermark" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Watermark PDF"; com.example.util.AppLanguage.HI -> "वॉटरमार्क जोड़ें"; com.example.util.AppLanguage.RU -> "Водяной Знак"; else -> "Водяной Знак" }
            "page_numbering" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Page Numbering"; com.example.util.AppLanguage.HI -> "पृष्ठ संख्या जोड़ें"; com.example.util.AppLanguage.RU -> "Нумерация Страниц"; else -> "Нумерация Страниц" }
            "sign_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Sign PDF"; com.example.util.AppLanguage.HI -> "हस्ताक्षर करें"; com.example.util.AppLanguage.RU -> "Подписать PDF"; else -> "Подписать PDF" }
            "pdf_to_images" -> when (targetLang) { com.example.util.AppLanguage.EN -> "PDF to Images"; com.example.util.AppLanguage.HI -> "पीडीएफ से तस्वीरें"; com.example.util.AppLanguage.RU -> "PDF в Картинки"; else -> "PDF в Картинки" }
            "grayscale_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Grayscale PDF"; com.example.util.AppLanguage.HI -> "ब्लैक एंड व्हाइट पीडीएफ"; com.example.util.AppLanguage.RU -> "Черно-белый PDF"; else -> "Черно-белый PDF" }
            "invert_colors" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Invert Colors"; com.example.util.AppLanguage.HI -> "रंग उलटें (डार्क मोड)"; com.example.util.AppLanguage.RU -> "Инвертировать Цвета"; else -> "Инвертировать Цвета" }
            "crop_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Crop Margins"; com.example.util.AppLanguage.HI -> "किनारे काटें"; com.example.util.AppLanguage.RU -> "Обретать Поля"; else -> "Обретать Поля" }
            "flatten_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Flatten PDF"; com.example.util.AppLanguage.HI -> "फ़्लैटन पीडीएफ"; com.example.util.AppLanguage.RU -> "Сведение PDF"; else -> "Сведение PDF" }
            "unlock_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Unlock PDF"; com.example.util.AppLanguage.HI -> "पीडीएफ अनलॉक करें"; com.example.util.AppLanguage.RU -> "Разблокировать PDF"; else -> "Разблокировать PDF" }
            "extract_text" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Extract Plain Text"; com.example.util.AppLanguage.HI -> "सादा टेक्स्ट निकालें"; com.example.util.AppLanguage.RU -> "Извлечь Простой Текст"; else -> "Извлечь Простой Текст" }
            "notepad_to_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Notepad to PDF"; com.example.util.AppLanguage.HI -> "नोटपैड से पीडीएफ"; com.example.util.AppLanguage.RU -> "Блокнот в PDF"; else -> "Блокнот в PDF" }
            "duplex_split" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Duplex Split"; com.example.util.AppLanguage.HI -> "डुप्लेक्स प्रिंट स्प्लिट"; com.example.util.AppLanguage.RU -> "Двусторонняя Печать"; else -> "Двусторонняя Печать" }
            "reorder_pages" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Reorder Pages"; com.example.util.AppLanguage.HI -> "पृष्ठ क्रम बदलें"; com.example.util.AppLanguage.RU -> "Изменить Порядок"; else -> "Изменить Порядок" }
            "add_blank_page" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Insert Blank Page"; com.example.util.AppLanguage.HI -> "खाली पेज जोड़ें"; com.example.util.AppLanguage.RU -> "Вставить Страницу"; else -> "Вставить Страницу" }
            "ram_cleaner" -> when (targetLang) { com.example.util.AppLanguage.EN -> "4GB RAM Booster"; com.example.util.AppLanguage.HI -> "रैम बूस्टर"; com.example.util.AppLanguage.RU -> "Оптимизатор Памяти"; else -> "Оптимизатор Памяти" }
            "repair_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Repair PDF"; com.example.util.AppLanguage.HI -> "खराब पीडीएफ ठीक करें"; com.example.util.AppLanguage.RU -> "Восстановить PDF"; else -> "Восстановить PDF" }
            "compare_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Compare PDFs"; com.example.util.AppLanguage.HI -> "दस्तावेजों की तुलना करें"; com.example.util.AppLanguage.RU -> "Сравнить PDF"; else -> "Сравнить PDF" }
            "qr_stamp" -> when (targetLang) { com.example.util.AppLanguage.EN -> "QR Code Stamp"; com.example.util.AppLanguage.HI -> "क्यूआर कोड स्टाम्प"; com.example.util.AppLanguage.RU -> "Штамп QR-Кода"; else -> "Штамп QR-Кода" }
            "hardware_benchmark" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Hardware Benchmark"; com.example.util.AppLanguage.HI -> "हार्डवेयर बेंचमार्क"; com.example.util.AppLanguage.RU -> "Тест Производительности"; else -> "Тест Производительности" }
            "extract_images" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Extract Images"; com.example.util.AppLanguage.HI -> "तस्वीरें निकालें"; com.example.util.AppLanguage.RU -> "Извлечь Картинки"; else -> "Извлечь Картинки" }
            "pdf_viewer_native" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Native PDF Reader"; com.example.util.AppLanguage.HI -> "पीडीएफ रीडर"; com.example.util.AppLanguage.RU -> "Просмотрщик PDF"; else -> "Просмотрщик PDF" }
            "pdf_metadata" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Metadata & Security Audit"; com.example.util.AppLanguage.HI -> "मेटाडेटा व सुरक्षा ऑडिट"; com.example.util.AppLanguage.RU -> "Аудит Метаданных и Безопасности"; else -> "Аудит Метаданных и Безопасности" }
            "word_counter" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Word Counter & Search"; com.example.util.AppLanguage.HI -> "शब्द गणना व खोज"; com.example.util.AppLanguage.RU -> "Счетчик Слов и Поиск"; else -> "Счетчик Слов и Поиск" }
            "split_range" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Extract Page Range"; com.example.util.AppLanguage.HI -> "पेज रेंज निकालें"; com.example.util.AppLanguage.RU -> "Извлечь Диапазон Страниц"; else -> "Извлечь Диапазон Страниц" }
            "bg_remover" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Magic Background Remover"; com.example.util.AppLanguage.HI -> "जादुई बैकग्राउंड रिमूवर"; com.example.util.AppLanguage.RU -> "Удаление Фона (ИИ)"; else -> "Удаление Фона (ИИ)" }
            "pdf_full_editor" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Visual PDF & Text Editor"; com.example.util.AppLanguage.HI -> "विज़ुअल पीडीएफ व टेक्स्ट एडिटर"; com.example.util.AppLanguage.RU -> "Редактор PDF и Текста"; else -> "Редактор PDF и Текста" }
            else -> tool.title
        }
    }

    fun getLocalizedShortDesc(tool: ToolItem, lang: com.example.util.AppLanguage): String {
        val targetLang = when (lang) {
            com.example.util.AppLanguage.EN -> com.example.util.AppLanguage.EN
            com.example.util.AppLanguage.HI -> com.example.util.AppLanguage.HI
            com.example.util.AppLanguage.RU -> com.example.util.AppLanguage.RU
            else -> com.example.util.AppLanguage.EN
        }
        return when (tool.id) {
            "edge_scanner" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Camera document scanner & auto crop"; com.example.util.AppLanguage.HI -> "कैमरा दस्तावेज़ स्कैनर और ऑटो क्रॉप"; com.example.util.AppLanguage.RU -> "Сканирование камерой и автообрезка"; else -> "Сканирование камерой и автообрезка" }
            "pdf_to_word" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Extract formatted text & convert to DOCX"; com.example.util.AppLanguage.HI -> "पीडीएफ को संपादन योग्य DOCX में बदलें"; com.example.util.AppLanguage.RU -> "Конвертация PDF в редактируемый DOCX"; else -> "Конвертация PDF в редактируемый DOCX" }
            "merge_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Combine multiple PDF files into one"; com.example.util.AppLanguage.HI -> "कई पीडीएफ फाइलों को एक में जोड़ें"; com.example.util.AppLanguage.RU -> "Объединение нескольких файлов PDF в один"; else -> "Объединение нескольких файлов PDF в один" }
            "ocr_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Extract text from images & documents"; com.example.util.AppLanguage.HI -> "छवियों और दस्तावेजों से टेक्स्ट निकालें"; com.example.util.AppLanguage.RU -> "Извлечение текста из изображений и документов"; else -> "Извлечение текста из изображений и документов" }
            "compress_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Reduce file size with quality slider"; com.example.util.AppLanguage.HI -> "गुणवत्ता स्लाइडर से फ़ाइल का आकार घटाएं"; com.example.util.AppLanguage.RU -> "Уменьшение размера файла со слайдером качества"; else -> "Уменьшение размера файла со слайдером качества" }
            "split_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Split pages or split into parts"; com.example.util.AppLanguage.HI -> "पृष्ठ निकालें या भागों में विभाजित करें"; com.example.util.AppLanguage.RU -> "Извлечение страниц или разделение на части"; else -> "Извлечение страниц или разделение на части" }
            "image_to_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Convert gallery photos into clean PDF"; com.example.util.AppLanguage.HI -> "गैलरी फोटो को साफ पीडीएफ में बदलें"; com.example.util.AppLanguage.RU -> "Преобразование фото из галереи в PDF"; else -> "Преобразование фото из галереи в PDF" }
            "protect_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Add AES-256 password lock"; com.example.util.AppLanguage.HI -> "AES-256 पासवर्ड सुरक्षा जोड़ें"; com.example.util.AppLanguage.RU -> "Добавление пароля AES-256"; else -> "Добавление пароля AES-256" }
            "word_to_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Typeset text into paginated PDF"; com.example.util.AppLanguage.HI -> "टेक्स्ट को स्वरूपित पीडीएफ में बदलें"; com.example.util.AppLanguage.RU -> "Преобразование текста в PDF"; else -> "Преобразование текста в PDF" }
            "rotate_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Rotate pages 90°, 180°, or 270°"; com.example.util.AppLanguage.HI -> "पृष्ठों को 90°, 180° या 270° घुमाएं"; com.example.util.AppLanguage.RU -> "Поворот страниц на 90°, 180° или 270°"; else -> "Поворот страниц на 90°, 180° или 270°" }
            "delete_pages" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Remove specific pages from document"; com.example.util.AppLanguage.HI -> "दस्तावेज़ से विशिष्ट पृष्ठ हटाएं"; com.example.util.AppLanguage.RU -> "Удаление выбранных страниц из документа"; else -> "Удаление выбранных страниц из документа" }
            "excel_to_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Convert CSV/sheets to formatted PDF"; com.example.util.AppLanguage.HI -> "CSV या शीट को पीडीएफ में बदलें"; com.example.util.AppLanguage.RU -> "Преобразование таблиц в PDF"; else -> "Преобразование таблиц в PDF" }
            "ppt_to_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Create slide presentations in PDF"; com.example.util.AppLanguage.HI -> "स्लाइड प्रस्तुतियों को पीडीएफ में बदलें"; com.example.util.AppLanguage.RU -> "Создание презентаций в формате PDF"; else -> "Создание презентаций в формате PDF" }
            "pdf_tts" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Listen to PDF in Hindi & English speech"; com.example.util.AppLanguage.HI -> "हिंदी और अंग्रेजी आवाज़ में पीडीएफ सुनें"; com.example.util.AppLanguage.RU -> "Прослушивание PDF на русском и английском"; else -> "Прослушивание PDF на русском и английском" }
            "pdf_to_excel" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Extract data tables into CSV"; com.example.util.AppLanguage.HI -> "डेटा तालिकाओं को CSV में निकालें"; com.example.util.AppLanguage.RU -> "Извлечение таблиц в CSV"; else -> "Извлечение таблиц в CSV" }
            "pdf_to_ppt" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Convert pages to presentation slides"; com.example.util.AppLanguage.HI -> "पृष्ठों को प्रेजेंटेशन स्लाइड में बदलें"; com.example.util.AppLanguage.RU -> "Преобразование страниц в слайды"; else -> "Преобразование страниц в слайды" }
            "pdf_watermark" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Stamp text or logo across pages"; com.example.util.AppLanguage.HI -> "पृष्ठों पर टेक्स्ट या लोगो वॉटरमार्क लगाएं"; com.example.util.AppLanguage.RU -> "Наложение текста или логотипа на страницы"; else -> "Наложение текста или логотипа на страницы" }
            "page_numbering" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Add page numbers to headers/footers"; com.example.util.AppLanguage.HI -> "हेडर या फुटर में पेज नंबर जोड़ें"; com.example.util.AppLanguage.RU -> "Добавление номеров страниц"; else -> "Добавление номеров страниц" }
            "sign_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Draw digital signature on document"; com.example.util.AppLanguage.HI -> "दस्तावेज़ पर डिजिटल हस्ताक्षर बनाएं"; com.example.util.AppLanguage.RU -> "Создание цифровой подписи на документе"; else -> "Создание цифровой подписи на документе" }
            "pdf_to_images" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Export pages as high-res images"; com.example.util.AppLanguage.HI -> "पृष्ठों को उच्च-रिज़ॉल्यूशन तस्वीरों में सहेजें"; com.example.util.AppLanguage.RU -> "Экспорт страниц в виде качественных изображений"; else -> "Экспорт страниц в виде качественных изображений" }
            "grayscale_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Convert color to B&W to save ink"; com.example.util.AppLanguage.HI -> "स्याही बचाने के लिए ब्लैक एंड व्हाइट में बदलें"; com.example.util.AppLanguage.RU -> "Преобразование в Ч/Б для экономии чернил"; else -> "Преобразование в Ч/Б для экономии чернил" }
            "invert_colors" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Dark mode reader for eye comfort"; com.example.util.AppLanguage.HI -> "आंँखों के आराम के लिए डार्क मोड रीडर"; com.example.util.AppLanguage.RU -> "Темный режим чтения для комфорта глаз"; else -> "Темный режим чтения для комфорта глаз" }
            "crop_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Trim excess white borders"; com.example.util.AppLanguage.HI -> "अनावश्यक सफेद किनारे हटाएं"; com.example.util.AppLanguage.RU -> "Обрезка лишних белых полей"; else -> "Обрезка лишних белых полей" }
            "flatten_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Lock form fields & annotations"; com.example.util.AppLanguage.HI -> "फॉर्म फ़ील्ड और नोट्स को स्थायी बनाएं"; com.example.util.AppLanguage.RU -> "Фиксация полей форм и заметок"; else -> "Фиксация полей форм и заметок" }
            "unlock_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Remove printing & editing restrictions"; com.example.util.AppLanguage.HI -> "प्रिंट और संपादन प्रतिबंध हटाएं"; com.example.util.AppLanguage.RU -> "Снятие ограничений на печать и правку"; else -> "Снятие ограничений на печать и правку" }
            "extract_text" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Export pure text into .TXT file"; com.example.util.AppLanguage.HI -> "सादा टेक्स्ट .TXT फ़ाइल में सहेजें"; com.example.util.AppLanguage.RU -> "Экспорт чистого текста в файл .TXT"; else -> "Экспорт чистого текста в файл .TXT" }
            "notepad_to_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Instant typing to formatted PDF"; com.example.util.AppLanguage.HI -> "टाइप किए गए नोट्स से पीडीएफ बनाएं"; com.example.util.AppLanguage.RU -> "Быстрое создание PDF из заметок"; else -> "Быстрое создание PDF из заметок" }
            "duplex_split" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Split odd and even pages for printing"; com.example.util.AppLanguage.HI -> "प्रिंटिंग के लिए सम और विषम पेज अलग करें"; com.example.util.AppLanguage.RU -> "Разделение четных и нечетных страниц"; else -> "Разделение четных и нечетных страниц" }
            "reorder_pages" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Rearrange or reverse page sequence"; com.example.util.AppLanguage.HI -> "पृष्ठों के क्रम को पुनर्व्यवस्थित करें"; com.example.util.AppLanguage.RU -> "Изменение или реверс порядка страниц"; else -> "Изменение или реверс порядка страниц" }
            "add_blank_page" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Add clean white pages inside PDF"; com.example.util.AppLanguage.HI -> "पीडीएफ में साफ खाली पन्ने जोड़ें"; com.example.util.AppLanguage.RU -> "Добавление чистых страниц в PDF"; else -> "Добавление чистых страниц в PDF" }
            "ram_cleaner" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Optimize memory heap for budget phones"; com.example.util.AppLanguage.HI -> "स्मूद स्पीड के लिए मेमोरी को अनुकूलित करें"; com.example.util.AppLanguage.RU -> "Оптимизация памяти для плавной работы"; else -> "Оптимизация памяти для плавной работы" }
            "repair_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Rebuild damaged document streams"; com.example.util.AppLanguage.HI -> "क्षतिग्रस्त पीडीएफ फाइलों को ठीक करें"; com.example.util.AppLanguage.RU -> "Восстановление поврежденных файлов PDF"; else -> "Восстановление поврежденных файлов PDF" }
            "compare_pdf" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Side-by-side page count & size delta"; com.example.util.AppLanguage.HI -> "दो पीडीएफ फाइलों की आपस में तुलना करें"; com.example.util.AppLanguage.RU -> "Сравнение количества страниц и размера"; else -> "Сравнение количества страниц и размера" }
            "qr_stamp" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Embed verification QR watermark"; com.example.util.AppLanguage.HI -> "सत्यापन के लिए क्यूआर कोड जोड़ें"; com.example.util.AppLanguage.RU -> "Добавление проверочного QR-кода"; else -> "Добавление проверочного QR-кода" }
            "hardware_benchmark" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Test multi-core CPU & RAM processing speed"; com.example.util.AppLanguage.HI -> "सीपीयू और रैम प्रोसेसिंग स्पीड मापें"; com.example.util.AppLanguage.RU -> "Тестирование скорости процессора и памяти"; else -> "Тестирование скорости процессора и памяти" }
            "extract_images" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Save embedded pictures from pages"; com.example.util.AppLanguage.HI -> "पीडीएफ में मौजूद तस्वीरें अलग से सहेजें"; com.example.util.AppLanguage.RU -> "Сохранение встроенных картинок из PDF"; else -> "Сохранение встроенных картинок из PDF" }
            "pdf_viewer_native" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Hardware-accelerated local document reader"; com.example.util.AppLanguage.HI -> "तेज़ और सुगम पीडीएफ दर्शक"; com.example.util.AppLanguage.RU -> "Быстрый автономный просмотр документов"; else -> "Быстрый автономный просмотр документов" }
            "pdf_metadata" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Audit PDF version, encryption & SHA-256 hash"; com.example.util.AppLanguage.HI -> "पीडीएफ संस्करण, एन्क्रिप्शन व हैश जांचें"; com.example.util.AppLanguage.RU -> "Проверка версии PDF, шифрования и хэша SHA-256"; else -> "Проверка версии PDF, шифрования и хэша SHA-256" }
            "word_counter" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Count words, lines & keyword occurrences"; com.example.util.AppLanguage.HI -> "शब्द, पंक्तियाँ और कीवर्ड आवृत्ति गिनें"; com.example.util.AppLanguage.RU -> "Подсчет слов, строк и частоты ключевых слов"; else -> "Подсчет слов, строк и частоты ключевых слов" }
            "split_range" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Extract custom page ranges (e.g. 1-3, 5)"; com.example.util.AppLanguage.HI -> "विशिष्ट पेज रेंज अलग करें (उदा. 1-3, 5)"; com.example.util.AppLanguage.RU -> "Извлечение выбранных диапазонов страниц (напр. 1-3, 5)"; else -> "Извлечение выбранных диапазонов страниц (напр. 1-3, 5)" }
            "bg_remover" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Instant on-device cutout & transparent PNG"; com.example.util.AppLanguage.HI -> "तुरंत बैकग्राउंड हटाएं व पारदर्शी PNG बनाएं"; com.example.util.AppLanguage.RU -> "Быстрое удаление фона и прозрачный PNG"; else -> "Быстрое удаление фона и прозрачный PNG" }
            "pdf_full_editor" -> when (targetLang) { com.example.util.AppLanguage.EN -> "Add/edit text, whiteout & annotations"; com.example.util.AppLanguage.HI -> "टेक्स्ट जोड़ें, मिटाएं और पीडीएफ संपादित करें"; com.example.util.AppLanguage.RU -> "Добавление/правка текста, стирание и заметки"; else -> "Добавление/правका текста, стирание и заметки" }
            else -> tool.shortDesc
        }
    }
}
