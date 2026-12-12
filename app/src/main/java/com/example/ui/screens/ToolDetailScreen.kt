package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Path
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Rotate90DegreesCw
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.SliderDefaults
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.AutoAwesome
import com.example.ui.components.MagicalProcessingCard
import com.example.ui.components.BackgroundRemoverView
import com.example.ui.components.VisualPdfEditorView
import com.example.ui.components.bouncyTouch
import com.example.ui.components.bouncyButton
import com.example.ui.components.shimmerEffect
import com.example.ui.components.magicalGlowBorder
import com.example.nativecore.DeviceMemoryGuard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.ToolItem
import com.example.R
import com.example.nativecore.SamplePdfGenerator
import com.example.nativecore.CompressionLevel
import com.example.nativecore.DrawnStroke
import com.example.nativecore.HtmlToPdfEngine
import com.example.nativecore.ImageFitMode
import com.example.nativecore.PageMargin
import com.example.nativecore.PdfEngineUtils
import com.example.nativecore.PhotoFilter
import com.example.nativecore.SecurityPermissions
import com.example.nativecore.TextAnnotation
import com.example.nativecore.WordToPdfConfig
import com.example.ui.DudiPdfViewModel
import com.example.ui.theme.DudiRedBorder
import com.example.ui.theme.DudiRedContainer
import com.example.ui.theme.DudiRedPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ToolDetailScreen(
    tool: ToolItem,
    viewModel: DudiPdfViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isProcessing by viewModel.isProcessing.collectAsState()
    val progressStatus by viewModel.processingStatus.collectAsState()
    val progressValue by viewModel.processingProgress.collectAsState()

    // Common file states
    var selectedSinglePdfUri by remember { mutableStateOf<Uri?>(null) }
    var selectedSinglePdfPages by remember { mutableIntStateOf(0) }
    val selectedMultiplePdfUris = remember { mutableStateListOf<Uri>() }
    val selectedImageUris = remember { mutableStateListOf<Uri>() }
    var photoEditorBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val activePageIndices = remember { mutableStateListOf<Int>() }
    LaunchedEffect(selectedSinglePdfUri, selectedSinglePdfPages) {
        activePageIndices.clear()
        if (selectedSinglePdfUri != null && selectedSinglePdfPages > 0) {
            try {
                for (i in 1..selectedSinglePdfPages) {
                    activePageIndices.add(i)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error setting pages: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val detailScope = rememberCoroutineScope()
    fun safeLaunch(action: () -> Unit) {
        try {
            action()
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to open picker: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    // Launchers
    val pickSinglePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedSinglePdfUri = uri
            detailScope.launch {
                try {
                    val pages = withContext(Dispatchers.IO) {
                        var temp: java.io.File? = null
                        try {
                            temp = PdfEngineUtils.createTempFileFromUri(context, uri)
                            PdfEngineUtils.getPdfPageCount(temp)
                        } finally {
                            temp?.delete()
                        }
                    }
                    selectedSinglePdfPages = pages
                } catch (e: Exception) {
                    Toast.makeText(context, "Failed to load PDF file: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    selectedSinglePdfUri = null
                    selectedSinglePdfPages = 0
                }
            }
        }
    }

    val pickMultiplePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        try {
            selectedMultiplePdfUris.clear()
            selectedMultiplePdfUris.addAll(uris)
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to load PDF files: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    val pickPhotosLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        try {
            selectedImageUris.clear()
            selectedImageUris.addAll(uris)
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to load photos: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    val pickSinglePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    photoEditorBitmap = BitmapFactory.decodeStream(stream)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    var showInAppScannerForDoc by remember { mutableStateOf(false) }
    var showInAppScannerForOcr by remember { mutableStateOf(false) }

    if (showInAppScannerForDoc) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showInAppScannerForDoc = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            com.example.ui.components.InAppCameraScanner(
                onPageCaptured = { uri, bmp ->
                    selectedImageUris.add(uri)
                    showInAppScannerForDoc = false
                },
                onClose = { showInAppScannerForDoc = false }
            )
        }
    }

    if (showInAppScannerForOcr) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showInAppScannerForOcr = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            com.example.ui.components.InAppCameraScanner(
                onPageCaptured = { uri, bmp ->
                    photoEditorBitmap = bmp
                    showInAppScannerForOcr = false
                },
                onClose = { showInAppScannerForOcr = false }
            )
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("btn_tool_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        com.example.ui.components.DudiOfficialLogo(
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = tool.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "dudipdfeditor.in • ${tool.technicalNote}",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFDCFCE7),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = Color(0xFF15803D),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "100% Offline",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tool Header Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tool.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DudiRedPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFFF1F2))
                                .border(1.dp, DudiRedBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = tool.badge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = DudiRedPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tool.fullDesc,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 17.sp
                    )
                }
            }

            // Dedicated Privacy & Offline Guarantee Box for this tool
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF0FDF4),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tool_privacy_notice")
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Offline Privacy Guarantee for ${tool.title}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF166534)
                        )
                        Text(
                            text = "Processes 100% locally in device memory and native CPU. Zero cloud latency and zero server uploads.",
                            fontSize = 10.5.sp,
                            color = Color(0xFF15803D),
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            // Quick Instant Sample Test Bar
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFEF2F2),
                border = androidx.compose.foundation.BorderStroke(1.dp, DudiRedBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tool_sample_test_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = DudiRedPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Quick Test: Load built-in sample document",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = DudiRedPrimary
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            try {
                                when (tool.id) {
                                    "merge_pdf" -> {
                                        val u1 = SamplePdfGenerator.createSamplePdf(context, "Dudi_Sample_Part1.pdf", 2)
                                        val u2 = SamplePdfGenerator.createSamplePdf(context, "Dudi_Sample_Part2.pdf", 3)
                                        selectedMultiplePdfUris.clear()
                                        selectedMultiplePdfUris.add(u1)
                                        selectedMultiplePdfUris.add(u2)
                                        Toast.makeText(context, "2 Sample PDFs Loaded for Merge!", Toast.LENGTH_SHORT).show()
                                    }
                                    "ocr_pdf", "photo_editor" -> {
                                        photoEditorBitmap = SamplePdfGenerator.createSampleOcrBitmap()
                                        Toast.makeText(context, "Sample Document Loaded!", Toast.LENGTH_SHORT).show()
                                    }
                                    "bg_remover" -> {
                                        val bmp = SamplePdfGenerator.createSampleOcrBitmap()
                                        val f = PdfEngineUtils.getOutputFile(context, "Dudi_Sample_Bg_${System.currentTimeMillis()}", "jpg")
                                        java.io.FileOutputStream(f).use { out ->
                                            bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
                                        }
                                        selectedSinglePdfUri = PdfEngineUtils.getShareableUri(context, f)
                                        selectedSinglePdfPages = 1
                                        Toast.makeText(context, "Sample Image Loaded!", Toast.LENGTH_SHORT).show()
                                    }
                                    "image_to_pdf" -> {
                                        val bmp = SamplePdfGenerator.createSampleOcrBitmap()
                                        val f1 = PdfEngineUtils.getOutputFile(context, "Dudi_Sample_Image1_${System.currentTimeMillis()}", "jpg")
                                        java.io.FileOutputStream(f1).use { out ->
                                            bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
                                        }
                                        val f2 = PdfEngineUtils.getOutputFile(context, "Dudi_Sample_Image2_${System.currentTimeMillis()}", "jpg")
                                        java.io.FileOutputStream(f2).use { out ->
                                            bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
                                        }
                                        selectedImageUris.clear()
                                        selectedImageUris.add(PdfEngineUtils.getShareableUri(context, f1))
                                        selectedImageUris.add(PdfEngineUtils.getShareableUri(context, f2))
                                        Toast.makeText(context, "Sample Images Loaded!", Toast.LENGTH_SHORT).show()
                                    }
                                    else -> {
                                        val u = SamplePdfGenerator.createSamplePdf(context, "Dudi_Sample_Document.pdf", 4)
                                        selectedSinglePdfUri = u
                                        selectedSinglePdfPages = 4
                                        Toast.makeText(context, "Sample 4-Page PDF Loaded!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Failed to load sample: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(32.dp)
                            .testTag("btn_load_sample_doc")
                    ) {
                        Text("Load Sample", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Processing Progress Banner with Jadui Animation
            AnimatedVisibility(visible = isProcessing) {
                MagicalProcessingCard(
                    status = progressStatus,
                    progress = progressValue
                )
            }

            // TOOL SPECIFIC INTERACTION VIEW
            when (tool.id) {
                "bg_remover" -> BackgroundRemoverView(
                    viewModel = viewModel,
                    initialImageUri = selectedSinglePdfUri
                )

                "pdf_full_editor" -> VisualPdfEditorView(
                    viewModel = viewModel,
                    initialPdfUri = selectedSinglePdfUri
                )

                "pdf_to_word" -> PdfToWordView(
                    selectedUri = selectedSinglePdfUri,
                    onPickPdf = { safeLaunch { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) } },
                    onConvert = {
                        selectedSinglePdfUri?.let { viewModel.convertPdfToWord(it) } ?: Toast.makeText(context, "Please select a PDF document first!", Toast.LENGTH_SHORT).show()
                    },
                    isProcessing = isProcessing
                )

                "merge_pdf" -> MergePdfView(
                    uris = selectedMultiplePdfUris,
                    onPickPdfs = { safeLaunch { pickMultiplePdfLauncher.launch(arrayOf("application/pdf")) } },
                    onRemoveUri = { selectedMultiplePdfUris.remove(it) },
                    onMoveLeft = { index ->
                        if (index > 0) {
                            try {
                                val temp = selectedMultiplePdfUris[index]
                                selectedMultiplePdfUris[index] = selectedMultiplePdfUris[index - 1]
                                selectedMultiplePdfUris[index - 1] = temp
                            } catch (e: Exception) {
                                Toast.makeText(context, "Failed to reorder: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onMoveRight = { index ->
                        if (index < selectedMultiplePdfUris.size - 1) {
                            try {
                                val temp = selectedMultiplePdfUris[index]
                                selectedMultiplePdfUris[index] = selectedMultiplePdfUris[index + 1]
                                selectedMultiplePdfUris[index + 1] = temp
                            } catch (e: Exception) {
                                Toast.makeText(context, "Failed to reorder: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onMerge = {
                        if (selectedMultiplePdfUris.size >= 2) {
                            viewModel.mergePdfs(selectedMultiplePdfUris)
                        } else {
                            Toast.makeText(context, "Please select at least 2 PDF documents to merge!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    isProcessing = isProcessing
                )

                "ocr_pdf" -> OcrPdfView(
                    bitmap = photoEditorBitmap,
                    onPickPhoto = { safeLaunch { pickSinglePhotoLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) } },
                    onTakePhoto = { showInAppScannerForOcr = true },
                    onPickSample = { type ->
                        try {
                            photoEditorBitmap = if (type == 1) {
                                com.example.nativecore.SamplePdfGenerator.createSampleHindiOcrBitmap()
                            } else {
                                com.example.nativecore.SamplePdfGenerator.createSampleOcrBitmap()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Failed to load sample: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onRunOcr = {
                        photoEditorBitmap?.let { viewModel.runOcrOnBitmap(it) } ?: Toast.makeText(context, "Please select or take a photo first!", Toast.LENGTH_SHORT).show()
                    },
                    isProcessing = isProcessing,
                    viewModel = viewModel
                )

                "compress_pdf" -> CompressPdfView(
                    selectedUri = selectedSinglePdfUri,
                    pageCount = selectedSinglePdfPages,
                    onPickPdf = { safeLaunch { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) } },
                    onCompress = { level ->
                        selectedSinglePdfUri?.let { viewModel.compressPdf(it, level) } ?: Toast.makeText(context, "Please select a PDF document first!", Toast.LENGTH_SHORT).show()
                    },
                    isProcessing = isProcessing
                )

                "split_pdf" -> SplitPdfView(
                    selectedUri = selectedSinglePdfUri,
                    pageCount = selectedSinglePdfPages,
                    activePageIndices = activePageIndices,
                    onRemovePageIndex = { activePageIndices.remove(it) },
                    onPickPdf = { safeLaunch { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) } },
                    onSplit = { range ->
                        selectedSinglePdfUri?.let { viewModel.splitPdf(it, range) } ?: Toast.makeText(context, "Please select a PDF document first!", Toast.LENGTH_SHORT).show()
                    },
                    isProcessing = isProcessing
                )

                "image_to_pdf" -> ImageToPdfView(
                    imageUris = selectedImageUris,
                    onPickImages = { safeLaunch { pickPhotosLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) } },
                    onRemoveUri = { selectedImageUris.remove(it) },
                    onConvert = { margin, fit ->
                        if (selectedImageUris.isNotEmpty()) {
                            viewModel.convertImagesToPdf(selectedImageUris, margin, fit)
                        } else {
                            Toast.makeText(context, "Please select at least 1 image first!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    isProcessing = isProcessing
                )

                "protect_pdf" -> ProtectPdfView(
                    selectedUri = selectedSinglePdfUri,
                    onPickPdf = { safeLaunch { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) } },
                    onProtect = { pass, perms ->
                        selectedSinglePdfUri?.let { viewModel.protectPdf(it, pass, perms) } ?: Toast.makeText(context, "Please select a PDF document first!", Toast.LENGTH_SHORT).show()
                    },
                    isProcessing = isProcessing
                )

                "sign_pdf" -> SignPdfView(
                    selectedUri = selectedSinglePdfUri,
                    onPickPdf = { safeLaunch { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) } },
                    onSign = { name, text, bitmap, x, y ->
                        selectedSinglePdfUri?.let { viewModel.signPdf(it, name, text, bitmap, x, y) } ?: Toast.makeText(context, "Please select a PDF document first!", Toast.LENGTH_SHORT).show()
                    },
                    isProcessing = isProcessing
                )

                "pdf_watermark" -> WatermarkPdfView(
                    selectedUri = selectedSinglePdfUri,
                    onPickPdf = { safeLaunch { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) } },
                    onAddWatermark = { text, opacity ->
                        selectedSinglePdfUri?.let { viewModel.addWatermark(it, text, opacity) } ?: Toast.makeText(context, "Please select a PDF document first!", Toast.LENGTH_SHORT).show()
                    },
                    isProcessing = isProcessing
                )

                "word_to_pdf" -> WordToPdfView(
                    onConvert = { config -> viewModel.convertWordToPdf(config) },
                    isProcessing = isProcessing
                )

                "rotate_pdf" -> RotatePdfView(
                    selectedUri = selectedSinglePdfUri,
                    pageCount = selectedSinglePdfPages,
                    onPickPdf = { safeLaunch { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) } },
                    onRotate = { deg ->
                        selectedSinglePdfUri?.let { viewModel.rotatePdf(it, deg) } ?: Toast.makeText(context, "Please select a PDF document first!", Toast.LENGTH_SHORT).show()
                    },
                    isProcessing = isProcessing
                )

                "delete_pages" -> DeletePagesView(
                    selectedUri = selectedSinglePdfUri,
                    pageCount = selectedSinglePdfPages,
                    onPickPdf = { safeLaunch { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) } },
                    onDeletePages = { pages ->
                        selectedSinglePdfUri?.let { viewModel.deletePages(it, pages) } ?: Toast.makeText(context, "Please select a PDF document first!", Toast.LENGTH_SHORT).show()
                    },
                    isProcessing = isProcessing
                )

                "photo_editor" -> PhotoEditorView(
                    bitmap = photoEditorBitmap,
                    onPickPhoto = { safeLaunch { pickSinglePhotoLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) } },
                    onTakePhoto = { showInAppScannerForOcr = true },
                    onExport = { bmp, filter, strokes, annot, rot, isPdf ->
                        viewModel.exportEditedPhoto(bmp, filter, strokes, annot, rot, isPdf)
                    },
                    isProcessing = isProcessing
                )

                "excel_to_pdf" -> ExcelToPdfView(
                    onConvert = { csv, title, landscape -> viewModel.convertExcelToPdf(csv, title, landscape) },
                    viewModel = viewModel,
                    isProcessing = isProcessing
                )

                "ppt_to_pdf" -> PptToPdfView(
                    onConvert = { slides, mainTopic -> viewModel.convertPptToPdf(slides, mainTopic) },
                    viewModel = viewModel,
                    isProcessing = isProcessing
                )

                "pdf_tts" -> PdfTtsView(
                    selectedUri = selectedSinglePdfUri,
                    onPickPdf = { safeLaunch { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) } },
                    viewModel = viewModel,
                    isProcessing = isProcessing
                )

                else -> UniversalNativeToolView(
                    tool = tool,
                    selectedUri = selectedSinglePdfUri,
                    pageCount = selectedSinglePdfPages,
                    onPickPdf = { safeLaunch { pickSinglePdfLauncher.launch(arrayOf("application/pdf")) } },
                    viewModel = viewModel,
                    isProcessing = isProcessing
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Dudi PDF Editor - All Rights Reserved 2026",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                )
                Text(
                    text = "100% Offline & Private • GPU/NPU Accelerated",
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }

    
    // Modal Loading Spinner during tool operations
    if (isProcessing) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { /* Modal: keep active during processing */ }
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .border(1.5.dp, DudiRedBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = DudiRedPrimary,
                        strokeWidth = 3.5.dp,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Working on Your File...",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = progressStatus.ifBlank { "Optimizing buffers and hardware acceleration..." },
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    if (progressValue > 0f) {
                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { progressValue },
                            color = DudiRedPrimary,
                            trackColor = DudiRedContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${(progressValue * 100).toInt()}% Done",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DudiRedPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = Color(0xFF15803D).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "⚡ Phone GPU & CPU Active • Safe for 4GB RAM",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 8. SIGN PDF VIEW
// -------------------------------------------------------------
@Composable
private fun SignPdfView(
    selectedUri: Uri?,
    onPickPdf: () -> Unit,
    onSign: (name: String, text: String, bitmap: Bitmap?, x: Float, y: Float) -> Unit,
    isProcessing: Boolean
) {
    var signatureName by remember { mutableStateOf("") }
    var signatureText by remember { mutableStateOf("") }
    var signatureBitmap by remember { mutableStateOf<Bitmap?>(null) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Interactive Signature Pad", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            if (selectedUri == null) {
                OutlinedButton(
                    onClick = onPickPdf,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_pick_sign_pdf")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = DudiRedPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select PDF to Sign", color = DudiRedPrimary, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DudiRedContainer.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DudiRedBorder),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(selectedUri.lastPathSegment ?: "Document.pdf", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = onPickPdf) {
                            Icon(Icons.Default.UploadFile, contentDescription = "Change", tint = DudiRedPrimary)
                        }
                    }
                }
                
                // Signature Pad
                Text("Draw Signature Below:", fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 4.dp))
                Box(modifier = Modifier.height(150.dp).fillMaxWidth().border(1.dp, Color.Gray, RoundedCornerShape(8.dp)).background(Color.White)) {
                    com.example.ui.components.SignaturePad(
                        modifier = Modifier.fillMaxSize(),
                        onSignatureChanged = { signatureBitmap = it }
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = signatureName,
                    onValueChange = { signatureName = it },
                    label = { Text("Your Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )

                Button(
                    onClick = { onSign(signatureName, signatureText, signatureBitmap, 100f, 100f) },
                    enabled = !isProcessing && signatureName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_sign")
                ) {
                    Icon(Icons.Default.Draw, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Apply Digital Signature", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}


// -------------------------------------------------------------
// 0. WATERMARK PDF VIEW
// -------------------------------------------------------------
@Composable
private fun WatermarkPdfView(
    selectedUri: Uri?,
    onPickPdf: () -> Unit,
    onAddWatermark: (String, Float) -> Unit,
    isProcessing: Boolean
) {
    var watermarkText by remember { mutableStateOf("DUDI PROTECTED") }
    var opacity by remember { mutableFloatStateOf(0.3f) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Watermark PDF", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            if (selectedUri == null) {
                OutlinedButton(
                    onClick = onPickPdf,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_pick_watermark_pdf")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = DudiRedPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select PDF for Watermark", color = DudiRedPrimary, fontWeight = FontWeight.SemiBold)
                }
            } else {
                OutlinedTextField(
                    value = watermarkText,
                    onValueChange = { watermarkText = it },
                    label = { Text("Watermark Text") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                
                Text("Opacity: ${(opacity * 100).toInt()}%", fontSize = 12.sp)
                Slider(
                    value = opacity,
                    onValueChange = { opacity = it },
                    valueRange = 0.1f..1.0f
                )

                // Live Preview box
                Box(
                    modifier = Modifier.fillMaxWidth().height(120.dp).background(MaterialTheme.colorScheme.surfaceVariant).padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(watermarkText, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = opacity), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onAddWatermark(watermarkText, opacity) },
                    enabled = !isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Apply Watermark", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 1. PDF TO WORD VIEW
// -------------------------------------------------------------
@Composable
private fun PdfToWordView(
    selectedUri: Uri?,
    onPickPdf: () -> Unit,
    onConvert: () -> Unit,
    isProcessing: Boolean
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Select PDF Document", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            if (selectedUri == null) {
                OutlinedButton(
                    onClick = onPickPdf,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_pick_pdf_word")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = DudiRedPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select PDF from Storage", color = DudiRedPrimary, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DudiRedContainer.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DudiRedBorder),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = DudiRedPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = selectedUri.lastPathSegment ?: "Selected PDF Document",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onPickPdf) {
                            Icon(Icons.Default.UploadFile, contentDescription = "Change PDF", tint = DudiRedPrimary)
                        }
                    }
                }

                Button(
                    onClick = onConvert,
                    enabled = !isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_pdf_to_word")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Extract Text & Convert to DOCX", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 2. MERGE PDF VIEW
// -------------------------------------------------------------
@Composable
private fun MergePdfView(
    uris: List<Uri>,
    onPickPdfs: () -> Unit,
    onRemoveUri: (Uri) -> Unit,
    onMoveLeft: (Int) -> Unit,
    onMoveRight: (Int) -> Unit,
    onMerge: () -> Unit,
    isProcessing: Boolean
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Merge Sequence Builder (${uris.size} Files)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onPickPdfs,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_pick_merge_pdfs")
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, tint = DudiRedPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (uris.isEmpty()) "Select 2 or More PDFs to Merge" else "Add More PDFs", color = DudiRedPrimary, fontWeight = FontWeight.SemiBold)
            }

            if (uris.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(uris) { index, uri ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .width(140.dp)
                                .height(180.dp)
                                .border(1.dp, DudiRedBorder.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Visual Thumbnail Header
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(70.dp)
                                            .background(DudiRedContainer.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Default.PictureAsPdf,
                                                contentDescription = null,
                                                tint = DudiRedPrimary,
                                                modifier = Modifier.size(28.dp)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "FILE #${index + 1}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = DudiRedPrimary
                                            )
                                        }
                                    }

                                    // File name label
                                    Text(
                                        text = uri.lastPathSegment ?: "Document.pdf",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )

                                    // Sequence shifting arrows
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        IconButton(
                                            onClick = { onMoveLeft(index) },
                                            enabled = index > 0,
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "Move Left",
                                                tint = if (index > 0) DudiRedPrimary else Color.LightGray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { onMoveRight(index) },
                                            enabled = index < uris.size - 1,
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = "Move Right",
                                                tint = if (index < uris.size - 1) DudiRedPrimary else Color.LightGray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                // Delete Trash icon on top right
                                IconButton(
                                    onClick = { onRemoveUri(uri) },
                                    modifier = Modifier
                                        .size(24.dp)
                                        .align(Alignment.TopEnd)
                                        .background(Color.White, CircleShape)
                                        .border(0.5.dp, Color.LightGray, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onMerge,
                    enabled = uris.size >= 2 && !isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_merge")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Merge ${uris.size} PDFs in Phone RAM", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 3. OCR PDF VIEW
// -------------------------------------------------------------
@Composable
private fun OcrPdfView(
    bitmap: Bitmap?,
    onPickPhoto: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickSample: (Int) -> Unit,
    onRunOcr: () -> Unit,
    isProcessing: Boolean,
    viewModel: DudiPdfViewModel
) {
    val context = LocalContext.current
    val ocrCoroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    var ocrText by remember(bitmap) { mutableStateOf("") }
    var isOcrRunning by remember { mutableStateOf(false) }
    var detectedLang by remember { mutableStateOf("") }
    var lineCount by remember { mutableStateOf(0) }
    var wordCount by remember { mutableStateOf(0) }
    val isSpeaking by viewModel.isTtsSpeaking.collectAsState()

    LaunchedEffect(bitmap) {
        if (bitmap != null) {
            isOcrRunning = true
            try {
                val result = com.example.nativecore.OcrPdfEngine.recognizeStructuredTextAsync(bitmap)
                ocrText = result.formattedText
                detectedLang = result.detectedLanguage
                lineCount = result.lineCount
                wordCount = result.wordCount
            } catch (e: Exception) {
                ocrText = "Recognition failed: ${e.localizedMessage}"
            } finally {
                isOcrRunning = false
            }
        } else {
            ocrText = ""
        }
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("100% Accurate Google ML Kit OCR", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DudiRedPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Hardware accelerated on-device neural network. Reconstructs rows and tables from English, Devanagari (Hindi), and Russian documents instantly.", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onPickPhoto,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(46.dp).testTag("btn_ocr_gallery")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = DudiRedPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Gallery", color = DudiRedPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onTakePhoto,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(46.dp).testTag("btn_ocr_camera")
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = DudiRedPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Camera", color = DudiRedPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                // Custom Sample Dropdown / Options
                var showSamplesMenu by remember { mutableStateOf(false) }
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { showSamplesMenu = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("btn_ocr_samples")
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Samples", color = Color(0xFF15803D), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = showSamplesMenu,
                        onDismissRequest = { showSamplesMenu = false }
                    ) {
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text("🧾 English Invoice (Table)") },
                            onClick = {
                                onPickSample(0)
                                showSamplesMenu = false
                            }
                        )
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text("📜 Hindi Document (हिंदी)") },
                            onClick = {
                                onPickSample(1)
                                showSamplesMenu = false
                            }
                        )
                    }
                }
            }

            if (bitmap != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black)
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "OCR Preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (isOcrRunning) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DudiRedPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Processing Neural OCR on device GPU...", fontSize = 12.sp, color = DudiRedPrimary, fontWeight = FontWeight.Bold)
                    }
                } else if (ocrText.isNotBlank()) {
                    // Document Details and Stats
                    Surface(
                        color = Color(0xFFF0FDF4),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDCFCE7)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Detected: $detectedLang",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                            Text(
                                text = "$wordCount words • $lineCount lines",
                                fontSize = 11.5.sp,
                                color = Color(0xFF166534),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Editable Extracted Text Editor Area
                    OutlinedTextField(
                        value = ocrText,
                        onValueChange = { ocrText = it },
                        label = { Text("Extracted Text Editor (Edit or correct any text)", fontSize = 11.sp, color = DudiRedPrimary) },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DudiRedPrimary,
                            focusedLabelColor = DudiRedPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Rich Extracted Text Action Toolbar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // 1. Copy All Text
                        OutlinedButton(
                            onClick = {
                                try {
                                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                    if (clipboard != null) {
                                        val clip = android.content.ClipData.newPlainText("Extracted OCR Text", ocrText)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Text copied to clipboard! 📋", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Clipboard unavailable", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Copy failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DudiRedPrimary),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }

                        // 2. TTS Play/Pause Voice Speaker
                        OutlinedButton(
                            onClick = {
                                if (isSpeaking) {
                                    viewModel.stopPdfText()
                                } else {
                                    val code = if (detectedLang.contains("Hindi")) "hi" else if (detectedLang.contains("Russian")) "ru" else "en"
                                    viewModel.speakPdfText(ocrText, code)
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF15803D)),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Icon(if (isSpeaking) Icons.Default.Close else Icons.Default.VolumeUp, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isSpeaking) "Stop" else "Speak", fontSize = 10.5.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold)
                        }

                        // 3. Save as TXT
                        OutlinedButton(
                            onClick = {
                                try {
                                    val f = PdfEngineUtils.getOutputFile(context, "ExtractedText_${System.currentTimeMillis()}", "txt")
                                    java.io.FileOutputStream(f).use { out ->
                                        out.write(ocrText.toByteArray())
                                    }
                                    ocrCoroutineScope.launch {
                                        com.example.nativecore.FileExportHelper.saveFileToDownloads(context, f)
                                        Toast.makeText(context, "Saved TXT to Downloads folder! 📥", Toast.LENGTH_LONG).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Failed to save TXT: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0284C7)),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save TXT", fontSize = 10.5.sp, color = Color(0xFF0284C7), fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 4. Export as Paginated PDF
                    Button(
                        onClick = onRunOcr,
                        enabled = !isProcessing,
                        colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("btn_execute_ocr")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export as Beautiful PDF Document", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 4. COMPRESS PDF VIEW
// -------------------------------------------------------------
@Composable
private fun CompressPdfView(
    selectedUri: Uri?,
    pageCount: Int,
    onPickPdf: () -> Unit,
    onCompress: (CompressionLevel) -> Unit,
    isProcessing: Boolean
) {
    val context = LocalContext.current
    var selectedLevel by remember { mutableStateOf(CompressionLevel.MEDIUM) }

    // Live File Size query
    val originalSizeBytes = remember(selectedUri) {
        if (selectedUri != null) {
            try {
                context.contentResolver.openFileDescriptor(selectedUri, "r")?.use { pfd ->
                    pfd.statSize
                } ?: 0L
            } catch (e: Exception) {
                0L
            }
        } else 0L
    }

    val formattedOriginalSize = remember(originalSizeBytes) {
        if (originalSizeBytes > 0) PdfEngineUtils.formatFileSize(originalSizeBytes) else "Unknown"
    }

    val estimatedBytes = remember(originalSizeBytes, selectedLevel) {
        if (originalSizeBytes > 0) {
            val factor = 1.0f - (selectedLevel.estimatedReductionPct / 100.0f)
            (originalSizeBytes * factor).toLong().coerceAtLeast(1024L)
        } else 0L
    }

    val formattedEstimatedSize = remember(estimatedBytes) {
        if (estimatedBytes > 0) PdfEngineUtils.formatFileSize(estimatedBytes) else "Dynamic"
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Compress PDF with Level Slider", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DudiRedPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Customize file compression level. View original file size and live predicted output size.", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))

            if (selectedUri == null) {
                OutlinedButton(
                    onClick = onPickPdf,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_pick_compress_pdf")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = DudiRedPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select PDF from Storage", color = DudiRedPrimary, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DudiRedContainer.copy(alpha = 0.35f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DudiRedBorder),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedUri.lastPathSegment ?: "Document.pdf",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Original Size: ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formattedOriginalSize,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = DudiRedPrimary
                                )
                                Text(
                                    text = " • $pageCount pages",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = onPickPdf) {
                            Icon(Icons.Default.UploadFile, contentDescription = "Change", tint = DudiRedPrimary)
                        }
                    }
                }

                // Interactive Level Slider & Preset Cards
                Text("Compression Level Selector", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                // Slider Bar
                val levels = CompressionLevel.entries
                val currentSliderIndex = levels.indexOf(selectedLevel).toFloat()
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                    Slider(
                        value = currentSliderIndex,
                        onValueChange = { idx ->
                            val roundIdx = idx.toInt().coerceIn(0, levels.size - 1)
                            selectedLevel = levels[roundIdx]
                        },
                        valueRange = 0f..(levels.size - 1).toFloat(),
                        steps = levels.size - 2,
                        colors = SliderDefaults.colors(
                            thumbColor = DudiRedPrimary,
                            activeTrackColor = DudiRedPrimary,
                            inactiveTrackColor = DudiRedContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        levels.forEach { lvl ->
                            Text(
                                text = lvl.title.substringBefore(" "),
                                fontSize = 10.sp,
                                fontWeight = if (selectedLevel == lvl) FontWeight.Black else FontWeight.Normal,
                                color = if (selectedLevel == lvl) DudiRedPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Level presets list
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    levels.forEach { level ->
                        val isSelected = selectedLevel == level
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) DudiRedContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) DudiRedPrimary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedLevel = level }
                                .padding(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(level.title, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = if (isSelected) DudiRedPrimary else Color(0xFF64748B),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "-${level.estimatedReductionPct}%",
                                                color = Color.White,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Text(level.desc, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (isSelected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = DudiRedPrimary, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Live Prediction Card (Original vs Compressed)
                Surface(
                    color = Color(0xFFF0FDF4),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF86EFAC)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Current Size", fontSize = 10.sp, color = Color(0xFF475569))
                                Text(formattedOriginalSize, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(18.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Estimated After Compression", fontSize = 10.sp, color = Color(0xFF15803D), fontWeight = FontWeight.SemiBold)
                                Text("~$formattedEstimatedSize", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFF15803D))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Estimated storage savings: ~${selectedLevel.estimatedReductionPct}% with on-device hardware rendering.",
                            fontSize = 10.5.sp,
                            color = Color(0xFF166534),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { onCompress(selectedLevel) },
                    enabled = !isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_compress")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Compress PDF (${selectedLevel.title})", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 5. SPLIT PDF VIEW
// -------------------------------------------------------------
@Composable
private fun SplitPdfView(
    selectedUri: Uri?,
    pageCount: Int,
    activePageIndices: List<Int>,
    onRemovePageIndex: (Int) -> Unit,
    onPickPdf: () -> Unit,
    onSplit: (String) -> Unit,
    isProcessing: Boolean
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Select Document & Exclude Pages", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            if (selectedUri == null) {
                OutlinedButton(
                    onClick = onPickPdf,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_pick_split_pdf")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = DudiRedPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select PDF from Storage", color = DudiRedPrimary, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DudiRedContainer.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DudiRedBorder),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Column {
                            Text(selectedUri.lastPathSegment ?: "Document.pdf", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Total Original Pages: $pageCount", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = onPickPdf) {
                            Icon(Icons.Default.UploadFile, contentDescription = "Change", tint = DudiRedPrimary)
                        }
                    }
                }

                Text(
                    text = "Page Exclude Board (${activePageIndices.size} Pages Remaining)",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = DudiRedPrimary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "Tap the Delete icon on any page card to exclude it from compilation. The final split PDF will only contain the remaining pages shown below.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                if (activePageIndices.isEmpty()) {
                    Surface(
                        color = Color(0xFFFEF2F2),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = "No pages remaining! Tap above to reload or select a different document.",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DudiRedPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    ) {
                        items(activePageIndices) { pageNum ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier
                                    .width(100.dp)
                                    .height(130.dp)
                                    .border(1.dp, DudiRedBorder.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Description,
                                            contentDescription = null,
                                            tint = DudiRedPrimary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Page $pageNum",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E293B)
                                        )
                                        Text(
                                            text = "Index ${pageNum - 1}",
                                            fontSize = 9.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }

                                    IconButton(
                                        onClick = { onRemovePageIndex(pageNum) },
                                        modifier = Modifier
                                            .size(24.dp)
                                            .align(Alignment.TopEnd)
                                            .background(Color.White.copy(alpha = 0.9f), CircleShape)
                                            .border(0.5.dp, Color.LightGray, CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Exclude Page",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val computedRange = remember(activePageIndices) {
                    if (activePageIndices.isEmpty()) "" else activePageIndices.joinToString(", ")
                }

                if (computedRange.isNotEmpty()) {
                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF475569), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Constructed page range: $computedRange",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF334155),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (computedRange.isBlank()) {
                            Toast.makeText(context, "Please ensure at least one page is selected!", Toast.LENGTH_SHORT).show()
                        } else {
                            onSplit(computedRange)
                        }
                    },
                    enabled = !isProcessing && activePageIndices.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_split")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Split & Extract Pages", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 6. IMAGE TO PDF VIEW
// -------------------------------------------------------------
@Composable
private fun ImageToPdfView(
    imageUris: List<Uri>,
    onPickImages: () -> Unit,
    onRemoveUri: (Uri) -> Unit,
    onConvert: (PageMargin, ImageFitMode) -> Unit,
    isProcessing: Boolean
) {
    var margin by remember { mutableStateOf(PageMargin.SMALL) }
    var fitMode by remember { mutableStateOf(ImageFitMode.FIT_PAGE) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Select Photos from Phone Gallery (${imageUris.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onPickImages,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_pick_images")
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = DudiRedPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (imageUris.isEmpty()) "Select Photos from Gallery" else "Add More Photos", color = DudiRedPrimary, fontWeight = FontWeight.SemiBold)
            }

            if (imageUris.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(imageUris) { uri ->
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, DudiRedBorder, RoundedCornerShape(8.dp))
                        ) {
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            IconButton(
                                onClick = { onRemoveUri(uri) },
                                modifier = Modifier
                                    .size(22.dp)
                                    .align(Alignment.TopEnd)
                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Margins
                Text("Page Margins", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    PageMargin.entries.forEach { m ->
                        FilterChip(
                            selected = margin == m,
                            onClick = { margin = m },
                            label = { Text(m.title, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DudiRedContainer, selectedLabelColor = DudiRedPrimary)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onConvert(margin, fitMode) },
                    enabled = !isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_image_to_pdf")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Assemble ${imageUris.size} Photos into PDF", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 7. PROTECT PDF VIEW
// -------------------------------------------------------------
@Composable
private fun ProtectPdfView(
    selectedUri: Uri?,
    onPickPdf: () -> Unit,
    onProtect: (password: String, perms: SecurityPermissions) -> Unit,
    isProcessing: Boolean
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var allowPrint by remember { mutableStateOf(true) }
    var allowCopy by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Set Encryption Password & Access Control", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            if (selectedUri == null) {
                OutlinedButton(
                    onClick = onPickPdf,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_pick_protect_pdf")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = DudiRedPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select PDF to Encrypt", color = DudiRedPrimary, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DudiRedContainer.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DudiRedBorder),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(selectedUri.lastPathSegment ?: "Document.pdf", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = onPickPdf) {
                            Icon(Icons.Default.UploadFile, contentDescription = "Change", tint = DudiRedPrimary)
                        }
                    }
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Document Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_protect_password")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirm Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = allowPrint,
                        onCheckedChange = { allowPrint = it },
                        colors = CheckboxDefaults.colors(checkedColor = DudiRedPrimary)
                    )
                    Text("Allow Document Printing", fontSize = 12.5.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = allowCopy,
                        onCheckedChange = { allowCopy = it },
                        colors = CheckboxDefaults.colors(checkedColor = DudiRedPrimary)
                    )
                    Text("Allow Content Extraction / Copy", fontSize = 12.5.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (password == confirmPassword && password.isNotBlank()) {
                            onProtect(password, SecurityPermissions(allowPrinting = allowPrint, allowCopying = allowCopy))
                        }
                    },
                    enabled = password.isNotBlank() && password == confirmPassword && !isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_protect")
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Apply AES-256 Encryption", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 8. WORD TO PDF VIEW
// -------------------------------------------------------------
@Composable
private fun WordToPdfView(
    onConvert: (WordToPdfConfig) -> Unit,
    isProcessing: Boolean
) {
    var title by remember { mutableStateOf("Quarterly Strategy & Operational Report") }
    var author by remember { mutableStateOf("Dudi Document Engineer") }
    var contentText by remember {
        mutableStateOf(
            """
            1. Executive Summary
            This document outlines the strategic priorities for offline native document computing. Modern mobile architectures require zero-cloud reliance to safeguard sensitive data and ensure instant processing regardless of network conditions.

            2. Technological Architecture
            By executing all document conversions, page transformations, and encryption directly within device RAM and processor cores, latency is minimized and full user privacy is preserved.

            3. Security Compliance & Standards
            All cryptographic operations leverage AES-256 with standard PKCS padding. Data never traverses third-party servers or unauthorized network nodes.

            4. Conclusion & Action Items
            Continue the expansion of native document utilities while adhering strictly to Material Design 3 guidelines and offline-first paradigms.
            """.trimIndent()
        )
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Typeset Document Text to PDF", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Document Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                label = { Text("Author / Organization") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = contentText,
                onValueChange = { contentText = it },
                label = { Text("Document Content (Multi-page auto paginated)") },
                modifier = Modifier.fillMaxWidth().height(160.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onConvert(
                        WordToPdfConfig(
                            title = title,
                            author = author,
                            contentText = contentText
                        )
                    )
                },
                enabled = contentText.isNotBlank() && !isProcessing,
                colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_word_to_pdf")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Typeset & Generate PDF", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------------------------------------------------
// 9. ROTATE PDF VIEW
// -------------------------------------------------------------
@Composable
private fun RotatePdfView(
    selectedUri: Uri?,
    pageCount: Int,
    onPickPdf: () -> Unit,
    onRotate: (degrees: Float) -> Unit,
    isProcessing: Boolean
) {
    var selectedDegrees by remember { mutableFloatStateOf(90f) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Select Document & Rotation Angle", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            if (selectedUri == null) {
                OutlinedButton(
                    onClick = onPickPdf,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_pick_rotate_pdf")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = DudiRedPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select PDF to Rotate", color = DudiRedPrimary, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DudiRedContainer.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DudiRedBorder),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Column {
                            Text(selectedUri.lastPathSegment ?: "Document.pdf", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("$pageCount pages", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = onPickPdf) {
                            Icon(Icons.Default.UploadFile, contentDescription = "Change", tint = DudiRedPrimary)
                        }
                    }
                }

                Text("Rotation Orientation", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        90f to "90° CW",
                        180f to "180° Flip",
                        270f to "270° CCW"
                    ).forEach { (deg, label) ->
                        val isSelected = selectedDegrees == deg
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedDegrees = deg },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DudiRedContainer,
                                selectedLabelColor = DudiRedPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onRotate(selectedDegrees) },
                    enabled = !isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_rotate")
                ) {
                    Icon(Icons.Default.Rotate90DegreesCw, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Rotate Document in Memory", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 10. DELETE PAGES VIEW
// -------------------------------------------------------------
@Composable
private fun DeletePagesView(
    selectedUri: Uri?,
    pageCount: Int,
    onPickPdf: () -> Unit,
    onDeletePages: (Set<Int>) -> Unit,
    isProcessing: Boolean
) {
    val selectedPagesToDelete = remember { mutableStateListOf<Int>() }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Select Pages to Remove", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            if (selectedUri == null) {
                OutlinedButton(
                    onClick = onPickPdf,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_pick_delete_pages_pdf")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = DudiRedPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select PDF from Storage", color = DudiRedPrimary, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DudiRedContainer.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DudiRedBorder),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Column {
                            Text(selectedUri.lastPathSegment ?: "Document.pdf", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Total Pages: $pageCount", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = onPickPdf) {
                            Icon(Icons.Default.UploadFile, contentDescription = "Change", tint = DudiRedPrimary)
                        }
                    }
                }

                Text("Tap pages you wish to DELETE:", fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(pageCount) { idx ->
                        val isMarkedForDeletion = selectedPagesToDelete.contains(idx)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isMarkedForDeletion) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.surfaceVariant)
                                .border(
                                    1.dp,
                                    if (isMarkedForDeletion) DudiRedPrimary else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    if (isMarkedForDeletion) {
                                        selectedPagesToDelete.remove(idx)
                                    } else {
                                        selectedPagesToDelete.add(idx)
                                    }
                                }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "P${idx + 1}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isMarkedForDeletion) DudiRedPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                if (isMarkedForDeletion) {
                                    Text("DEL", fontSize = 9.sp, color = DudiRedPrimary, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onDeletePages(selectedPagesToDelete.toSet()) },
                    enabled = selectedPagesToDelete.isNotEmpty() && selectedPagesToDelete.size < pageCount && !isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_delete_pages")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Remove ${selectedPagesToDelete.size} Pages & Export Clean PDF", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 11. PHOTO EDITOR VIEW
// -------------------------------------------------------------
@Composable
private fun PhotoEditorView(
    bitmap: Bitmap?,
    onPickPhoto: () -> Unit,
    onTakePhoto: () -> Unit,
    onExport: (Bitmap, PhotoFilter, List<DrawnStroke>, TextAnnotation?, Float, Boolean) -> Unit,
    isProcessing: Boolean
) {
    var selectedFilter by remember { mutableStateOf(PhotoFilter.ORIGINAL) }
    var selectedBrushColor by remember { mutableStateOf(Color.Red) }
    var watermarkText by remember { mutableStateOf("CONFIDENTIAL") }
    var exportAsPdf by remember { mutableStateOf(true) }
    var rotation by remember { mutableFloatStateOf(0f) }

    val strokes = remember { mutableStateListOf<DrawnStroke>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Integrated Offline Canvas Editor", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            if (bitmap == null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onPickPhoto,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = DudiRedPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gallery", color = DudiRedPrimary)
                    }

                    OutlinedButton(
                        onClick = onTakePhoto,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = DudiRedPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Camera", color = DudiRedPrimary)
                    }
                }
            } else {
                // Interactive Canvas Preview
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val path = Path().apply { moveTo(offset.x, offset.y) }
                                    currentPath = path
                                    strokes.add(DrawnStroke(path, selectedBrushColor.toArgb(), 6f))
                                },
                                onDrag = { change, _ ->
                                    currentPath?.lineTo(change.position.x, change.position.y)
                                }
                            )
                        }
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Edit photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Overlay watermark preview
                    if (watermarkText.isNotBlank()) {
                        Text(
                            text = watermarkText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Red.copy(alpha = 0.65f),
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Filters Row
                Text("Document Filters", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                    items(PhotoFilter.entries) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.title, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DudiRedContainer,
                                selectedLabelColor = DudiRedPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Brush Tools Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Brush Color:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(Color.Red, Color.Black, Color.Blue, Color.Green, Color.Yellow).forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(if (selectedBrushColor == c) 2.dp else 0.dp, Color.White, CircleShape)
                                    .clickable { selectedBrushColor = c }
                            )
                        }
                    }
                    IconButton(onClick = { strokes.clear() }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear Brush", tint = MaterialTheme.colorScheme.error)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = watermarkText,
                    onValueChange = { watermarkText = it },
                    label = { Text("Watermark / Signature Text") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Export as Single-Page PDF", fontSize = 13.sp)
                    Checkbox(
                        checked = exportAsPdf,
                        onCheckedChange = { exportAsPdf = it },
                        colors = CheckboxDefaults.colors(checkedColor = DudiRedPrimary)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val annotation = if (watermarkText.isNotBlank()) {
                            TextAnnotation(text = watermarkText, color = android.graphics.Color.RED)
                        } else null
                        onExport(bitmap, selectedFilter, strokes.toList(), annotation, rotation, exportAsPdf)
                    },
                    enabled = !isProcessing,
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_photo_editor")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (exportAsPdf) "Export Canvas to PDF" else "Save as High-Res Image", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 12. EXCEL TO PDF VIEW
// -------------------------------------------------------------
@Composable
private fun ExcelToPdfView(
    onConvert: (csv: String, title: String, landscape: Boolean) -> Unit,
    viewModel: DudiPdfViewModel,
    isProcessing: Boolean
) {
    val templates = remember {
        mapOf(
            "Monthly Expense Tracker" to """Item Name, Category, Price, Status
Hostinger Server, Tech, 1200, Paid
Google Play Console, License, 2000, Paid
Advertising Campaign, Ads, 5000, Pending
Dudi Domain Registration, Marketing, 800, Paid
Figma Pro Subscription, Design, 1500, Paid""",
            "Sales Ledger Report" to """Invoice ID, Client Name, Total Amount, Due Date
INV-2026-001, Rohan Sharma, 45000, 2026-10-15
INV-2026-002, Priya Patel, 28000, 2026-10-22
INV-2026-003, Amit Kumar, 62000, 2026-11-05
INV-2026-004, Surbhi Gupta, 15000, Paid""",
            "Personal Budget Log" to """Category, Budget Limit, Actual Spent, Status
Grocery, 12000, 9500, Under Budget
Fuel & Transport, 5000, 5200, Exceeded
Entertainment, 4000, 2300, Under Budget
Electricity Bills, 6000, 5900, Under Budget"""
        )
    }

    var selectedTemplateKey by remember { mutableStateOf("Monthly Expense Tracker") }
    var documentTitle by remember { mutableStateOf(viewModel.getDraft("excel_title") ?: "Monthly Expense Tracker") }
    var csvContent by remember { mutableStateOf(viewModel.getDraft("excel_csv") ?: (templates["Monthly Expense Tracker"] ?: "")) }
    var isLandscape by remember { mutableStateOf(true) }

    // Auto-save draft on value change
    LaunchedEffect(documentTitle) {
        viewModel.saveDraft("excel_title", documentTitle)
    }
    LaunchedEffect(csvContent) {
        viewModel.saveDraft("excel_csv", csvContent)
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Excel Grid & Spreadsheet to PDF Engine", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            // Presets
            Text("Quick Spreadsheet Presets", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                items(templates.keys.toList()) { key ->
                    FilterChip(
                        selected = selectedTemplateKey == key,
                        onClick = {
                            selectedTemplateKey = key
                            documentTitle = key
                            csvContent = templates[key] ?: ""
                        },
                        label = { Text(key, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DudiRedContainer,
                            selectedLabelColor = DudiRedPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = documentTitle,
                onValueChange = { documentTitle = it },
                label = { Text("Spreadsheet Title Header") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = csvContent,
                onValueChange = { csvContent = it },
                label = { Text("CSV / Comma-Separated Spreadsheet Rows") },
                modifier = Modifier.fillMaxWidth().height(140.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Landscape/Portrait Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Page Orientation: ${if (isLandscape) "Landscape (Horizontal)" else "Portrait (Vertical)"}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Switch(
                    checked = isLandscape,
                    onCheckedChange = { isLandscape = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = DudiRedPrimary)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onConvert(csvContent, documentTitle, isLandscape) },
                enabled = csvContent.isNotBlank() && !isProcessing,
                colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_excel_to_pdf")
            ) {
                Icon(Icons.Default.GridOn, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Format and Export Excel as PDF", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------------------------------------------------
// 13. PPT TO PDF VIEW
// -------------------------------------------------------------
@Composable
private fun PptToPdfView(
    onConvert: (slides: String, mainTopic: String) -> Unit,
    viewModel: DudiPdfViewModel,
    isProcessing: Boolean
) {
    val templates = remember {
        mapOf(
            "Dudi PDF App Pitch" to """Dudi PDF Editor Pitch
• 100% Offline Processing Engine
• 4GB RAM Optimization Guard
• Direct Vector PDF Canvas Rendering
• Private, Fast, Ad-Supported Setup
---
Why Offline Matters
• No cloud subscription cost
• Instant speed, no upload lag
• 100% client-side privacy protection
• Works inside subways & flight mode
---
Target Audience
• Small Business Owners (Invoices/Ledgers)
• College Students (Assignments/Notes)
• Office Professionals (Form Signing & Splitting)""",
            "4GB RAM Guard System" to """Hardware Protection
• Automated Device Memory Guard
• Real-Time Heap Defragmentation
• Instant Garbage Collection Trigger
---
Lightweight Architecture
• Zero heavy third-party binaries
• Single contiguous file processing
• Automated 24h temp file deletion"""
        )
    }

    var selectedTemplateKey by remember { mutableStateOf("Dudi PDF App Pitch") }
    var mainTopic by remember { mutableStateOf(viewModel.getDraft("ppt_title") ?: "Dudi PDF App Pitch") }
    var slidesContent by remember { mutableStateOf(viewModel.getDraft("ppt_slides") ?: (templates["Dudi PDF App Pitch"] ?: "")) }

    // Auto-save draft on value change
    LaunchedEffect(mainTopic) {
        viewModel.saveDraft("ppt_title", mainTopic)
    }
    LaunchedEffect(slidesContent) {
        viewModel.saveDraft("ppt_slides", slidesContent)
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("PPT Presentation Slides Compiler", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            // Presets
            Text("Quick Presentation Outline Presets", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                items(templates.keys.toList()) { key ->
                    FilterChip(
                        selected = selectedTemplateKey == key,
                        onClick = {
                            selectedTemplateKey = key
                            mainTopic = key
                            slidesContent = templates[key] ?: ""
                        },
                        label = { Text(key, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DudiRedContainer,
                            selectedLabelColor = DudiRedPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = mainTopic,
                onValueChange = { mainTopic = it },
                label = { Text("Presentation Main Topic") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = slidesContent,
                onValueChange = { slidesContent = it },
                label = { Text("Slide outline (Use '---' to split slides)") },
                modifier = Modifier.fillMaxWidth().height(160.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onConvert(slidesContent, mainTopic) },
                enabled = slidesContent.isNotBlank() && !isProcessing,
                colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_execute_ppt_to_pdf")
            ) {
                Icon(Icons.Default.Slideshow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Compile Presentation slides PDF", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------------------------------------------------
// 14. PDF VOICE READER (TTS) VIEW
// -------------------------------------------------------------
@Composable
private fun PdfTtsView(
    selectedUri: Uri?,
    onPickPdf: () -> Unit,
    viewModel: DudiPdfViewModel,
    isProcessing: Boolean
) {
    val isSpeaking by viewModel.isTtsSpeaking.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    var extractedTextPreview by remember { mutableStateOf("Ready to listen. Select a PDF file to extract texts...") }
    var isExtracting by remember { mutableStateOf(false) }
    var selectedLang by remember { mutableStateOf("hi") } // Default to Hindi as requested
    var speechRate by remember { mutableFloatStateOf(1.0f) }

    // Read and OCR the text whenever a PDF is selected
    LaunchedEffect(selectedUri) {
        if (selectedUri != null) {
            isExtracting = true
            extractedTextPreview = "Extracting text and running neural OCR..."
            withContext(Dispatchers.IO) {
                try {
                    val tempFile = PdfEngineUtils.createTempFileFromUri(context, selectedUri)
                    var text = com.example.nativecore.PdfToWordEngine.extractTextFromPdfFile(tempFile)
                    
                    // If stream text is empty or very short (like scanned PDFs), run ML Kit OCR on the first page
                    if (text.isBlank() || text.length < 20) {
                        val ocrText = com.example.nativecore.OcrPdfEngine.recognizeTextFromPdfPage(tempFile, 0)
                        if (ocrText.isNotBlank()) {
                            text = ocrText
                        }
                    }
                    tempFile.delete()

                    withContext(Dispatchers.Main) {
                        extractedTextPreview = if (text.isNotBlank()) {
                            text.take(2000)
                        } else {
                            "Dudi PDF Engine: Document scan finished. No readable text could be recognized. Please upload a clear document."
                        }
                        isExtracting = false
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        extractedTextPreview = "Failed to load PDF: ${e.localizedMessage ?: "Unknown error"}"
                        isExtracting = false
                    }
                }
            }
        } else {
            extractedTextPreview = "Ready to listen. Select a PDF file to extract texts..."
        }
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Smart PDF Voice Reader & Speech Synthesizer", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DudiRedPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Extract document text and listen via native offline speech synthesis in Hindi or English.", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))

            // PDF Pick button
            Button(
                onClick = onPickPdf,
                colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (selectedUri == null) "Select PDF File 📄" else "Change Selected PDF 📄", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Language & Speed Controls
            Text("Voice Language & Speech Rate:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Hindi button
                FilterChip(
                    selected = selectedLang == "hi",
                    onClick = { selectedLang = "hi" },
                    label = { Text("🇮🇳 Hindi (हिंदी)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DudiRedContainer,
                        selectedLabelColor = DudiRedPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )

                // English button
                FilterChip(
                    selected = selectedLang == "en",
                    onClick = { selectedLang = "en" },
                    label = { Text("🇬🇧 English", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DudiRedContainer,
                        selectedLabelColor = DudiRedPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Speed selector chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Speed:", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                listOf(0.8f to "0.8x Slow", 1.0f to "1.0x Normal", 1.25f to "1.25x Fast").forEach { (speed, label) ->
                    FilterChip(
                        selected = speechRate == speed,
                        onClick = { speechRate = speed },
                        label = { Text(label, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DudiRedContainer,
                            selectedLabelColor = DudiRedPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Text Preview Box
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().height(160.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Detected Document Text:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                        if (isExtracting) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = DudiRedPrimary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Scanning OCR...", fontSize = 10.sp, color = DudiRedPrimary)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = extractedTextPreview,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (isSpeaking) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFF15803D).copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Speaking out loud in ${if (selectedLang == "hi") "Hindi 🇮🇳" else "English 🇬🇧"} at ${speechRate}x speed...",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Speak / Stop Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.speakPdfText(extractedTextPreview, selectedLang, speechRate) },
                    enabled = selectedUri != null && !isExtracting && extractedTextPreview.isNotBlank() && !isSpeaking,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (selectedLang == "hi") "हिंदी में बोलें 🔊" else "Play Voice 🔊", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.stopPdfText() },
                    enabled = isSpeaking,
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.VolumeOff, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Stop Voice ⏹️", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// EXPANDED NATIVE ENGINE VIEW (ALL 32 TOOLS)
// -------------------------------------------------------------
@Composable
private fun UniversalNativeToolView(
    tool: ToolItem,
    selectedUri: Uri?,
    pageCount: Int,
    onPickPdf: () -> Unit,
    viewModel: DudiPdfViewModel,
    isProcessing: Boolean
) {
    val context = LocalContext.current
    var watermarkText by remember { mutableStateOf("CONFIDENTIAL") }
    var watermarkOpacity by remember { mutableFloatStateOf(0.35f) }
    var pagePrefix by remember { mutableStateOf("Page ") }
    var signerName by remember { mutableStateOf("Authorized Signatory") }
    var signatureSeal by remember { mutableStateOf("Digitally Verified • Offline Security") }
    val signaturePoints = remember { androidx.compose.runtime.mutableStateListOf<androidx.compose.ui.geometry.Offset>() }
    var scannedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var scannerMode by remember { mutableStateOf("Magic Color") }
    var noteTitle by remember { mutableStateOf(viewModel.getDraft("note_title") ?: "Meeting Notes") }
    var noteBody by remember { mutableStateOf(viewModel.getDraft("note_body") ?: "Generated with Dudi PDF Editor (dudipdfeditor.in).\n100% offline document processing powered by on-device CPU & RAM.") }

    // Auto-save draft on value change
    LaunchedEffect(noteTitle) {
        viewModel.saveDraft("note_title", noteTitle)
    }
    LaunchedEffect(noteBody) {
        viewModel.saveDraft("note_body", noteBody)
    }
    var cropPercent by remember { mutableFloatStateOf(0.08f) }
    var qrContent by remember { mutableStateOf("https://dudipdfeditor.in/verify") }
    var extractOdd by remember { mutableStateOf(true) }
    var reverseOrder by remember { mutableStateOf(true) }
    var benchmarkResult by remember { mutableStateOf<String?>(null) }
    var secondCompareUri by remember { mutableStateOf<Uri?>(null) }
    var rangeInput by remember { mutableStateOf("1-2") }
    var keywordInput by remember { mutableStateOf("") }
    val pickSecondPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            secondCompareUri = uri
        }
    }
    var showInAppScannerLocal by remember { mutableStateOf(false) }
    val multipleScannerPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
        onResult = { uris -> scannedImages = uris }
    )
    val takeCameraForScannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            val file = com.example.nativecore.PdfEngineUtils.getOutputFile(context, "ScannedPage_${System.currentTimeMillis()}", "jpg")
            try {
                java.io.FileOutputStream(file).use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }
                val uri = com.example.nativecore.PdfEngineUtils.getShareableUri(context, file)
                scannedImages = scannedImages + uri
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                takeCameraForScannerLauncher.launch()
            } catch (e: Exception) {
                android.widget.Toast.makeText(context, "Camera launch failed: ${e.localizedMessage}", android.widget.Toast.LENGTH_SHORT).show()
            }
        } else {
            android.widget.Toast.makeText(context, "Camera Permission is required to scan pages! 📷", android.widget.Toast.LENGTH_LONG).show()
        }
    }
    var ramBoostResult by remember { mutableStateOf<String?>(null) }

    // Memory status check for selected file
    val memoryStatus = remember { DeviceMemoryGuard.getMemoryStatus(context) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.2.dp, DudiRedBorder, RoundedCornerShape(14.dp))
            .testTag("universal_tool_card_${tool.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Tool Specific Input & Options
            when (tool.id) {
                "notepad_to_pdf" -> {
                    Text("Type Note / Document Text", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DudiRedPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("Document Header Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_notepad_title")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = noteBody,
                        onValueChange = { noteBody = it },
                        label = { Text("Note Content / Text") },
                        modifier = Modifier.fillMaxWidth().height(160.dp).testTag("input_notepad_body")
                    )
                }

                "ram_cleaner" -> {
                    Text("4GB RAM Device Monitor & Memory Guard", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DudiRedPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("• Total Phone RAM: ${memoryStatus.totalRamMb} MB", fontSize = 12.sp)
                            Text("• Available Free RAM: ${memoryStatus.availableRamMb} MB", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                            Text("• App Heap Limit: ${memoryStatus.maxHeapMb} MB", fontSize = 12.sp)
                            Text("• Safe File Size Limit: 60 MB", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    ramBoostResult?.let { boostMsg ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(boostMsg, fontSize = 11.5.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold)
                    }
                }

                "hardware_benchmark" -> {
                    Text("Native CPU & RAM Speed Benchmark", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DudiRedPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Tests multi-core math performance and device memory bandwidth on your hardware.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    benchmarkResult?.let { resultMsg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color(0xFFF0FDF4),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(resultMsg, modifier = Modifier.padding(12.dp), fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                else -> {
                    // Standard File Selection for PDF tools
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedUri != null) "Selected Document" else "Select PDF File",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (selectedUri != null) "Ready for processing ($pageCount pages)" else "Pick a document from storage",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val pickInteractionSource = remember { MutableInteractionSource() }
                        Button(
                            onClick = onPickPdf,
                            colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                            shape = RoundedCornerShape(8.dp),
                            interactionSource = pickInteractionSource,
                            modifier = Modifier
                                .bouncyButton(pickInteractionSource)
                                .magicalGlowBorder(
                                    colors = listOf(Color(0xFFE5322D), Color(0xFF10B981), Color(0xFFE5322D)),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .testTag("btn_pick_universal_pdf")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Browse PDF", fontSize = 12.sp)
                        }
                    }

                    // Live thumbnail document preview card (As requested)
                    if (selectedUri != null) {
                        val previewBitmap by produceState<Bitmap?>(initialValue = null, selectedUri) {
                            value = withContext(Dispatchers.IO) {
                                var tempFile: java.io.File? = null
                                try {
                                    tempFile = PdfEngineUtils.createTempFileFromUri(context, selectedUri)
                                    PdfEngineUtils.renderPdfPageToBitmap(tempFile, 0, 320)
                                } catch (_: Exception) {
                                    null
                                } finally {
                                    tempFile?.delete()
                                }
                            }
                        }

                        val currentPreviewBitmap = previewBitmap
                        if (currentPreviewBitmap != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp)),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    androidx.compose.foundation.Image(
                                        bitmap = currentPreviewBitmap.asImageBitmap(),
                                        contentDescription = "Document Live Preview",
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .border(0.5.dp, Color.LightGray, RoundedCornerShape(6.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Document Live Preview",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color(0xFF1E293B)
                                        )
                                        Text(
                                            text = "Page 1 of $pageCount (Rendered Locally 🔒)",
                                            fontSize = 10.5.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Options for specific tools
                    when (tool.id) {
                        "pdf_watermark" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedTextField(
                                value = watermarkText,
                                onValueChange = { watermarkText = it },
                                label = { Text("Watermark Text (e.g., CONFIDENTIAL, DRAFT)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Watermark Opacity: ${(watermarkOpacity * 100).toInt()}%", fontSize = 12.sp)
                            Slider(
                                value = watermarkOpacity,
                                onValueChange = { watermarkOpacity = it },
                                valueRange = 0.1f..0.8f
                            )
                        }

                        "page_numbering" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedTextField(
                                value = pagePrefix,
                                onValueChange = { pagePrefix = it },
                                label = { Text("Prefix Text (e.g. 'Page ', '#', 'P. ')") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        "sign_pdf" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("Draw E-Signature below (finger sign):", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .border(1.5.dp, DudiRedBorder, RoundedCornerShape(10.dp))
                                    .background(Color.White)
                                    .pointerInput(Unit) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            signaturePoints.add(change.position)
                                        }
                                    }
                            ) {
                                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                    for (i in 0 until signaturePoints.size - 1) {
                                        val p1 = signaturePoints[i]
                                        val p2 = signaturePoints[i+1]
                                        if (kotlin.math.abs(p1.x - p2.x) < 40f && kotlin.math.abs(p1.y - p2.y) < 40f) {
                                            drawLine(
                                                color = Color(0xFF1E3A8A),
                                                start = p1,
                                                end = p2,
                                                strokeWidth = 6f,
                                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                                            )
                                        }
                                    }
                                }
                                if (signaturePoints.isEmpty()) {
                                    Text(
                                        "Draw your signature using finger here...",
                                        color = Color.LightGray,
                                        fontSize = 11.5.sp,
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { signaturePoints.clear() },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Clear Pad", fontSize = 11.sp)
                                }
                                Text("Verification Secure Stamp", fontSize = 11.sp, color = Color(0xFF15803D), fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = signerName,
                                onValueChange = { signerName = it },
                                label = { Text("Signer Name / Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        "edge_scanner" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("Smart Document Camera Scan Mode", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DudiRedPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Capture high-clarity document pages via camera, apply auto-crop bounds, and render crisp PDF scans.", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            if (scannedImages.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .border(1.2.dp, DudiRedBorder, RoundedCornerShape(8.dp))
                                        .background(DudiRedContainer.copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = DudiRedPrimary, modifier = Modifier.size(28.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("No scanned pages captured yet", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { showInAppScannerLocal = true },
                                                colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("📷 Capture Page", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    try {
                                                        multipleScannerPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                                    } catch (e: Exception) {
                                                        Toast.makeText(context, "Gallery unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("📁 Pick Gallery", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        androidx.compose.material3.TextButton(
                                            onClick = {
                                                try {
                                                    val bmp = com.example.nativecore.SamplePdfGenerator.createSampleOcrBitmap()
                                                    val f = com.example.nativecore.PdfEngineUtils.getOutputFile(context, "SamplePage_${System.currentTimeMillis()}", "jpg")
                                                    java.io.FileOutputStream(f).use { out -> bmp.compress(Bitmap.CompressFormat.JPEG, 95, out) }
                                                    val u = com.example.nativecore.PdfEngineUtils.getShareableUri(context, f)
                                                    scannedImages = listOf(u)
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "Failed to load sample: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        ) {
                                            Text("⚡ Load Instant Test Document", fontSize = 11.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Picked ${scannedImages.size} pages for processing", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF15803D))
                                    androidx.compose.material3.TextButton(onClick = { scannedImages = emptyList() }) {
                                        Text("Clear All ❌", fontSize = 11.sp, color = DudiRedPrimary)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                ) {
                                    Button(
                                        onClick = { showInAppScannerLocal = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("+ 📷 Add Page", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            try {
                                                multipleScannerPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Gallery unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("+ 📁 Add Gallery", fontSize = 11.sp)
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(scannedImages) { uri ->
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .border(1.dp, Color.LightGray, RoundedCornerShape(6.dp))
                                                .clip(RoundedCornerShape(6.dp))
                                        ) {
                                            Box(modifier = Modifier.fillMaxSize().background(Color.DarkGray)) {
                                                Box(modifier = Modifier.fillMaxSize().border(1.dp, Color.Green).padding(4.dp).border(0.5.dp, Color.Green.copy(alpha = 0.5f)))
                                            }
                                            Text("Crop ✅", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomCenter).background(Color.Black.copy(alpha = 0.7f)).fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            
                            Text("Page Filter Enhancement Preview:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val filters = listOf("Magic Color", "High Contrast Mono", "Original Grayscale")
                                filters.forEach { f ->
                                    FilterChip(
                                        selected = scannerMode == f,
                                        onClick = { scannerMode = f },
                                        label = { Text(f, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DudiRedContainer,
                                            selectedLabelColor = DudiRedPrimary
                                        )
                                    )
                                }
                            }

                            if (showInAppScannerLocal) {
                                androidx.compose.ui.window.Dialog(
                                    onDismissRequest = { showInAppScannerLocal = false },
                                    properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
                                ) {
                                    com.example.ui.components.InAppCameraScanner(
                                        onPageCaptured = { uri, bmp ->
                                            scannedImages = scannedImages + uri
                                            showInAppScannerLocal = false
                                        },
                                        onClose = { showInAppScannerLocal = false }
                                    )
                                }
                            }
                        }

                        "pdf_to_excel" -> {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Spreadsheet Grid Extraction Preview", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DudiRedPrimary)
                            Text("Rips out all tabular grids, numeric data, and structures into an offline-friendly CSV file. (Excel fully compatible).", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        "pdf_to_ppt" -> {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Presentation Compiler", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DudiRedPrimary)
                            Text("Translates paragraphs and chapters from the PDF into slide outline sections offline.", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        "add_blank_page" -> {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Blank Sheet Appender", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DudiRedPrimary)
                            Text("Appends a clean white formatted page spacer onto the end of this document offline.", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        "pdf_viewer_native" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            selectedUri?.let { uri ->
                                val viewerDocState by produceState<Triple<Boolean, java.io.File?, Int>>(
                                    initialValue = Triple(true, null, 0),
                                    uri
                                ) {
                                    value = withContext(Dispatchers.IO) {
                                        try {
                                            val f = PdfEngineUtils.createTempFileFromUri(context, uri)
                                            val count = PdfEngineUtils.getPdfPageCount(f)
                                            Triple(false, f, count)
                                        } catch (_: Exception) {
                                            Triple(false, null, 0)
                                        }
                                    }
                                }
                                val viewerFile = viewerDocState.second
                                val viewerPageCount = viewerDocState.third

                                DisposableEffect(viewerFile) {
                                    onDispose {
                                        viewerFile?.delete()
                                    }
                                }

                                if (viewerDocState.first) {
                                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = DudiRedPrimary)
                                    }
                                } else if (viewerFile != null && viewerPageCount > 0) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text("Native Offline PDF Reader Mode", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF15803D))
                                        Spacer(modifier = Modifier.height(8.dp))

                                        LazyColumn(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(380.dp)
                                                .border(1.2.dp, DudiRedBorder, RoundedCornerShape(10.dp))
                                                .background(Color(0xFFF9FAFB))
                                                .padding(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            items(viewerPageCount) { index ->
                                                val pageBitmap by produceState<Bitmap?>(initialValue = null, viewerFile, index) {
                                                    value = withContext(Dispatchers.IO) {
                                                        try {
                                                            PdfEngineUtils.renderPdfPageToBitmap(viewerFile, index, 800)
                                                        } catch (_: Exception) {
                                                            null
                                                        }
                                                    }
                                                }

                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(6.dp),
                                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                                    border = androidx.compose.foundation.BorderStroke(0.8.dp, Color.LightGray)
                                                ) {
                                                    Column(modifier = Modifier.padding(6.dp)) {
                                                        Text("Page ${index + 1} of $viewerPageCount", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 2.dp))
                                                        val currentPageBmp = pageBitmap
                                                        if (currentPageBmp != null) {
                                                            androidx.compose.foundation.Image(
                                                                bitmap = currentPageBmp.asImageBitmap(),
                                                                contentDescription = "Page ${index + 1}",
                                                                modifier = Modifier.fillMaxWidth()
                                                            )
                                                        } else {
                                                            Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                                                                CircularProgressIndicator(color = DudiRedPrimary)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Text("Failed to read document safely from storage.", color = Color.Red, fontSize = 12.sp)
                                }
                            } ?: run {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                        .border(1.2.dp, DudiRedBorder, RoundedCornerShape(8.dp))
                                        .background(DudiRedContainer.copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = DudiRedPrimary, modifier = Modifier.size(28.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("No document selected", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Please click 'Browse PDF' to select and read instantly.", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }

                        "crop_pdf" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("Border Crop Margin: ${(cropPercent * 100).toInt()}%", fontSize = 12.sp)
                            Slider(
                                value = cropPercent,
                                onValueChange = { cropPercent = it },
                                valueRange = 0.03f..0.20f
                            )
                        }

                        "qr_stamp" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedTextField(
                                value = qrContent,
                                onValueChange = { qrContent = it },
                                label = { Text("QR Code / Link to Stamp") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        "duplex_split" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FilterChip(
                                    selected = extractOdd,
                                    onClick = { extractOdd = true },
                                    label = { Text("Odd Pages (1, 3, 5...)") }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                FilterChip(
                                    selected = !extractOdd,
                                    onClick = { extractOdd = false },
                                    label = { Text("Even Pages (2, 4, 6...)") }
                                )
                            }
                        }

                        "reorder_pages" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FilterChip(
                                    selected = reverseOrder,
                                    onClick = { reverseOrder = true },
                                    label = { Text("Reverse Order (Backwards)") }
                                )
                            }
                        }

                        "compare_pdf" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("Document 2 for Comparison:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            pickSecondPdfLauncher.launch(arrayOf("application/pdf"))
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "File picker unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (secondCompareUri != null) "Doc 2 Selected ✅" else "📁 Select Doc 2",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            val u = com.example.nativecore.SamplePdfGenerator.createSamplePdf(context, "Dudi_Sample_Compare_Doc2.pdf", 3)
                                            secondCompareUri = u
                                            android.widget.Toast.makeText(context, "Sample Doc 2 Loaded!", android.widget.Toast.LENGTH_SHORT).show()
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Failed to load sample: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("⚡ Load Sample 2", fontSize = 11.sp)
                                }
                            }
                            if (secondCompareUri != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Second document loaded and ready for differential analysis.", fontSize = 11.sp, color = Color(0xFF15803D))
                            }
                        }

                        "split_range" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("Specify Page Range to Extract:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = rangeInput,
                                onValueChange = { rangeInput = it },
                                label = { Text("e.g. 1-3, 5 or 2, 4") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = rangeInput == "1-2",
                                    onClick = { rangeInput = "1-2" },
                                    label = { Text("Pages 1-2", fontSize = 11.sp) }
                                )
                                FilterChip(
                                    selected = rangeInput == "1",
                                    onClick = { rangeInput = "1" },
                                    label = { Text("Cover Page Only", fontSize = 11.sp) }
                                )
                                FilterChip(
                                    selected = rangeInput == "2-4",
                                    onClick = { rangeInput = "2-4" },
                                    label = { Text("Pages 2-4", fontSize = 11.sp) }
                                )
                            }
                        }

                        "word_counter" -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("Keyword Search (Optional):", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = keywordInput,
                                onValueChange = { keywordInput = it },
                                label = { Text("Enter keyword to count (e.g. total, invoice, date)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Analyzes entire document text, calculating word count, character count, and keyword occurrences 100% offline.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        "pdf_metadata" -> {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Deep Document Architecture & Cryptographic Hash", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DudiRedPrimary)
                            Text("Inspects internal PDF header version, page catalog, encryption dictionary, and calculates full SHA-256 integrity hash locally on your device.", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Execute Button
            val executeInteractionSource = remember { MutableInteractionSource() }
            Button(
                onClick = {
                    when (tool.id) {
                        "pdf_watermark" -> selectedUri?.let { viewModel.addWatermark(it, watermarkText, watermarkOpacity) }
                        "page_numbering" -> selectedUri?.let { viewModel.addPageNumbers(it, pagePrefix) }
                        "sign_pdf" -> selectedUri?.let { viewModel.signPdf(it, signerName, signatureSeal) }
                        "pdf_to_images" -> selectedUri?.let { viewModel.convertPdfToImages(it) }
                        "grayscale_pdf" -> selectedUri?.let { viewModel.convertToGrayscale(it) }
                        "invert_colors" -> selectedUri?.let { viewModel.invertPdfColors(it) }
                        "crop_pdf" -> selectedUri?.let { viewModel.cropPdf(it, cropPercent) }
                        "flatten_pdf" -> selectedUri?.let { viewModel.flattenPdf(it) }
                        "unlock_pdf" -> selectedUri?.let { viewModel.unlockPdf(it) }
                        "extract_text" -> selectedUri?.let { viewModel.extractPlainText(it) }
                        "notepad_to_pdf" -> viewModel.createPdfFromText(noteTitle, noteBody)
                        "duplex_split" -> selectedUri?.let { viewModel.splitDuplex(it, extractOdd) }
                        "reorder_pages" -> selectedUri?.let { viewModel.reorderPages(it, reverseOrder) }
                        "ram_cleaner" -> { ramBoostResult = viewModel.runRamBoost() }
                        "repair_pdf" -> selectedUri?.let { viewModel.repairPdf(it) }
                        "compare_pdf" -> selectedUri?.let { viewModel.comparePdfs(it, secondCompareUri ?: it) }
                        "qr_stamp" -> selectedUri?.let { viewModel.embedQrStamp(it, qrContent) }
                        "hardware_benchmark" -> { benchmarkResult = viewModel.runHardwareBenchmark() }
                        "extract_images" -> selectedUri?.let { viewModel.convertPdfToImages(it) }
                        "pdf_viewer_native" -> selectedUri?.let { viewModel.flattenPdf(it) }
                        "pdf_to_excel" -> selectedUri?.let { viewModel.convertPdfToExcel(it) }
                        "pdf_to_ppt" -> selectedUri?.let { viewModel.convertPdfToPpt(it) }
                        "add_blank_page" -> selectedUri?.let { viewModel.addBlankPage(it) }
                        "edge_scanner" -> { viewModel.scanDocumentToPdf(scannedImages, scannerMode) }
                        "pdf_metadata" -> selectedUri?.let { viewModel.inspectPdfMetadata(it) }
                        "word_counter" -> selectedUri?.let { viewModel.countWordsAndKeywords(it, keywordInput) }
                        "split_range" -> selectedUri?.let { viewModel.splitPagesByRange(it, rangeInput) }
                    }
                },
                enabled = !isProcessing && (selectedUri != null || tool.id in listOf("notepad_to_pdf", "ram_cleaner", "hardware_benchmark") || (tool.id == "edge_scanner" && scannedImages.isNotEmpty())),
                colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                shape = RoundedCornerShape(12.dp),
                interactionSource = executeInteractionSource,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .bouncyButton(executeInteractionSource)
                    .magicalGlowBorder(
                        colors = listOf(Color(0xFFE5322D), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFFE5322D)),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .testTag("btn_execute_universal_tool")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFDE047))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (tool.id) {
                        "ram_cleaner" -> "Boost Device RAM & Clear Heap"
                        "hardware_benchmark" -> "Run Native CPU Benchmark"
                        "notepad_to_pdf" -> "Create PDF from Note"
                        "pdf_viewer_native" -> "Verify & Close Document"
                        "edge_scanner" -> "✨ Convert Scanned Pages to PDF"
                        else -> "✨ Execute ${tool.title} (Native CPU)"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
