package com.nutriscan.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.data.NutritionManager
import com.nutriscan.app.data.RecentScanItem
import com.nutriscan.app.ui.theme.LocalNutriColors

data class HistoryAlertCardData(
    val id: String,
    val iconEmoji: String,
    val title: String,
    val message: String,
    val timeLabel: String,
    val tagText: String,
    val tagColor: Color,
    val containerBorderColor: Color
)

@Composable
fun HistoryScreen(
    nutritionManager: NutritionManager,
    onSelectRecent: (String) -> Unit
) {
    val colors = LocalNutriColors.current
    var selectedFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val recentScans = nutritionManager.recentScans

    // Filtered Scans List based on search & filter tabs
    val filteredList = remember(selectedFilter, searchQuery, recentScans.toList()) {
        recentScans.filter { item ->
            val matchQuery = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.brand.contains(searchQuery, ignoreCase = true) ||
                    item.category.contains(searchQuery, ignoreCase = true) ||
                    item.hazardAlert.contains(searchQuery, ignoreCase = true)
            val matchFilter = when (selectedFilter) {
                "Good Fit" -> item.verdict == "GOOD_FIT"
                "Alerts" -> item.verdict != "GOOD_FIT"
                else -> true
            }
            matchQuery && matchFilter
        }
    }

    var inspectingScanItem by remember { mutableStateOf<RecentScanItem?>(null) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            containerColor = colors.surface,
            title = { Text("Clear All History", fontWeight = FontWeight.Bold, color = colors.textPrimary) },
            text = { Text("Are you sure you want to clear your entire nutrition scan audit log?", color = colors.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        nutritionManager.clearAllScans()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentRed)
                ) {
                    Text("Clear All", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Cancel", color = colors.textPrimary)
                }
            }
        )
    }

    // Detail Inspection Dialog for selected history item
    if (inspectingScanItem != null) {
        val item = inspectingScanItem!!
        AlertDialog(
            onDismissRequest = { inspectingScanItem = null },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textPrimary,
            confirmButton = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val target = item.barcode.ifBlank { item.name }
                            inspectingScanItem = null
                            onSelectRecent(target)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accentEmerald),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Full Scan Sheet", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                    Button(
                        onClick = { inspectingScanItem = null },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceVariant),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Close", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        nutritionManager.deleteScan(item.id)
                        inspectingScanItem = null
                    }
                ) {
                    Text("Delete Scan", color = colors.accentRed, fontWeight = FontWeight.Medium, fontSize = 11.5.sp)
                }
            },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.imageEmoji.ifBlank { "🍱" }, fontSize = 26.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.brand.isNotBlank()) {
                            Text(
                                text = item.brand,
                                fontSize = 11.5.sp,
                                color = colors.textMuted
                            )
                        }
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val isHazard = item.verdict == "AVOID_ALLERGEN"
                    val isModerate = item.verdict == "MODERATE"
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = when {
                            isHazard -> colors.accentRed.copy(alpha = 0.12f)
                            isModerate -> colors.accentAmber.copy(alpha = 0.15f)
                            else -> colors.primaryContainer.copy(alpha = 0.3f)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isHazard -> colors.accentRed.copy(alpha = 0.4f)
                                isModerate -> colors.accentAmber.copy(alpha = 0.4f)
                                else -> colors.primary.copy(alpha = 0.4f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when {
                                    isHazard -> "⚠ Avoid — Allergen Conflict"
                                    isModerate -> "⚡ Use Moderately"
                                    else -> "✓ Great Fit"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isHazard -> colors.accentRed
                                    isModerate -> colors.accentAmber
                                    else -> colors.primary
                                }
                            )
                        }
                    }

                    if (item.hazardAlert.isNotBlank()) {
                        Text(
                            text = item.hazardAlert,
                            fontSize = 11.sp,
                            color = colors.accentRed,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Health Score: ${item.score}/100", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Text("Serving: ${item.servingSize.ifBlank { "100g" }}", fontSize = 12.sp, color = colors.textMuted)
                    }

                    Divider(color = colors.cardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Calories", fontSize = 10.sp, color = colors.textMuted)
                            Text("${item.calories}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Protein", fontSize = 10.sp, color = colors.textMuted)
                            Text("${item.protein}g", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.accentEmerald)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Carbs", fontSize = 10.sp, color = colors.textMuted)
                            Text("${item.carbs}g", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.accentAmber)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Fat", fontSize = 10.sp, color = colors.textMuted)
                            Text("${item.fat}g", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.accentBlue)
                        }
                    }

                    if (item.barcode.isNotBlank()) {
                        Text(
                            text = "Barcode: ${item.barcode}",
                            fontSize = 10.sp,
                            color = colors.textMuted
                        )
                    }
                    Text(
                        text = "Scanned at ${item.time} · ${item.category}",
                        fontSize = 10.sp,
                        color = colors.textMuted
                    )
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. STATUS BAR INSET (Uniform with HomeScreen)
        item {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(2.dp))
        }

        // =========================================================
        // 1. TOP HEADER
        // =========================================================
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        colors.primaryContainer.copy(alpha = 0.85f),
                                        colors.primary.copy(alpha = 0.35f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "History Feed",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Audits, logs & security reports",
                            fontSize = 10.5.sp,
                            color = colors.textMuted
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (recentScans.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearConfirmDialog = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Clear History",
                                tint = colors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(0.8.dp, colors.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(colors.primary)
                            )
                            Text(
                                text = "${recentScans.size} Total",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // =========================================================
        // 2. SEARCH INPUT FIELD
        // =========================================================
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Search scans, meals, or brands...", fontSize = 12.sp, color = colors.textMuted)
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(18.dp))
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = colors.textMuted, modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice", tint = colors.textMuted, modifier = Modifier.size(17.dp))
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Barcode", tint = colors.textMuted, modifier = Modifier.size(17.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerLowest,
                    unfocusedContainerColor = colors.surfaceContainerLowest,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                )
            )
        }

        // =========================================================
        // 3. THREE CLEAN FILTER TABS (NO WEIRD BACKGROUND BOXES)
        // =========================================================
        item {
            val filters = listOf(
                Triple("All", "All Scans", recentScans.size),
                Triple("Good Fit", "Safe Fit", recentScans.count { it.verdict == "GOOD_FIT" }),
                Triple("Alerts", "Alerts", recentScans.count { it.verdict != "GOOD_FIT" })
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { (key, label, count) ->
                    val isSelected = selectedFilter == key
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) colors.primaryContainer else colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, if (isSelected) colors.primary else colors.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedFilter = key }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 9.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$label ($count)",
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) colors.primary else colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // =========================================================
        // 4. REAL IMMUNOLOGICAL ALERTS (SHOWN ONLY IF USER ACTUALLY HAS ALERTS)
        // =========================================================
        val realAlerts = recentScans.filter { it.verdict == "AVOID_ALLERGEN" || it.hazardAlert.isNotBlank() }
        if (realAlerts.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = colors.accentRed,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Flagged Allergen Interceptions",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }

                    realAlerts.take(3).forEach { alertCard ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceContainerLowest,
                            border = BorderStroke(0.8.dp, colors.accentRed.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { inspectingScanItem = alertCard }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(text = "🛡️", fontSize = 15.sp)
                                        Text(
                                            text = alertCard.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = colors.accentRed.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "ALERT",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.accentRed,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = alertCard.hazardAlert.ifBlank { "Flagged conflict with your medical allergen profile." },
                                    fontSize = 11.sp,
                                    color = colors.accentRed,
                                    lineHeight = 14.sp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = alertCard.time,
                                        fontSize = 9.5.sp,
                                        color = colors.textMuted
                                    )
                                    Text(
                                        text = "View Details ›",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // =========================================================
        // 5. TIMELINE AUDIT & HISTORICAL REPORTS
        // =========================================================
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (searchQuery.isNotBlank()) "Search Results" else "Timeline Audit Reports",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.surfaceContainerLow
                ) {
                    Text(
                        text = "${filteredList.size} logged items",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }

        if (filteredList.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(0.8.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("📋", fontSize = 32.sp)
                        Text(
                            text = if (searchQuery.isNotBlank()) "No scans match '$searchQuery'" else "No scan history yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (searchQuery.isNotBlank()) "Try searching a brand, nutrient, or clear the filter." else "Scan barcodes or search food items to build your personal nutrition history.",
                            fontSize = 11.5.sp,
                            color = colors.textMuted,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                        if (searchQuery.isNotBlank()) {
                            TextButton(onClick = { searchQuery = "" }) {
                                Text("Clear Search", fontSize = 11.5.sp, color = colors.primary)
                            }
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Button(
                                    onClick = { nutritionManager.loadSampleScans() },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Load Demo Scans", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredList) { item ->
                HistoryAuditCard(
                    item = item,
                    onClick = { inspectingScanItem = item },
                    onInspectFull = { onSelectRecent(item.barcode.ifBlank { item.name }) }
                )
            }
        }

        // =========================================================
        // 6. VAULT ARCHIVE FOOTER
        // =========================================================
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "End of Historical Stream",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Previous scans are archived securely in your offline health vault.",
                    fontSize = 10.sp,
                    color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = 20.dp),
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp
                )
            }
        }

        // Clean bottom padding - no oversized gap
        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
fun HistoryAuditCard(
    item: RecentScanItem,
    onClick: () -> Unit,
    onInspectFull: () -> Unit = {}
) {
    val colors = LocalNutriColors.current
    val isHazard = item.verdict == "AVOID_ALLERGEN"
    val isModerate = item.verdict == "MODERATE"

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 0.5.dp),
        border = BorderStroke(0.7.dp, if (isHazard) colors.accentRed.copy(alpha = 0.45f) else colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isHazard) colors.accentRed.copy(alpha = if (colors.isDark) 0.18f else 0.12f)
                                else colors.surfaceContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item.imageEmoji, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${item.time} · ${item.category}",
                                fontSize = 9.5.sp,
                                color = colors.textMuted
                            )
                        }
                        Text(
                            text = item.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (item.brand.isNotBlank()) "${item.brand} • ${item.servingSize} • ${item.calories} kcal" else "${item.servingSize} • ${item.calories} kcal",
                            fontSize = 10.sp,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = colors.surfaceContainerLow
                ) {
                    Text(
                        text = "Score ${item.score}",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Badges & Status Row
            if (isHazard) {
                Surface(
                    color = colors.accentRed.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                    shape = RoundedCornerShape(7.dp),
                    border = BorderStroke(0.6.dp, colors.accentRed.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AVOID — ALLERGEN",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.accentRed
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = item.hazardAlert.ifEmpty { "Flagged conflict with your profile" },
                            fontSize = 9.sp,
                            color = colors.accentRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (isModerate) colors.accentAmber.copy(alpha = 0.15f) else colors.primaryContainer.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (isModerate) "USE MODERATELY" else "GOOD FIT",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isModerate) colors.accentAmber else colors.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            softWrap = false,
                            maxLines = 1
                        )
                    }

                    Surface(
                        color = colors.surfaceContainerLow,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "✓ Verified Safe",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            softWrap = false,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = colors.surfaceContainerLow,
                    shape = RoundedCornerShape(5.dp)
                ) {
                    Text(
                        text = "Logged to Diary",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onInspectFull() }
                ) {
                    Text(
                        text = "View full analysis",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary
                    )
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
