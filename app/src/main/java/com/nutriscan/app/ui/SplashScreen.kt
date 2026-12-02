package com.nutriscan.app.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.R
import com.nutriscan.app.auth.GoogleAuthManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import com.nutriscan.app.ui.permissions.PermissionGate
import com.nutriscan.app.ui.permissions.PermissionUtils

import com.nutriscan.app.ui.screens.HealthOnboardingScreen

@Composable
fun NutriScanRootNavigation() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nutriscan_prefs", android.content.Context.MODE_PRIVATE) }
    var hasPermissions by remember { mutableStateOf(PermissionUtils.arePermissionsCompleted(context)) }
    var isSplashActive by remember { mutableStateOf(!GoogleAuthManager.isLoggedIn(context)) }
    var isHealthOnboarded by remember { mutableStateOf(prefs.getBoolean("health_profile_onboarded", false)) }

    if (!hasPermissions) {
        PermissionGate(
            onPermissionsSatisfied = {
                hasPermissions = true
            }
        )
    } else if (isSplashActive) {
        NutriScanVectorSplash(
            onFinished = {
                isSplashActive = false
                isHealthOnboarded = prefs.getBoolean("health_profile_onboarded", false)
            }
        )
    } else if (!isHealthOnboarded) {
        HealthOnboardingScreen(
            onFinished = {
                isHealthOnboarded = true
            }
        )
    } else {
        NutriScanApp(
            onSignOutRequested = {
                GoogleAuthManager.signOut(context) {
                    isSplashActive = true
                }
            }
        )
    }
}

@Composable
fun NutriScanVectorSplash(onFinished: () -> Unit) {
    val context = LocalContext.current

    // Check if user is already logged in
    val alreadyLoggedIn = remember { GoogleAuthManager.isLoggedIn(context) }
    var isSigningIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showLoginUi by remember { mutableStateOf(alreadyLoggedIn.not()) }

    // If already logged in, show splash animation for 1.2s then transition directly into app
    LaunchedEffect(alreadyLoggedIn) {
        if (alreadyLoggedIn) {
            delay(1200)
            onFinished()
        } else {
            delay(600)
            showLoginUi = true
        }
    }

    // Google Sign-In Activity Result Launcher
    val signInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.data != null) {
            val parseResult = GoogleAuthManager.parseSignInResult(result.data)
            parseResult.onSuccess { user ->
                GoogleAuthManager.saveUser(context, user)
                // Instantly sync user session to Cloudflare D1 in background
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    com.nutriscan.app.network.CloudflareClient.syncUserSession(user)
                }
                isSigningIn = false
                onFinished()
            }.onFailure { err ->
                isSigningIn = false
                if (err is com.google.android.gms.common.api.ApiException && err.statusCode == 12501) {
                    errorMessage = null
                } else {
                    errorMessage = "Login: ${err.message ?: "Please try again"}"
                }
            }
        } else {
            isSigningIn = false
        }
    }

    // 1. Slow, organic ambient background motion (White + Soft Grey + Mint Green)
    val infiniteTransition = rememberInfiniteTransition(label = "AmbientMotion")

    val driftX by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "DriftX"
    )

    val driftY by infiniteTransition.animateFloat(
        initialValue = 0.0f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "DriftY"
    )

    // 2. Slow-motion organic emblem entrance & breathing animations
    var hasStartedEntrance by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        hasStartedEntrance = true
    }

    val entranceScale by animateFloatAsState(
        targetValue = if (hasStartedEntrance) 1f else 0.75f,
        animationSpec = tween(durationMillis = 1400, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)),
        label = "EntranceScale"
    )

    val entranceAlpha by animateFloatAsState(
        targetValue = if (hasStartedEntrance) 1f else 0f,
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        label = "EntranceAlpha"
    )

    val slowPulseScale by infiniteTransition.animateFloat(
        initialValue = 0.975f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SlowPulse"
    )

    val slowFloatY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SlowFloat"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Dynamic slowly moving White-Grey-Green ambient mesh gradient
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val dynamicStart = Offset(w * driftX, h * (1f - driftY))
            val dynamicEnd = Offset(w * (1f - driftX), h * driftY)

            val gradientBrush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFFFFF), // Pure White
                    Color(0xFFF1F5F9), // Soft Cloud Grey
                    Color(0xFFE6F4EA), // Subtle Organic Mint
                    Color(0xFFD1FAE5), // Fresh Sage Green
                    Color(0xFFF8FAFC)  // Crisp Off-White
                ),
                start = dynamicStart,
                end = dynamicEnd
            )

            drawRect(brush = gradientBrush)
        }

        // Center Brand & Animated Pure SVG Sprout Emblem (NO background circle, pure logo)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(bottom = if (showLoginUi && !alreadyLoggedIn) 120.dp else 0.dp)
        ) {
            // Direct Pure Vector Emblem with Smooth Slow-Motion Animation
            Icon(
                painter = painterResource(id = R.drawable.ic_nutriscan_emblem),
                contentDescription = "NutriScan Emblem",
                tint = Color(0xFF059669),
                modifier = Modifier
                    .size(105.dp)
                    .graphicsLayer {
                        scaleX = slowPulseScale * entranceScale
                        scaleY = slowPulseScale * entranceScale
                        translationY = slowFloatY
                        alpha = entranceAlpha
                    }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Clean, Bold Brand Typography
            Text(
                text = "NUTRISCAN",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 4.sp,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "INTELLIGENT BIO-NUTRITION",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = Color(0xFF059669)
            )
        }

        // =========================================================
        // BOTTOM LOGIN / ONBOARDING DOCK (SAME UI/UX AS SPLASH)
        // =========================================================
        AnimatedVisibility(
            visible = showLoginUi && !alreadyLoggedIn,
            enter = fadeIn(tween(600)) + slideInVertically(initialOffsetY = { it / 3 }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFEF2F2),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            fontSize = 11.sp,
                            color = Color(0xFFDC2626),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Official Google Sign-In Card Button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isSigningIn) {
                            isSigningIn = true
                            errorMessage = null
                            try {
                                val intent = GoogleAuthManager.getSignInIntent(context)
                                signInLauncher.launch(intent)
                            } catch (e: Exception) {
                                isSigningIn = false
                                errorMessage = e.localizedMessage ?: "Failed to open Google sign-in"
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color(0xFF10B981),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Connecting Google Account...",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E293B)
                            )
                        } else {
                            // Authentic Official Google 'G' Multi-Color Vector
                            Icon(
                                painter = painterResource(id = R.drawable.ic_google_g),
                                contentDescription = "Google",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Continue with Google",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B),
                                letterSpacing = (-0.2).sp
                            )
                        }
                    }
                }

                // Skip / Explore as Guest Option
                Row(
                    modifier = Modifier
                        .clickable { onFinished() }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Explore as Guest / Skip",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "›",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Security & Health Privacy Tagline
                Text(
                    text = "🔒 On-Device Encryption · Zero Ads · HIPAA Aligned",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Default bottom copyright pill for initial splash transition
        if (!showLoginUi || alreadyLoggedIn) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(20.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🌿 100% Free Public Health • Zero Ads",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF047857)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "© 2026 NutriScan Inc. All rights reserved.",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}
