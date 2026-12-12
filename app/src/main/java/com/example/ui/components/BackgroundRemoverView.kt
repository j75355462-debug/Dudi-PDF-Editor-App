package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.nativecore.BackgroundRemoverEngine
import com.example.nativecore.BgReplaceMode
import com.example.nativecore.FileExportHelper
import com.example.nativecore.PdfEngineUtils
import com.example.ui.DudiPdfViewModel
import com.example.ui.theme.DudiRedBorder
import com.example.ui.theme.DudiRedContainer
import com.example.ui.theme.DudiRedPrimary
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

@Composable
fun BackgroundRemoverView(
    viewModel: DudiPdfViewModel,
    initialImageUri: Uri? = null,
    onClose: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var processedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var outputFile by remember { mutableStateOf<File?>(null) }

    var isProcessing by remember { mutableStateOf(false) }
    var progressStatus by remember { mutableStateOf("Initializing Magic Cutout...") }
    var progressPercent by remember { mutableIntStateOf(0) }

    var tolerance by remember { mutableFloatStateOf(30f) }
    var selectedBgMode by remember { mutableStateOf(BgReplaceMode.TRANSPARENT) }
    var customBgColor by remember { mutableIntStateOf(android.graphics.Color.TRANSPARENT) }

    var showJaduiRevealAnimation by remember { mutableStateOf(false) }

    // Picker Launchers
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    sourceBitmap = bmp
                    processedBitmap = null
                    outputFile = null
                    showJaduiRevealAnimation = false
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load image: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            sourceBitmap = bmp
            processedBitmap = null
            outputFile = null
            showJaduiRevealAnimation = false
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                cameraLauncher.launch(null)
            } catch (e: Exception) {
                Toast.makeText(context, "Camera unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Camera permission is required to capture photo", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchGalleryPicker() {
        try {
            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } catch (e: Exception) {
            Toast.makeText(context, "Gallery unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchCameraWithPermission() {
        try {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
            if (granted) {
                cameraLauncher.launch(null)
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Camera unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    // Load initial image if provided
    LaunchedEffect(initialImageUri) {
        if (initialImageUri != null && sourceBitmap == null) {
            try {
                context.contentResolver.openInputStream(initialImageUri)?.use { stream ->
                    sourceBitmap = BitmapFactory.decodeStream(stream)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun executeRemoval() {
        val src = sourceBitmap ?: return
        isProcessing = true
        showJaduiRevealAnimation = false
        scope.launch {
            try {
                val (resultBmp, file) = BackgroundRemoverEngine.removeBackground(
                    context = context,
                    sourceBitmap = src,
                    tolerance = tolerance,
                    replaceMode = selectedBgMode,
                    customColor = customBgColor,
                    onProgress = { pct, status ->
                        progressPercent = pct
                        progressStatus = status
                    }
                )
                processedBitmap = resultBmp
                outputFile = file
                showJaduiRevealAnimation = true
                viewModel.recordRecentDocument(file, "bg_remover", "Magic Transparent PNG", 1)
            } catch (e: Exception) {
                Toast.makeText(context, "Background Removal Failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            } finally {
                isProcessing = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        // Hero Header Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF06B6D4).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.magic_orb_glow),
                        contentDescription = "Magic Orb",
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "✨ AI Magic Background Remover",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    Text(
                        text = "100% On-Device Cutout • Zero Cloud Uploads",
                        fontSize = 11.sp,
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Main Image Display / Canvas
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, if (processedBitmap != null) Color(0xFF06B6D4) else DudiRedBorder, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center
                ) {
                    // Transparency Checkerboard Pattern background
                    TransparencyCheckerboard(modifier = Modifier.fillMaxSize())

                    val resBmp = processedBitmap
                    val srcBmp = sourceBitmap
                    if (isProcessing) {
                        // USER'S ANIMATED GLOWING CELESTIAL ORB WHILE PROCESSING
                        MagicOrbProcessingOverlay(
                            status = progressStatus,
                            progressPercent = progressPercent
                        )
                    } else if (resBmp != null) {
                        // JADUI REVEAL ANIMATED IMAGE
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showJaduiRevealAnimation,
                            enter = fadeIn(tween(800)) + scaleIn(tween(800, easing = FastOutSlowInEasing))
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Image(
                                    bitmap = resBmp.asImageBitmap(),
                                    contentDescription = "Cutout Result",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Sparkle badge top right
                                Surface(
                                    color = Color(0xFF0F172A).copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Jadui Cutout ✨", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else if (srcBmp != null) {
                        // Original Source Image
                        Image(
                            bitmap = srcBmp.asImageBitmap(),
                            contentDescription = "Original Photo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Empty State Placeholder
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.magic_orb_glow),
                                contentDescription = null,
                                modifier = Modifier.size(72.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Upload any photo, document or signature",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Background will be erased instantly in device RAM",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { launchGalleryPicker() },
                                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pick Gallery", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { launchCameraWithPermission() },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Take Camera", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    try {
                                        val bmp = com.example.nativecore.SamplePdfGenerator.createSampleOcrBitmap()
                                        sourceBitmap = bmp
                                        processedBitmap = null
                                        outputFile = null
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Failed to load sample: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Text("⚡ Load Sample Photo For Quick Test", fontSize = 11.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // If image loaded, show Pick New / Camera controls
                if (sourceBitmap != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { launchGalleryPicker() },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("📁 Change Image", fontSize = 11.sp)
                        }
                        if (processedBitmap != null) {
                            OutlinedButton(
                                onClick = {
                                    processedBitmap = null
                                    outputFile = null
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Original", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Removal & Background Tuning Controls
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DudiRedBorder, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Background Replace Options:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedBgMode == BgReplaceMode.TRANSPARENT,
                        onClick = {
                            selectedBgMode = BgReplaceMode.TRANSPARENT
                            if (processedBitmap != null) executeRemoval()
                        },
                        label = { Text("Transparent (PNG)", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = selectedBgMode == BgReplaceMode.WHITE,
                        onClick = {
                            selectedBgMode = BgReplaceMode.WHITE
                            if (processedBitmap != null) executeRemoval()
                        },
                        label = { Text("Studio White", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = selectedBgMode == BgReplaceMode.STUDIO_BLUE,
                        onClick = {
                            selectedBgMode = BgReplaceMode.STUDIO_BLUE
                            if (processedBitmap != null) executeRemoval()
                        },
                        label = { Text("Passport Blue", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = selectedBgMode == BgReplaceMode.NEON_RED,
                        onClick = {
                            selectedBgMode = BgReplaceMode.NEON_RED
                            if (processedBitmap != null) executeRemoval()
                        },
                        label = { Text("Dudi Red", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = selectedBgMode == BgReplaceMode.BLACK,
                        onClick = {
                            selectedBgMode = BgReplaceMode.BLACK
                            if (processedBitmap != null) executeRemoval()
                        },
                        label = { Text("Deep Black", fontSize = 11.sp) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tolerance Slider
                Text(
                    text = "Edge Smoothing / Cutout Tolerance: ${tolerance.toInt()}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = tolerance,
                    onValueChange = { tolerance = it },
                    valueRange = 15f..65f,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Primary Remove Background Button
                Button(
                    onClick = { executeRemoval() },
                    enabled = !isProcessing && sourceBitmap != null,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_remove_background_magic")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.magic_orb_glow),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isProcessing) "Removing Background..." else "✨ Remove Background (AI Magic)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF38BDF8)
                    )
                }
            }
        }

        // Export & Download Options when result is available
        val outFile = outputFile
        if (processedBitmap != null && outFile != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, Color(0xFF86EFAC), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Background Removed Successfully! ✨",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF15803D)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "High-resolution transparent cutout saved locally in phone storage (${PdfEngineUtils.formatFileSize(outFile.length())}).",
                        fontSize = 11.5.sp,
                        color = Color(0xFF166534)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    try {
                                        val uri = FileExportHelper.saveFileToDownloads(context, outFile)
                                        if (uri != null) {
                                            Toast.makeText(context, "Transparent PNG saved to Downloads! 📥", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Failed to save file to Downloads", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Download failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("btn_download_cutout_png")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Download PNG", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                try {
                                    val shareUri = PdfEngineUtils.getShareableUri(context, outFile)
                                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "image/png"
                                        putExtra(android.content.Intent.EXTRA_STREAM, shareUri)
                                        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(android.content.Intent.createChooser(intent, "Share Cutout Image"))
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Unable to share image: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("btn_share_cutout_png")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share PNG", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Animated glowing celestial magic orb overlay matching user's uploaded asset
 */
@Composable
private fun MagicOrbProcessingOverlay(
    status: String,
    progressPercent: Int
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF030712).copy(alpha = 0.88f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Rotating and Pulsing Orb
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .scale(scale)
                    .rotate(rotation),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.magic_orb_glow),
                    contentDescription = "Pulsing Magic Orb",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "✨ AI Magic Background Remover",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color(0xFF38BDF8)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$status ($progressPercent%)",
                fontSize = 11.5.sp,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Animated Scanning Beam
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF0284C7))
            )
        }
    }
}

/**
 * Transparency Checkerboard Canvas
 */
@Composable
private fun TransparencyCheckerboard(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val squareSize = 24f
        val cols = (size.width / squareSize).toInt() + 1
        val rows = (size.height / squareSize).toInt() + 1

        val lightColor = Color(0xFFFFFFFF)
        val darkColor = Color(0xFFE2E8F0)

        for (c in 0 until cols) {
            for (r in 0 until rows) {
                val color = if ((c + r) % 2 == 0) lightColor else darkColor
                drawRect(
                    color = color,
                    topLeft = Offset(c * squareSize, r * squareSize),
                    size = androidx.compose.ui.geometry.Size(squareSize, squareSize)
                )
            }
        }
    }
}
