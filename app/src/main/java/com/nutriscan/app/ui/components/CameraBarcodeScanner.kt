package com.nutriscan.app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors

import androidx.camera.core.Camera
import androidx.camera.core.CameraControl
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.AutoAwesome

@Composable
fun CameraBarcodeScanner(
    modifier: Modifier = Modifier,
    onBarcodeDetected: (String) -> Unit,
    onIngredientsDetected: ((String) -> Unit)? = null,
    onManualCapture: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
        }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    // Laser Animation
    val infiniteTransition = rememberInfiniteTransition(label = "ScannerLaser")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LaserY"
    )

    // Flashlight / Torch State
    var isTorchOn by remember { mutableStateOf(false) }
    var isAutoFlashActive by remember { mutableStateOf(false) }
    var cameraControlRef by remember { mutableStateOf<CameraControl?>(null) }
    var isVerifyingTarget by remember { mutableStateOf(false) }
    var verificationStatusText by remember { mutableStateOf("Hold packaging steady inside frame") }

    fun toggleTorch(enable: Boolean, isAuto: Boolean = false) {
        isTorchOn = enable
        isAutoFlashActive = isAuto && enable
        cameraControlRef?.enableTorch(enable)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(265.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                LiveCameraPreview(
                    isTorchRequested = isTorchOn,
                    onCameraReady = { camera ->
                        cameraControlRef = camera.cameraControl
                    },
                    onLowLightOrStruggling = {
                        // If camera detects low light or is struggling to scan, auto turn on flash!
                        if (!isTorchOn) {
                            toggleTorch(enable = true, isAuto = true)
                        }
                    },
                    onTargetStabilizing = { isStabilizing ->
                        isVerifyingTarget = isStabilizing
                        verificationStatusText = if (isStabilizing) {
                            "Verifying barcode... Keep steady"
                        } else {
                            "Hold packaging steady inside frame"
                        }
                    },
                    onBarcodeDetected = { code ->
                        // Auto-turn OFF flashlight immediately on successful detection
                        toggleTorch(enable = false)
                        isVerifyingTarget = false
                        verificationStatusText = "Target Verified! Fetching information..."
                        onBarcodeDetected(code)
                    },
                    onTextDetected = if (onIngredientsDetected != null) { text ->
                        // Auto-turn OFF flashlight immediately on successful detection
                        toggleTorch(enable = false)
                        isVerifyingTarget = false
                        verificationStatusText = "Nutrition Label Detected! Analyzing..."
                        onIngredientsDetected(text)
                    } else null
                )

                // Animated Laser Reticle
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val beamY = h * laserProgress
                    val laserColor = if (isVerifyingTarget) Color(0xFFFDE047) else Color(0xFF00E676)

                    drawLine(
                        brush = Brush.horizontalGradient(
                            0.0f to Color.Transparent,
                            0.25f to laserColor.copy(alpha = 0.6f),
                            0.5f to laserColor,
                            0.75f to laserColor.copy(alpha = 0.6f),
                            1.0f to Color.Transparent
                        ),
                        start = Offset(24f, beamY),
                        end = Offset(w - 24f, beamY),
                        strokeWidth = 3.5.dp.toPx()
                    )
                }

                // Center Target Crosshair (Changes color when locking/verifying target)
                val targetBorderColor = if (isVerifyingTarget) Color(0xFFFDE047) else Color(0xFF00E676).copy(alpha = 0.85f)
                Box(
                    modifier = Modifier
                        .size(155.dp, 115.dp)
                        .border(
                            width = if (isVerifyingTarget) 2.5.dp else 2.dp,
                            color = targetBorderColor,
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isVerifyingTarget) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.6f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    color = Color(0xFFFDE047),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Locking...",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFDE047)
                                )
                            }
                        }
                    }
                }

                // Top Floating Control Bar: Torch Toggle & Auto-Flash Indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Auto-Flash Mode Tag
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isAutoFlashActive) Color(0xFFEAB308).copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.55f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isAutoFlashActive) Color(0xFFFDE047) else Color.White.copy(alpha = 0.2f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (isAutoFlashActive) Color.Black else Color(0xFF00E676),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isAutoFlashActive) "Auto-Flash ON" else "Smart Auto-Flash",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAutoFlashActive) Color.Black else Color.White
                            )
                        }
                    }

                    // Manual Flashlight Toggle Button
                    IconButton(
                        onClick = {
                            toggleTorch(enable = !isTorchOn, isAuto = false)
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isTorchOn) Color(0xFF00E676) else Color.Black.copy(alpha = 0.65f))
                            .border(
                                1.5.dp,
                                if (isTorchOn) Color(0xFF00E676) else Color.White.copy(alpha = 0.4f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = if (isTorchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = if (isTorchOn) "Torch Off" else "Torch On",
                            tint = if (isTorchOn) Color.Black else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Bottom Status Banner Inside Viewfinder
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = verificationStatusText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isVerifyingTarget) Color(0xFFFDE047) else Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = "Camera Permission",
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Camera Permission Needed",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Grant access to scan physical food barcodes live with ML Kit",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { launcher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                    ) {
                        Text("Grant Camera Access", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Camera Shutter Button Below Scanner Viewfinder
        if (onManualCapture != null && hasCameraPermission) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .border(3.dp, Color(0xFF00E676), CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00E676))
                        .clickable {
                            // Turn off torch on capture
                            toggleTorch(enable = false)
                            onManualCapture()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = "Capture Now",
                        tint = Color.Black,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tap to Capture & Scan Manually",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF94A3B8)
            )
        }
    }
}

