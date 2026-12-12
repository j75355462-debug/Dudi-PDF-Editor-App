package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RemoteConfigData
import com.example.model.ToolCategory
import com.example.model.ToolItem
import com.example.model.ToolRegistry
import com.example.nativecore.DeviceMemoryGuard
import com.example.ui.components.DudiHeader
import com.example.ui.components.RemoteConfigBanner
import com.example.ui.components.ToolCard
import com.example.ui.components.AdMobBannerAd
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import com.example.ui.components.bouncyTouch
import com.example.ui.components.magicalGlowBorder
import com.example.ui.components.shimmerEffect
import com.example.ui.theme.DudiRedBorder
import com.example.ui.theme.DudiRedContainer
import com.example.ui.theme.DudiRedPrimary

data class LegalLink(
    val title: String,
    val url: String,
    val icon: ImageVector,
    val testTag: String,
    val articleKey: String? = null
)

@Composable
fun HomeScreen(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: ToolCategory,
    onSelectCategory: (ToolCategory) -> Unit,
    remoteConfig: RemoteConfigData,
    historyCount: Int,
    onSelectTool: (ToolItem) -> Unit,
    onOpenRemoteConfig: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenArticle: (String) -> Unit,
    devModeUnlocked: Boolean,
    onDevModeChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    language: com.example.util.AppLanguage = com.example.util.AppLanguage.EN
) {
    val context = LocalContext.current
    val allTools = ToolRegistry.TOOLS

    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open link: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    val legalLinks = listOf(
        LegalLink("Privacy Policy", "https://dudipdfeditor.in", Icons.Default.Policy, "link_privacy_policy", "privacy"),
        LegalLink("FAQ Support", "https://dudipdfeditor.in", Icons.Default.HelpOutline, "link_faq_support", "faq"),
        LegalLink("Our Products", "https://dudipdfeditor.in", Icons.Default.Description, "link_our_products", "products"),
        LegalLink("Terms of Service", "https://dudipdfeditor.in", Icons.Default.Gavel, "link_terms_service", "terms"),
        LegalLink("Contact Us", "https://dudipdfeditor.in", Icons.Default.Email, "link_contact_us", "contact"),
        LegalLink("Disclaimer", "https://dudipdfeditor.in", Icons.Default.Info, "link_disclaimer", "disclaimer"),
        LegalLink("How to Use", "https://dudipdfeditor.in", Icons.Default.MenuBook, "link_how_to_use", "how_to_use"),
        LegalLink("Blogs & Guides", "https://dudipdfeditor.in", Icons.Default.Article, "link_blogs_guides", "blogs")
    )

    // Filter by search query, category, and remote config disabled tools
    val filteredTools = allTools.filter { tool ->
        val matchesCategory = (selectedCategory == ToolCategory.ALL || tool.category == selectedCategory)
        val matchesSearch = searchQuery.isBlank() ||
                tool.title.contains(searchQuery, ignoreCase = true) ||
                tool.shortDesc.contains(searchQuery, ignoreCase = true) ||
                tool.technicalNote.contains(searchQuery, ignoreCase = true)
        val isNotDisabledByCloud = !remoteConfig.disabledTools.contains(tool.id)

        matchesCategory && matchesSearch && isNotDisabledByCloud
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Top Bar & Official Branding
        DudiHeader(
            onOpenRemoteConfig = onOpenRemoteConfig,
            onOpenHistory = onOpenHistory,
            onOpenPrivacy = onOpenPrivacy,
            onOpenProfile = onOpenProfile,
            historyCount = historyCount,
            isCloudSynced = remoteConfig.isCloudConnected,
            devModeUnlocked = devModeUnlocked,
            onDevModeChanged = onDevModeChanged
        )

        // Unified Premium Feature & Security Banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DudiRedPrimary),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Dudi PDF Editor", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Max Secure • High Speed • Native Processing", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
            }
        }

        // Automatic AdMob Banner Ad (Enabled by Remote Config "show_ad" variable)
        if (remoteConfig.showAd) {
            AdMobBannerAd(
                adUnitId = remoteConfig.adBannerUnitId,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        // Main Content Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {

            // 1. Hero Banner featuring Official Luxury 3D Logo & Branding
            item(span = { GridItemSpan(2) }) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFFEF2F2),
                                        Color(0xFFFFFFFF)
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = remoteConfig.buttonText,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = Color(0xFFFEF3C7),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "PRO",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFFB45309),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "dudipdfeditor.in • Secure Private Platform",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF475569)
                                )
                            }
                        }
                    }
                }
            }

            // 1.5. USER REQUEST HIGHLIGHT #1: MAGIC BACKGROUND REMOVER (Appears clean and prominent at top)
            item(span = { GridItemSpan(2) }) {
                val bgRemoverTool = allTools.firstOrNull { it.id == "bg_remover" }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .magicalGlowBorder(
                            colors = listOf(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFEC4899), Color(0xFF38BDF8)),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .bouncyTouch(
                            onClick = {
                                bgRemoverTool?.let(onSelectTool)
                            }
                        )
                        .testTag("btn_hero_bg_remover")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF0F172A),
                                        Color(0xFF1E293B),
                                        Color(0xFF0C4A6E)
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Static Celestial Orb Icon Asset
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.magic_orb_glow),
                                    contentDescription = "Magic Cutout",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = Color(0xFF0284C7).copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "✨ 100% OFFLINE CUTOUT",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF38BDF8),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = com.example.util.Localization.t(
                                        language,
                                        "Magic Background Remover",
                                        "जादुई बैकग्राउंड रिमूवर",
                                        "Удаление Фона (Magic)"
                                    ),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.5.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = com.example.util.Localization.t(
                                        language,
                                        "Remove photo BG in 1-tap with HD PNG download!",
                                        "फोटो का बैकग्राउंड 1-क्लिक में हटाएं और पारदर्शी PNG डाउनलोड करें!",
                                        "Удаление фона фото в один клик с прозрачностью!"
                                    ),
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF94A3B8),
                                    maxLines = 2
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open",
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // 1.6. SECONDARY HERO CARD: VISUAL PDF & TEXT EDITOR
            item(span = { GridItemSpan(2) }) {
                val editorTool = allTools.firstOrNull { it.id == "pdf_full_editor" }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyTouch(onClick = { editorTool?.let(onSelectTool) })
                        .testTag("btn_hero_pdf_full_editor")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("✍️", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Visual PDF & Text Editor", fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color.White)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Edit existing text, add custom text, whiteout & move elements freely!", fontSize = 11.sp, color = Color(0xFF6EE7B7))
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open",
                            tint = Color(0xFF6EE7B7),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 1.7. CORE PDF READER & VIEWER HERO CARD
            item(span = { GridItemSpan(2) }) {
                val viewerTool = allTools.firstOrNull { it.id == "pdf_viewer_native" }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
                        .bouncyTouch(onClick = { viewerTool?.let(onSelectTool) })
                        .testTag("btn_hero_pdf_viewer")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(DudiRedPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "Open PDF Reader",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = com.example.util.Localization.t(
                                    language,
                                    "Open & Read Local PDF",
                                    "लोकल पीडीएफ खोलें और पढ़ें",
                                    "Открыть и Читать PDF"
                                ),
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Zoom, page thumbnails, swipe/scroll, night mode, print & share",
                                fontSize = 11.sp,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 2. PRIMARY HERO ACTION: SMART DOCUMENT SCANNER (#1 User Priority Quick Scan Button)
            item(span = { GridItemSpan(2) }) {
                val scannerTool = allTools.firstOrNull { it.id == "edge_scanner" }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .magicalGlowBorder(
                            colors = listOf(Color(0xFFE5322D), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFFE5322D)),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .bouncyTouch(
                            onClick = {
                                scannerTool?.let(onSelectTool)
                            }
                        )
                        .testTag("btn_hero_smart_scanner")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    listOf(
                                        Color(0xFFFEF2F2),
                                        Color(0xFFFFF1F2)
                                    )
                                )
                            )
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = com.example.util.Localization.t(
                                language,
                                "Smart Document Camera Scanner",
                                "स्मार्ट दस्तावेज़ कैमरा स्कैनर",
                                "Умный Сканер Документов"
                            ),
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            color = Color(0xFF1E293B)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = com.example.util.Localization.t(
                                language,
                                "Instant camera capture with auto-crop & enhancement",
                                "कैमरा से स्पष्ट दस्तावेज़ तुरंत स्कैन करें",
                                "Мгновенное сканирование документов камерой"
                            ),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFDC2626)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Large Centered Beautiful Camera Icon Button
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626))
                                .border(3.dp, Color.White, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Open Scanner",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = com.example.util.Localization.t(
                                language,
                                "Auto Edge Crop • Magic Color • 1-Tap PDF",
                                "ऑटो एज क्रॉप • मैजिक रंग • १-टैप पीडीएफ",
                                "Автообрезка • Улучшение цвета • 1-Тап PDF"
                            ),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }

            // 3. (REMOVED)

            // 4. Search Field
            item(span = { GridItemSpan(2) }) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = com.example.util.Localization.t(
                                language,
                                "Search all Dudi PDF tools...",
                                "सभी ३७ टूल्स खोजें...",
                                "Поиск инструментов PDF..."
                            ),
                            fontSize = 13.5.sp,
                            color = Color(0xFF94A3B8)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = DudiRedPrimary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color(0xFF64748B))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DudiRedPrimary,
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_search_tools")
                )
            }

            // 5. Category Filter Chips (Support for all categories)
            item(span = { GridItemSpan(2) }) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    ToolCategory.entries.forEach { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                val count = when (category) {
                                    ToolCategory.ALL -> allTools.size
                                    else -> allTools.count { it.category == category }
                                }
                                Text(
                                    text = "${category.getLocalizedTitle(language)} ($count)",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DudiRedContainer,
                                selectedLabelColor = DudiRedPrimary,
                                containerColor = Color.White,
                                labelColor = Color(0xFF475569)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                selectedBorderColor = DudiRedPrimary,
                                borderColor = Color(0xFFE2E8F0)
                            ),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("filter_chip_${category.name.lowercase()}")
                        )
                    }
                }
            }

            // 6. Section Heading
            item(span = { GridItemSpan(2) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    Text(
                        text = "32 Native PDF Tools & Utilities",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${filteredTools.size} available",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 7. Tool Cards Grid (Shows all 37 Tools)
            items(filteredTools, key = { it.id }) { tool ->
                ToolCard(
                    tool = tool,
                    onClick = { onSelectTool(tool) },
                    language = language
                )
            }

            // 8. Premium Feature & Security Banner (Repositioned)
            item(span = { GridItemSpan(2) }) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DudiRedPrimary),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Dudi PDF Editor", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("100% Secure • Max Speed • Native Processing", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }

            // 9. LEGAL COMPLIANCE FOOTER SECTION (8 Native Link Buttons)
            item(span = { GridItemSpan(2) }) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .border(1.5.dp, DudiRedBorder, RoundedCornerShape(14.dp))
                        .testTag("section_legal_compliance_footer")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(DudiRedContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Gavel,
                                    contentDescription = null,
                                    tint = DudiRedPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Official Platform & Legal Compliance",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = "dudipdfeditor.in — Safe, Compliant & Certified",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Clean 2-Column Grid for the 8 Buttons
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            legalLinks.chunked(2).forEach { rowLinks ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    rowLinks.forEach { link ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color.White,
                                            border = androidx.compose.foundation.BorderStroke(1.dp, DudiRedBorder),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    if (link.articleKey != null) {
                                                        onOpenArticle(link.articleKey)
                                                    } else {
                                                        openUrl(link.url)
                                                    }
                                                }
                                                .testTag(link.testTag)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                ) {
                                                    Icon(
                                                        imageVector = link.icon,
                                                        contentDescription = null,
                                                        tint = DudiRedPrimary,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = link.title,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFF1E293B),
                                                        maxLines = 1
                                                    )
                                                }

                                                Icon(
                                                    imageVector = Icons.Default.OpenInBrowser,
                                                    contentDescription = "Open in browser",
                                                    tint = DudiRedPrimary.copy(alpha = 0.6f),
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }
                                    // Balance odd row if necessary
                                    if (rowLinks.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Dudi PDF Editor All Rights Reserved 2026",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DudiRedPrimary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "100% Secure • Safe & Compliant Private PDF Architecture",
                            fontSize = 10.sp,
                            color = Color(0xFF94A3B8),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
