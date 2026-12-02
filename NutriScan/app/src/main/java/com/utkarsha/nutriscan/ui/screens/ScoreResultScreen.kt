package com.utkarsha.nutriscan.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarsha.nutriscan.model.ProductScan
import com.utkarsha.nutriscan.ui.components.HealthScoreRing
import com.utkarsha.nutriscan.ui.components.NutriCard
import com.utkarsha.nutriscan.ui.components.getScoreColor
import com.utkarsha.nutriscan.ui.theme.*

@Composable
fun ScoreResultScreen(
    scan: ProductScan,
    onBackClicked: () -> Unit,
    onCompareAlternativeClicked: (ProductScan) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExplanationExpanded by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NutriBackground)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Navigation Header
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
                    text = "ANALYSIS RESULT",
                    style = MaterialTheme.typography.labelSmall,
                    color = NutriTextMuted,
                    letterSpacing = 1.sp
                )

                IconButton(
                    onClick = { /* Share result */ },
                    modifier = Modifier
                        .size(40.dp)
                        .background(NutriCardSurface, RoundedCornerShape(14.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = NutriTextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Product Score Hero Card with Circular Ring
        item {
            NutriCard(
                cornerRadius = 28.dp,
                elevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NutriGreenBgLight
                        ) {
                            Text(
                                text = scan.category,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = NutriGreenDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = scan.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = scan.brandAndSize,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NutriTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Color Coded Score Ring
                    HealthScoreRing(
                        score = scan.score,
                        size = 80.dp,
                        strokeWidth = 7.dp,
                        trackColor = Color(0xFFE5E7EB),
                        progressColor = getScoreColor(scan.score),
                        textColor = NutriTextPrimary,
                        subtitleColor = NutriTextMuted,
                        fontSize = 22
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = NutriCardBorder)
                Spacer(modifier = Modifier.height(14.dp))

                // Quick Macro Pill Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MacroBox(title = "Calories", value = "${scan.caloriesKcal} kcal", isHighlight = false, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(6.dp))
                    MacroBox(title = "Protein", value = "${scan.proteinGrams}g", isHighlight = true, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(6.dp))
                    MacroBox(title = "Sugar", value = "${scan.sugarGrams}g", isHighlight = false, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(6.dp))
                    MacroBox(title = "Sodium", value = "${scan.sodiumMg}mg", isHighlight = false, modifier = Modifier.weight(1f))
                }
            }
        }

        // Ingredient & Allergen Evaluation
        item {
            NutriCard(cornerRadius = 24.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ingredient Safety",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "✓ Safe for Alex",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NutriEmeraldOptimal
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tag Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    scan.safeAllergens.take(2).forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NutriGreenBgLight
                        ) {
                            Text(
                                text = "✓ $tag",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NutriGreenDeep,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (scan.flaggedIngredients.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NutriAmberBg
                        ) {
                            Text(
                                text = "! ${scan.flaggedIngredients.first()}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NutriAmberText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Expandable "Why this score" Card
        item {
            NutriCard(cornerRadius = 24.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExplanationExpanded = !isExplanationExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "💡", fontSize = 18.sp)
                        Text(
                            text = "Why this score is ${scan.score}/100?",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Icon(
                        imageVector = if (isExplanationExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = NutriTextMuted
                    )
                }

                AnimatedVisibility(visible = isExplanationExpanded) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        scan.positiveFactors.forEach { factor ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(text = "🟢", fontSize = 12.sp)
                                Text(
                                    text = factor,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NutriTextPrimary
                                )
                            }
                        }

                        scan.negativeFactors.forEach { factor ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(text = "🟡", fontSize = 12.sp)
                                Text(
                                    text = factor,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NutriTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Direct Action: Compare Healthier Alternative
        if (scan.alternativeName != null) {
            item {
                Button(
                    onClick = { onCompareAlternativeClicked(scan) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NutriGreenBgLight,
                        contentColor = NutriGreenDeep
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .border(1.dp, NutriGreenPrimary.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                ) {
                    Text(
                        text = "🌱 Compare with Healthier Alternative",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun MacroBox(
    title: String,
    value: String,
    isHighlight: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (isHighlight) NutriGreenBgLight else NutriBackground
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isHighlight) NutriGreenDeep else NutriTextMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isHighlight) NutriGreenDeep else NutriTextPrimary
            )
        }
    }
}
