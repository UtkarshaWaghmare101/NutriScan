package com.nutriscan.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.data.ScanResult
import com.nutriscan.app.data.UserMedicalProfile
import com.nutriscan.app.nativecore.NativeEngine
import com.nutriscan.app.network.NutriScanService
import com.nutriscan.app.ui.components.AppTab
import com.nutriscan.app.ui.components.NutriBottomBar
import com.nutriscan.app.ui.screens.*
import com.nutriscan.app.ui.theme.DarkNutriColors
import com.nutriscan.app.ui.theme.LightNutriColors
import com.nutriscan.app.ui.theme.LocalNutriColors
import kotlinx.coroutines.launch

@Composable
fun NutriScanApp(
    onSignOutRequested: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()

    val context = androidx.compose.ui.platform.LocalContext.current
    // 1. Nutrition Management Engine (Persistent SQLite Vault)
    val nutritionManager = remember { com.nutriscan.app.data.NutritionManager(context) }

    // 2. DYNAMIC DARK / LIGHT THEME STATE (Backed by SQLite Vault)
    val isDarkMode = nutritionManager.isDarkMode
    val currentColors = if (isDarkMode) DarkNutriColors else LightNutriColors

    // 3. Active Bottom Navigation Tab
    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var showScanSheet by remember { mutableStateOf(false) }
    var activeMealCategory by remember { mutableStateOf("Breakfast") }
    var activeScanMode by remember { mutableIntStateOf(0) } // Default: 0 = Barcode Scanner

    // 4. Scan State
    var isScanning by remember { mutableStateOf(false) }
    var currentResult by remember { mutableStateOf<ScanResult?>(null) }

    fun executeScan(targetQuery: String) {
        coroutineScope.launch {
            isScanning = true
            NativeEngine.enqueueScanTask(System.currentTimeMillis().toString(), targetQuery)
            val result = NutriScanService.scanBarcodeOrSearch(targetQuery, nutritionManager.userProfile)
            currentResult = result
            nutritionManager.logRecentScan(result)
            isScanning = false
        }
    }

    // 5. Bottom Nav Bar Scroll-Aware Visibility
    var isNavBarVisible by remember { mutableStateOf(true) }

    val m3ColorScheme = if (isDarkMode) {
        androidx.compose.material3.darkColorScheme(
            surface = currentColors.surface,
            background = currentColors.background,
            onSurface = currentColors.textPrimary,
            onBackground = currentColors.textPrimary,
            surfaceContainer = currentColors.surfaceContainerLow,
            surfaceContainerLow = currentColors.surfaceContainerLow,
            surfaceContainerLowest = currentColors.surfaceContainerLowest
        )
    } else {
        androidx.compose.material3.lightColorScheme(
            surface = currentColors.surface,
            background = currentColors.background,
            onSurface = currentColors.textPrimary,
            onBackground = currentColors.textPrimary,
            surfaceContainer = currentColors.surfaceContainerLow,
            surfaceContainerLow = currentColors.surfaceContainerLow,
            surfaceContainerLowest = currentColors.surfaceContainerLowest
        )
    }

    CompositionLocalProvider(LocalNutriColors provides currentColors) {
        MaterialTheme(colorScheme = m3ColorScheme) {
            Scaffold(
            bottomBar = {
                NutriBottomBar(
                    currentTab = currentTab,
                    onTabSelected = {
                        currentTab = it
                        isNavBarVisible = true
                    },
                    onScanClick = {
                        activeScanMode = 0 // Barcode Scanner Default
                        activeMealCategory = "Lunch"
                        showScanSheet = true
                        isNavBarVisible = true
                    },
                    isVisible = true
                )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = currentColors.background
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .background(currentColors.background)
            ) {
                // Smooth animated transition between the screens
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "TabTransition"
                ) { targetTab ->
                    when (targetTab) {
                        AppTab.HOME -> {
                            HomeScreen(
                                nutritionManager = nutritionManager,
                                onQuickScan = { query ->
                                    executeScan(query)
                                    showScanSheet = true
                                },
                                onOpenScanner = { mealType ->
                                    activeMealCategory = mealType
                                    showScanSheet = true
                                },
                                onAddWater = { delta ->
                                    nutritionManager.addWater(delta)
                                },
                                onScrollVisibilityChanged = { visible ->
                                    isNavBarVisible = visible
                                },
                                onOpenInsights = {
                                    currentTab = AppTab.INSIGHTS
                                    isNavBarVisible = true
                                },
                                onOpenProfile = {
                                    currentTab = AppTab.PROFILE
                                    isNavBarVisible = true
                                }
                            )
                        }
                        AppTab.INSIGHTS, AppTab.MORE -> {
                            InsightsScreen(
                                nutritionManager = nutritionManager,
                                onTriggerQuery = { query ->
                                    executeScan(query)
                                    showScanSheet = true
                                }
                            )
                        }
                        AppTab.HISTORY, AppTab.RECENT -> {
                            HistoryScreen(
                                nutritionManager = nutritionManager,
                                onSelectRecent = { query ->
                                    executeScan(query)
                                    showScanSheet = true
                                }
                            )
                        }
                        AppTab.PROFILE, AppTab.ACCOUNT, AppTab.ABOUT -> {
                            ProfileScreen(
                                userProfile = nutritionManager.userProfile,
                                onProfileChange = { nutritionManager.updateUserProfile(it) },
                                isDarkMode = isDarkMode,
                                onToggleDarkMode = { nutritionManager.toggleDarkMode(it) },
                                onResetVault = {
                                    nutritionManager.resetToDefaults()
                                },
                                onSignOut = onSignOutRequested
                            )
                        }
                        AppTab.SCAN -> {
                            ScanScreen(
                                nutritionManager = nutritionManager,
                                onOpenScanner = { mode ->
                                    activeMealCategory = "Lunch"
                                    activeScanMode = mode
                                    showScanSheet = true
                                },
                                onTriggerScan = { query ->
                                    executeScan(query)
                                    activeScanMode = 0
                                    showScanSheet = true
                                }
                            )
                        }
                    }
                }
            }

            // Central Scan Sheet Overlay (Triggered by raised UPI style button)
            if (showScanSheet) {
                ScanBottomSheet(
                    isScanning = isScanning,
                    currentResult = currentResult,
                    initialMealType = activeMealCategory,
                    initialMode = activeScanMode,
                    onClose = { 
                        showScanSheet = false
                        currentResult = null
                    },
                    onRunScan = { query -> executeScan(query) },
                    onLogFood = { result, mealType ->
                        nutritionManager.logFood(result, mealType)
                    },
                    onClearResult = { currentResult = null }
                )
            }
        }
    }
}
}

