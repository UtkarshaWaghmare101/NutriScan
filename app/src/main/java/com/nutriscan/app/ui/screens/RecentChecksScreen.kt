package com.nutriscan.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.data.RecentScanItem
import com.nutriscan.app.ui.theme.LocalNutriColors

@Composable
fun RecentChecksScreen(
    nutritionManager: com.nutriscan.app.data.NutritionManager,
    onSelectRecent: (String) -> Unit
) {
    val colors = LocalNutriColors.current
    var selectedFilter by remember { mutableStateOf("All") }

    val recentList = nutritionManager.recentScans

    val filteredList = when (selectedFilter) {
        "Clean 80+" -> recentList.filter { it.score >= 80 }
        "Alerts" -> recentList.filter { it.score < 50 }
        else -> recentList
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        // Header Title
        item {
            Text(
                text = "Recent Checks",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary
            )
            Text(
                text = "Audit log of your scanned barcodes, food and ingredient labels",
                fontSize = 13.sp,
                color = colors.textMuted
            )
        }

        // Filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Clean 80+", "Alerts")) { filter ->
                    val isSelected = selectedFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentEmerald,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Recent Scans List
        items(filteredList) { item ->
            RecentItemCard(item, onClick = { onSelectRecent(item.name) })
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun RecentItemCard(
    item: RecentScanItem,
    onClick: () -> Unit
) {
    val colors = LocalNutriColors.current
    val scoreColor = when {
        item.score >= 75 -> colors.accentEmerald
        item.score >= 50 -> colors.accentAmber
        else -> colors.accentRed
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Food Icon Emoji
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(item.imageEmoji, fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${item.calories} kcal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
                    Text(" • ", fontSize = 12.sp, color = colors.textMuted)
                    Text("P:${item.protein}g C:${item.carbs}g F:${item.fat}g", fontSize = 11.sp, color = colors.textMuted)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(item.time, fontSize = 10.sp, color = colors.textMuted)
            }

            // Health Score Badge
            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    color = scoreColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${item.score}/100",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = scoreColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.category,
                    fontSize = 10.sp,
                    color = if (item.score < 50) colors.accentRed else colors.textMuted
                )
            }
        }
    }
}
