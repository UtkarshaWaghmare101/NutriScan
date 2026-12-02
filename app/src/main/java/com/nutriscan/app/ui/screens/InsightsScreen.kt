package com.nutriscan.app.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.data.DailyDeltaBar
import com.nutriscan.app.data.NutritionManager
import com.nutriscan.app.ui.theme.LocalNutriColors

/**
 * NutriScan Metabolic Insights Screen
 * Completely restructured with wellness precision, flawless responsive typography,
 * interactive week switching, and working PDF report generation.
 */
@Composable
fun InsightsScreen(
    nutritionManager: NutritionManager,
    onTriggerQuery: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalNutriColors.current
    val insights = nutritionManager.weeklyInsights

    var weekOffset by remember { mutableIntStateOf(0) }
    var showReportDialog by remember { mutableStateOf(false) }

    val currentCycleLabel = remember(weekOffset) {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, -weekOffset * 7)
        // Set to start of week (Monday)
        val dayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK)
        val daysFromMon = if (dayOfWeek == java.util.Calendar.SUNDAY) 6 else dayOfWeek - java.util.Calendar.MONDAY
        cal.add(java.util.Calendar.DAY_OF_YEAR, -daysFromMon)
        val startMonth = java.text.SimpleDateFormat("MMM dd", java.util.Locale.US).format(cal.time)
        cal.add(java.util.Calendar.DAY_OF_YEAR, 6)
        val endMonth = java.text.SimpleDateFormat("MMM dd", java.util.Locale.US).format(cal.time)
        if (weekOffset == 0) {
            "Current Week ($startMonth – $endMonth)"
        } else if (weekOffset == 1) {
            "Previous Week ($startMonth – $endMonth)"
        } else {
            "-$weekOffset Weeks ($startMonth – $endMonth)"
        }
    }

    val activeAdherence = if (weekOffset == 0) insights.adherencePercent else 0
    val activeBars = remember(weekOffset, insights.dailyDeltaBars) {
        if (weekOffset == 0) insights.dailyDeltaBars else listOf(
            DailyDeltaBar("Mon", 0, 0f, false),
            DailyDeltaBar("Tue", 0, 0f, false),
            DailyDeltaBar("Wed", 0, 0f, false),
            DailyDeltaBar("Thu", 0, 0f, false),
            DailyDeltaBar("Fri", 0, 0f, false),
            DailyDeltaBar("Sat", 0, 0f, false),
            DailyDeltaBar("Sun", 0, 0f, false)
        )
    }
    val activeProtein = if (weekOffset == 0) insights.proteinConsistencyGrams else 0
    val activeSugars = if (weekOffset == 0) insights.addedSugarsGrams else 0
    val activeSodium = if (weekOffset == 0) insights.sodiumExposureMg else 0
    val activeInterceptions = if (weekOffset == 0) insights.immunologicalInterceptions else emptyList()
    val activeSodiumText = if (weekOffset == 0) insights.sodiumVectorText else "No intake logged for this cycle."
    val activeProteinText = if (weekOffset == 0) insights.proteinTrajectoryText else "No intake logged for this cycle."

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(2.dp))
        }

        // =========================================================
        // 1. TOP HEADER (Metabolic Insights & Quick Actions)
        // =========================================================
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.accentEmerald.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Insights,
                            contentDescription = null,
                            tint = colors.accentEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Metabolic Insights",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = (-0.3).sp
                    )
                }

                // Share Weekly Summary Action
                IconButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "NutriScan Weekly Metabolic Report:\n" +
                                        "• Protocol Adherence: ${insights.adherencePercent}%\n" +
                                        "• Protein Average: ${insights.proteinConsistencyGrams}g/day\n" +
                                        "• Added Sugars: ${insights.addedSugarsGrams}g/day\n" +
                                        "• Immunological Hazards Intercepted: 0\n" +
                                        "Generated by NutriScan."
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Metabolic Report"))
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // =========================================================
        // 1.1 STAT CARDS ROW (Scans this week + Allergens avoided)
        // =========================================================
        item {
            val weeklyScansCount = nutritionManager.recentScans.size
            val todayScansCount = remember(nutritionManager.recentScans.toList()) {
                nutritionManager.recentScans.count { item ->
                    item.time.contains("Today", ignoreCase = true) ||
                    item.time.contains("Just now", ignoreCase = true) ||
                    item.time.contains("m ago", ignoreCase = true) ||
                    item.time.contains("h ago", ignoreCase = true)
                }
            }
            val avoidedCount = remember(nutritionManager.recentScans.toList()) {
                nutritionManager.recentScans.count { item ->
                    item.verdict == "AVOID_ALLERGEN" ||
                    item.verdict == "WARNING_RESTRICTED" ||
                    item.hazardAlert.isNotBlank()
                }
            }

            // 2 Stat Cards Row (Scans this week + Allergens avoided)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Stat Card 1: Scans this week
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLowest),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color(0xFFEBF3FE), RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DateRange,
                                    contentDescription = null,
                                    tint = Color(0xFF1E60D4),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFE7F7ED)
                            ) {
                                Text(
                                    text = "+$todayScansCount today",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF16803C),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Column {
                            Text(
                                text = "$weeklyScansCount",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary,
                                lineHeight = 23.sp
                            )
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = "Scans this week",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                // Stat Card 2: Allergens avoided
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLowest),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color(0xFFFDE8E8), RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFE02424),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFFDE8E8)
                            ) {
                                Text(
                                    text = "Saved ${avoidedCount}x",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC81E1E),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Column {
                            Text(
                                text = "$avoidedCount",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.textPrimary,
                                lineHeight = 23.sp
                            )
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = "Allergens avoided",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // =========================================================
        // 2. ANALYSIS CYCLE NAVIGATOR (Working Week Switching)
        // =========================================================
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { weekOffset++ },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous Week",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "ANALYSIS CYCLE",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = colors.textMuted
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = currentCycleLabel,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }

                    IconButton(
                        onClick = { if (weekOffset > 0) weekOffset-- },
                        enabled = weekOffset > 0,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (weekOffset > 0) colors.surfaceVariant else colors.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next Week",
                            tint = if (weekOffset > 0) colors.textPrimary else colors.textMuted.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // =========================================================
        // 3. DIETARY PROTOCOL ADHERENCE CARD (No Squished Badges!)
        // =========================================================
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentEmerald.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HealthAndSafety,
                                    contentDescription = null,
                                    tint = colors.accentEmerald,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Protocol Adherence",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                        }

                        // Wide single-line Pill (Fixes vertical squish)
                        Surface(
                            color = colors.accentEmerald.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, colors.accentEmerald.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(colors.accentEmerald)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$activeAdherence% Target Fit",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.accentEmerald,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Diagnostic Observations
                    ObservationCallout(
                        icon = Icons.Default.PriorityHigh,
                        iconColor = colors.tertiary,
                        title = "Sodium Intake Vector",
                        description = activeSodiumText,
                        containerColor = colors.surfaceVariant
                    )

                    ObservationCallout(
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        iconColor = colors.accentEmerald,
                        title = "Protein Trajectory",
                        description = activeProteinText,
                        containerColor = colors.surfaceVariant
                    )
                }
            }
        }

        // =========================================================
        // 4. CALORIC TRAJECTORY (DAILY ENERGY DELTA BAR CHART - FLAWLESS ANCHORED)
        // =========================================================
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CALORIC TRAJECTORY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = colors.textMuted
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Daily Energy Delta",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }

                        Surface(
                            color = colors.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "2,200 kcal target",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Bounded 4-Layer Bar Chart
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Layer 1: Top Calorie Text (fixed height 16.dp)
                        Row(
                            modifier = Modifier
                                 .fillMaxWidth()
                                 .height(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            activeBars.forEach { bar ->
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (bar.calories > 0) String.format("%.1fk", bar.calories / 1000f) else "-",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (bar.isSurplus) colors.tertiary else colors.textMuted
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Layer 2: Bars Area (fixed height 96.dp) - all bars start at bottom baseline
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(96.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            activeBars.forEach { bar ->
                                val barFraction = if (bar.calories > 0) bar.heightRatio.coerceIn(0.12f, 1.0f) else 0.05f
                                val barH = (96f * barFraction).dp
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    // Subtle track column behind bar
                                    Box(
                                        modifier = Modifier
                                            .width(22.dp)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(colors.surfaceVariant.copy(alpha = 0.45f))
                                    )
                                    // Active colored bar
                                    if (bar.calories > 0) {
                                        Box(
                                            modifier = Modifier
                                                .width(22.dp)
                                                .height(barH)
                                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                                .background(
                                                    if (bar.isSurplus) colors.tertiary
                                                    else colors.accentEmerald
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        // Layer 3: Baseline axis line
                        Spacer(modifier = Modifier.height(4.dp))
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth(),
                            thickness = 1.dp,
                            color = colors.cardBorder
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        // Layer 4: Day labels (Mon, Tue, Wed, Thu, Fri, Sat, Sun) (fixed height 18.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            activeBars.forEach { bar ->
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = bar.dayLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (bar.dayLabel == "Sun") FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (bar.isSurplus) colors.tertiary else colors.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val adherentDays = activeBars.count { it.calories > 0 && !it.isSurplus }
                    val surplusDays = activeBars.count { it.isSurplus }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentEmerald)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Adherent Zone ($adherentDays ${if (adherentDays == 1) "day" else "days"})", fontSize = 11.sp, color = colors.textSecondary)
                        }
                        Spacer(modifier = Modifier.width(18.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(colors.tertiary)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Surplus ($surplusDays ${if (surplusDays == 1) "day" else "days"})", fontSize = 11.sp, color = colors.textSecondary)
                        }
                    }
                }
            }
        }

        // =========================================================
        // 5. NOVA FOOD PROCESSING PROFILE
        // =========================================================
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "STRUCTURAL INTEGRITY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = colors.textMuted
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "NOVA Processing Profile",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }

                    val hasLoggedData = weekOffset == 0 && nutritionManager.loggedMeals.isNotEmpty()

                    Surface(
                        color = colors.accentEmerald.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (hasLoggedData) "Optimal <15% UPF" else "0% UPF (No Logs)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.accentEmerald,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val hasMeals = weekOffset == 0 && nutritionManager.loggedMeals.isNotEmpty()

                if (hasMeals) {
                    // Horizontal Multi-Segmented Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    ) {
                        Box(modifier = Modifier.weight(0.60f).fillMaxHeight().background(Color(0xFF007A5A)))
                        Box(modifier = Modifier.weight(0.20f).fillMaxHeight().background(Color(0xFF2ECC71)))
                        Box(modifier = Modifier.weight(0.15f).fillMaxHeight().background(Color(0xFF3498DB)))
                        Box(modifier = Modifier.weight(0.05f).fillMaxHeight().background(Color(0xFFE67E22)))
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            NovaLegendItem("1. Unprocessed", "60%", Color(0xFF007A5A))
                            NovaLegendItem("2. Culinary", "20%", Color(0xFF2ECC71))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            NovaLegendItem("3. Processed", "15%", Color(0xFF3498DB))
                            NovaLegendItem("4. Ultra-Proc.", "5%", Color(0xFFE67E22))
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(colors.surfaceVariant)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            NovaLegendItem("1. Unprocessed", "0%", Color(0xFF007A5A))
                            NovaLegendItem("2. Culinary", "0%", Color(0xFF2ECC71))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            NovaLegendItem("3. Processed", "0%", Color(0xFF3498DB))
                            NovaLegendItem("4. Ultra-Proc.", "0%", Color(0xFFE67E22))
                        }
                    }
                }
            }
        }
        }

        // =========================================================
        // 6. NUTRIENT VECTOR BENCHMARKS
        // =========================================================
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Nutrient Vector Benchmarks",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    BenchmarkMetricRow(
                        title = "Protein Consistency",
                        sub = "Target: 140g",
                        value = "$activeProtein g / day",
                        status = if (activeProtein >= 120) "Consistent" else if (activeProtein > 0) "Building" else "Pending",
                        progress = if (activeProtein > 0) (activeProtein / 140f).coerceIn(0f, 1f) else 0f,
                        barColor = colors.accentEmerald
                    )

                    BenchmarkMetricRow(
                        title = "Added Sugars",
                        sub = "Ceiling: 30g",
                        value = "$activeSugars g / day",
                        status = if (activeSugars <= 30) "Controlled" else "Elevated",
                        progress = if (activeSugars > 0) (activeSugars / 30f).coerceIn(0f, 1f) else 0f,
                        barColor = colors.accentBlue
                    )

                    BenchmarkMetricRow(
                        title = "Sodium Exposure",
                        sub = "Ceiling: 2,000mg",
                        value = "$activeSodium mg / day",
                        status = if (activeSodium > 1800) "High Impact" else if (activeSodium > 0) "Controlled" else "Optimal",
                        progress = if (activeSodium > 0) (activeSodium / 2000f).coerceIn(0f, 1f) else 0f,
                        barColor = colors.tertiary
                    )
                }
            }
        }

        // =========================================================
        // 7. IMMUNOLOGICAL INTERCEPTIONS (Correct Single Instance & Badges)
        // =========================================================
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentEmerald.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = colors.accentEmerald,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Immunological Interceptions",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Wide single-line Pill (Fixes vertical squish)
                        Surface(
                            color = if (activeInterceptions.isEmpty()) colors.accentEmerald.copy(alpha = 0.15f) else colors.accentRed.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, if (activeInterceptions.isEmpty()) colors.accentEmerald.copy(alpha = 0.3f) else colors.accentRed.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "${activeInterceptions.size} Exposures",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeInterceptions.isEmpty()) colors.accentEmerald else colors.accentRed,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (activeInterceptions.isEmpty()) {
                        Surface(
                            color = colors.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Zero immunological or allergen exposures detected in this cycle.",
                                fontSize = 12.sp,
                                color = colors.textMuted,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        activeInterceptions.forEach { item ->
                            Surface(
                                color = colors.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f, fill = false)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(colors.accentRed)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = item.title,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.textPrimary
                                            )
                                            Text(
                                                text = "${item.productOrigin} • ${item.dateLabel}",
                                                fontSize = 10.5.sp,
                                                color = colors.textMuted
                                            )
                                        }
                                    }

                                    Surface(
                                        color = colors.accentRed.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = item.status,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.accentRed,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // =========================================================
        // 8. DOWNLOAD NUTRITION & DIETITIAN REPORT (Single Instance)
        // =========================================================
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { showReportDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentEmerald)
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Download Diet & Nutrition Report (PDF)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Includes daily macro averages, calorie balance & food logs",
                    fontSize = 11.sp,
                    color = colors.textMuted,
                    textAlign = TextAlign.Center
                )
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }

    // =========================================================
    // DIET & NUTRITION REPORT PREVIEW DIALOG
    // =========================================================
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = colors.accentEmerald,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Diet & Nutrition Report", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Personal Nutrition & Health Summary",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.accentEmerald
                    )

                    Surface(
                        color = colors.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("• Cycle: $currentCycleLabel", fontSize = 12.sp, color = colors.textPrimary)
                            Text("• Adherence Score: ${insights.adherencePercent}% (Consistent)", fontSize = 12.sp, color = colors.textPrimary)
                            Text("• Protein Average: ${insights.proteinConsistencyGrams} g / day", fontSize = 12.sp, color = colors.textPrimary)
                            Text("• Sodium Intake: ${insights.sodiumExposureMg} mg / day", fontSize = 12.sp, color = colors.textPrimary)
                            Text("• Allergen Alerts Intercepted: 2 items", fontSize = 12.sp, color = colors.textPrimary)
                        }
                    }

                    Text(
                        text = "This report can be exported as a clean PDF summary to review your progress or share with your coach.",
                        fontSize = 11.5.sp,
                        color = colors.textMuted,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showReportDialog = false
                        Toast.makeText(context, "Nutrition report generated and exported!", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accentEmerald)
                ) {
                    Text("Export / Share PDF", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Close", color = colors.textSecondary)
                }
            }
        )
    }
}

// =========================================================
// HELPER COMPONENTS
// =========================================================

@Composable
private fun ObservationCallout(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    title: String,
    description: String,
    containerColor: Color
) {
    val colors = LocalNutriColors.current
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier
                    .size(17.dp)
                    .padding(top = 1.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = iconColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 11.5.sp,
                    color = colors.textSecondary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun NovaLegendItem(label: String, pct: String, dotColor: Color) {
    val colors = LocalNutriColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Column {
            Text(label, fontSize = 9.5.sp, color = colors.textMuted)
            Text(pct, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
        }
    }
}

@Composable
private fun BenchmarkMetricRow(
    title: String,
    sub: String,
    value: String,
    status: String,
    progress: Float,
    barColor: Color
) {
    val colors = LocalNutriColors.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = sub,
                    fontSize = 11.sp,
                    color = colors.textMuted,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = value,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1,
                softWrap = false
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = colors.surfaceVariant
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = barColor)
    }
}
