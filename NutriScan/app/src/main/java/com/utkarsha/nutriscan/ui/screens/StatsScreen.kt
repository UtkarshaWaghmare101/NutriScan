package com.utkarsha.nutriscan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarsha.nutriscan.data.NutriSampleData
import com.utkarsha.nutriscan.ui.components.NutriCard
import com.utkarsha.nutriscan.ui.components.RiskBarChart
import com.utkarsha.nutriscan.ui.components.Sparkline
import com.utkarsha.nutriscan.ui.theme.*

@Composable
fun StatsScreen(
    onBackClicked: () -> Unit,
    hasScanHistory: Boolean = true,
    modifier: Modifier = Modifier
) {
    // Section 4.6 Time range toggle: Week / Month / All-time (default: Week)
    var selectedRange by remember { mutableStateOf("Week") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NutriBackground)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClicked,
                    modifier = Modifier
                        .size(40.dp)
                        .background(NutriCardSurface, RoundedCornerShape(14.dp))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = NutriTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "View Insights",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )

                // Time Range Segmented Toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NutriCardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, NutriCardBorder)
                ) {
                    Row(modifier = Modifier.padding(2.dp)) {
                        listOf("Week", "Month", "All").forEach { range ->
                            val isSelected = selectedRange == range
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) NutriGreenPrimary else Color.Transparent)
                                    .clickable { selectedRange = range }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = range,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else NutriTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!hasScanHistory) {
            // Section 4.6 Empty State for Insights
            item {
                NutriCard(cornerRadius = 24.dp) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "📊", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No Trends Yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Scan a few products to start seeing trends and nutrient risk breakdowns.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NutriTextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // Section 4.6 Single AI-Generated Summary Sentence (plain language, no jargon)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(NutriGreenPrimary, NutriGreenDark)
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = "✨", fontSize = 18.sp)
                            Text(
                                text = "Your score improved 12% this week — mainly from reducing sugary drinks.",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }

            // Health Score Chart Card over selected range
            item {
                NutriCard(cornerRadius = 24.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "HEALTH SCORE BREAKDOWN",
                                style = MaterialTheme.typography.labelSmall,
                                color = NutriTextMuted
                            )
                            Text(
                                text = "$selectedRange Performance",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Legend with accessibility icons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ChartLegendDot(color = NutriGreenPrimary, label = "✓ ≥70")
                            ChartLegendDot(color = NutriAmberWarning, label = "! 40-69")
                            ChartLegendDot(color = NutriRedAlert, label = "✕ <40")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    RiskBarChart(items = NutriSampleData.sampleWeeklyStats)

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = NutriCardBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Avg Score: 84 / 100",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NutriTextPrimary
                        )
                        Text(
                            text = "✓ 88% Clean Intake",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NutriEmeraldOptimal
                        )
                    }
                }
            }

            // Sparkline tiles
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NutriCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp) {
                        Text(text = "SCORE TREND", style = MaterialTheme.typography.labelSmall, color = NutriTextMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "88.4 avg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Sparkline(
                            points = listOf(68f, 74f, 82f, 80f, 92f, 88f, 94f),
                            lineColor = NutriGreenPrimary,
                            modifier = Modifier.fillMaxWidth().height(36.dp)
                        )
                    }

                    NutriCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp) {
                        Text(text = "SUGAR AVOIDED", style = MaterialTheme.typography.labelSmall, color = NutriTextMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "42 grams", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Sparkline(
                            points = listOf(10f, 20f, 25f, 32f, 38f, 40f, 42f),
                            lineColor = NutriBlueInfo,
                            modifier = Modifier.fillMaxWidth().height(36.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChartLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(modifier = Modifier.size(6.dp).background(color, CircleShape))
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NutriTextSecondary)
    }
}
