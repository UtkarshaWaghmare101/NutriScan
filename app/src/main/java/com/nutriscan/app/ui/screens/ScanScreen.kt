package com.nutriscan.app.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nutriscan.app.data.NutritionManager
import com.nutriscan.app.data.RecentScanItem
import com.nutriscan.app.ui.theme.LocalNutriColors

@Composable
fun ScanScreen(
    nutritionManager: NutritionManager,
    onOpenScanner: (mode: Int) -> Unit, // 0 = Barcode, 1 = OCR Camera, 2 = Search
    onTriggerScan: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalNutriColors.current

    val recentScans = nutritionManager.recentScans
    val recentBarcodes = remember(recentScans.toList()) {
        recentScans.filter { it.barcode.isNotBlank() }.take(5)
    }
    val recentSearches = remember(recentScans.toList()) {
        recentScans.filter { it.barcode.isBlank() }.take(5)
    }

    var inspectingItem by remember { mutableStateOf<RecentScanItem?>(null) }

    inspectingItem?.let { item ->
        val isHazard = item.hazardAlert.isNotBlank()
        val isModerate = item.score in 50..74

        AlertDialog(
            onDismissRequest = { inspectingItem = null },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textPrimary,
            confirmButton = {
                TextButton(onClick = { inspectingItem = null }) {
                    Text("Close", color = colors.textPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    val query = if (item.barcode.isNotBlank()) item.barcode else item.name
                    inspectingItem = null
                    onTriggerScan(query)
                }) {
                    Text("Re-Scan", color = colors.accentEmerald, fontWeight = FontWeight.SemiBold)
                }
            },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = when {
                            isHazard -> colors.accentRed.copy(alpha = 0.15f)
                            isModerate -> colors.accentAmber.copy(alpha = 0.15f)
                            else -> colors.accentEmerald.copy(alpha = 0.15f)
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (item.score >= 75) "Safe Fit" else if (item.score >= 50) "Moderate" else "Alert",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isHazard -> colors.accentRed
                                isModerate -> colors.accentAmber
                                else -> colors.accentEmerald
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (item.brand.isNotBlank()) {
                        Text("Brand: ${item.brand}", fontSize = 12.sp, color = colors.textSecondary)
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

                    HorizontalDivider(color = colors.cardBorder)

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
                        Text("Barcode: ${item.barcode}", fontSize = 10.sp, color = colors.textMuted)
                    }
                    Text("Logged at: ${item.time} • ${item.category}", fontSize = 10.sp, color = colors.textMuted)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Top App Bar Title: "Scan" centered
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Scan",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Main Header: "Scan Your Food" & Subtitle
        item {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    text = "Scan Your Food",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Take a photo and instantly see its calories and macros",
                    fontSize = 14.sp,
                    color = colors.textMuted,
                    lineHeight = 20.sp
                )
            }
        }

        // Single Unified Smart Food Scanner Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.2.dp, colors.accentEmerald.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenScanner(0) } // Opens Barcode Scanner by default (0 = Barcode Scanner)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    colors.accentEmerald.copy(alpha = 0.14f),
                                    Color(0xFF2563EB).copy(alpha = 0.08f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.accentEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Scan Food or Barcode",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Instant barcode & packaging label scanner",
                                fontSize = 12.sp,
                                color = colors.textMuted,
                                lineHeight = 16.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = colors.accentEmerald,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Quick Food Name Search Field
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenScanner(2) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = colors.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Search food...",
                        fontSize = 13.5.sp,
                        color = colors.textMuted,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Section 1: Recently Scanned Barcodes
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = Color(0xFF4C6EF5),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Recently Scanned Barcodes",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                if (recentBarcodes.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant.copy(alpha = 0.45f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No barcodes scanned yet. Scan your first product to see it here.",
                            fontSize = 13.sp,
                            color = colors.textMuted,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentBarcodes.forEach { item ->
                            RecentItemRow(item = item, onClick = { inspectingItem = item })
                        }
                    }
                }
            }
        }

        // Section 2: Recent Searches
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Recent Searches",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                if (recentSearches.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant.copy(alpha = 0.45f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No food searched yet. Your searches will appear here.",
                            fontSize = 13.sp,
                            color = colors.textMuted,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentSearches.forEach { item ->
                            RecentItemRow(item = item, onClick = { inspectingItem = item })
                        }
                    }
                }
            }
        }

        // Section 3: Helpful Analysis Tip Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceVariant.copy(alpha = 0.5f),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = colors.accentEmerald,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Tip: Photos taken in good light from above give more accurate analysis.",
                        fontSize = 12.5.sp,
                        color = colors.textMuted,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(100.dp)) }
    }
}

@Composable
private fun ScanActionItem(
    label: String,
    icon: ImageVector,
    circleColor: Color,
    onClick: () -> Unit
) {
    val colors = LocalNutriColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    spotColor = circleColor.copy(alpha = 0.35f),
                    ambientColor = circleColor.copy(alpha = 0.2f)
                )
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(27.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
        )
    }
}

@Composable
private fun RecentItemRow(
    item: RecentScanItem,
    onClick: () -> Unit
) {
    val colors = LocalNutriColors.current
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (item.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.name,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column {
                    Text(
                        text = item.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.calories} kcal • ${item.time}",
                        fontSize = 11.5.sp,
                        color = colors.textMuted
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
