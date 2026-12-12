package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.R
import com.example.nativecore.PdfEngineUtils
import com.example.nativecore.SamplePdfGenerator
import com.example.ui.theme.DudiRedPrimary
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

@Composable
fun InAppCameraScanner(
    onPageCaptured: (Uri, Bitmap) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    var cameraUnavailable by remember { mutableStateOf(false) }
    var isFlashOn by remember { mutableStateOf(false) }
    var cameraControl by remember { mutableStateOf<Camera?>(null) }
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    var isCapturing by remember { mutableStateOf(false) }

    // Crop Mode States
    var tempBitmapForCrop by remember { mutableStateOf<Bitmap?>(null) }
    var tempUriForCrop by remember { mutableStateOf<Uri?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            Toast.makeText(context, "Camera permission is needed for live scanning", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    if (bmp != null) {
                        val file = PdfEngineUtils.getOutputFile(context, "ScannedPage_${System.currentTimeMillis()}", "jpg")
                        FileOutputStream(file).use { out ->
                            bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
                        }
                        val shareUri = PdfEngineUtils.getShareableUri(context, file)
                        tempBitmapForCrop = bmp
                        tempUriForCrop = shareUri
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load image: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // System camera fallback with explicit FileProvider output
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var tempCameraFile by remember { mutableStateOf<File?>(null) }
    val systemCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = tempCameraFile
        val uri = tempCameraUri
        if (success && file != null && uri != null) {
            try {
                val bmp = BitmapFactory.decodeFile(file.absolutePath)
                if (bmp != null) {
                    tempBitmapForCrop = bmp
                    tempUriForCrop = uri
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Camera capture error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            try {
                permissionLauncher.launch(android.Manifest.permission.CAMERA)
            } catch (e: Exception) {
                cameraUnavailable = true
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("in_app_camera_scanner")
    ) {
        if (hasCameraPermission && !cameraUnavailable) {
            // Live CameraX View
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }

                    try {
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }

                                val capture = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .build()
                                imageCapture = capture

                                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                                cameraProvider.unbindAll()
                                val cam = cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    capture
                                )
                                cameraControl = cam
                            } catch (exc: Exception) {
                                cameraUnavailable = true
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                    } catch (exc: Exception) {
                        cameraUnavailable = true
                    }

                    previewView
                }
            )

            // Document Viewfinder Overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 3.dp.toPx()
                val cornerLength = 32.dp.toPx()
                val marginHoriz = size.width * 0.08f
                val marginVert = size.height * 0.16f
                val rectW = size.width - (marginHoriz * 2)
                val rectH = size.height - (marginVert * 2)

                // Darken outside viewfinder
                drawRect(
                    color = Color.Black.copy(alpha = 0.5f)
                )

                // Clear center
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(marginHoriz, marginVert),
                    size = Size(rectW, rectH),
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    blendMode = BlendMode.Clear
                )

                // Subtle inner grid guide
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.4f),
                    topLeft = Offset(marginHoriz, marginVert),
                    size = Size(rectW, rectH),
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Corner brackets in Dudi Red
                val redColor = Color(0xFFE5322D)
                // Top-Left
                drawLine(redColor, Offset(marginHoriz, marginVert), Offset(marginHoriz + cornerLength, marginVert), strokeWidth)
                drawLine(redColor, Offset(marginHoriz, marginVert), Offset(marginHoriz, marginVert + cornerLength), strokeWidth)

                // Top-Right
                drawLine(redColor, Offset(marginHoriz + rectW, marginVert), Offset(marginHoriz + rectW - cornerLength, marginVert), strokeWidth)
                drawLine(redColor, Offset(marginHoriz + rectW, marginVert), Offset(marginHoriz + rectW, marginVert + cornerLength), strokeWidth)

                // Bottom-Left
                drawLine(redColor, Offset(marginHoriz, marginVert + rectH), Offset(marginHoriz + cornerLength, marginVert + rectH), strokeWidth)
                drawLine(redColor, Offset(marginHoriz, marginVert + rectH), Offset(marginHoriz, marginVert + rectH - cornerLength), strokeWidth)

                // Bottom-Right
                drawLine(redColor, Offset(marginHoriz + rectW, marginVert + rectH), Offset(marginHoriz + rectW - cornerLength, marginVert + rectH), strokeWidth)
                drawLine(redColor, Offset(marginHoriz + rectW, marginVert + rectH), Offset(marginHoriz + rectW, marginVert + rectH - cornerLength), strokeWidth)
            }
        } else {
            // Camera unavailable or permission denied: Clean zero-glitch fallback
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Enhanced Hero Banner for Scanner Fallback
                Image(
                    painter = painterResource(id = R.drawable.scanner_illustration_1790403791165),
                    contentDescription = "Document Scanner Illustration",
                    modifier = Modifier.size(160.dp).clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Document Scanner Mode",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (!hasCameraPermission) {
                        "Camera permission is required to capture live pages. You can also pick documents from your gallery or load a test invoice."
                    } else {
                        "Live camera preview is unavailable in this environment. You can select an image from gallery or test with an instant document sample."
                    },
                    color = Color(0xFF94A3B8),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(24.dp))

                // Action 1: Gallery
                Button(
                    onClick = {
                        try {
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        } catch (e: Exception) {
                            Toast.makeText(context, "Gallery unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select Document from Gallery", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action 2: Load Instant Sample
                OutlinedButton(
                    onClick = {
                        try {
                            val bmp = SamplePdfGenerator.createSampleOcrBitmap()
                            val file = PdfEngineUtils.getOutputFile(context, "Sample_Invoice_${System.currentTimeMillis()}", "jpg")
                            FileOutputStream(file).use { out ->
                                bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
                            }
                            val shareUri = PdfEngineUtils.getShareableUri(context, file)
                            tempBitmapForCrop = bmp
                            tempUriForCrop = shareUri
                        } catch (e: Exception) {
                            Toast.makeText(context, "Failed to load sample: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = Color(0xFF10B981))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Load Sample Invoice (Instant Test)", color = Color.White, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action 3: Try System Camera
                OutlinedButton(
                    onClick = {
                        try {
                            val f = PdfEngineUtils.getOutputFile(context, "CameraPage_${System.currentTimeMillis()}", "jpg")
                            tempCameraFile = f
                            val u = PdfEngineUtils.getShareableUri(context, f)
                            tempCameraUri = u
                            systemCameraLauncher.launch(u)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Cannot open camera: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Launch System Camera", color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("Cancel / Go Back", color = Color.White)
                }
            }
        }

        // Top Control Bar (Close, Flash, Title)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.6f)
            ) {
                Text(
                    text = "Align Document in Frame",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            if (cameraControl != null) {
                IconButton(
                    onClick = {
                        try {
                            val nextFlash = !isFlashOn
                            isFlashOn = nextFlash
                            cameraControl?.cameraControl?.enableTorch(nextFlash)
                        } catch (e: Exception) {
                            isFlashOn = false
                            Toast.makeText(context, "Flash unavailable on this device", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = "Torch",
                        tint = if (isFlashOn) Color(0xFFFBBF24) else Color.White
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(42.dp))
            }
        }

        // Bottom Shutter & Picker Bar (when camera is live)
        if (hasCameraPermission && !cameraUnavailable) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 36.dp, start = 24.dp, end = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gallery button
                IconButton(
                    onClick = {
                        try {
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        } catch (e: Exception) {
                            Toast.makeText(context, "Gallery unavailable: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = Color.White)
                }

                // Main Circular Shutter Button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(4.dp, DudiRedPrimary, CircleShape)
                        .testTag("btn_camera_shutter")
                ) {
                    if (isCapturing) {
                        CircularProgressIndicator(color = DudiRedPrimary, modifier = Modifier.size(36.dp))
                    } else {
                        Button(
                            onClick = {
                                val cap = imageCapture
                                if (cap != null && !isCapturing) {
                                    isCapturing = true
                                    try {
                                        val photoFile = PdfEngineUtils.getOutputFile(
                                            context,
                                            "Scan_${System.currentTimeMillis()}",
                                            "jpg"
                                        )
                                        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

                                        cap.takePicture(
                                            outputOptions,
                                            ContextCompat.getMainExecutor(context),
                                            object : ImageCapture.OnImageSavedCallback {
                                                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                                    isCapturing = false
                                                    try {
                                                        val uri = PdfEngineUtils.getShareableUri(context, photoFile)
                                                        val bmp = BitmapFactory.decodeFile(photoFile.absolutePath)
                                                        if (bmp != null) {
                                                            tempBitmapForCrop = bmp
                                                            tempUriForCrop = uri
                                                        } else {
                                                            Toast.makeText(context, "Captured image could not be decoded", Toast.LENGTH_SHORT).show()
                                                        }
                                                    } catch (e: Exception) {
                                                        Toast.makeText(context, "Error processing capture: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                                    }
                                                }

                                                override fun onError(exc: ImageCaptureException) {
                                                    isCapturing = false
                                                    Toast.makeText(context, "Capture error: ${exc.message}", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        )
                                    } catch (e: Exception) {
                                        isCapturing = false
                                        Toast.makeText(context, "Camera capture failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                            shape = CircleShape,
                            modifier = Modifier.size(64.dp)
                        ) {}
                    }
                }

                // Sample Document Button
                IconButton(
                    onClick = {
                        try {
                            val bmp = SamplePdfGenerator.createSampleOcrBitmap()
                            val file = PdfEngineUtils.getOutputFile(context, "Sample_Invoice_${System.currentTimeMillis()}", "jpg")
                            FileOutputStream(file).use { out ->
                                bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
                            }
                            val shareUri = PdfEngineUtils.getShareableUri(context, file)
                            tempBitmapForCrop = bmp
                            tempUriForCrop = shareUri
                        } catch (e: Exception) {
                            Toast.makeText(context, "Failed to load sample: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Default.Description, contentDescription = "Sample Document", tint = Color.White)
                }
            }
        }

        // --- EXTREMELY POLISHED, INTERACTIVE CROP BOX SYSTEM OVERLAY ---
        val originalBmp = tempBitmapForCrop
        if (originalBmp != null) {
            var topCrop by remember { mutableStateOf(0.05f) }
            var bottomCrop by remember { mutableStateOf(0.05f) }
            var leftCrop by remember { mutableStateOf(0.05f) }
            var rightCrop by remember { mutableStateOf(0.05f) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Precision Border Crop ✂️",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        IconButton(onClick = { tempBitmapForCrop = null; tempUriForCrop = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    // Interactive Preview Card with Red Crop borders
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                            modifier = Modifier.wrapContentSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                // Draw Captured Image
                                Image(
                                    bitmap = originalBmp.asImageBitmap(),
                                    contentDescription = "Original",
                                    modifier = Modifier.sizeIn(maxHeight = 320.dp, maxWidth = 260.dp)
                                )

                                // Overlay Bounding Red Box representing crop margin
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val w = size.width
                                    val h = size.height
                                    val stroke = 2.5.dp.toPx()

                                    val x1 = leftCrop * w
                                    val y1 = topCrop * h
                                    val x2 = w - (rightCrop * w)
                                    val y2 = h - (bottomCrop * h)

                                    // Highlight crop area in red
                                    drawRect(
                                        color = Color(0xFFE5322D),
                                        topLeft = Offset(x1, y1),
                                        size = Size(x2 - x1, y2 - y1),
                                        style = Stroke(width = stroke)
                                    )

                                    // Highlight cropped-out area in translucent gray
                                    drawRect(
                                        color = Color.Black.copy(alpha = 0.5f),
                                        topLeft = Offset(0f, 0f),
                                        size = Size(x1, h)
                                    )
                                    drawRect(
                                        color = Color.Black.copy(alpha = 0.5f),
                                        topLeft = Offset(x2, 0f),
                                        size = Size(w - x2, h)
                                    )
                                    drawRect(
                                        color = Color.Black.copy(alpha = 0.5f),
                                        topLeft = Offset(x1, 0f),
                                        size = Size(x2 - x1, y1)
                                    )
                                    drawRect(
                                        color = Color.Black.copy(alpha = 0.5f),
                                        topLeft = Offset(x1, y2),
                                        size = Size(x2 - x1, h - y2)
                                    )
                                }
                            }
                        }
                    }

                    // Adjustment Sliders Card (Beautifully styled)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Adjust Crop Borders (Precision Sliders):",
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            // Sliders
                            val sliderColors = SliderDefaults.colors(
                                thumbColor = DudiRedPrimary,
                                activeTrackColor = DudiRedPrimary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Top", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(36.dp))
                                Slider(value = topCrop, onValueChange = { topCrop = it }, valueRange = 0f..0.45f, colors = sliderColors, modifier = Modifier.weight(1f))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Bottom", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(36.dp))
                                Slider(value = bottomCrop, onValueChange = { bottomCrop = it }, valueRange = 0f..0.45f, colors = sliderColors, modifier = Modifier.weight(1f))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Left", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(36.dp))
                                Slider(value = leftCrop, onValueChange = { leftCrop = it }, valueRange = 0f..0.45f, colors = sliderColors, modifier = Modifier.weight(1f))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Right", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(36.dp))
                                Slider(value = rightCrop, onValueChange = { rightCrop = it }, valueRange = 0f..0.45f, colors = sliderColors, modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // Crop execution confirmation button
                    Button(
                        onClick = {
                            try {
                                val ow = originalBmp.width
                                val oh = originalBmp.height

                                val pxL = (leftCrop * ow).toInt()
                                val pxR = (rightCrop * ow).toInt()
                                val pxT = (topCrop * oh).toInt()
                                val pxB = (bottomCrop * oh).toInt()

                                val finalW = ow - pxL - pxR
                                val finalH = oh - pxT - pxB

                                if (finalW > 10 && finalH > 10) {
                                    val croppedBmp = Bitmap.createBitmap(originalBmp, pxL, pxT, finalW, finalH)
                                    val croppedFile = PdfEngineUtils.getOutputFile(context, "Cropped_${System.currentTimeMillis()}", "jpg")
                                    FileOutputStream(croppedFile).use { out ->
                                        croppedBmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
                                    }
                                    val croppedUri = PdfEngineUtils.getShareableUri(context, croppedFile)

                                    onPageCaptured(croppedUri, croppedBmp)
                                    tempBitmapForCrop = null
                                    tempUriForCrop = null
                                } else {
                                    Toast.makeText(context, "Crop margins too large!", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Failed to crop: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Confirm Crop & Save Page ➔", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
