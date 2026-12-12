package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ToolItem
import com.example.model.ToolRegistry
import com.example.ui.DudiPdfViewModel
import com.example.ui.components.OperationResultSheet
import com.example.ui.components.PrivacyDialog
import com.example.ui.components.RemoteConfigInspectorDialog
import com.example.ui.components.SecurityStartupDialog
import com.example.ui.screens.ArticleViewerPage
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PdfViewerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ToolDetailScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.util.AppLanguage
import java.io.File

enum class AppScreen {
    SPLASH,
    HOME,
    TOOL_DETAIL,
    PDF_VIEWER,
    HISTORY,
    SETTINGS,
    USER_PROFILE,
    ARTICLE
}

class MainActivity : ComponentActivity() {
    private var incomingPdfUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)
        setContent {
            val viewModel: DudiPdfViewModel = viewModel()
            val isDarkPref by viewModel.isDarkTheme.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val useDark = isDarkPref ?: systemDark
            val appLanguage by viewModel.appLanguage.collectAsState()

            MyApplicationTheme(darkTheme = useDark) {
                MainAppContent(
                    viewModel = viewModel,
                    appLanguage = appLanguage,
                    externalPdfUri = incomingPdfUri,
                    onConsumeExternalPdfUri = { incomingPdfUri = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW && intent.data != null) {
            incomingPdfUri = intent.data
        }
    }
}

@Composable
fun MainAppContent(
    viewModel: DudiPdfViewModel,
    appLanguage: AppLanguage,
    externalPdfUri: Uri? = null,
    onConsumeExternalPdfUri: () -> Unit = {}
) {
    var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }
    var viewerReturnScreen by remember { mutableStateOf(AppScreen.HOME) }
    var viewerFile by remember { mutableStateOf<File?>(null) }
    var viewerUri by remember { mutableStateOf<Uri?>(null) }
    var activeTool by remember { mutableStateOf<ToolItem?>(null) }
    var activeArticleKey by remember { mutableStateOf("privacy") }
    var devModeUnlocked by remember { mutableStateOf(false) }

    var showRemoteConfigDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var securityUnlocked by remember { mutableStateOf(false) }

    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val remoteConfig by viewModel.remoteConfig.collectAsState()
    val recentDocs by viewModel.recentDocuments.collectAsState()
    val lastResult by viewModel.lastResult.collectAsState()
    val previewFile by viewModel.previewFile.collectAsState()

    LaunchedEffect(externalPdfUri) {
        if (externalPdfUri != null) {
            viewerReturnScreen = if (currentScreen == AppScreen.SPLASH || currentScreen == AppScreen.PDF_VIEWER) AppScreen.HOME else currentScreen
            viewerFile = null
            viewerUri = externalPdfUri
            currentScreen = AppScreen.PDF_VIEWER
            onConsumeExternalPdfUri()
        }
    }

    LaunchedEffect(previewFile) {
        val file = previewFile
        if (file != null) {
            viewerReturnScreen = if (currentScreen == AppScreen.SPLASH || currentScreen == AppScreen.PDF_VIEWER) AppScreen.HOME else currentScreen
            viewerUri = null
            viewerFile = file
            viewModel.clearResult()
            viewModel.closeViewer()
            currentScreen = AppScreen.PDF_VIEWER
        }
    }

    val isLockEnabled by viewModel.isAppLockEnabled.collectAsState()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (currentScreen) {
                AppScreen.SPLASH -> {
                    SplashScreen(
                        onSplashFinished = {
                            currentScreen = AppScreen.HOME
                        }
                    )
                }

                AppScreen.HOME -> {
                    HomeScreen(
                        searchQuery = searchQuery,
                        onSearchChange = { viewModel.setSearchQuery(it) },
                        selectedCategory = selectedCategory,
                        onSelectCategory = { viewModel.setSelectedCategory(it) },
                        remoteConfig = remoteConfig,
                        historyCount = recentDocs.size,
                        onSelectTool = { tool ->
                            if (tool.id == "pdf_viewer_native") {
                                viewerReturnScreen = AppScreen.HOME
                                viewerFile = null
                                viewerUri = null
                                currentScreen = AppScreen.PDF_VIEWER
                            } else {
                                activeTool = tool
                                viewModel.selectTool(tool)
                                currentScreen = AppScreen.TOOL_DETAIL
                            }
                        },
                        onOpenRemoteConfig = { showRemoteConfigDialog = true },
                        onOpenHistory = { currentScreen = AppScreen.HISTORY },
                        onOpenPrivacy = { showPrivacyDialog = true },
                        onOpenProfile = { currentScreen = AppScreen.USER_PROFILE },
                        onOpenArticle = { key ->
                            activeArticleKey = key
                            currentScreen = AppScreen.ARTICLE
                        },
                        devModeUnlocked = devModeUnlocked,
                        onDevModeChanged = { devModeUnlocked = it },
                        language = appLanguage
                    )
                }

                AppScreen.PDF_VIEWER -> {
                    PdfViewerScreen(
                        initialFile = viewerFile,
                        initialUri = viewerUri,
                        recentDocuments = recentDocs,
                        onBack = {
                            viewerFile = null
                            viewerUri = null
                            currentScreen = viewerReturnScreen
                        },
                        onOpenInEditor = { _ ->
                            val editorTool = ToolRegistry.getToolById("pdf_full_editor")
                            if (editorTool != null) {
                                viewerFile = null
                                viewerUri = null
                                activeTool = editorTool
                                viewModel.selectTool(editorTool)
                                currentScreen = AppScreen.TOOL_DETAIL
                            }
                        },
                        onSignedPdfCreated = { file, pages ->
                            viewModel.recordRecentDocument(
                                file = file,
                                toolId = "green_tick_sign",
                                toolName = "Green Tick Sign ✓",
                                pageCount = pages
                            )
                        }
                    )
                }

                AppScreen.TOOL_DETAIL -> {
                    BackHandler {
                        viewModel.selectTool(null)
                        activeTool = null
                        currentScreen = AppScreen.HOME
                    }
                    activeTool?.let { tool ->
                        ToolDetailScreen(
                            tool = tool,
                            viewModel = viewModel,
                            onBack = {
                                viewModel.selectTool(null)
                                activeTool = null
                                currentScreen = AppScreen.HOME
                            }
                        )
                    } ?: run {
                        currentScreen = AppScreen.HOME
                    }
                }

                AppScreen.HISTORY -> {
                    BackHandler { currentScreen = AppScreen.HOME }
                    HistoryScreen(
                        documents = recentDocs,
                        onBack = { currentScreen = AppScreen.HOME },
                        onOpenFile = { file -> viewModel.openFileInViewer(file) },
                        onDeleteDoc = { doc -> viewModel.deleteRecentDocument(doc) }
                    )
                }

                AppScreen.SETTINGS -> {
                    BackHandler { currentScreen = AppScreen.HOME }
                    SettingsScreen(
                        viewModel = viewModel,
                        onOpenArticle = { key ->
                            activeArticleKey = key
                            currentScreen = AppScreen.ARTICLE
                        },
                        onBack = { currentScreen = AppScreen.HOME }
                    )
                }

                AppScreen.USER_PROFILE -> {
                    val bytes = recentDocs.sumOf { it.fileSizeBytes }
                    BackHandler { currentScreen = AppScreen.HOME }
                    UserProfileScreen(
                        operationsCount = recentDocs.size,
                        bytesProcessed = bytes,
                        isDarkTheme = viewModel.isDarkTheme.collectAsState().value ?: false,
                        onToggleDarkTheme = { viewModel.setDarkTheme(it) },
                        appLanguage = appLanguage,
                        onChangeLanguage = { viewModel.setAppLanguage(it) },
                        onTriggerRamBoost = { viewModel.runRamBoost() },
                        onBack = { currentScreen = AppScreen.HOME }
                    )
                }

                AppScreen.ARTICLE -> {
                    BackHandler { currentScreen = AppScreen.HOME }
                    ArticleViewerPage(
                        articleKey = activeArticleKey,
                        onBack = { currentScreen = AppScreen.HOME }
                    )
                }
            }

            // Security Lock Gate on Startup
            if (isLockEnabled && !securityUnlocked && currentScreen != AppScreen.SPLASH) {
                SecurityStartupDialog(
                    viewModel = viewModel,
                    onSecurityPassed = { securityUnlocked = true }
                )
            }

            // Operation Result Bottom Sheet / Dialog
            lastResult?.let { result ->
                OperationResultSheet(
                    result = result,
                    onViewInViewer = {
                        viewModel.openFileInViewer(result.outputFile)
                    },
                    onDismiss = { viewModel.clearResult() }
                )
            }

            // Remote Config Inspector Dialog
            if (showRemoteConfigDialog) {
                RemoteConfigInspectorDialog(
                    config = remoteConfig,
                    onSyncFromCloud = { onFinished ->
                        viewModel.refreshRemoteConfig(onFinished)
                    },
                    onApplyOverride = { ann, banner, prov, bAd, iAd, mon, show, btn ->
                        viewModel.saveRemoteConfigOverride(ann, banner, prov, bAd, iAd, mon, show, btn)
                    },
                    onDismiss = { showRemoteConfigDialog = false }
                )
            }

            // Privacy Dialog
            if (showPrivacyDialog) {
                PrivacyDialog(
                    onDismiss = { showPrivacyDialog = false }
                )
            }
        }
    }
}
