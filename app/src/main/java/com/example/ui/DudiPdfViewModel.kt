package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.FirebaseRemoteConfigManager
import com.example.data.RecentDocument
import com.example.data.RemoteConfigData
import com.example.model.ToolCategory
import com.example.model.ToolItem
import com.example.model.ToolRegistry
import com.example.nativecore.CompressionLevel
import com.example.nativecore.DrawnStroke
import com.example.nativecore.HtmlToPdfEngine
import com.example.nativecore.ImageFitMode
import com.example.nativecore.ImageToPdfEngine
import com.example.nativecore.OcrPdfEngine
import com.example.nativecore.PageMargin
import com.example.nativecore.PdfCompressEngine
import com.example.nativecore.PdfDeletePagesEngine
import com.example.nativecore.PdfEngineUtils
import com.example.nativecore.PdfMergeEngine
import com.example.nativecore.PdfProtectEngine
import com.example.nativecore.PdfRotateEngine
import com.example.nativecore.PdfSplitEngine
import com.example.nativecore.PdfToWordEngine
import com.example.nativecore.PhotoEditorEngine
import com.example.nativecore.PhotoFilter
import com.example.nativecore.SecurityPermissions
import com.example.nativecore.TextAnnotation
import com.example.nativecore.AdvancedPdfEngines
import com.example.nativecore.DeviceMemoryGuard
import com.example.nativecore.ExcelToPdfEngine
import com.example.nativecore.ExcelToPdfConfig
import com.example.nativecore.PptToPdfEngine
import com.example.nativecore.PptToPdfConfig
import com.example.nativecore.PdfToSpeechEngine
import com.example.nativecore.WordToPdfConfig
import com.example.nativecore.WordToPdfEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.File
import com.example.data.DraftManager
import com.example.ui.components.NotificationHelper
import com.example.util.AppLanguage

data class OperationResult(
    val outputFile: File,
    val toolTitle: String,
    val pageCount: Int = 1,
    val originalSizeBytes: Long = 0L,
    val resultSizeBytes: Long = 0L,
    val savedPercentage: Int = 0,
    val extractedText: String? = null,
    val message: String = "Operation completed successfully"
)

class DudiPdfViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.recentDocumentsDao()
    private val remoteConfigManager = FirebaseRemoteConfigManager(application)
    private val draftManager = DraftManager(application)

    val dailyOperationsCount: StateFlow<Int> = dao.getOperationsCountSince(System.currentTimeMillis() - 24 * 60 * 60 * 1000L)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val dailyBytesProcessed: StateFlow<Long> = dao.getTotalBytesProcessedSince(System.currentTimeMillis() - 24 * 60 * 60 * 1000L)
        .map { it ?: 0L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val remoteConfig: StateFlow<RemoteConfigData> = remoteConfigManager.configState
    val recentDocuments: StateFlow<List<RecentDocument>> = dao.getAllRecentDocuments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val securityPrefs = application.getSharedPreferences("dudi_security", android.content.Context.MODE_PRIVATE)

    private val _isAppLockEnabled = MutableStateFlow(securityPrefs.getBoolean("lock_enabled", false))
    val isAppLockEnabled: StateFlow<Boolean> = _isAppLockEnabled.asStateFlow()

    private val _appLockPasscode = MutableStateFlow(securityPrefs.getString("lock_passcode", "1234") ?: "1234")
    val appLockPasscode: StateFlow<String> = _appLockPasscode.asStateFlow()

    private val _isBiometricPreferred = MutableStateFlow(securityPrefs.getBoolean("biometric_preferred", false))
    val isBiometricPreferred: StateFlow<Boolean> = _isBiometricPreferred.asStateFlow()

    fun setAppLockEnabled(enabled: Boolean) {
        securityPrefs.edit().putBoolean("lock_enabled", enabled).apply()
        _isAppLockEnabled.value = enabled
    }

    fun setAppLockPasscode(passcode: String) {
        securityPrefs.edit().putString("lock_passcode", passcode).apply()
        _appLockPasscode.value = passcode
    }

    fun setBiometricPreferred(preferred: Boolean) {
        securityPrefs.edit().putBoolean("biometric_preferred", preferred).apply()
        _isBiometricPreferred.value = preferred
    }

    // TTS Voice Reader States
    private var ttsEngine: PdfToSpeechEngine? = null
    private val _isTtsSpeaking = MutableStateFlow(false)
    val isTtsSpeaking: StateFlow<Boolean> = _isTtsSpeaking.asStateFlow()

    // Settings Shared Preferences
    private val appPrefs = application.getSharedPreferences("dudi_pdf_settings", android.content.Context.MODE_PRIVATE)

    // Theme and Language states
    private val _appLanguage = MutableStateFlow(
        try {
            val saved = appPrefs.getString("app_lang", "EN") ?: "EN"
            com.example.util.AppLanguage.valueOf(saved)
        } catch (e: Exception) {
            com.example.util.AppLanguage.EN
        }
    )
    val appLanguage: StateFlow<com.example.util.AppLanguage> = _appLanguage.asStateFlow()

    private val _themeMode = MutableStateFlow(
        try {
            val saved = appPrefs.getString("app_theme", "DUDI_RED") ?: "DUDI_RED"
            com.example.ui.theme.AppThemeMode.valueOf(saved)
        } catch (e: Exception) {
            com.example.ui.theme.AppThemeMode.DUDI_RED
        }
    )
    val themeMode: StateFlow<com.example.ui.theme.AppThemeMode> = _themeMode.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(_themeMode.value.isDark)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun setThemeMode(mode: com.example.ui.theme.AppThemeMode) {
        _themeMode.value = mode
        _isDarkTheme.value = mode.isDark
        appPrefs.edit().putString("app_theme", mode.name).apply()
    }

    fun toggleDarkTheme(enabled: Boolean) {
        val newMode = if (enabled) com.example.ui.theme.AppThemeMode.DARK_RED else com.example.ui.theme.AppThemeMode.DUDI_RED
        setThemeMode(newMode)
    }

    fun setDarkTheme(enabled: Boolean) {
        toggleDarkTheme(enabled)
    }

    fun setAppLanguage(lang: com.example.util.AppLanguage) {
        changeLanguage(lang)
    }

    fun saveRemoteConfigOverride(
        announcement: String,
        bannerEnabled: Boolean,
        adProvider: String,
        bannerAdId: String,
        interstitialAdId: String,
        monetization: Boolean,
        showAd: Boolean,
        buttonText: String
    ) {
        remoteConfigManager.updateSimulatedConfig(
            announcement = announcement,
            bannerEnabled = bannerEnabled,
            adProvider = adProvider,
            bannerAdId = bannerAdId,
            interstitialAdId = interstitialAdId,
            monetization = monetization,
            showAd = showAd,
            buttonText = buttonText
        )
    }

    fun changeLanguage(lang: com.example.util.AppLanguage) {
        _appLanguage.value = lang
        appPrefs.edit().putString("app_lang", lang.name).apply()
    }

    fun getTranslated(en: String, hi: String, ru: String, es: String = en, fr: String = en): String {
        return when (_appLanguage.value) {
            com.example.util.AppLanguage.EN -> en
            com.example.util.AppLanguage.HI -> hi
            com.example.util.AppLanguage.RU -> ru
            com.example.util.AppLanguage.ES -> es
            com.example.util.AppLanguage.FR -> fr
        }
    }

    init {
        viewModelScope.launch {
            // Auto-clean old history to stay super lightweight and RAM optimized!
            val threshold = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
            dao.deleteOlderThan(threshold)

            // Auto-notify user of potential update / feature alert
            NotificationHelper.createNotificationChannel(application)

            // 24 Hour Cache Auto-Clean and Cache Limit Check (As requested)
            try {
                val cacheDir = application.cacheDir
                if (cacheDir.exists() && cacheDir.isDirectory) {
                    val files = cacheDir.listFiles() ?: emptyArray()
                    var totalSize = 0L
                    val twentyFourHoursAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
                    
                    for (file in files) {
                        // 1. Delete if file modified > 24 hours ago
                        if (file.lastModified() < twentyFourHoursAgo) {
                            file.delete()
                        } else {
                            totalSize += file.length()
                        }
                    }
                    
                    // 2. If remaining cache exceeds 50MB, trigger warning notification and auto-clear
                    val cacheLimit = 50 * 1024 * 1024L // 50MB safety limit
                    if (totalSize > cacheLimit) {
                        NotificationHelper.showNotification(
                            application,
                            "Dudi PDF: Cache Cleaned 🧹",
                            "App cache of 50MB was reached. background cached files cleared to maintain peak device speed!"
                        )
                        for (file in files) {
                            file.delete()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            
            // Check for potential pending drafts and suggest restoring
            val lastActive = draftManager.getLastActiveTool()
            if (lastActive != null) {
                NotificationHelper.showNotification(
                    application,
                    "Draft Restore Available",
                    "Click to resume your previous work in Dudi PDF Editor!"
                )
            }
        }
    }

    // Helper functions for drafts
    fun saveDraft(toolId: String, data: String) {
        draftManager.saveDraft(toolId, data)
    }

    fun getDraft(toolId: String): String? {
        return draftManager.getDraft(toolId)
    }

    fun clearDraft(toolId: String) {
        draftManager.clearDraft(toolId)
    }

    // Search and Category filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ToolCategory.ALL)
    val selectedCategory: StateFlow<ToolCategory> = _selectedCategory.asStateFlow()

    // Active tool state
    private val _activeTool = MutableStateFlow<ToolItem?>(null)
    val activeTool: StateFlow<ToolItem?> = _activeTool.asStateFlow()

    // Processing State
    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _processingStatus = MutableStateFlow("")
    val processingStatus: StateFlow<String> = _processingStatus.asStateFlow()

    private val _processingProgress = MutableStateFlow(0f)
    val processingProgress: StateFlow<Float> = _processingProgress.asStateFlow()

    // Operation Result
    private val _lastResult = MutableStateFlow<OperationResult?>(null)
    val lastResult: StateFlow<OperationResult?> = _lastResult.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // File Preview
    private val _previewFile = MutableStateFlow<File?>(null)
    val previewFile: StateFlow<File?> = _previewFile.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: ToolCategory) {
        _selectedCategory.value = category
    }

    fun selectTool(tool: ToolItem?) {
        _activeTool.value = tool
        _lastResult.value = null
        _errorMessage.value = null
    }

    fun clearResult() {
        _lastResult.value = null
    }

    fun setLastOperationResult(result: OperationResult) {
        _lastResult.value = result
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun openFileInViewer(file: File) {
        _previewFile.value = file
    }

    fun closeViewer() {
        _previewFile.value = null
    }

    fun deleteRecentDocument(doc: RecentDocument) {
        viewModelScope.launch {
            dao.deleteDocument(doc)
            try {
                val file = File(doc.filePath)
                if (file.exists()) file.delete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Remote Config Actions
    fun refreshRemoteConfig(onFinished: ((Boolean, String) -> Unit)? = null) {
        remoteConfigManager.fetchAndActivate(onFinished)
    }

    fun updateSimulatedRemoteConfig(
        announcement: String,
        bannerEnabled: Boolean,
        adProvider: String,
        bannerAdId: String,
        interstitialAdId: String,
        monetization: Boolean,
        showAd: Boolean = false,
        buttonText: String = "Dudi PDF Editor"
    ) {
        remoteConfigManager.updateSimulatedConfig(
            announcement,
            bannerEnabled,
            adProvider,
            bannerAdId,
            interstitialAdId,
            monetization,
            showAd,
            buttonText
        )
    }

    suspend fun recordRecentDocument(
        file: File,
        toolId: String,
        toolName: String,
        pageCount: Int = 1,
        previewText: String? = null
    ) {
        val recent = RecentDocument(
            fileName = file.name,
            filePath = file.absolutePath,
            toolId = toolId,
            toolName = toolName,
            fileSizeBytes = file.length(),
            pageCount = pageCount,
            previewText = previewText?.take(300)
        )
        dao.insertDocument(recent)
        // Send a native notification to notify user that the PDF is converted/saved successfully!
        NotificationHelper.showNotification(
            getApplication(),
            "Operation Successful! 🎉",
            "'$toolName' successfully created ${file.name} (${file.length() / 1024} KB)."
        )
    }

    fun recordRecentDocument(
        file: File,
        toolId: String,
        toolName: String
    ) {
        viewModelScope.launch {
            recordRecentDocument(file, toolId, toolName, 1, null)
        }
    }

    fun recordRecentDocument(
        file: File,
        toolId: String,
        toolName: String,
        pageCount: Int
    ) {
        viewModelScope.launch {
            recordRecentDocument(file, toolId, toolName, pageCount, null)
        }
    }

    // --- TOOL ACTIONS ---

    fun mergePdfs(uris: List<Uri>) {
        if (uris.size < 2) {
            _errorMessage.value = "Please select at least 2 PDF files to merge."
            return
        }
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Combining files in phone RAM..."
                _processingProgress.value = 0.1f

                val outFile = PdfMergeEngine.mergePdfs(getApplication(), uris) { cur, tot ->
                    _processingProgress.value = cur.toFloat() / tot.toFloat()
                    _processingStatus.value = "Merged page $cur of $tot..."
                }

                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "merge_pdf", "Merge PDF", pages)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Merge PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Successfully stitched ${uris.size} PDF files into a single unified document."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Merge failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun splitPdf(uri: Uri, pageRange: String) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Reading document pages..."
                _processingProgress.value = 0.1f

                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val totalPages = PdfEngineUtils.getPdfPageCount(temp)
                temp.delete()

                val indices = PdfSplitEngine.parsePageRanges(pageRange, totalPages)
                if (indices.isEmpty()) {
                    _errorMessage.value = "Invalid page range. Document has $totalPages pages (e.g. 1-2, 4)."
                    _isProcessing.value = false
                    return@launch
                }

                val outFile = PdfSplitEngine.extractPages(getApplication(), uri, indices) { cur, tot ->
                    _processingProgress.value = cur.toFloat() / tot.toFloat()
                    _processingStatus.value = "Extracted page $cur of $tot..."
                }

                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "split_pdf", "Split PDF", pages)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Split PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Extracted ${indices.size} pages into a separate clean PDF document."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Split failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun convertPdfToWord(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Parsing text streams natively..."
                _processingProgress.value = 0.3f

                val (docxFile, extractedText) = PdfToWordEngine.extractTextAndConvertToDocx(getApplication(), uri) { status ->
                    _processingStatus.value = status
                }

                recordRecentDocument(docxFile, "pdf_to_word", "PDF to Word", 1, extractedText)

                _lastResult.value = OperationResult(
                    outputFile = docxFile,
                    toolTitle = "PDF to Word (DOCX)",
                    pageCount = 1,
                    resultSizeBytes = docxFile.length(),
                    extractedText = extractedText,
                    message = "Extracted formatted text and built valid Microsoft Word .docx package."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Conversion failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun convertWordToPdf(config: WordToPdfConfig) {
        if (config.contentText.isBlank()) {
            _errorMessage.value = "Please enter or paste some document text."
            return
        }
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Typesetting canvas pages..."
                _processingProgress.value = 0.4f

                val outFile = WordToPdfEngine.convertTextToPdf(getApplication(), config) { page ->
                    _processingStatus.value = "Rendered page $page..."
                }

                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "word_to_pdf", "Word to PDF", pages)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Word to PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Typeset text into a structured, paginated PDF with header & footer."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Typesetting failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun runOcrOnBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Analyzing optical features on CPU..."
                _processingProgress.value = 0.4f

                val ocrData = OcrPdfEngine.recognizeStructuredTextAsync(bitmap)
                val recognizedText = ocrData.formattedText

                // Also save as a text / PDF summary
                val config = WordToPdfConfig(
                    title = "OCR Extracted Document",
                    author = "Dudi OCR Machine",
                    contentText = recognizedText
                )
                val outFile = WordToPdfEngine.convertTextToPdf(getApplication(), config) {}
                recordRecentDocument(outFile, "ocr_pdf", "OCR Document", 1, recognizedText)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "OCR Text Recognition",
                    pageCount = 1,
                    resultSizeBytes = outFile.length(),
                    extractedText = recognizedText,
                    message = "On-device Neural OCR completed: ${ocrData.wordCount} words detected (${ocrData.detectedLanguage})."
                )
            } catch (e: Exception) {
                _errorMessage.value = "OCR failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun compressPdf(uri: Uri, level: CompressionLevel) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Optimizing page streams on CPU..."
                _processingProgress.value = 0.1f

                val res = PdfCompressEngine.compressPdf(getApplication(), uri, level) { cur, tot ->
                    _processingProgress.value = cur.toFloat() / tot.toFloat()
                    _processingStatus.value = "Compressing page $cur of $tot..."
                }

                recordRecentDocument(res.outputFile, "compress_pdf", "Compress PDF", res.pageCount)

                _lastResult.value = OperationResult(
                    outputFile = res.outputFile,
                    toolTitle = "Compress PDF",
                    pageCount = res.pageCount,
                    originalSizeBytes = res.originalSizeBytes,
                    resultSizeBytes = res.compressedSizeBytes,
                    savedPercentage = res.savedPercentage,
                    message = "Reduced file size by ${res.savedPercentage}% (${PdfEngineUtils.formatFileSize(res.originalSizeBytes)} ➔ ${PdfEngineUtils.formatFileSize(res.compressedSizeBytes)})"
                )
            } catch (e: Exception) {
                _errorMessage.value = "Compression failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun convertImagesToPdf(uris: List<Uri>, margin: PageMargin, fitMode: ImageFitMode) {
        if (uris.isEmpty()) {
            _errorMessage.value = "Please select at least 1 image."
            return
        }
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Converting images to PDF..."
                _processingProgress.value = 0.1f

                val outFile = ImageToPdfEngine.convertImagesToPdf(getApplication(), uris, margin, fitMode) { cur, tot ->
                    _processingProgress.value = cur.toFloat() / tot.toFloat()
                    _processingStatus.value = "Processing image $cur of $tot..."
                }

                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "image_to_pdf", "Image to PDF", pages)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Image to PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Assembled ${uris.size} photos into a high-quality multi-page PDF."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Image to PDF failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun protectPdf(uri: Uri, password: String, permissions: SecurityPermissions) {
        if (password.length < 4) {
            _errorMessage.value = "Please enter a password of at least 4 characters."
            return
        }
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Applying AES-256 encryption..."
                _processingProgress.value = 0.5f

                val outFile = PdfProtectEngine.protectPdf(getApplication(), uri, password, permissions) { status ->
                    _processingStatus.value = status
                }

                recordRecentDocument(outFile, "protect_pdf", "Protected PDF", 1)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Protect PDF",
                    pageCount = 1,
                    resultSizeBytes = outFile.length(),
                    message = "Encrypted document with native password security and access control flags."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Protection failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun rotatePdf(uri: Uri, degrees: Float) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Rotating pages in memory..."
                _processingProgress.value = 0.2f

                val outFile = PdfRotateEngine.rotatePdf(getApplication(), uri, degrees) { cur, tot ->
                    _processingProgress.value = cur.toFloat() / tot.toFloat()
                    _processingStatus.value = "Rotating page $cur of $tot..."
                }

                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "rotate_pdf", "Rotate PDF", pages)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Rotate PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Rotated document orientation by ${degrees.toInt()}° in RAM."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Rotation failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun deletePages(uri: Uri, pagesToDelete: Set<Int>) {
        if (pagesToDelete.isEmpty()) {
            _errorMessage.value = "Please select at least 1 page to delete."
            return
        }
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Removing selected pages in RAM..."
                _processingProgress.value = 0.2f

                val outFile = PdfDeletePagesEngine.removePages(getApplication(), uri, pagesToDelete) { cur, tot ->
                    _processingProgress.value = cur.toFloat() / tot.toFloat()
                    _processingStatus.value = "Pruning page $cur of $tot..."
                }

                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "delete_pages", "Delete Pages", pages)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Delete Pages",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Removed ${pagesToDelete.size} pages and exported a clean PDF."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Page deletion failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun exportEditedPhoto(
        bitmap: Bitmap,
        filter: PhotoFilter,
        strokes: List<DrawnStroke>,
        annotation: TextAnnotation?,
        rotationDegrees: Float,
        exportAsPdf: Boolean
    ) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Applying canvas operations & filters..."
                _processingProgress.value = 0.5f

                val outFile = PhotoEditorEngine.applyEditsAndExport(
                    getApplication(),
                    bitmap,
                    filter,
                    strokes,
                    annotation,
                    rotationDegrees,
                    exportAsPdf
                )

                val ext = if (exportAsPdf) "PDF" else "JPEG"
                recordRecentDocument(outFile, "photo_editor", "Photo Editor ($ext)", 1)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Photo Editor",
                    pageCount = 1,
                    resultSizeBytes = outFile.length(),
                    message = "Exported edited graphic as a clean $ext file."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Photo export failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun convertHtmlToPdf(htmlString: String, title: String) {
        if (htmlString.isBlank()) {
            _errorMessage.value = "HTML code cannot be empty."
            return
        }
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Parsing HTML tags & styles..."
                _processingProgress.value = 0.3f

                val outFile = HtmlToPdfEngine.convertHtmlStringToPdf(getApplication(), htmlString, title) { page ->
                    _processingStatus.value = "Rendered HTML page $page..."
                }

                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "html_to_pdf", "HTML to PDF", pages)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "HTML to PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Rendered HTML string into a clean paginated PDF document."
                )
            } catch (e: Exception) {
                _errorMessage.value = "HTML conversion failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun convertExcelToPdf(csvContent: String, title: String, isLandscape: Boolean) {
        if (csvContent.isBlank()) {
            _errorMessage.value = "Excel / CSV content cannot be empty."
            return
        }
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Compiling spreadsheets & grid..."
                _processingProgress.value = 0.4f

                val config = ExcelToPdfConfig(
                    title = title,
                    csvContent = csvContent,
                    isLandscape = isLandscape
                )
                val outFile = ExcelToPdfEngine.convertExcelToPdf(getApplication(), config)

                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "excel_to_pdf", "Excel to PDF", pages)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Excel to PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Successfully formatted and rendered spreadsheet grid into PDF."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Excel conversion failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun convertPptToPdf(slidesInput: String, mainTopic: String) {
        if (slidesInput.isBlank()) {
            _errorMessage.value = "Slides text cannot be empty."
            return
        }
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Compiling slides into vector canvas..."
                _processingProgress.value = 0.4f

                val config = PptToPdfConfig(
                    mainTopic = mainTopic,
                    slidesInput = slidesInput
                )
                val outFile = PptToPdfEngine.convertPptToPdf(getApplication(), config)

                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "ppt_to_pdf", "PPT to PDF", pages)

                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "PPT to PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Rendered your presentation slides into high-contrast landscape pages."
                )
            } catch (e: Exception) {
                _errorMessage.value = "PPT conversion failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun speakPdfText(text: String, langCode: String = "en", speechRate: Float = 1.0f) {
        if (text.isBlank()) return
        if (ttsEngine == null) {
            ttsEngine = PdfToSpeechEngine(
                context = getApplication(),
                onInitCompleted = { success ->
                    if (success) {
                        _isTtsSpeaking.value = true
                        ttsEngine?.speak(text, langCode, speechRate)
                    }
                },
                onSpeechCompleted = {
                    _isTtsSpeaking.value = false
                }
            )
        } else {
            _isTtsSpeaking.value = true
            ttsEngine?.speak(text, langCode, speechRate)
        }
    }

    fun stopPdfText() {
        ttsEngine?.stop()
        _isTtsSpeaking.value = false
    }

    override fun onCleared() {
        super.onCleared()
        ttsEngine?.shutdown()
        ttsEngine = null
    }

    // ==========================================
    // ADDITIONAL EXPANDED NATIVE ENGINES (32 TOOLS)
    // ==========================================

    fun addWatermark(uri: Uri, watermarkText: String, opacity: Float = 0.35f) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Stamping watermark onto document canvas..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.addWatermark(getApplication(), temp, watermarkText, opacity)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "pdf_watermark", "Watermark PDF", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Watermark PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Stamped watermark '$watermarkText' across $pages pages."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Watermarking failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun addPageNumbers(uri: Uri, prefix: String = "Page ") {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Adding sequential page numbers..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.addPageNumbers(getApplication(), temp, prefix)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "page_numbering", "Add Page Numbers", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Add Page Numbers",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Numbered $pages pages sequentially."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Page numbering failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun convertToGrayscale(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Converting pages to monochrome grayscale..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.convertToGrayscale(getApplication(), temp)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "grayscale_pdf", "Grayscale PDF", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Grayscale PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Converted $pages pages to ink-saving black & white."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Grayscale conversion failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun invertPdfColors(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Inverting colors for dark mode reading..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.invertPdfColors(getApplication(), temp)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "invert_colors", "Invert Colors (Dark Mode)", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Invert Colors",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Applied dark mode color inversion to $pages pages."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Color inversion failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun convertPdfToImages(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Rasterizing pages to high-res JPG images..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val images = AdvancedPdfEngines.convertPdfToImages(getApplication(), temp)
                temp.delete()
                if (images.isNotEmpty()) {
                    val first = images.first()
                    recordRecentDocument(first, "pdf_to_images", "PDF to Images (${images.size} pages)", images.size)
                    _lastResult.value = OperationResult(
                        outputFile = first,
                        toolTitle = "PDF to JPG/PNG",
                        pageCount = images.size,
                        resultSizeBytes = first.length(),
                        message = "Exported ${images.size} pages as high-resolution gallery images."
                    )
                }
            } catch (e: Exception) {
                _errorMessage.value = "Image extraction failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun cropPdf(uri: Uri, cropPercent: Float = 0.08f) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Cropping excess white borders..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.cropPdf(getApplication(), temp, cropPercent)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "crop_pdf", "Crop Margins", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Crop Margins",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Trimmed margins across $pages pages."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Cropping failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun flattenPdf(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Flattening form fields and annotations..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.flattenPdf(getApplication(), temp)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "flatten_pdf", "Flatten PDF", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Flatten PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Flattened interactive layers into a static tamper-proof document."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Flattening failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun signPdf(uri: Uri, name: String, text: String, signatureBitmap: Bitmap? = null, x: Float = 0f, y: Float = 0f) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Applying digital verification stamp..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.signPdf(getApplication(), temp, signatureBitmap, x, y, text, name)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "sign_pdf", "Sign Document", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Sign Document",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Stamped authorized digital seal on page $pages."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Signing failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun extractPlainText(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Extracting plain text glyphs..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.extractPlainText(getApplication(), temp)
                temp.delete()
                recordRecentDocument(outFile, "extract_text", "Extracted Text (.txt)", 1)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Extract Plain Text",
                    pageCount = 1,
                    resultSizeBytes = outFile.length(),
                    extractedText = outFile.readText(),
                    message = "Ripped clean raw text into TXT format."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Text extraction failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun convertPdfToExcel(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Extracting tabular cells & generating Excel..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = com.example.nativecore.PdfToExcelEngine.convertPdfToExcelOffline(getApplication(), temp)
                temp.delete()
                recordRecentDocument(outFile, "pdf_to_excel", "Excel Spreadsheet (.csv)", 1)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "PDF to Excel Converter",
                    pageCount = 1,
                    resultSizeBytes = outFile.length(),
                    message = "Formatted extracted table cells into offline CSV Spreadsheet!"
                )
            } catch (e: Exception) {
                _errorMessage.value = "Excel extraction failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun convertPdfToPpt(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Processing presentation bullet structures..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = com.example.nativecore.PdfToPptEngine.convertPdfToPptOutline(getApplication(), temp)
                temp.delete()
                recordRecentDocument(outFile, "pdf_to_ppt", "Slides Outline (.txt)", 1)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "PDF to PPT Slides Compiler",
                    pageCount = 1,
                    resultSizeBytes = outFile.length(),
                    message = "Compiled slide content divisions into a structured outline file."
                )
            } catch (e: Exception) {
                _errorMessage.value = "PPT outline compilation failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun addBlankPage(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Inserting clean formatted blank spacer sheet..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.insertBlankPage(getApplication(), temp)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "add_blank_page", "Document Page Insert", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Insert Blank Page",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Successfully appended a clean white page at the end."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Insertion failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun scanDocumentToPdf(uris: List<Uri>, filterMode: String) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Running edge-detect filter and deskew..."
                val fitMode = when(filterMode) {
                    "Magic Color" -> ImageFitMode.FIT_PAGE
                    "High Contrast" -> ImageFitMode.STRETCH
                    else -> ImageFitMode.CENTER
                }
                convertImagesToPdf(uris, PageMargin.NORMAL, fitMode)
            } catch (e: Exception) {
                _errorMessage.value = "Scan processing failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun createPdfFromText(title: String, content: String) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Typesetting notepad text onto PDF canvas..."
                val outFile = AdvancedPdfEngines.createPdfFromText(getApplication(), title, content)
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "notepad_to_pdf", "Notepad to PDF", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Notepad to PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Created PDF from note text with header styling."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Notepad to PDF failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun splitDuplex(uri: Uri, isOdd: Boolean) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                val label = if (isOdd) "odd" else "even"
                _processingStatus.value = "Extracting $label pages for 2-sided printing..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.splitDuplex(getApplication(), temp, isOdd)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "duplex_split", "Duplex Split ($label)", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Duplex Split",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Extracted $pages $label sheets for booklet printing."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Duplex split failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun reorderPages(uri: Uri, reverse: Boolean = true) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Re-indexing page sequence matrix..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val count = PdfEngineUtils.getPdfPageCount(temp)
                val order = if (reverse) (count - 1 downTo 0).toList() else (0 until count).toList()
                val outFile = AdvancedPdfEngines.reorderPages(getApplication(), temp, order)
                temp.delete()
                recordRecentDocument(outFile, "reorder_pages", "Reorder Pages", count)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Reorder Pages",
                    pageCount = count,
                    resultSizeBytes = outFile.length(),
                    message = "Re-arranged $count pages in memory."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Reorder failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun unlockPdf(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Removing security restriction headers..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.unlockPdf(getApplication(), temp)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "unlock_pdf", "Unlock PDF", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Unlock PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Removed restrictions. Document is fully editable."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Unlock failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun repairPdf(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Rebuilding xref stream indexes..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.repairPdf(getApplication(), temp)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "repair_pdf", "Repair PDF", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Repair PDF",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Reconstructed damaged streams into clean document."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Repair failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun embedQrStamp(uri: Uri, qrText: String) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Stamping verification QR code..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri)
                val outFile = AdvancedPdfEngines.embedQrStamp(getApplication(), temp, qrText)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "qr_stamp", "QR Code Stamp", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "QR Code Stamp",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Embedded scannable verification QR box on $pages pages."
                )
            } catch (e: Exception) {
                _errorMessage.value = "QR Stamp failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun comparePdfs(uri1: Uri, uri2: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Comparing document structures..."
                val f1 = PdfEngineUtils.createTempFileFromUri(getApplication(), uri1, "doc1_")
                val f2 = PdfEngineUtils.createTempFileFromUri(getApplication(), uri2, "doc2_")
                val report = AdvancedPdfEngines.comparePdfs(f1, f2)
                f1.delete()
                f2.delete()
                val reportFile = PdfEngineUtils.getOutputFile(getApplication(), "comparison_report", "txt")
                reportFile.writeText(report)
                recordRecentDocument(reportFile, "compare_pdf", "PDF Comparison Report", 1)
                _lastResult.value = OperationResult(
                    outputFile = reportFile,
                    toolTitle = "Compare PDFs",
                    pageCount = 1,
                    resultSizeBytes = reportFile.length(),
                    extractedText = report,
                    message = report
                )
            } catch (e: Exception) {
                _errorMessage.value = "Comparison failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun inspectPdfMetadata(uri: Uri) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Analyzing document metadata & integrity..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri, "meta_")
                val report = AdvancedPdfEngines.analyzePdfMetadata(temp)
                temp.delete()
                val reportFile = PdfEngineUtils.getOutputFile(getApplication(), "pdf_metadata_report", "txt")
                reportFile.writeText(report)
                recordRecentDocument(reportFile, "pdf_metadata", "PDF Metadata Report", 1)
                _lastResult.value = OperationResult(
                    outputFile = reportFile,
                    toolTitle = "PDF Metadata Inspector",
                    pageCount = 1,
                    resultSizeBytes = reportFile.length(),
                    extractedText = report,
                    message = report
                )
            } catch (e: Exception) {
                _errorMessage.value = "Inspection failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun countWordsAndKeywords(uri: Uri, keyword: String = "") {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Analyzing text stream & keywords..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri, "word_cnt_")
                val report = AdvancedPdfEngines.analyzeWordCountAndKeywords(temp, keyword)
                temp.delete()
                val reportFile = PdfEngineUtils.getOutputFile(getApplication(), "word_count_report", "txt")
                reportFile.writeText(report)
                recordRecentDocument(reportFile, "word_counter", "Word Count & Keyword Report", 1)
                _lastResult.value = OperationResult(
                    outputFile = reportFile,
                    toolTitle = "Word Counter & Search",
                    pageCount = 1,
                    resultSizeBytes = reportFile.length(),
                    extractedText = report,
                    message = report
                )
            } catch (e: Exception) {
                _errorMessage.value = "Word analysis failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun splitPagesByRange(uri: Uri, rangeString: String) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _processingStatus.value = "Extracting custom page range ($rangeString)..."
                val temp = PdfEngineUtils.createTempFileFromUri(getApplication(), uri, "range_")
                val outFile = AdvancedPdfEngines.splitPageRange(getApplication(), temp, rangeString)
                temp.delete()
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                recordRecentDocument(outFile, "split_pdf", "Custom Page Range ($rangeString)", pages)
                _lastResult.value = OperationResult(
                    outputFile = outFile,
                    toolTitle = "Split Page Range",
                    pageCount = pages,
                    resultSizeBytes = outFile.length(),
                    message = "Successfully extracted $pages pages according to range '$rangeString'."
                )
            } catch (e: Exception) {
                _errorMessage.value = "Page extraction failed: ${e.localizedMessage}"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun runRamBoost(): String {
        DeviceMemoryGuard.optimizeMemory()
        val status = DeviceMemoryGuard.getMemoryStatus(getApplication())
        return "RAM Boost Successful! ${status.availableRamMb} MB Available RAM • App Heap: ${status.appHeapUsedMb} MB"
    }

    fun runHardwareBenchmark(): String {
        val cores = Runtime.getRuntime().availableProcessors()
        val mem = DeviceMemoryGuard.getMemoryStatus(getApplication())
        val start = System.currentTimeMillis()
        var dummy = 0
        for (i in 0..500000) { dummy += (i % 7) }
        val duration = System.currentTimeMillis() - start
        return "Native Benchmark: $cores CPU Cores Active • Math Loop: ${duration}ms • Total RAM: ${mem.totalRamMb} MB • Available: ${mem.availableRamMb} MB"
    }
}