// -------------------------------------------------------------
// REUSABLE CARDS FOR RESULT VISUALIZATION
// -------------------------------------------------------------

@Composable
fun ScoreDialCard(result: ScanResult) {
    val colors = LocalNutriColors.current
    val scoreColor = when {
        result.overallScore >= 75 -> colors.accentEmerald
        result.overallScore >= 50 -> colors.accentAmber
        else -> colors.accentRed
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = result.productName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = result.brand.ifEmpty { "Verified Nutrition Entry" },
                fontSize = 13.sp,
                color = colors.textMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Score Dial Circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(scoreColor.copy(alpha = 0.1f))
                    .border(5.dp, scoreColor, CircleShape)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${result.overallScore}",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = scoreColor
                    )
                    Text(
                        text = "/ 100",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scoreColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                color = when (result.novaGroup) {
                    1 -> colors.accentEmerald.copy(alpha = 0.15f)
                    4 -> colors.accentRed.copy(alpha = 0.15f)
                    else -> colors.accentAmber.copy(alpha = 0.15f)
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "NOVA Group ${result.novaGroup}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (result.novaGroup) {
                        1 -> colors.accentEmerald
                        4 -> colors.accentRed
                        else -> colors.accentAmber
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = result.summary,
                fontSize = 13.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun WarningsCard(result: ScanResult) {
    val colors = LocalNutriColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.accentRed.copy(alpha = 0.12f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.accentRed.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⚠️", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Medical Sentinel Alerts",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentRed
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            result.medicineConflicts.forEach { conflict ->
                Text(
                    text = "🚨 $conflict",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentRed,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }

            result.warnings.forEach { warning ->
                Text(
                    text = "• $warning",
                    fontSize = 13.sp,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun XRayCard(result: ScanResult) {
    val colors = LocalNutriColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🔬", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "X-Ray Layer-by-Layer Decomposition",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }
            Text(
                text = "Native nutrient density split across organic food layers.",
                fontSize = 12.sp,
                color = colors.textMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            result.xrayLayers.forEach { layer ->
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = layer.layerName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${layer.percentage}% (${layer.dominantNutrient})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.accentBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { layer.percentage / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = colors.accentBlue,
                        trackColor = colors.surfaceVariant
                    )
                    Text(
                        text = layer.description,
                        fontSize = 11.sp,
                        color = colors.textMuted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MacrosCard(result: ScanResult) {
    val colors = LocalNutriColors.current
    val nutrients = result.nutrients
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Nutritional Breakdown (per 100g)",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                NutrientTile("Calories", "${nutrients.calories.toInt()} kcal", colors.accentAmber)
                NutrientTile("Sugars", "${nutrients.sugars}g", colors.accentRed)
                NutrientTile("Protein", "${nutrients.protein}g", colors.accentEmerald)
                NutrientTile("Sodium", "${nutrients.sodiumMg.toInt()}mg", colors.accentBlue)
            }
        }
    }
}

@Composable
fun NutrientTile(label: String, value: String, color: Color) {
    val colors = LocalNutriColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(text = label, fontSize = 11.sp, color = colors.textMuted)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun IngredientsCard(result: ScanResult) {
    val colors = LocalNutriColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Extracted Ingredients",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = result.ingredients.ifEmpty { "Ingredients list unavailable." },
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = colors.textSecondary
            )
        }
    }
}
