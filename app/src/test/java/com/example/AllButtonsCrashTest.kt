package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.model.ToolCategory
import com.example.model.ToolItem
import com.example.model.ToolRegistry
import com.example.nativecore.SamplePdfGenerator
import com.example.ui.DudiPdfViewModel
import com.example.ui.screens.ArticleViewerPage
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PdfViewerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolDetailScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.util.AppLanguage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AllButtonsCrashTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    @Test
    fun homeScreen_header_and_hero_buttons_do_not_crash() {
        val context = appContext()
        val viewModel = DudiPdfViewModel(context)
        var selectedToolId: String? = null

        composeRule.setContent {
            MyApplicationTheme {
                HomeScreen(
                    searchQuery = "",
                    onSearchChange = {},
                    selectedCategory = ToolCategory.ALL,
                    onSelectCategory = {},
                    remoteConfig = viewModel.remoteConfig.value,
                    historyCount = 0,
                    onSelectTool = { selectedToolId = it.id },
                    onOpenRemoteConfig = {},
                    onOpenHistory = {},
                    onOpenPrivacy = {},
                    onOpenProfile = {},
                    onOpenArticle = {},
                    devModeUnlocked = false,
                    onDevModeChanged = {},
                    language = AppLanguage.EN
                )
            }
        }
        composeRule.waitForIdle()

        // Header buttons
        composeRule.onNodeWithTag("btn_header_donate").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_header_profile").performClick()
        composeRule.waitForIdle()

        // Hero cards
        composeRule.onNodeWithTag("btn_hero_bg_remover").performScrollTo().performClick()
        composeRule.waitForIdle()
        assert(selectedToolId == "bg_remover")

        composeRule.onNodeWithTag("btn_hero_pdf_full_editor").performScrollTo().performClick()
        composeRule.waitForIdle()
        assert(selectedToolId == "pdf_full_editor")

        composeRule.onNodeWithTag("btn_hero_pdf_viewer").performScrollTo().performClick()
        composeRule.waitForIdle()
        assert(selectedToolId == "pdf_viewer_native")

        composeRule.onNodeWithTag("btn_hero_smart_scanner").performScrollTo().performClick()
        composeRule.waitForIdle()
        assert(selectedToolId == "edge_scanner")

        // Filter chips
        ToolCategory.entries.forEach { cat ->
            composeRule.onNodeWithTag("filter_chip_${cat.name.lowercase()}").performScrollTo().performClick()
            composeRule.waitForIdle()
        }
    }

    @Test
    fun allTools_in_toolDetailScreen_render_and_sample_clicks_do_not_crash() {
        val context = appContext()
        val viewModel = DudiPdfViewModel(context)
        var activeTool by mutableStateOf<ToolItem>(ToolRegistry.TOOLS.first())

        composeRule.setContent {
            MyApplicationTheme {
                ToolDetailScreen(
                    tool = activeTool,
                    viewModel = viewModel,
                    onBack = {}
                )
            }
        }

        for (tool in ToolRegistry.TOOLS) {
            composeRule.runOnUiThread {
                activeTool = tool
            }
            composeRule.waitForIdle()

            // Load Sample button is present on ToolDetailScreen
            val sampleNodes = composeRule.onAllNodesWithTag("btn_load_sample_doc").fetchSemanticsNodes()
            if (sampleNodes.isNotEmpty()) {
                composeRule.onNodeWithTag("btn_load_sample_doc").performScrollTo().performClick()
                composeRule.waitForIdle()
            }
        }
    }

    @Test
    fun pdfViewer_and_secondary_screens_do_not_crash() {
        val context = appContext()
        val viewModel = DudiPdfViewModel(context)
        val sampleUri = SamplePdfGenerator.createSamplePdf(context, "Robo_Sample.pdf", 2)
        var screenKey by mutableStateOf("viewer")

        composeRule.setContent {
            MyApplicationTheme {
                when (screenKey) {
                    "viewer" -> PdfViewerScreen(
                        initialUri = sampleUri,
                        recentDocuments = emptyList(),
                        onBack = {}
                    )
                    "history" -> HistoryScreen(
                        documents = emptyList(),
                        onBack = {},
                        onOpenFile = {},
                        onDeleteDoc = {}
                    )
                    "settings" -> SettingsScreen(
                        viewModel = viewModel,
                        onOpenArticle = {},
                        onBack = {}
                    )
                    "profile" -> UserProfileScreen(
                        operationsCount = 1,
                        bytesProcessed = 1024L,
                        isDarkTheme = false,
                        onToggleDarkTheme = {},
                        appLanguage = AppLanguage.EN,
                        onChangeLanguage = {},
                        onTriggerRamBoost = {},
                        onBack = {}
                    )
                    else -> ArticleViewerPage(articleKey = screenKey, onBack = {})
                }
            }
        }

        listOf("viewer", "history", "settings", "profile", "privacy", "faq", "products", "contact").forEach { key ->
            composeRule.runOnUiThread {
                screenKey = key
            }
            composeRule.waitForIdle()
        }
    }
}
