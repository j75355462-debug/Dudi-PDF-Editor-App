package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RecentDocument
import com.example.nativecore.FileExportHelper
import com.example.nativecore.PdfDocumentSession
import com.example.nativecore.PdfEngineUtils
import com.example.nativecore.PdfViewerEngine
import com.example.nativecore.SamplePdfGenerator
import com.example.ui.theme.DudiRedBorder
import com.example.ui.theme.DudiRedContainer
import com.example.ui.theme.DudiRedPrimary
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class PdfReadLayoutMode {
    CONTINUOUS_SCROLL,
    SINGLE_PAGE_SWIPE
}

@Composable
fun PdfViewerScreen(
    initialFile: File? = null,
    initialUri: Uri? = null,
    recentDocuments: List<RecentDocument> = emptyList(),
    onBack: () -> Unit,
    onOpenInEditor: ((Uri) -> Unit)? = null,
    onSignedPdfCreated: ((File, Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    var activeFile by remember(initialFile) { mutableStateOf(initialFile) }
    var activeDisplayName by remember(initialFile) { mutableStateOf(initialFile?.name ?: "") }
    var session by remember { mutableStateOf<PdfDocumentSession?>(null) }
    var isOpeningFile by remember { mutableStateOf(false) }
    var openError by remember { mutableStateOf<String?>(null) }

    var currentPageIndex by remember { mutableIntStateOf(0) }
    var pendingRestorePage by remember { mutableIntStateOf(0) }
    var layoutMode by remember { mutableStateOf(PdfReadLayoutMode.CONTINUOUS_SCROLL) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    var isNightFilter by remember { mutableStateOf(false) }
    var keepScreenOn by remember { mutableStateOf(true) }
    var showControls by remember { mutableStateOf(true) }
    var showThumbnailStrip by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showGoToPageDialog by remember { mutableStateOf(false) }
    var showDocInfoDialog by remember { mutableStateOf(false) }

    // Generate Sign (Green Tick ONLY Watermark) state
    var isGenerateSignMode by remember { mutableStateOf(false) }
    var isStampingTick by remember { mutableStateOf(false) }
    var tickXPercent by remember { mutableFloatStateOf(0.76f) }
    var tickYPercent by remember { mutableFloatStateOf(0.80f) }
    var tickSizePercent by remember { mutableFloatStateOf(0.14f) }
    var tickOpacity by remember { mutableFloatStateOf(0.88f) }

    // Keep screen on toggle while reading
    DisposableEffect(keepScreenOn, activeFile) {
        view.keepScreenOn = keepScreenOn && activeFile != null
        onDispose {
            view.keepScreenOn = false
        }
    }

    // Cleanup PdfRenderer session when file changes or screen exits
    DisposableEffect(session) {
        val currentSession = session
        onDispose {
            currentSession?.close()
        }
    }

    fun resetZoom() {
        zoomScale = 1f
        panX = 0f
        panY = 0f
    }

    fun loadLocalUri(uri: Uri) {
        scope.launch {
            isOpeningFile = true
            openError = null
            try {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                }
                val (copiedFile, displayName) = PdfViewerEngine.copyUriToViewerCache(context, uri)
                pendingRestorePage = 0
                activeDisplayName = displayName
                activeFile = copiedFile
                currentPageIndex = 0
                resetZoom()
            } catch (e: Exception) {
                openError = e.localizedMessage ?: "Failed to open selected PDF file."
            } finally {
                isOpeningFile = false
            }
        }
    }

    // Handle initial Uri if provided (e.g. external ACTION_VIEW)
    LaunchedEffect(initialUri) {
        if (initialUri != null) {
            loadLocalUri(initialUri)
        }
    }

    // Open PdfDocumentSession whenever activeFile updates
    LaunchedEffect(activeFile) {
        val file = activeFile
        session?.close()
        session = null
        if (file != null) {
            isOpeningFile = true
            openError = null
            val result = PdfDocumentSession.open(file)
            result.onSuccess { opened ->
                session = opened
                resetZoom()
            }.onFailure { err ->
                openError = err.localizedMessage ?: "Unable to open PDF document."
            }
            isOpeningFile = false
        }
    }

    val openPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            loadLocalUri(uri)
        }
    }

    val listState = rememberLazyListState()
    val totalPages = session?.pageCount ?: 0
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { totalPages.coerceAtLeast(1) }
    )

    LaunchedEffect(session) {
        val opened = session
        if (opened != null && opened.pageCount > 0) {
            val targetPage = pendingRestorePage.coerceIn(0, opened.pageCount - 1)
            currentPageIndex = targetPage
            if (targetPage > 0) {
                if (layoutMode == PdfReadLayoutMode.CONTINUOUS_SCROLL) {
                    listState.scrollToItem(targetPage)
                } else {
                    pagerState.scrollToPage(targetPage)
                }
            }
            pendingRestorePage = 0
        }
    }

    // Sync currentPageIndex when scrolling in Continuous mode
    val visibleScrollPage by remember {
        derivedStateOf { listState.firstVisibleItemIndex }
    }
    LaunchedEffect(visibleScrollPage, layoutMode, totalPages) {
        if (layoutMode == PdfReadLayoutMode.CONTINUOUS_SCROLL && totalPages > 0) {
            currentPageIndex = visibleScrollPage.coerceIn(0, totalPages - 1)
        }
    }

    // Sync currentPageIndex when swiping in Pager mode
    LaunchedEffect(pagerState.currentPage, layoutMode, totalPages) {
        if (layoutMode == PdfReadLayoutMode.SINGLE_PAGE_SWIPE && totalPages > 0) {
            currentPageIndex = pagerState.currentPage.coerceIn(0, totalPages - 1)
        }
    }

    fun jumpToPage(targetIndex: Int) {
        if (totalPages <= 0) return
        val clamped = targetIndex.coerceIn(0, totalPages - 1)
        currentPageIndex = clamped
        scope.launch {
            if (layoutMode == PdfReadLayoutMode.CONTINUOUS_SCROLL) {
                listState.animateScrollToItem(clamped)
            } else {
                pagerState.animateScrollToPage(clamped)
            }
        }
    }

    BackHandler {
        if (isGenerateSignMode) {
            isGenerateSignMode = false
        } else if (zoomScale > 1.05f) {
            resetZoom()
        } else if (!showControls && activeFile != null) {
            showControls = true
        } else {
            onBack()
        }
    }

    val nightColorFilter = remember(isNightFilter) {
        if (!isNightFilter) null
        else {
            // Invert RGB while keeping contrast readable for night reading
            val invertMatrix = ColorMatrix(
                floatArrayOf(
                    -0.9f, 0f, 0f, 0f, 235f,
                    0f, -0.9f, 0f, 0f, 235f,
                    0f, 0f, -0.88f, 0f, 228f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            ColorFilter.colorMatrix(invertMatrix)
        }
    }

    val canvasBackground = if (isNightFilter) Color(0xFF0B1120) else Color(0xFF1E293B)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (activeFile == null) MaterialTheme.colorScheme.background else canvasBackground)
    ) {
        if (activeFile == null && !isOpeningFile) {
            // --- LANDING STATE: BROWSE LOCAL PDF + RECENT DOCUMENTS + SAMPLE ---
            PdfReaderLandingView(
                recentDocuments = recentDocuments.filter {
                    it.fileName.endsWith(".pdf", ignoreCase = true) && File(it.filePath).exists()
                },
                errorMsg = openError,
                onBack = onBack,
                onBrowsePdf = {
                    try {
                        openPdfLauncher.launch(arrayOf("application/pdf"))
                    } catch (e: Exception) {
                        Toast.makeText(context, "File picker unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                },
                onOpenRecentFile = { doc ->
                    val f = File(doc.filePath)
                    if (f.exists()) {
                        activeDisplayName = doc.fileName
                        activeFile = f
                    } else {
                        Toast.makeText(context, "File no longer exists on device.", Toast.LENGTH_SHORT).show()
                    }
                },
                onOpenSample = {
                    try {
                        val sampleUri = SamplePdfGenerator.createSamplePdf(context, "Dudi_Reader_Guide.pdf", 4)
                        loadLocalUri(sampleUri)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Unable to create sample PDF: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        } else {
            // --- ACTIVE DOCUMENT READING VIEWPORT ---
            val activeSession = session
            val loadedFile = activeFile

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isOpeningFile -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = DudiRedPrimary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Rendering PDF pages locally...",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    openError != null -> {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                                .widthIn(max = 460.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = DudiRedPrimary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Cannot Open PDF",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = openError ?: "Unsupported or encrypted PDF.",
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(onClick = {
                                        activeFile = null
                                        openError = null
                                    }) {
                                        Text("Back")
                                    }
                                    Button(
                                        onClick = {
                                            try {
                                                openPdfLauncher.launch(arrayOf("application/pdf"))
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "File picker unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary)
                                    ) {
                                        Text("Choose Another")
                                    }
                                }
                            }
                        }
                    }

                    activeSession != null && totalPages > 0 -> {
                        val animatedScale by animateFloatAsState(
                            targetValue = zoomScale,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "PdfZoomScale"
                        )

                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(totalPages) {
                                    detectTapGestures(
                                        onDoubleTap = {
                                            if (zoomScale > 1.25f) {
                                                resetZoom()
                                            } else {
                                                zoomScale = 2.2f
                                            }
                                        },
                                        onTap = {
                                            showControls = !showControls
                                        }
                                    )
                                }
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        do {
                                            val event = awaitPointerEvent()
                                            val pointerCount = event.changes.count { it.pressed }
                                            if (pointerCount > 1 || zoomScale > 1.02f) {
                                                val zoomFactor = event.calculateZoom()
                                                val panDelta = event.calculatePan()

                                                if (pointerCount > 1 || zoomFactor != 1f) {
                                                    val newScale = (zoomScale * zoomFactor).coerceIn(1f, 4.5f)
                                                    zoomScale = newScale
                                                    if (newScale <= 1.02f) {
                                                        panX = 0f
                                                        panY = 0f
                                                    }
                                                }

                                                if (zoomScale > 1.02f) {
                                                    val maxPanX = (size.width * (zoomScale - 1f)) / 2f
                                                    val maxPanY = (size.height * (zoomScale - 1f)) / 2f
                                                    panX = (panX + panDelta.x).coerceIn(-maxPanX, maxPanX)
                                                    panY = (panY + panDelta.y).coerceIn(-maxPanY, maxPanY)
                                                    event.changes.forEach {
                                                        if (it.positionChanged()) it.consume()
                                                    }
                                                } else if (pointerCount > 1) {
                                                    event.changes.forEach {
                                                        if (it.positionChanged()) it.consume()
                                                    }
                                                }
                                            }
                                        } while (event.changes.any { it.pressed })
                                    }
                                }
                        ) {
                            val renderWidthPx = if (zoomScale > 1.8f) 1650 else 1150
                            val viewportModifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = animatedScale
                                    scaleY = animatedScale
                                    translationX = panX
                                    translationY = panY
                                }

                            if (layoutMode == PdfReadLayoutMode.CONTINUOUS_SCROLL) {
                                LazyColumn(
                                    state = listState,
                                    userScrollEnabled = zoomScale <= 1.05f,
                                    contentPadding = PaddingValues(
                                        top = 74.dp,
                                        bottom = if (showThumbnailStrip) 190.dp else 130.dp,
                                        start = 10.dp,
                                        end = 10.dp
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = viewportModifier
                                ) {
                                    items(
                                        count = totalPages,
                                        key = { idx -> "${loadedFile?.absolutePath}_$idx" }
                                    ) { pageIdx ->
                                        PdfRenderedPageCard(
                                            session = activeSession,
                                            pageIndex = pageIdx,
                                            totalPages = totalPages,
                                            targetWidth = renderWidthPx,
                                            colorFilter = nightColorFilter,
                                            isNightFilter = isNightFilter
                                        )
                                    }
                                }
                            } else {
                                HorizontalPager(
                                    state = pagerState,
                                    userScrollEnabled = zoomScale <= 1.05f,
                                    contentPadding = PaddingValues(
                                        top = 72.dp,
                                        bottom = if (showThumbnailStrip) 186.dp else 124.dp,
                                        start = 12.dp,
                                        end = 12.dp
                                    ),
                                    pageSpacing = 12.dp,
                                    modifier = viewportModifier
                                ) { pageIdx ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        PdfRenderedPageCard(
                                            session = activeSession,
                                            pageIndex = pageIdx,
                                            totalPages = totalPages,
                                            targetWidth = renderWidthPx,
                                            colorFilter = nightColorFilter,
                                            isNightFilter = isNightFilter
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Subtle Floating Page Pill when HUD is hidden (Immersive Reading)
                AnimatedVisibility(
                    visible = !showControls && totalPages > 0,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp)
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.68f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.clickable { showControls = true }
                    ) {
                        Text(
                            text = "Page ${currentPageIndex + 1} / $totalPages • ${(zoomScale * 100).roundToInt()}%",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                // --- TOP APP BAR HUD ---
                AnimatedVisibility(
                    visible = showControls,
                    enter = slideInVertically { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut(),
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        tonalElevation = 3.dp,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_pdf_viewer_back")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activeDisplayName.ifBlank { loadedFile?.name ?: "PDF Document" },
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = buildString {
                                            loadedFile?.let {
                                                append(PdfEngineUtils.formatFileSize(it.length()))
                                                append(" • ")
                                            }
                                            if (totalPages > 0) {
                                                append("Page ${currentPageIndex + 1} of $totalPages")
                                            } else {
                                                append("Loading...")
                                            }
                                        },
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Open another PDF
                                IconButton(
                                    onClick = {
                                        try {
                                            openPdfLauncher.launch(arrayOf("application/pdf"))
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "File picker unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_viewer_open_pdf")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FolderOpen,
                                        contentDescription = stringResource(R.string.pdf_viewer_open_other),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                // Share PDF
                                if (loadedFile != null) {
                                    IconButton(
                                        onClick = {
                                            if (!PdfViewerEngine.sharePdfFile(context, loadedFile)) {
                                                Toast.makeText(context, "Unable to share this PDF.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("btn_viewer_share")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = stringResource(R.string.pdf_viewer_share),
                                            tint = DudiRedPrimary
                                        )
                                    }
                                }

                                // More Actions Menu
                                Box {
                                    IconButton(
                                        onClick = { showMoreMenu = true },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("btn_viewer_more")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MoreVert,
                                            contentDescription = "More Options",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = showMoreMenu,
                                        onDismissRequest = { showMoreMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    if (layoutMode == PdfReadLayoutMode.CONTINUOUS_SCROLL)
                                                        "Switch to Page-by-Page Swipe"
                                                    else
                                                        "Switch to Continuous Scroll"
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (layoutMode == PdfReadLayoutMode.CONTINUOUS_SCROLL)
                                                        Icons.Default.SwapHoriz
                                                    else
                                                        Icons.Default.SwapVert,
                                                    contentDescription = null
                                                )
                                            },
                                            onClick = {
                                                showMoreMenu = false
                                                val target = currentPageIndex
                                                layoutMode = if (layoutMode == PdfReadLayoutMode.CONTINUOUS_SCROLL) {
                                                    PdfReadLayoutMode.SINGLE_PAGE_SWIPE
                                                } else {
                                                    PdfReadLayoutMode.CONTINUOUS_SCROLL
                                                }
                                                scope.launch {
                                                    if (layoutMode == PdfReadLayoutMode.SINGLE_PAGE_SWIPE) {
                                                        pagerState.scrollToPage(target)
                                                    } else {
                                                        listState.scrollToItem(target)
                                                    }
                                                }
                                            }
                                        )

                                        DropdownMenuItem(
                                            text = { Text(if (showThumbnailStrip) "Hide Page Thumbnails" else "Show Page Thumbnails") },
                                            leadingIcon = { Icon(Icons.Default.CollectionsBookmark, contentDescription = null) },
                                            onClick = {
                                                showMoreMenu = false
                                                showThumbnailStrip = !showThumbnailStrip
                                            }
                                        )

                                        DropdownMenuItem(
                                            text = { Text(if (isNightFilter) "Day Reading Mode" else "Night Reading Filter") },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (isNightFilter) Icons.Default.WbSunny else Icons.Default.Brightness4,
                                                    contentDescription = null
                                                )
                                            },
                                            onClick = {
                                                showMoreMenu = false
                                                isNightFilter = !isNightFilter
                                            }
                                        )

                                        DropdownMenuItem(
                                            text = { Text("Keep Screen On") },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (keepScreenOn) Icons.Default.Check else Icons.Default.Visibility,
                                                    contentDescription = null,
                                                    tint = if (keepScreenOn) DudiRedPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            onClick = {
                                                showMoreMenu = false
                                                keepScreenOn = !keepScreenOn
                                                Toast.makeText(
                                                    context,
                                                    if (keepScreenOn) "Screen will stay awake while reading" else "Default screen timeout restored",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        )

                                        DropdownMenuItem(
                                            text = { Text("Hide Toolbars (Fullscreen)") },
                                            leadingIcon = { Icon(Icons.Default.Fullscreen, contentDescription = null) },
                                            onClick = {
                                                showMoreMenu = false
                                                showControls = false
                                            }
                                        )

                                        if (loadedFile != null) {
                                            HorizontalDivider()

                                            DropdownMenuItem(
                                                text = { Text("Generate Sign (Green Tick ✓)") },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color(0xFF16A34A)
                                                    )
                                                },
                                                onClick = {
                                                    showMoreMenu = false
                                                    isGenerateSignMode = true
                                                }
                                            )

                                            DropdownMenuItem(
                                                text = { Text("Save Copy to Downloads") },
                                                leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) },
                                                onClick = {
                                                    showMoreMenu = false
                                                    scope.launch {
                                                        val saved = FileExportHelper.saveFileToDownloads(context, loadedFile)
                                                        Toast.makeText(
                                                            context,
                                                            if (saved != null) "Saved to Downloads/DudiPDF!" else "Unable to export file.",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                                }
                                            )

                                            DropdownMenuItem(
                                                text = { Text("Print PDF") },
                                                leadingIcon = { Icon(Icons.Default.Print, contentDescription = null) },
                                                onClick = {
                                                    showMoreMenu = false
                                                    try {
                                                        PdfViewerEngine.printPdfFile(
                                                            context,
                                                            loadedFile,
                                                            activeDisplayName.ifBlank { loadedFile.name }
                                                        )
                                                    } catch (e: Exception) {
                                                        Toast.makeText(context, "Printing unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            )

                                            if (onOpenInEditor != null) {
                                                DropdownMenuItem(
                                                    text = { Text("Open in PDF Editor") },
                                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = DudiRedPrimary) },
                                                    onClick = {
                                                        showMoreMenu = false
                                                        try {
                                                            val shareUri = PdfEngineUtils.getShareableUri(context, loadedFile)
                                                            onOpenInEditor(shareUri)
                                                        } catch (e: Exception) {
                                                            Toast.makeText(context, "Cannot open in editor: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                )
                                            }

                                            DropdownMenuItem(
                                                text = { Text("Document Info") },
                                                leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                                                onClick = {
                                                    showMoreMenu = false
                                                    showDocInfoDialog = true
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // --- BOTTOM CONTROLS: THUMBNAIL STRIP + ZOOM + GENERATE SIGN + PAGE NAVIGATION ---
                AnimatedVisibility(
                    visible = showControls && totalPages > 0 && !isGenerateSignMode,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Floating Zoom + Generate Sign Action Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            // Zoom Pill
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                tonalElevation = 4.dp,
                                shadowElevation = 6.dp,
                                border = BorderStroke(1.dp, DudiRedBorder)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            val next = (zoomScale - 0.35f).coerceAtLeast(1f)
                                            zoomScale = next
                                            if (next <= 1.02f) resetZoom()
                                        },
                                        enabled = zoomScale > 1.02f,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("btn_viewer_zoom_out")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ZoomOut,
                                            contentDescription = "Zoom Out",
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }

                                    Text(
                                        text = "${(zoomScale * 100).roundToInt()}%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DudiRedPrimary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { resetZoom() }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                            .testTag("btn_viewer_zoom_reset")
                                    )

                                    IconButton(
                                        onClick = { zoomScale = (zoomScale + 0.35f).coerceAtMost(4.5f) },
                                        enabled = zoomScale < 4.5f,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("btn_viewer_zoom_in")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ZoomIn,
                                            contentDescription = "Zoom In",
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }

                            // 1-Tap Generate Sign (Green Tick Watermark) Button
                            if (loadedFile != null) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = Color(0xFF16A34A),
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(24.dp))
                                        .clickable {
                                            isGenerateSignMode = true
                                        }
                                        .testTag("btn_viewer_generate_sign")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Generate Sign",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Generate Sign",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // Optional Page Thumbnails Strip
                        AnimatedVisibility(visible = showThumbnailStrip && activeSession != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                                tonalElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val thumbListState = rememberLazyListState()
                                LaunchedEffect(currentPageIndex, showThumbnailStrip) {
                                    if (showThumbnailStrip) {
                                        thumbListState.animateScrollToItem(currentPageIndex)
                                    }
                                }
                                LazyRow(
                                    state = thumbListState,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(totalPages) { idx ->
                                        activeSession?.let { sess ->
                                            PdfThumbnailItem(
                                                session = sess,
                                                pageIndex = idx,
                                                isSelected = idx == currentPageIndex,
                                                onClick = { jumpToPage(idx) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom Navigation & Scrubber Bar
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                            tonalElevation = 4.dp,
                            shadowElevation = 8.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                if (totalPages > 1) {
                                    Slider(
                                        value = currentPageIndex.toFloat(),
                                        onValueChange = { target ->
                                            val idx = target.roundToInt().coerceIn(0, totalPages - 1)
                                            if (idx != currentPageIndex) {
                                                jumpToPage(idx)
                                            }
                                        },
                                        valueRange = 0f..(totalPages - 1).toFloat(),
                                        steps = (totalPages - 2).coerceAtLeast(0),
                                        colors = SliderDefaults.colors(
                                            thumbColor = DudiRedPrimary,
                                            activeTrackColor = DudiRedPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(26.dp)
                                            .testTag("slider_page_scrubber")
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IconButton(
                                        onClick = { jumpToPage(currentPageIndex - 1) },
                                        enabled = currentPageIndex > 0,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("btn_prev_page")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Previous Page"
                                        )
                                    }

                                    // Clickable Go-to-Page Indicator Pill
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = DudiRedContainer,
                                        border = BorderStroke(1.dp, DudiRedBorder),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { showGoToPageDialog = true }
                                            .testTag("btn_goto_page_pill")
                                    ) {
                                        Text(
                                            text = "Page ${currentPageIndex + 1} of $totalPages",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DudiRedPrimary,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { jumpToPage(currentPageIndex + 1) },
                                        enabled = currentPageIndex < totalPages - 1,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("btn_next_page")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Next Page"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // --- GENERATE SIGN (ONLY GREEN TICK WATERMARK) PLACEMENT OVERLAY ---
                if (isGenerateSignMode && activeSession != null && loadedFile != null) {
                    GreenTickSignPlacementOverlay(
                        session = activeSession,
                        pageIndex = currentPageIndex,
                        totalPages = totalPages,
                        tickXPercent = tickXPercent,
                        tickYPercent = tickYPercent,
                        tickSizePercent = tickSizePercent,
                        tickOpacity = tickOpacity,
                        isGenerating = isStampingTick,
                        onPositionChange = { x, y ->
                            tickXPercent = x
                            tickYPercent = y
                        },
                        onSizeChange = { tickSizePercent = it },
                        onOpacityChange = { tickOpacity = it },
                        onCancel = { isGenerateSignMode = false },
                        onGenerate = {
                            if (isStampingTick) return@GreenTickSignPlacementOverlay
                            isStampingTick = true
                            val targetIdx = currentPageIndex
                            scope.launch {
                                try {
                                    val signedFile = PdfViewerEngine.stampGreenTickWatermark(
                                        context = context,
                                        inputFile = loadedFile,
                                        targetPageIndex = targetIdx,
                                        xPercent = tickXPercent,
                                        yPercent = tickYPercent,
                                        sizePercent = tickSizePercent,
                                        opacity = tickOpacity
                                    )
                                    pendingRestorePage = targetIdx
                                    activeDisplayName = signedFile.name
                                    activeFile = signedFile
                                    isGenerateSignMode = false
                                    onSignedPdfCreated?.invoke(signedFile, totalPages)
                                    Toast.makeText(
                                        context,
                                        "Green Tick watermark added on Page ${targetIdx + 1}! ✓",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Failed to add Green Tick: ${e.localizedMessage}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } finally {
                                    isStampingTick = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    // --- GO TO PAGE DIALOG ---
    if (showGoToPageDialog && totalPages > 0) {
        var pageInput by remember { mutableStateOf((currentPageIndex + 1).toString()) }
        AlertDialog(
            onDismissRequest = { showGoToPageDialog = false },
            title = { Text("Jump to Page", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter a page number between 1 and $totalPages:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = pageInput,
                        onValueChange = { str ->
                            if (str.all { it.isDigit() }) pageInput = str
                        },
                        label = { Text("Page Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = pageInput.toIntOrNull()
                        if (parsed != null && parsed in 1..totalPages) {
                            jumpToPage(parsed - 1)
                            showGoToPageDialog = false
                        } else {
                            Toast.makeText(context, "Enter a valid page (1 - $totalPages)", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary)
                ) {
                    Text("Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoToPageDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- DOCUMENT INFO DIALOG ---
    val docInfoFile = activeFile
    if (showDocInfoDialog && docInfoFile != null) {
        val f = docInfoFile
        val meta = session?.firstPageMeta
        AlertDialog(
            onDismissRequest = { showDocInfoDialog = false },
            title = { Text("Document Properties", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoRow("File Name", activeDisplayName.ifBlank { f.name })
                    InfoRow("File Size", PdfEngineUtils.formatFileSize(f.length()))
                    InfoRow("Total Pages", "$totalPages")
                    if (meta != null) {
                        InfoRow("Page Size (pts)", "${meta.widthPts} × ${meta.heightPts} pt")
                    }
                    InfoRow(
                        "Reading Mode",
                        if (layoutMode == PdfReadLayoutMode.CONTINUOUS_SCROLL) "Continuous Scroll" else "Page Swipe"
                    )
                    InfoRow("Security", "100% Local On-Device Rendering")
                }
            },
            confirmButton = {
                Button(
                    onClick = { showDocInfoDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun PdfRenderedPageCard(
    session: PdfDocumentSession,
    pageIndex: Int,
    totalPages: Int,
    targetWidth: Int,
    colorFilter: ColorFilter?,
    isNightFilter: Boolean
) {
    var bitmap by remember(session, pageIndex, targetWidth) { mutableStateOf<Bitmap?>(null) }
    var aspectRatio by remember(session, pageIndex) {
        mutableFloatStateOf(session.firstPageMeta?.aspectRatio ?: (595f / 842f))
    }

    LaunchedEffect(session, pageIndex, targetWidth) {
        aspectRatio = session.getPageAspectRatio(pageIndex)
        bitmap = session.renderPage(pageIndex, targetWidth)
    }

    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isNightFilter) Color(0xFF141B2D) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 820.dp)
            .border(
                width = 0.8.dp,
                color = if (isNightFilter) Color(0xFF334155) else Color(0xFF475569).copy(alpha = 0.4f),
                shape = RoundedCornerShape(8.dp)
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            val bmp = bitmap
            if (bmp != null && !bmp.isRecycled) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "PDF Page ${pageIndex + 1} of $totalPages",
                    contentScale = ContentScale.FillWidth,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspectRatio.coerceIn(0.4f, 2.2f))
                        .background(if (isNightFilter) Color(0xFF1E293B) else Color(0xFFF8FAFC))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = DudiRedPrimary,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Page ${pageIndex + 1}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfThumbnailItem(
    session: PdfDocumentSession,
    pageIndex: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    var thumbBitmap by remember(session, pageIndex) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(session, pageIndex) {
        thumbBitmap = session.renderPage(pageIndex, 180)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) DudiRedPrimary else Color(0xFFCBD5E1),
                shape = RoundedCornerShape(8.dp)
            )
            .background(if (isSelected) DudiRedContainer else Color.White)
            .padding(4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(54.dp)
                .height(74.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFF1F5F9))
        ) {
            val bmp = thumbBitmap
            if (bmp != null && !bmp.isRecycled) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Thumbnail Page ${pageIndex + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text("${pageIndex + 1}", fontSize = 11.sp, color = Color.Gray)
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "${pageIndex + 1}",
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) DudiRedPrimary else Color(0xFF475569)
        )
    }
}

@Composable
private fun PdfReaderLandingView(
    recentDocuments: List<RecentDocument>,
    errorMsg: String?,
    onBack: () -> Unit,
    onBrowsePdf: () -> Unit,
    onOpenRecentFile: (RecentDocument) -> Unit,
    onOpenSample: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd • HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_reader_landing_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = stringResource(R.string.pdf_viewer_title),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Hardware-Accelerated Local PDF Viewer",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .border(1.5.dp, DudiRedBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(DudiRedContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = DudiRedPrimary,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = stringResource(R.string.pdf_viewer_no_file_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.pdf_viewer_no_file_subtitle),
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (errorMsg != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMsg,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = onBrowsePdf,
                            colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_browse_local_pdf")
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.pdf_viewer_browse_btn),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = onOpenSample,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DudiRedBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("btn_open_sample_pdf")
                        ) {
                            Text(
                                text = "Open Sample 4-Page PDF Guide",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DudiRedPrimary
                            )
                        }
                    }
                }
            }

            if (recentDocuments.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Local PDFs",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${recentDocuments.size} ready",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(recentDocuments, key = { it.id }) { doc ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .border(1.dp, DudiRedBorder, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenRecentFile(doc) }
                            .testTag("recent_pdf_item_${doc.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(DudiRedContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = DudiRedPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = doc.fileName,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${PdfEngineUtils.formatFileSize(doc.fileSizeBytes)} • ${doc.pageCount} pages • ${dateFormat.format(Date(doc.timestamp))}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Read PDF",
                                tint = DudiRedPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GreenTickSignPlacementOverlay(
    session: PdfDocumentSession,
    pageIndex: Int,
    totalPages: Int,
    tickXPercent: Float,
    tickYPercent: Float,
    tickSizePercent: Float,
    tickOpacity: Float,
    isGenerating: Boolean,
    onPositionChange: (Float, Float) -> Unit,
    onSizeChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onCancel: () -> Unit,
    onGenerate: () -> Unit
) {
    var pageBitmap by remember(session, pageIndex) { mutableStateOf<Bitmap?>(null) }
    var boxW by remember { mutableFloatStateOf(1f) }
    var boxH by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(session, pageIndex) {
        pageBitmap = session.renderPage(pageIndex, 1200)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Generate Green Tick Sign (Page ${pageIndex + 1}/$totalPages)",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap or drag ✓ below Signature / Seal (Mohr)",
                            fontSize = 11.5.sp,
                            color = Color(0xFF16A34A),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    TextButton(onClick = onCancel, enabled = !isGenerating) {
                        Text("Cancel")
                    }
                }
            }

            // Interactive Page Canvas with Live Green Tick ONLY Preview
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                val bmp = pageBitmap
                if (bmp != null && !bmp.isRecycled) {
                    val ratio = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
                    Box(
                        modifier = Modifier
                            .aspectRatio(ratio)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White)
                            .border(1.5.dp, Color(0xFF22C55E), RoundedCornerShape(6.dp))
                            .onSizeChanged { size ->
                                boxW = size.width.toFloat().coerceAtLeast(1f)
                                boxH = size.height.toFloat().coerceAtLeast(1f)
                            }
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    onPositionChange(
                                        (offset.x / boxW).coerceIn(0.05f, 0.95f),
                                        (offset.y / boxH).coerceIn(0.05f, 0.95f)
                                    )
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val newX = (tickXPercent + dragAmount.x / boxW).coerceIn(0.05f, 0.95f)
                                    val newY = (tickYPercent + dragAmount.y / boxH).coerceIn(0.05f, 0.95f)
                                    onPositionChange(newX, newY)
                                }
                            }
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Page preview for Green Tick placement",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Vector WYSIWYG Green Tick ONLY Watermark Preview
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = tickXPercent * size.width
                            val cy = tickYPercent * size.height
                            val tickWidth = size.width * tickSizePercent

                            val path = Path().apply {
                                moveTo(cx - 0.42f * tickWidth, cy + 0.04f * tickWidth)
                                lineTo(cx - 0.10f * tickWidth, cy + 0.34f * tickWidth)
                                lineTo(cx + 0.44f * tickWidth, cy - 0.34f * tickWidth)
                            }

                            drawPath(
                                path = path,
                                color = Color(0xFF16A34A).copy(alpha = tickOpacity),
                                style = Stroke(
                                    width = (tickWidth * 0.18f).coerceAtLeast(5f),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                } else {
                    CircularProgressIndicator(color = Color(0xFF22C55E))
                }
            }

            // Bottom Control Panel for Size, Watermark Opacity & Generate Button
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tick Size: ${(tickSizePercent * 100).roundToInt()}%",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Slider(
                                value = tickSizePercent,
                                onValueChange = onSizeChange,
                                valueRange = 0.06f..0.30f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFF16A34A),
                                    activeTrackColor = Color(0xFF16A34A)
                                ),
                                modifier = Modifier.height(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Watermark Alpha: ${(tickOpacity * 100).roundToInt()}%",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Slider(
                                value = tickOpacity,
                                onValueChange = onOpacityChange,
                                valueRange = 0.25f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFF16A34A),
                                    activeTrackColor = Color(0xFF16A34A)
                                ),
                                modifier = Modifier.height(28.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            enabled = !isGenerating,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(0.35f)
                                .height(48.dp)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = onGenerate,
                            enabled = !isGenerating,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(0.65f)
                                .height(48.dp)
                                .testTag("btn_confirm_generate_green_tick")
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generating...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generate Green Tick", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

