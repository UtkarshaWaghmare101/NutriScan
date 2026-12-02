package com.utkarsha.nutriscan.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Warning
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
import com.utkarsha.nutriscan.model.PrimaryGoalTag
import com.utkarsha.nutriscan.model.ProductScan
import com.utkarsha.nutriscan.model.UserProfile
import com.utkarsha.nutriscan.ui.components.*
import com.utkarsha.nutriscan.ui.theme.*

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    onScanSelected: (ProductScan) -> Unit,
    onViewStatsClicked: () -> Unit,
    onViewHistoryClicked: () -> Unit,
    onProfileClicked: () -> Unit,
    onScanNowClicked: () -> Unit,
    onShoppingListClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    // State to toggle between Populated and First-Time Empty State for evaluation
    var isDemoEmptyState by remember { mutableStateOf(false) }

    // Expanded scan item on Home for inline Explainable AI reasoning (accordion style, one at a time)
    var expandedScanId by remember { mutableStateOf<String?>("1") }

    val activeScans = if (isDemoEmptyState) emptyList() else NutriSampleData.sampleScans
    val dayAverageScore = if (activeScans.isEmpty()) 0 else (activeScans.map { it.score }.average()).toInt()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NutriBackground)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header Row: Greeting ("Hi, [Name]") + User Avatar Only (no notification bell)
        item {
            val displayName = if (userProfile.name.isNotBlank()) userProfile.name.split(" ").first() else "Friend"
            val initials = userProfile.name.split(" ")
                .filter { it.isNotBlank() }
                .map { it.first() }
                .take(2)
                .joinToString("")
                .uppercase()
                .ifEmpty { "NS" }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hi, $displayName",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Your AI health scanner is ready",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NutriTextSecondary
                    )
                }

                // User Avatar (tapping opens Settings / Profile)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NutriGreenBgLight,
                    border = androidx.compose.foundation.BorderStroke(2.dp, NutriGreenPrimary),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onProfileClicked)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NutriGreenDeep
                        )
                    }
                }
            }
        }

        // 2. Allergen / Condition Quick-Glance Chip Row (from user's profile)
        item {
            val chips = (userProfile.allergies.map { "⚠️ $it" } + userProfile.conditions.filter { it != "None" }.map { "🩺 $it" } + listOf("${userProfile.primaryGoal.emoji} ${userProfile.primaryGoal.title}"))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                chips.forEach { chip ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (chip.startsWith("⚠️")) NutriRedBg else NutriGreenBgLight,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (chip.startsWith("⚠️")) NutriRedAlert.copy(alpha = 0.3f) else NutriGreenPrimary.copy(alpha = 0.3f)
                        )
                    ) {
                        Text(
                            text = chip,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (chip.startsWith("⚠️")) NutriRedText else NutriGreenDeep,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NutriCardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, NutriCardBorder),
                    modifier = Modifier.clickable(onClick = onProfileClicked)
                ) {
                    Text(
                        text = "+ Edit",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NutriGreenPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // 3. Hero Card OR First-Time Empty State
        if (isDemoEmptyState || activeScans.isEmpty()) {
            // Section 4.4 Empty State: Single Friendly Hero Card with Scan Now CTA
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = NutriCardSurface,
                    shadowElevation = 3.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, NutriCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .background(NutriGreenBgLight, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.QrCodeScanner,
                                contentDescription = null,
                                tint = NutriGreenPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Scan your first product to see your personalized health score",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = NutriTextPrimary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Point your camera at any food barcode or ingredients label to get an instant AI evaluation tailored to your profile.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NutriTextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }

                        Button(
                            onClick = onScanNowClicked,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NutriGreenPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.QrCodeScanner,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Scan Now",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            // Populated Hero Card (Goal-Adapted Message + Score Ring)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(NutriGreenPrimary, NutriGreenDark)
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "✨ ${userProfile.primaryGoal.title}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Today's Health Score",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = when (userProfile.primaryGoal) {
                                        PrimaryGoalTag.QUICK_SCAN -> "Instant ingredient analysis active. 3 clean items logged today."
                                        PrimaryGoalTag.MANAGING_CONDITION -> "Zero allergen red-flags detected across all scans today."
                                        PrimaryGoalTag.WEIGHT_FITNESS -> "High protein density & zero added sugars maintained today."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                    lineHeight = 16.sp
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = onViewStatsClicked,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = NutriGreenDeep
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text(
                                        text = "View Insights",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Circular Progress Ring with Accessibility Indicator
                            HealthScoreRing(
                                score = dayAverageScore,
                                size = 96.dp,
                                strokeWidth = 9.dp,
                                fontSize = 28
                            )
                        }
                    }
                }
            }

            // 4. Two-Stat-Card Row (Fixed 2-card structure)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Scans this week",
                        value = "19",
                        badgeText = "+4 today",
                        icon = Icons.Outlined.DateRange,
                        iconBgColor = NutriBlueBg,
                        iconTint = NutriBlueText,
                        badgeBgColor = NutriEmeraldOptimal.copy(alpha = 0.12f),
                        badgeTextColor = NutriEmeraldOptimal,
                        modifier = Modifier.weight(1f)
                    )

                    StatCard(
                        title = userProfile.primaryGoal.secondaryStatTitle,
                        value = userProfile.primaryGoal.secondaryStatValue,
                        badgeText = userProfile.primaryGoal.secondaryStatBadge,
                        icon = Icons.Outlined.Warning,
                        iconBgColor = NutriRedBg,
                        iconTint = NutriRedAlert,
                        badgeBgColor = NutriRedBg,
                        badgeTextColor = NutriRedText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 5. Smart Shopping List Entry Point (Separate distinct nav shortcut below 2-stat row)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = NutriCardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, NutriCardBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onShoppingListClicked)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(NutriGreenBgLight, RoundedCornerShape(10.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ShoppingCart,
                                    contentDescription = null,
                                    tint = NutriGreenDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Smart Grocery Swap List",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "3 healthier alternative products saved",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NutriTextSecondary
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = NutriGreenPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 6. Daily Scan Log (Horizontal strip of day dots using Score Tokens)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Scan Log",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "View all",
                            style = MaterialTheme.typography.labelMedium,
                            color = NutriGreenPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(onClick = onViewHistoryClicked)
                        )
                    }

                    TimelineDaySelector(
                        days = NutriSampleData.sampleTimeline,
                        onDayClick = { /* day selection */ }
                    )
                }
            }

            // 7. Recent Product Scans Header with Demo Empty Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Recent Product Scans",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NutriGreenBgLight
                        ) {
                            Text(
                                text = "Tap to expand reason",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = NutriGreenDeep,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isDemoEmptyState) "Demo: Fill" else "Demo: Empty",
                        fontSize = 11.sp,
                        color = NutriTextMuted,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { isDemoEmptyState = !isDemoEmptyState }
                    )
                }
            }

            // Recent Product Scans: Accordion Tap-to-Expand in Place
            items(activeScans) { scan ->
                ExpandableScanRowCard(
                    scan = scan,
                    isExpanded = expandedScanId == scan.id,
                    onToggleExpand = {
                        expandedScanId = if (expandedScanId == scan.id) null else scan.id
                    },
                    onFullDetailsClick = { onScanSelected(scan) }
                )
            }
        }
    }
}

