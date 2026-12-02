package com.utkarsha.nutriscan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarsha.nutriscan.model.ProductScan
import com.utkarsha.nutriscan.ui.components.NutriCard
import com.utkarsha.nutriscan.ui.components.getScoreAccessoryIcon
import com.utkarsha.nutriscan.ui.components.getScoreBgColor
import com.utkarsha.nutriscan.ui.components.getScoreTextColor
import com.utkarsha.nutriscan.ui.theme.*

data class RankedAlternative(
    val name: String,
    val brand: String,
    val score: Int,
    val emoji: String,
    val suitabilityReason: String,
    val isTopPick: Boolean = false
)

@Composable
fun ComparisonScreen(
    scan: ProductScan,
    onBackClicked: () -> Unit,
    onSwapConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rankedAlternatives = listOf(
        RankedAlternative(
            name = "Malk Organic Clean Oat",
            brand = "3 Simple Ingredients • 0g Sugar",
            score = 94,
            emoji = "🌿",
            suitabilityReason = "Best suited: Zero dipotassium phosphate, non-GMO, zero added oil.",
            isTopPick = true
        ),
        RankedAlternative(
            name = "Elmhurst 1925 Milked Oats",
            brand = "No Gums or Emulsifiers • 240ml",
            score = 89,
            emoji = "🌾",
            suitabilityReason = "HydroRelease method retains natural fiber with zero synthetic gums."
        ),
        RankedAlternative(
            name = "Califia Farms Organic Oat",
            brand = "Unsweetened • Calcium Enriched",
            score = 82,
            emoji = "🥛",
            suitabilityReason = "Good choice: Low sodium, but contains small sunflower lecithin trace."
        )
    )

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
                    text = "Product Comparison",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.width(40.dp))
            }
        }

        // Current Scanned Item Summary Card
        item {
            NutriCard(cornerRadius = 22.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .background(getScoreBgColor(scan.score), RoundedCornerShape(12.dp))
                        ) {
                            Text(text = scan.emoji, fontSize = 22.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "SCANNED ITEM", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = NutriTextMuted)
                            Text(text = scan.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(text = scan.brandAndSize, style = MaterialTheme.typography.bodyMedium, color = NutriTextSecondary, maxLines = 1)
                        }
                    }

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
                }
            }
        }

        // Section Title: Similar Products Ranked by Score
        item {
            Text(
                text = "SIMILAR PRODUCTS RANKED FOR YOU",
                style = MaterialTheme.typography.labelSmall,
                color = NutriTextMuted,
                letterSpacing = 1.sp
            )
        }

        // List of Ranked Similar Products with one-line suitability reasons
        items(rankedAlternatives) { alt ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = NutriCardSurface,
                border = androidx.compose.foundation.BorderStroke(
                    if (alt.isTopPick) 2.dp else 1.dp,
                    if (alt.isTopPick) NutriGreenPrimary else NutriCardBorder
                ),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = alt.emoji, fontSize = 24.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                if (alt.isTopPick) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = NutriGreenBgLight
                                    ) {
                                        Text(
                                            text = "⭐ TOP HEALTHIER PICK",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = NutriGreenDeep,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                }
                                Text(text = alt.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(text = alt.brand, style = MaterialTheme.typography.bodyMedium, color = NutriTextSecondary, maxLines = 1)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = getScoreBgColor(alt.score)
                        ) {
                            Text(
                                text = "${getScoreAccessoryIcon(alt.score)} ${alt.score}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = getScoreTextColor(alt.score),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Section 4.7 One-line suitability reason tailored to user profile
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NutriBackground
                    ) {
                        Text(
                            text = alt.suitabilityReason,
                            fontSize = 11.sp,
                            color = NutriTextPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(8.dp),
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // Add to Grocery Swap List CTA
        item {
            Button(
                onClick = onSwapConfirmed,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NutriGreenPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Add Top Alternative to Smart Swap List",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