@Composable
fun FoodPhotoCaptureView(
    modifier: Modifier = Modifier,
    onPhotoConfirmed: (detectedContent: String) -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
        }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    var isCaptured by remember { mutableStateOf(false) }
    var detectedContent by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                LiveCameraPreview(
                    onBarcodeDetected = { code ->
                        if (!isCaptured) detectedContent = code
                    },
                    onTextDetected = { text ->
                        if (!isCaptured && text.length > detectedContent.length) {
                            detectedContent = text
                        }
                    }
                )

                if (isCaptured) {
                    // Frozen capture overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF00E676).copy(alpha = 0.2f),
                                border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF00E676))
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF00E676),
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .size(36.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Photo Captured",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ready to analyze nutrition and calories",
                                fontSize = 12.sp,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                } else {
                    // Frame guide for food plate
                    Box(
                        modifier = Modifier
                            .size(190.dp)
                            .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                    )
                    Text(
                        text = "Position food plate inside frame",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Camera Permission Required",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { launcher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                    ) {
                        Text("Allow Camera", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (isCaptured) {
            // Captured state: Retake [X] and Confirm [✓]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // X (Retake) Button
                Button(
                    onClick = { isCaptured = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Close,
                        contentDescription = "Retake",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retake (✕)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                }

                // ✓ (Confirm & Analyze) Button
                Button(
                    onClick = {
                        isCaptured = false
                        val finalPayload = detectedContent.ifBlank { "Whole Food Meal Plate" }
                        onPhotoConfirmed(finalPayload)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Check,
                        contentDescription = "Confirm",
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan Photo (✓)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                }
            }
        } else {
            // Normal Camera Shutter Button
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .border(4.dp, Color.White, CircleShape)
                        .padding(5.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable {
                            if (hasCameraPermission) {
                                isCaptured = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00E676))
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap Shutter to Take Food Photo",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

@Composable
fun LiveCameraPreview(
    isTorchRequested: Boolean = false,
    onCameraReady: ((Camera) -> Unit)? = null,
    onLowLightOrStruggling: (() -> Unit)? = null,
    onTargetStabilizing: ((Boolean) -> Unit)? = null,
    onBarcodeDetected: (String) -> Unit,
    onTextDetected: ((String) -> Unit)? = null
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var lastScannedBarcode by remember { mutableStateOf<String?>(null) }
    var lastScanTime by remember { mutableLongStateOf(0L) }
    var lastOcrTime by remember { mutableLongStateOf(0L) }
    var lowLightCounter by remember { mutableIntStateOf(0) }
    var scanningStartTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Multi-frame candidate stabilization tracking
    var candidateBarcode by remember { mutableStateOf<String?>(null) }
    var candidateBarcodeCount by remember { mutableIntStateOf(0) }
    var candidateBarcodeFirstSeenTime by remember { mutableLongStateOf(0L) }

    var candidateOcrText by remember { mutableStateOf<String?>(null) }
    var candidateOcrCount by remember { mutableIntStateOf(0) }
    var candidateOcrFirstSeenTime by remember { mutableLongStateOf(0L) }

    DisposableEffect(Unit) {
        onDispose {
            try {
                activeCamera?.cameraControl?.enableTorch(false)
            } catch (e: Exception) {
                // Ignore cleanup error
            }
            cameraExecutor.shutdown()
        }
    }

    LaunchedEffect(isTorchRequested, activeCamera) {
        try {
            activeCamera?.cameraControl?.enableTorch(isTorchRequested)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val barcodeOptions = BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(
                        Barcode.FORMAT_EAN_13,
                        Barcode.FORMAT_EAN_8,
                        Barcode.FORMAT_UPC_A,
                        Barcode.FORMAT_UPC_E,
                        Barcode.FORMAT_CODE_128,
                        Barcode.FORMAT_QR_CODE
                    )
                    .build()

                val barcodeScanner = BarcodeScanning.getClient(barcodeOptions)
                val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                    // Calculate Luminance (low-light detection)
                    val buffer = imageProxy.planes[0].buffer
                    val data = ByteArray(buffer.remaining().coerceAtMost(3200))
                    buffer.get(data)
                    var pixelSum = 0L
                    for (byte in data) {
                        pixelSum += (byte.toInt() and 0xFF)
                    }
                    val avgLuma = if (data.isNotEmpty()) (pixelSum / data.size).toInt() else 128

                    val timeElapsedScanning = System.currentTimeMillis() - scanningStartTime

                    // Auto-flashlight logic:
                    // If scene is dim (luma < 55) OR user is trying to scan for > 2.5 seconds without hit
                    if (avgLuma < 55 || (timeElapsedScanning > 2500 && avgLuma < 85)) {
                        lowLightCounter++
                        if (lowLightCounter > 3) {
                            ContextCompat.getMainExecutor(ctx).execute {
                                onLowLightOrStruggling?.invoke()
                            }
                        }
                    } else {
                        lowLightCounter = 0
                    }

                    processDualVisionProxy(
                        imageProxy = imageProxy,
                        barcodeScanner = barcodeScanner,
                        textRecognizer = textRecognizer,
                        onBarcodeSuccess = { rawBarcode ->
                            val now = System.currentTimeMillis()
                            // Multi-frame verification: Avoid hasty scanning on accidental frame
                            if (rawBarcode == candidateBarcode) {
                                candidateBarcodeCount++
                                val duration = now - candidateBarcodeFirstSeenTime
                                // Require at least 3 consistent frames AND ~550ms hold time
                                if (candidateBarcodeCount >= 3 && duration >= 550) {
                                    if (rawBarcode != lastScannedBarcode || (now - lastScanTime) > 3500) {
                                        lastScannedBarcode = rawBarcode
                                        lastScanTime = now
                                        candidateBarcode = null
                                        candidateBarcodeCount = 0
                                        ContextCompat.getMainExecutor(ctx).execute {
                                            onTargetStabilizing?.invoke(false)
                                            activeCamera?.cameraControl?.enableTorch(false)
                                            onBarcodeDetected(rawBarcode)
                                        }
                                    }
                                } else {
                                    ContextCompat.getMainExecutor(ctx).execute {
                                        onTargetStabilizing?.invoke(true)
                                    }
                                }
                            } else {
                                candidateBarcode = rawBarcode
                                candidateBarcodeCount = 1
                                candidateBarcodeFirstSeenTime = now
                                ContextCompat.getMainExecutor(ctx).execute {
                                    onTargetStabilizing?.invoke(true)
                                }
                            }
                        },
                        onTextSuccess = if (onTextDetected != null) { detectedText ->
                            val now = System.currentTimeMillis()
                            // Multi-frame OCR verification
                            if (candidateOcrText != null && (detectedText.take(25) == candidateOcrText?.take(25))) {
                                candidateOcrCount++
                                val ocrDuration = now - candidateOcrFirstSeenTime
                                if (candidateOcrCount >= 3 && ocrDuration >= 650) {
                                    if ((now - lastOcrTime) > 3500) {
                                        lastOcrTime = now
                                        candidateOcrText = null
                                        candidateOcrCount = 0
                                        ContextCompat.getMainExecutor(ctx).execute {
                                            onTargetStabilizing?.invoke(false)
                                            activeCamera?.cameraControl?.enableTorch(false)
                                            onTextDetected(detectedText)
                                        }
                                    }
                                } else {
                                    ContextCompat.getMainExecutor(ctx).execute {
                                        onTargetStabilizing?.invoke(true)
                                    }
                                }
                            } else {
                                candidateOcrText = detectedText
                                candidateOcrCount = 1
                                candidateOcrFirstSeenTime = now
                            }
                        } else null
                    )
                }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )
                    activeCamera = camera
                    onCameraReady?.invoke(camera)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}

@OptIn(ExperimentalGetImage::class)
private fun processDualVisionProxy(
    imageProxy: ImageProxy,
    barcodeScanner: com.google.mlkit.vision.barcode.BarcodeScanner,
    textRecognizer: TextRecognizer,
    onBarcodeSuccess: (String) -> Unit,
    onTextSuccess: ((String) -> Unit)?
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        barcodeScanner.process(image)
            .addOnSuccessListener { barcodes ->
                var foundBarcode = false
                for (barcode in barcodes) {
                    val rawValue = barcode.rawValue
                    // Ensure barcode has valid length (at least 8 digits) and isn't empty
                    if (!rawValue.isNullOrBlank() && rawValue.trim().length >= 8) {
                        foundBarcode = true
                        onBarcodeSuccess(rawValue.trim())
                        break
                    }
                }

                if (!foundBarcode && onTextSuccess != null) {
                    textRecognizer.process(image)
                        .addOnSuccessListener { visionText ->
                            val fullText = visionText.text.trim()
                            // Require substantial text (at least 35 chars) with digits and nutrition terms
                            if (fullText.length >= 35 && fullText.any { it.isDigit() }) {
                                val lower = fullText.lowercase()
                                val hasNutriIndicator = lower.contains("ingredient") ||
                                        lower.contains("nutrition") ||
                                        lower.contains("contains") ||
                                        lower.contains("serving") ||
                                        lower.contains("calories") ||
                                        lower.contains("protein") ||
                                        lower.contains("sugar") ||
                                        lower.contains("sodium") ||
                                        lower.contains("total fat") ||
                                        lower.contains("carbohydrate") ||
                                        lower.contains("energy") ||
                                        lower.contains("kcal")
                                if (hasNutriIndicator) {
                                    onTextSuccess(fullText)
                                }
                            }
                        }
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    } else {
        imageProxy.close()
    }
}