@Composable
fun ExpandableScanRowCard(
    scan: ProductScan,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onFullDetailsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(300))
            .clickable(onClick = onToggleExpand),
        shape = RoundedCornerShape(20.dp),
        color = NutriCardSurface,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, NutriCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Main Row: Product + Flagged Ingredient + Score Badge with Accessibility Symbol
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .background(getScoreBgColor(scan.score), RoundedCornerShape(14.dp))
                    ) {
                        Text(text = scan.emoji, fontSize = 22.sp)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = scan.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (scan.flaggedIngredients.isNotEmpty()) "Flagged: ${scan.flaggedIngredients.first()}" else scan.brandAndSize,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (scan.score < 50) NutriRedAlert else NutriTextSecondary,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Standard Score Badge with Non-Color Accessibility Symbol
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = getScoreBgColor(scan.score)
                    ) {
                        Text(
                            text = "${getScoreAccessoryIcon(scan.score)} ${scan.score}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = getScoreTextColor(scan.score),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand AI reasoning",
                        tint = NutriTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Accordion-style inline Explainable AI reasoning
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    HorizontalDivider(color = NutriCardBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NutriBackground
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = "🤖", fontSize = 13.sp)
                                Text(
                                    text = "Why this score (Personalized for your profile):",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NutriTextPrimary
                                )
                            }
                            Text(
                                text = scan.riskSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NutriTextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (scan.positiveFactors.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Text(text = "🟢", fontSize = 11.sp)
                            Text(
                                text = scan.positiveFactors.first(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NutriTextPrimary
                            )
                        }
                    }

                    if (scan.negativeFactors.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Text(text = "🟡", fontSize = 11.sp)
                            Text(
                                text = scan.negativeFactors.first(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NutriTextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "View Full Analysis Report →",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NutriGreenPrimary,
                            modifier = Modifier.clickable(onClick = onFullDetailsClick)
                        )
                    }
                }
            }
        }
    }
}
