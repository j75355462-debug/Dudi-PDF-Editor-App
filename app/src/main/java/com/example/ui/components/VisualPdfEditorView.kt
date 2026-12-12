package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nativecore.DrawnStroke
import com.example.nativecore.EditableTextItem
import com.example.nativecore.PageEditState
import com.example.nativecore.PdfEngineUtils
import com.example.nativecore.PdfPageEditorEngine
import com.example.nativecore.SamplePdfGenerator
import com.example.nativecore.WhiteoutBox
import com.example.ui.DudiPdfViewModel
import com.example.ui.OperationResult
import com.example.ui.theme.DudiRedBorder
import com.example.ui.theme.DudiRedContainer
import com.example.ui.theme.DudiRedPrimary
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun VisualPdfEditorView(
    viewModel: DudiPdfViewModel,
    initialPdfUri: Uri? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedPdfUri by remember { mutableStateOf<Uri?>(initialPdfUri) }
    var currentPdfFile by remember { mutableStateOf<File?>(null) }
    var totalPages by remember { mutableIntStateOf(1) }
    var currentPageIndex by remember { mutableIntStateOf(0) }
    var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Page Edits Map: pageIndex -> PageEditState
    val pageEdits = remember { mutableStateMapOf<Int, PageEditState>() }

    var isSaving by remember { mutableStateOf(false) }
    var saveStatus by remember { mutableStateOf("Saving edited document...") }

    // Editor Tool Mode: TEXT, WHITEOUT, PEN, STAMP
    var activeEditorMode by remember { mutableStateOf("TEXT") }

    // New Text Item Inputs
    var textInput by remember { mutableStateOf("Enter Note / Correction") }
    var textSize by remember { mutableFloatStateOf(26f) }
    var selectedTextColor by remember { mutableIntStateOf(android.graphics.Color.BLACK) }
    var isTextBold by remember { mutableStateOf(true) }
    var isHighlightYellow by remember { mutableStateOf(false) }

    // File Picker
    val pickPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedPdfUri = uri
            pageEdits.clear()
        }
    }

    // Load PDF when URI changes
    LaunchedEffect(selectedPdfUri) {
        val uri = selectedPdfUri ?: return@LaunchedEffect
        try {
            val file = PdfEngineUtils.createTempFileFromUri(context, uri, prefix = "edit_doc_")
            currentPdfFile = file
            totalPages = PdfEngineUtils.getPdfPageCount(file).coerceAtLeast(1)
            currentPageIndex = 0
            currentBitmap = PdfPageEditorEngine.loadPageForEditing(file, 0, 1080)
        } catch (e: Exception) {
            Toast.makeText(context, "Error loading document: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    // Reload page bitmap when page changes
    LaunchedEffect(currentPageIndex, currentPdfFile) {
        val file = currentPdfFile ?: return@LaunchedEffect
        try {
            currentBitmap = PdfPageEditorEngine.loadPageForEditing(file, currentPageIndex, 1080)
        } catch (e: Exception) {
            Toast.makeText(context, "Error rendering page: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun getOrCreatePageState(page: Int): PageEditState {
        return pageEdits.getOrPut(page) { PageEditState(page) }
    }

    fun saveEditedPdf() {
        val file = currentPdfFile ?: return
        isSaving = true
        scope.launch {
            try {
                saveStatus = "Compositing text, whiteouts & annotations..."
                val outFile = PdfPageEditorEngine.savePdfWithEdits(
                    context = context,
                    originalPdfFile = file,
                    pageEdits = pageEdits,
                    onProgress = { cur, tot ->
                        saveStatus = "Rendering Page $cur of $tot..."
                    }
                )
                val pages = PdfEngineUtils.getPdfPageCount(outFile)
                viewModel.recordRecentDocument(outFile, "pdf_full_editor", "Edited Document", pages)
                viewModel.setLastOperationResult(
                    OperationResult(
                        outputFile = outFile,
                        toolTitle = "Visual PDF & Text Editor",
                        pageCount = pages,
                        resultSizeBytes = outFile.length(),
                        message = "All text edits, whiteout redactions, and signatures flattened into clean offline PDF! 📝✨"
                    )
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Save failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            } finally {
                isSaving = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        // Document Selection Bar
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DudiRedBorder, RoundedCornerShape(14.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectedPdfUri != null) "Document Loaded ($totalPages Pages)" else "No PDF Selected",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (selectedPdfUri != null) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Edit text, whiteout sections, add notes & stamps",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            try {
                                pickPdfLauncher.launch(arrayOf("application/pdf"))
                            } catch (e: Exception) {
                                Toast.makeText(context, "File picker unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("📁 Pick PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    if (selectedPdfUri == null) {
                        Button(
                            onClick = {
                                try {
                                    val u = SamplePdfGenerator.createSamplePdf(context, "Dudi_Sample_Editor_Doc.pdf", 3)
                                    selectedPdfUri = u
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Failed to load sample: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("⚡ Sample", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val pageBmp = currentBitmap
        if (currentPdfFile != null && pageBmp != null && pageBmp.width > 0 && pageBmp.height > 0) {
            // Page Navigator Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (currentPageIndex > 0) currentPageIndex-- },
                    enabled = currentPageIndex > 0
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Prev Page", tint = Color.White)
                }

                Text(
                    text = "Page ${currentPageIndex + 1} of $totalPages",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.White
                )

                IconButton(
                    onClick = { if (currentPageIndex < totalPages - 1) currentPageIndex++ },
                    enabled = currentPageIndex < totalPages - 1
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Page", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            var isScanningText by remember { mutableStateOf(false) }

            // Tool Mode Selection Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = isScanningText,
                    onClick = {
                        val bmp = currentBitmap ?: return@FilterChip
                        if (bmp.width <= 0 || bmp.height <= 0 || isScanningText) return@FilterChip
                        isScanningText = true
                        scope.launch {
                            try {
                                val blocks = com.example.nativecore.OcrPdfEngine.extractEditablePageTextBlocks(bmp)
                                if (blocks.isNotEmpty()) {
                                    val state = getOrCreatePageState(currentPageIndex)
                                    var addedCount = 0
                                    for ((rect, text) in blocks) {
                                        val leftP = (rect.left.toFloat() / bmp.width).coerceIn(0f, 0.95f)
                                        val topP = (rect.top.toFloat() / bmp.height).coerceIn(0f, 0.95f)
                                        val rightP = (rect.right.toFloat() / bmp.width).coerceIn(leftP + 0.02f, 1f)
                                        val bottomP = (rect.bottom.toFloat() / bmp.height).coerceIn(topP + 0.01f, 1f)

                                        val whiteout = WhiteoutBox(
                                            leftPercent = leftP,
                                            topPercent = topP,
                                            rightPercent = rightP,
                                            bottomPercent = bottomP,
                                            boxColor = android.graphics.Color.WHITE
                                        )
                                        val fontSize = (rect.height().toFloat() / bmp.height * 750f).coerceIn(12f, 44f)
                                        val item = EditableTextItem(
                                            text = text,
                                            xPercent = leftP,
                                            yPercent = topP,
                                            fontSize = fontSize,
                                            color = android.graphics.Color.BLACK,
                                            isBold = true
                                        )
                                        state.whiteouts.add(whiteout)
                                        state.textItems.add(item)
                                        addedCount++
                                    }
                                    Toast.makeText(context, "Detected $addedCount text blocks! Touch any text box to edit or move.", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "No text detected on Page ${currentPageIndex + 1}", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Text scan error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            } finally {
                                isScanningText = false
                            }
                        }
                    },
                    label = {
                        if (isScanningText) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp, color = DudiRedPrimary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Scanning...", fontSize = 11.5.sp)
                            }
                        } else {
                            Text("🔍 Edit Existing Text", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
                FilterChip(
                    selected = activeEditorMode == "TEXT",
                    onClick = { activeEditorMode = "TEXT" },
                    label = { Text("➕ Add Text", fontSize = 11.5.sp) }
                )
                FilterChip(
                    selected = activeEditorMode == "WHITEOUT",
                    onClick = { activeEditorMode = "WHITEOUT" },
                    label = { Text("⬜ Whiteout Eraser", fontSize = 11.5.sp) }
                )
                FilterChip(
                    selected = activeEditorMode == "STAMP",
                    onClick = { activeEditorMode = "STAMP" },
                    label = { Text("✍️ Stamp Seal", fontSize = 11.5.sp) }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mode Specific Inputs
            when (activeEditorMode) {
                "TEXT" -> {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            OutlinedTextField(
                                value = textInput,
                                onValueChange = { textInput = it },
                                label = { Text("Text to Insert on Page") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val colors = listOf(
                                        android.graphics.Color.BLACK to "Black",
                                        android.graphics.Color.RED to "Red",
                                        android.graphics.Color.BLUE to "Blue",
                                        android.graphics.Color.parseColor("#15803D") to "Green"
                                    )
                                    colors.forEach { (c, name) ->
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(Color(c))
                                                .border(
                                                    if (selectedTextColor == c) 2.dp else 0.5.dp,
                                                    if (selectedTextColor == c) Color.Yellow else Color.Gray,
                                                    CircleShape
                                                )
                                                .clickable { selectedTextColor = c }
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = isTextBold,
                                        onClick = { isTextBold = !isTextBold },
                                        label = { Text("Bold", fontSize = 11.sp) }
                                    )
                                    FilterChip(
                                        selected = isHighlightYellow,
                                        onClick = { isHighlightYellow = !isHighlightYellow },
                                        label = { Text("Highlight", fontSize = 11.sp) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (textInput.isNotBlank()) {
                                        val state = getOrCreatePageState(currentPageIndex)
                                        // Default placing near center/top
                                        val offsetFactor = (state.textItems.size * 0.08f) % 0.6f
                                        state.textItems.add(
                                            EditableTextItem(
                                                text = textInput,
                                                xPercent = 0.15f,
                                                yPercent = 0.25f + offsetFactor,
                                                fontSize = textSize,
                                                color = selectedTextColor,
                                                isBold = isTextBold,
                                                hasHighlightBg = isHighlightYellow,
                                                highlightColor = android.graphics.Color.YELLOW
                                            )
                                        )
                                        Toast.makeText(context, "Text Added! Drag on canvas to place. 📍", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().height(38.dp)
                            ) {
                                Text("+ Place Text on Document", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                "WHITEOUT" -> {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "⬜ Whiteout Eraser Box",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = DudiRedPrimary
                            )
                            Text(
                                text = "Places an opaque white rectangle to redact or blank out unwanted text or signatures.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    val state = getOrCreatePageState(currentPageIndex)
                                    val count = state.whiteouts.size
                                    val yOffset = (count * 0.10f) % 0.5f
                                    state.whiteouts.add(
                                        WhiteoutBox(
                                            leftPercent = 0.12f,
                                            topPercent = 0.35f + yOffset,
                                            rightPercent = 0.88f,
                                            bottomPercent = 0.42f + yOffset,
                                            boxColor = android.graphics.Color.WHITE
                                        )
                                    )
                                    Toast.makeText(context, "Whiteout Box Added! ⬜", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().height(38.dp)
                            ) {
                                Text("+ Add Whiteout Erase Box", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                "STAMP" -> {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "✍️ Instant Verification Stamp",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = DudiRedPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        val state = getOrCreatePageState(currentPageIndex)
                                        state.textItems.add(
                                            EditableTextItem(
                                                text = "APPROVED • DUDI VERIFIED 🔒",
                                                xPercent = 0.20f,
                                                yPercent = 0.85f,
                                                fontSize = 28f,
                                                color = android.graphics.Color.parseColor("#15803D"),
                                                isBold = true,
                                                hasHighlightBg = true,
                                                highlightColor = android.graphics.Color.parseColor("#DCFCE7")
                                            )
                                        )
                                        Toast.makeText(context, "Approved Stamp Added!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).height(38.dp)
                                ) {
                                    Text("APPROVED Stamp", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        val state = getOrCreatePageState(currentPageIndex)
                                        state.textItems.add(
                                            EditableTextItem(
                                                text = "CONFIDENTIAL • DO NOT COPY",
                                                xPercent = 0.20f,
                                                yPercent = 0.85f,
                                                fontSize = 28f,
                                                color = android.graphics.Color.RED,
                                                isBold = true,
                                                hasHighlightBg = true,
                                                highlightColor = android.graphics.Color.parseColor("#FEE2E2")
                                            )
                                        )
                                        Toast.makeText(context, "Confidential Stamp Added!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).height(38.dp)
                                ) {
                                    Text("CONFIDENTIAL", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Interactive PDF Page Canvas
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, DudiRedBorder, RoundedCornerShape(12.dp))
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(pageBmp.width.toFloat() / pageBmp.height.toFloat())
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    val boxW = maxWidth
                    val boxH = maxHeight

                    // Base Page Bitmap
                    Image(
                        bitmap = pageBmp.asImageBitmap(),
                        contentDescription = "PDF Page Canvas",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Render interactive overlays for current page
                    val currentState = pageEdits[currentPageIndex]
                    if (currentState != null) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Draw Whiteout boxes
                            for (box in currentState.whiteouts) {
                                drawRect(
                                    color = Color(box.boxColor),
                                    topLeft = Offset(box.leftPercent * w, box.topPercent * h),
                                    size = androidx.compose.ui.geometry.Size(
                                        (box.rightPercent - box.leftPercent) * w,
                                        (box.bottomPercent - box.topPercent) * h
                                    )
                                )
                                drawRect(
                                    color = Color.LightGray,
                                    topLeft = Offset(box.leftPercent * w, box.topPercent * h),
                                    size = androidx.compose.ui.geometry.Size(
                                        (box.rightPercent - box.leftPercent) * w,
                                        (box.bottomPercent - box.topPercent) * h
                                    ),
                                    style = Stroke(1.5f)
                                )
                            }
                        }

                        // Display Editable Text items with touch position
                        for (item in currentState.textItems) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(item.id) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            val newX = (item.xPercent + dragAmount.x / size.width).coerceIn(0.01f, 0.90f)
                                            val newY = (item.yPercent + dragAmount.y / size.height).coerceIn(0.01f, 0.95f)
                                            item.xPercent = newX
                                            item.yPercent = newY
                                        }
                                    }
                            ) {
                                Surface(
                                    color = if (item.hasHighlightBg) Color(item.highlightColor) else Color(0xFFF1F5F9).copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(4.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0284C7).copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(
                                            start = boxW * item.xPercent,
                                            top = boxH * item.yPercent
                                        )
                                ) {
                                    Text(
                                        text = item.text,
                                        color = Color(item.color),
                                        fontSize = (item.fontSize * 0.45f).sp,
                                        fontWeight = if (item.isBold) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Current Page Edits Summary & Remove/Edit List
            val currentState = pageEdits[currentPageIndex]
            if (currentState != null && (currentState.textItems.isNotEmpty() || currentState.whiteouts.isNotEmpty())) {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Text & Whiteout Edits on Page ${currentPageIndex + 1} (${currentState.textItems.size} text, ${currentState.whiteouts.size} erased)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    currentState.textItems.clear()
                                    currentState.whiteouts.clear()
                                }
                            ) {
                                Text("Clear Page", fontSize = 11.sp, color = DudiRedPrimary)
                            }
                        }

                        // Inline text editing list
                        currentState.textItems.forEachIndexed { idx, item ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White, RoundedCornerShape(8.dp))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#${idx + 1}", fontSize = 11.sp, fontWeight = FontWeight.Black, color = DudiRedPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                OutlinedTextField(
                                    value = item.text,
                                    onValueChange = { item.text = it },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).height(46.dp),
                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = {
                                        if (idx in currentState.textItems.indices) {
                                            currentState.textItems.removeAt(idx)
                                        }
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Save Edited PDF Button
            Button(
                onClick = { saveEditedPdf() },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_save_edited_pdf")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(saveStatus, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("💾 Save Edited PDF (Flatten & Export)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
