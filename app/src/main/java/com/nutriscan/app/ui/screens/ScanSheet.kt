package com.nutriscan.app.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nutriscan.app.data.ScanResult
import com.nutriscan.app.data.SearchSuggestion
import com.nutriscan.app.network.NutriScanService
import com.nutriscan.app.ui.WarningsCard
import com.nutriscan.app.ui.XRayCard
import com.nutriscan.app.ui.components.CameraBarcodeScanner
import com.nutriscan.app.ui.theme.LocalNutriColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanBottomSheet(
    isScanning: Boolean,
    currentResult: ScanResult?,
    initialMealType: String = "Lunch",
    initialMode: Int = 0, // 0 = Barcode Scanner (Default), 1 = OCR Camera, 2 = Food Search
    onClose: () -> Unit,
    onRunScan: (String) -> Unit,
    onLogFood: (ScanResult, String) -> Unit,
    onClearResult: (() -> Unit)? = null
) {
    val colors = LocalNutriColors.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var scanQuery by remember { mutableStateOf("") }
    // Tab 0 = Barcode Scanner (Default), Tab 1 = OCR Camera
    var selectedTab by remember { mutableIntStateOf(if (initialMode == 0 || initialMode == 1) initialMode else 0) }
    var selectedMealType by remember { mutableStateOf(initialMealType) }
    var foodLoggedSuccess by remember { mutableStateOf(false) }

    // Live search suggestions
    var suggestions by remember { mutableStateOf<List<SearchSuggestion>>(emptyList()) }
    var isSearchingOnline by remember { mutableStateOf(false) }
    var searchJob by remember { mutableStateOf<Job?>(null) }

    fun playBeep() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
        } catch (e: Exception) {
            // Ignore if audio permissions or device muted
        }
    }

    fun handleScanDetected(query: String) {
        if (query.isBlank() || isScanning) return
        playBeep()
        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
        scanQuery = query
        suggestions = emptyList()
        onRunScan(query)
    }

    fun triggerSearch(text: String) {
        scanQuery = text
        searchJob?.cancel()
        if (text.trim().length >= 2) {
            searchJob = coroutineScope.launch {
                delay(350)
                isSearchingOnline = true
                suggestions = NutriScanService.searchOnlineFoods(text)
                isSearchingOnline = false
            }
        } else {
            suggestions = emptyList()
        }
    }

    // Scroll to top when showing new results
    LaunchedEffect(currentResult) {
        if (currentResult != null) {
            listState.scrollToItem(0)
            foodLoggedSuccess = false
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onClose,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.background
        ) {
            // =========================================================================
            // SCENARIO 1: SCAN COMPLETE -> DEDICATED FULL NUTRITION INFO REPORT
            // Camera viewfinder is completely closed! Full product details shown.
            // =========================================================================
            if (currentResult != null) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    // Navigation Header: Back to Scanner + Screen Title + Close Dialog
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onClearResult?.invoke() },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.surfaceVariant)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Scan Another Item",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Nutritional Breakdown",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Nutrition & Ingredients",
                                    fontSize = 11.5.sp,
                                    color = colors.textMuted
                                )
                            }

                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.surfaceVariant)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // 1. Always-Visible Product Header Card (Photo / Icon + Name + Brand + Live Badge)
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.surface),
                            border = BorderStroke(1.dp, colors.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (currentResult.imageUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = currentResult.imageUrl,
                                        contentDescription = currentResult.productName,
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.QrCodeScanner,
                                            contentDescription = null,
                                            tint = colors.accentEmerald,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentResult.productName,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = currentResult.brand.ifEmpty { "Packaged Food" },
                                        fontSize = 12.5.sp,
                                        color = colors.textMuted
                                    )
                                    if (currentResult.barcode.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = colors.surfaceVariant,
                                            border = BorderStroke(0.5.dp, colors.cardBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.QrCode,
                                                    contentDescription = null,
                                                    tint = colors.accentEmerald,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (currentResult.barcode.startsWith("OCR")) "OCR Vision Scan" else "Barcode: ${currentResult.barcode}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colors.textPrimary
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = colors.accentEmerald.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "${currentResult.nutrients.calories.toInt()} kcal",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.accentEmerald,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                            )
                                        }
                                        Text(
                                            text = "Serving: ${currentResult.servingSize.ifBlank { "100g" }}",
                                            fontSize = 11.5.sp,
                                            color = colors.textMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Primary Diagnostic Verdict Banner (Top Priority: Shows RED ALERT on Database Mismatch)
                    item {
                        com.nutriscan.app.ui.components.DiagnosticVerdictBanner(currentResult)
                    }

                    val isMismatch = currentResult.isDatabaseMismatch || currentResult.verdict == "DATABASE_NOT_UPDATED"

                    // 3. Interactive "Log Food to Daily Diary" Section (Only for verified items)
                    if (!isMismatch) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = colors.accentEmerald.copy(alpha = 0.12f)),
                                border = BorderStroke(1.dp, colors.accentEmerald.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Log This Food to Daily Diary",
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "+${currentResult.nutrients.calories.toInt()} kcal",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = colors.accentEmerald
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Meal Type Selector
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(listOf("Breakfast", "Lunch", "Dinner", "Snack")) { mType ->
                                            FilterChip(
                                                selected = selectedMealType == mType,
                                                onClick = { selectedMealType = mType },
                                                label = { Text(mType, fontSize = 11.5.sp) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = colors.accentEmerald,
                                                    selectedLabelColor = Color.White
                                                )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                            onLogFood(currentResult, selectedMealType)
                                            foodLoggedSuccess = true
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.accentEmerald)
                                    ) {
                                        if (foodLoggedSuccess) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Logged to $selectedMealType! ✓", color = Color.Black, fontWeight = FontWeight.Bold)
                                        } else {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Add to Today's Meals", color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. AI Formulation & Ingredient Intelligence Card
                    if (currentResult.aiInsight.isNotBlank() && !isMismatch) {
                        item {
                            com.nutriscan.app.ui.components.AiIntelligenceCard(currentResult)
                        }
                    }

                    // 5. Why This Matches You
                    if (!isMismatch && currentResult.verdict != "AVOID_ALLERGEN" && currentResult.whyMatches.isNotEmpty()) {
                        item {
                            com.nutriscan.app.ui.components.WhyThisMatchesCard(currentResult)
                        }
                    }

                    // 6. Allergen Conflicts & Safe Substitutes
                    if (currentResult.isAllergenConflict || currentResult.verdict == "AVOID_ALLERGEN") {
                        if (currentResult.safeSubstitutes.isNotEmpty()) {
                            item {
                                com.nutriscan.app.ui.components.SafeSubstitutesCard(currentResult)
                            }
                        }
                    }

                    // 7. Personalized Health & Medical Warnings (Diabetic, Hypertensive, Celiac, Vegan, Allergies)
                    if (currentResult.medicineConflicts.isNotEmpty() || currentResult.warnings.isNotEmpty()) {
                        item { WarningsCard(currentResult) }
                    }

                    // 8. Core Nutritional Analysis (Macronutrient Deck & Micros)
                    if (!isMismatch) {
                        item {
                            com.nutriscan.app.ui.components.NutritionalAnalysisDeck(currentResult)
                        }
                    }

                    // 9. Forensic Ingredients Breakdown (Only real ingredients)
                    if (!isMismatch && currentResult.forensicIngredients.isNotEmpty()) {
                        item {
                            com.nutriscan.app.ui.components.ForensicIngredientsBreakdown(currentResult)
                        }
                    }

                    // 10. X-Ray Structural Bio-Matrix (if available)
                    if (!isMismatch && currentResult.xrayLayers.isNotEmpty()) {
                        item { XRayCard(currentResult) }
                    }

                    // 9. Scan Another Food Item Button
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = { onClearResult?.invoke() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, colors.accentEmerald)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = colors.accentEmerald)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scan Another Food Item", color = colors.accentEmerald, fontWeight = FontWeight.Bold)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(40.dp)) }
                }
            }
            // =========================================================================
            // SCENARIO 2: ACTIVE SCAN QUERY IN PROGRESS (Loading View)
            // =========================================================================
            else if (isScanning) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(52.dp),
                            color = colors.accentEmerald,
                            strokeWidth = 3.5.dp
                        )
                        Text(
                            text = "Fetching Food Information...",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Analyzing food nutrition and ingredients...",
                            fontSize = 12.5.sp,
                            color = colors.textMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            // =========================================================================
            // SCENARIO 3: SCANNER HUB & VIEWFINDER (Barcode + OCR Camera + Search)
            // =========================================================================
            else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    // Scanner Header
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.surfaceVariant)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(
                                    text = "Nutri Scanner",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Live Barcode & Smart OCR Camera",
                                    fontSize = 11.5.sp,
                                    color = colors.textMuted
                                )
                            }

                            IconButton(onClick = onClose) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = colors.textPrimary)
                            }
                        }
                    }

                    // 2 Clean Mode Tabs: [ Barcode Scanner ] [ OCR Camera ]
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceContainerLowest,
                            border = BorderStroke(0.8.dp, colors.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    Pair(0, "Barcode Scanner"),
                                    Pair(1, "OCR Camera")
                                ).forEach { (idx, title) ->
                                    val isSelected = selectedTab == idx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) Brush.linearGradient(
                                                    listOf(colors.primary, Color(0xFF2563EB))
                                                ) else Brush.linearGradient(
                                                    listOf(Color.Transparent, Color.Transparent)
                                                )
                                            )
                                            .clickable { selectedTab = idx }
                                            .padding(vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (idx == 0) Icons.Default.QrCodeScanner else Icons.Default.CameraAlt,
                                                contentDescription = null,
                                                tint = if (isSelected) Color.White else colors.textMuted,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = title,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.sp,
                                                color = if (isSelected) Color.White else colors.textMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Mode 0: PURE BARCODE SCANNER
                    if (selectedTab == 0) {
                        item {
                            CameraBarcodeScanner(
                                onBarcodeDetected = { handleScanDetected(it) },
                                onIngredientsDetected = null,
                                onManualCapture = null
                            )
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, colors.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = null,
                                        tint = colors.accentEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Aim laser directly at the product barcode",
                                        fontSize = 12.sp,
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                    // Mode 1: MERGED OCR CAMERA (Auto-detects Live + Shutter Button to Snap Photo)
                    else {
                        item {
                            CameraBarcodeScanner(
                                onBarcodeDetected = { handleScanDetected(it) },
                                onIngredientsDetected = { detectedText ->
                                    if (detectedText.length > 25) {
                                        handleScanDetected(detectedText)
                                    }
                                },
                                onManualCapture = {
                                    handleScanDetected(
                                        if (scanQuery.isNotBlank()) scanQuery else "Scanned Food Nutrition Panel"
                                    )
                                }
                            )
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, colors.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DocumentScanner,
                                        contentDescription = null,
                                        tint = colors.accentEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Auto-detects printed labels, or tap the green shutter button below to snap photo!",
                                        fontSize = 11.5.sp,
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Input & Quick Search Field
                    item {
                        OutlinedTextField(
                            value = scanQuery,
                            onValueChange = { triggerSearch(it) },
                            placeholder = { Text("Type food name...", fontSize = 12.5.sp) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = "Search", tint = colors.textMuted)
                            },
                            trailingIcon = {
                                if (isSearchingOnline) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = colors.accentEmerald)
                                } else if (scanQuery.isNotBlank()) {
                                    IconButton(onClick = { handleScanDetected(scanQuery) }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Scan", tint = colors.accentEmerald)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accentEmerald,
                                unfocusedBorderColor = colors.cardBorder
                            )
                        )
                    }

                    // Suggestions from Open Food Facts Database
                    if (suggestions.isNotEmpty()) {
                        item {
                            Text(
                                text = "Matching Foods (${suggestions.size}):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textMuted
                            )
                        }
                        items(suggestions) { item ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = colors.surface),
                                border = BorderStroke(1.dp, colors.cardBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        handleScanDetected(item.barcode.ifEmpty { item.name })
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (item.imageUrl.isNotEmpty()) {
                                        AsyncImage(
                                            model = item.imageUrl,
                                            contentDescription = item.name,
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.brand} • ${item.calories} kcal/100g",
                                            fontSize = 11.sp,
                                            color = colors.textMuted
                                        )
                                    }
                                    Surface(
                                        color = when (item.scoreGrade) {
                                            "a" -> Color(0xFF00E676)
                                            "b" -> Color(0xFF8BC34A)
                                            "c" -> Color(0xFFFFEB3B)
                                            "d" -> Color(0xFFFF9800)
                                            else -> Color(0xFFF44336)
                                        }.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = item.scoreGrade.uppercase(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = colors.textPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Quick Food Search Chips
                    item {
                        Text(
                            text = "Quick Food Search",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                listOf(
                                    "Oatmeal" to "🥣 Oatmeal",
                                    "Greek Yogurt" to "🥛 Greek Yogurt",
                                    "Almond Milk" to "🌱 Almond Milk",
                                    "Brown Rice" to "🍚 Brown Rice",
                                    "Fresh Apple" to "🍎 Fresh Apple"
                                )
                            ) { (query, label) ->
                                AssistChip(
                                    onClick = { handleScanDetected(query) },
                                    label = { Text(label, fontSize = 11.5.sp) }
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(30.dp)) }
                }
            }
        }
    }
}
