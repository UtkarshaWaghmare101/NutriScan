package com.nutriscan.app.ui.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

enum class PermissionStep {
    STORAGE,
    NOTIFICATION,
    LOCATION,
    CAMERA,
    ALL_GRANTED
}

object PermissionUtils {
    fun hasStoragePermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Auto granted on older APIs
        }
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun hasCameraPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun arePermissionsCompleted(context: Context): Boolean {
        val prefs = context.getSharedPreferences("nutriscan_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("permissions_onboarded", false)) {
            return true
        }
        return hasStoragePermission(context) && hasLocationPermission(context) && hasCameraPermission(context)
    }

    fun getNextMissingStep(context: Context): PermissionStep {
        if (!hasStoragePermission(context)) return PermissionStep.STORAGE
        if (!hasNotificationPermission(context)) return PermissionStep.NOTIFICATION
        if (!hasLocationPermission(context)) return PermissionStep.LOCATION
        if (!hasCameraPermission(context)) return PermissionStep.CAMERA
        return PermissionStep.ALL_GRANTED
    }

    fun markPermissionsCompleted(context: Context) {
        context.getSharedPreferences("nutriscan_prefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("permissions_onboarded", true)
            .apply()
    }
}

@Composable
fun PermissionGate(
    onPermissionsSatisfied: () -> Unit
) {
    val context = LocalContext.current

    // Sequential list of permissions that NutriScan can introduce
    val allSteps = remember {
        listOf(
            PermissionStep.STORAGE,
            PermissionStep.NOTIFICATION,
            PermissionStep.LOCATION,
            PermissionStep.CAMERA
        )
    }

    // Keep only steps not yet granted
    val stepsList = remember {
        mutableStateListOf<PermissionStep>().apply {
            addAll(allSteps.filter { step ->
                when (step) {
                    PermissionStep.STORAGE -> !PermissionUtils.hasStoragePermission(context)
                    PermissionStep.NOTIFICATION -> !PermissionUtils.hasNotificationPermission(context)
                    PermissionStep.LOCATION -> !PermissionUtils.hasLocationPermission(context)
                    PermissionStep.CAMERA -> !PermissionUtils.hasCameraPermission(context)
                    else -> false
                }
            })
        }
    }

    var stepIndex by remember { mutableIntStateOf(0) }

    fun finishAllAndEnter() {
        PermissionUtils.markPermissionsCompleted(context)
        onPermissionsSatisfied()
    }

    fun advanceOrFinish() {
        if (stepIndex + 1 < stepsList.size) {
            stepIndex++
        } else {
            finishAllAndEnter()
        }
    }

    // If no permissions were missing at all, exit immediately
    LaunchedEffect(Unit) {
        if (stepsList.isEmpty()) {
            finishAllAndEnter()
        }
    }

    // Launchers for each permission type
    val storageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        advanceOrFinish()
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        advanceOrFinish()
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        advanceOrFinish()
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        advanceOrFinish()
    }

    if (stepsList.isEmpty() || stepIndex >= stepsList.size) {
        return
    }

    val currentStep = stepsList[stepIndex]
    val currentStepNumber = stepIndex + 1
    val totalStepsCount = stepsList.size

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF8FAFC)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            // Top Bar with Step Dots and "Skip All" Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Step Indicator Pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until totalStepsCount) {
                        Box(
                            modifier = Modifier
                                .height(5.dp)
                                .width(if (i == stepIndex) 24.dp else 10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (i == stepIndex) Color(0xFF047857) else Color(0xFFCBD5E1))
                        )
                    }
                }

                // Global "Skip All" Button
                Surface(
                    onClick = { finishAllAndEnter() },
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE2E8F0).copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Skip All",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569)
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Skip All",
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            // Main Centered Permission Card
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                when (currentStep) {
                    PermissionStep.STORAGE -> {
                        PermissionCard(
                            stepIndex = currentStepNumber,
                            totalSteps = totalStepsCount,
                            icon = Icons.Default.FolderSpecial,
                            iconTint = Color(0xFF3B82F6),
                            title = "Storage & Database Access",
                            subtitle = "Encrypted Offline Data & Cache",
                            description = "NutriScan can use storage access to initialize local food databases, audit components, and cache nutrition logs privately on your device.",
                            primaryButtonText = "Grant Storage Permission",
                            onPrimaryClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    storageLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
                                } else {
                                    storageLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                                }
                            },
                            canSkip = true,
                            onSkipClick = { advanceOrFinish() }
                        )
                    }
                    PermissionStep.NOTIFICATION -> {
                        PermissionCard(
                            stepIndex = currentStepNumber,
                            totalSteps = totalStepsCount,
                            icon = Icons.Default.NotificationsActive,
                            iconTint = Color(0xFF10B981),
                            title = "Health Notifications",
                            subtitle = "Real-time Interception Alerts",
                            description = "Receive instant alerts when scanning dangerous allergens, threshold exceedances, or when hydration reminders are due.",
                            primaryButtonText = "Allow Notifications",
                            onPrimaryClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    advanceOrFinish()
                                }
                            },
                            canSkip = true,
                            onSkipClick = { advanceOrFinish() }
                        )
                    }
                    PermissionStep.LOCATION -> {
                        PermissionCard(
                            stepIndex = currentStepNumber,
                            totalSteps = totalStepsCount,
                            icon = Icons.Default.LocationOn,
                            iconTint = Color(0xFFF59E0B),
                            title = "Regional Nutrition Alignment",
                            subtitle = "Precise or Approximate Regional Food Data",
                            description = "Location access matches regional ingredient regulations (US FDA, EU EFSA, FSSAI) and local product variations.",
                            primaryButtonText = "Choose Location Access",
                            onPrimaryClick = {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            canSkip = true,
                            onSkipClick = { advanceOrFinish() }
                        )
                    }
                    PermissionStep.CAMERA -> {
                        PermissionCard(
                            stepIndex = currentStepNumber,
                            totalSteps = totalStepsCount,
                            icon = Icons.Default.CameraAlt,
                            iconTint = Color(0xFF047857),
                            title = "Nutri Scanner Camera",
                            subtitle = "Barcode, QR & OCR AI Detection",
                            description = "Camera permission enables high-speed scanning for grocery barcodes, QR codes, and nutrition facts labels. You can also grant this contextually later inside the scanner.",
                            primaryButtonText = "Grant Camera Access",
                            onPrimaryClick = {
                                cameraLauncher.launch(Manifest.permission.CAMERA)
                            },
                            canSkip = true,
                            onSkipClick = { advanceOrFinish() }
                        )
                    }
                    PermissionStep.ALL_GRANTED -> {
                        CircularProgressIndicator(color = Color(0xFF047857))
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionCard(
    stepIndex: Int,
    totalSteps: Int,
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    description: String,
    primaryButtonText: String,
    onPrimaryClick: () -> Unit,
    canSkip: Boolean = false,
    onSkipClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Step Pill
            Surface(
                color = Color(0xFFF1F5F9),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = "STEP $stepIndex OF $totalSteps",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Icon Circle
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = iconTint,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = description,
                fontSize = 12.5.sp,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Primary Action Button
            Button(
                onClick = onPrimaryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857))
            ) {
                Text(
                    text = primaryButtonText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            if (canSkip) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onSkipClick) {
                    Text(
                        text = "Skip for Now",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}
