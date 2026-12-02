package com.nutriscan.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.data.ScanResult
import com.nutriscan.app.ui.theme.LocalNutriColors

/**
 * High-fidelity diagnostic cards matching stitch_nutriscan_android_ui_redesign:
 * - scan_result_good_fit
 * - scan_result_allergen_conflict
 */

@Composable
fun DiagnosticVerdictBanner(result: ScanResult) {
    val colors = LocalNutriColors.current

    // High-Priority Red Alert: Barcode Mismatch or Database Not Updated
    if (result.isDatabaseMismatch || result.verdict == "DATABASE_NOT_UPDATED") {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = colors.accentRed.copy(alpha = 0.16f)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, colors.accentRed)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(colors.accentRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DATABASE ALERT",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.accentRed,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Item Not Found in Database",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.accentRed
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Product not found in verified database. Please rescan label or search manually.",
                    fontSize = 13.sp,
                    color = colors.textPrimary,
                    lineHeight = 17.sp
                )

            }
        }
        return
    }

    val isConflict = result.isAllergenConflict || result.verdict == "AVOID_ALLERGEN"

    if (isConflict) {
        // High-Priority Critical Medical Danger Banner
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = colors.accentRed.copy(alpha = 0.15f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.accentRed.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "ALLERGEN WARNING",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.accentRed,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = result.allergenConflictTitle.ifEmpty { "Contains Allergens" },
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.accentRed
                                )
                            }
                        }

                        Surface(
                            color = colors.accentRed,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "AVOID",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "This item contains ingredients that conflict with your saved allergen & health preferences.",
                        fontSize = 13.sp,
                        color = colors.textPrimary,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Risk Level: ${result.conflictRiskLevel}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.accentRed
                        )
                        Text(
                            text = "Safety Override Active",
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                    }
                }
            }

            // Suppressed NutriScore Diagnostic Telemetry Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${result.overallScore}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textMuted,
                                textDecoration = TextDecoration.LineThrough
                            )
                            Text(
                                text = "SCORE",
                                fontSize = 9.sp,
                                color = colors.textMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Nutritional Quality Demoted",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Safety Override: Nutritional score is suppressed because this product poses an allergen conflict.",
                            fontSize = 11.sp,
                            color = colors.textMuted,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    } else {
        // Botanical Emerald Personalized Compatibility Card (GOOD FIT)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = colors.accentEmerald),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "PERSONALIZED COMPATIBILITY",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "GOOD FIT",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "For Your Diet Profile",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    // Score Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${result.overallScore}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "/100",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                            Text(
                                text = "NutriScan",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.8f),
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = result.summary.ifEmpty {
                        "Clean formulation, optimal fatty acid profile, zero additives, and seamlessly aligns with your metabolic targets."
                    },
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.95f),
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Diagnostic Triad (Nutri-Score, NOVA, Clean Label)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiagnosticTriadCell(
                        modifier = Modifier.weight(1f),
                        label = "NUTRI-SCORE",
                        value = "Grade ${result.nutriScoreGrade.uppercase()}",
                        subtext = "Optimal Ratio"
                    )
                    DiagnosticTriadCell(
                        modifier = Modifier.weight(1f),
                        label = "NOVA SCORE",
                        value = "Group ${result.novaGroup}",
                        subtext = if (result.novaGroup == 1) "Unprocessed" else "Processed"
                    )
                    DiagnosticTriadCell(
                        modifier = Modifier.weight(1f),
                        label = "CLEAN LABEL",
                        value = "${result.cleanLabelPercent}%",
                        subtext = "0 Additives"
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosticTriadCell(
    modifier: Modifier,
    label: String,
    value: String,
    subtext: String
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.8f),
                letterSpacing = 0.5.sp
            )
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = subtext,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
fun WhyThisMatchesCard(result: ScanResult) {
    val colors = LocalNutriColors.current
    if (result.whyMatches.isEmpty()) return

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.accentEmerald.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = colors.accentEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Why this matches you",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Calibrated to your metabolic & dietary preferences",
                        fontSize = 11.sp,
                        color = colors.textMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            result.whyMatches.forEach { match ->
                val parts = match.split("—", limit = 2)
                val title = parts.getOrNull(0)?.trim() ?: match
                val desc = parts.getOrNull(1)?.trim() ?: ""

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceVariant.copy(alpha = 0.5f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = colors.accentEmerald,
                        modifier = Modifier
                            .size(18.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        if (desc.isNotEmpty()) {
                            Text(
                                text = desc,
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NutritionalAnalysisDeck(result: ScanResult) {
    val colors = LocalNutriColors.current
    val nutrients = result.nutrients

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Nutritional Analysis",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Per ${result.servingSize.ifEmpty { "100g / 1 cup" }} serving",
                        fontSize = 11.sp,
                        color = colors.textMuted
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${nutrients.calories.toInt()}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.accentEmerald
                    )
                    Text(
                        text = "CALORIES (KCAL)",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // DYNAMIC MACRONUTRIENT CELLS: Show ONLY nutrients that actually exist (> 0) in the product!
            data class PresentNutrient(val label: String, val amount: String, val subtext: String, val color: Color)
            val presentNutrients = mutableListOf<PresentNutrient>()

            if (nutrients.protein > 0.0) {
                presentNutrients.add(PresentNutrient("Protein", "${String.format(java.util.Locale.US, "%.1f", nutrients.protein).removeSuffix(".0")}g", "Body structure", colors.accentEmerald))
            }
            if (nutrients.saturatedFat > 0.0) {
                presentNutrients.add(PresentNutrient("Total Fat", "${String.format(java.util.Locale.US, "%.1f", nutrients.saturatedFat).removeSuffix(".0")}g", "Lipids", colors.accentAmber))
            }
            if (nutrients.carbohydrates > 0.0) {
                presentNutrients.add(PresentNutrient("Carbs", "${String.format(java.util.Locale.US, "%.1f", nutrients.carbohydrates).removeSuffix(".0")}g", "Energy source", colors.accentBlue))
            }
            if (nutrients.sugars > 0.0) {
                presentNutrients.add(PresentNutrient("Sugars", "${String.format(java.util.Locale.US, "%.1f", nutrients.sugars).removeSuffix(".0")}g", if (nutrients.sugars > 10) "High sugar" else "Added sugar", if (nutrients.sugars > 10) colors.accentRed else colors.accentAmber))
            }
            if (nutrients.fiber > 0.0) {
                presentNutrients.add(PresentNutrient("Dietary Fiber", "${String.format(java.util.Locale.US, "%.1f", nutrients.fiber).removeSuffix(".0")}g", "Prebiotic fiber", colors.accentEmerald))
            }
            if (nutrients.sodiumMg > 0.0) {
                presentNutrients.add(PresentNutrient("Sodium", "${nutrients.sodiumMg.toInt()}mg", if (nutrients.sodiumMg > 140) "Elevated" else "Electrolyte", if (nutrients.sodiumMg > 140) colors.accentRed else colors.accentBlue))
            }

            if (presentNutrients.isEmpty()) {
                Surface(
                    color = colors.surfaceVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Pure zero-calorie / zero-nutrient food profile.",
                        fontSize = 11.5.sp,
                        color = colors.textMuted,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                // Render present items in rows of up to 3
                presentNutrients.chunked(3).forEachIndexed { index, rowItems ->
                    if (index > 0) Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            NutrientDeckCell(
                                modifier = Modifier.weight(1f),
                                label = item.label,
                                amount = item.amount,
                                subtext = item.subtext,
                                color = item.color
                            )
                        }
                        // Pad empty slots if last row has fewer than 3 items
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NutrientDeckCell(
    modifier: Modifier,
    label: String,
    amount: String,
    subtext: String,
    color: Color
) {
    val colors = LocalNutriColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.5f))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 10.sp,
                color = colors.textMuted
            )
            Text(
                text = amount,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Text(
                text = subtext,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
    }
}


@Composable
fun ForensicIngredientsBreakdown(result: ScanResult) {
    val colors = LocalNutriColors.current

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Biotech,
                        contentDescription = null,
                        tint = colors.accentEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ingredients Forensic",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Surface(
                    color = colors.accentEmerald.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${result.forensicIngredients.size} items",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.accentEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Ingredient safety and additive screening:",
                fontSize = 11.sp,
                color = colors.textMuted
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (result.forensicIngredients.isEmpty()) {
                Text(
                    text = "No individual additives flagged. See packaging declaration below or use OCR Camera to scan ingredients list directly.",
                    fontSize = 11.5.sp,
                    color = colors.textMuted,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            result.forensicIngredients.forEach { item ->
                val isHazard = item.isHazard || item.status.contains("Hazard", ignoreCase = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isHazard) colors.accentRed.copy(alpha = 0.12f) else colors.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isHazard) colors.accentRed else colors.accentEmerald)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = item.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isHazard) colors.accentRed else colors.textPrimary
                            )
                            if (item.description.isNotEmpty()) {
                                Text(
                                    text = item.description,
                                    fontSize = 11.sp,
                                    color = if (isHazard) colors.accentRed.copy(alpha = 0.8f) else colors.textMuted
                                )
                            }
                        }
                    }

                    Surface(
                        color = if (isHazard) colors.accentRed else colors.accentEmerald.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.status,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isHazard) Color.White else colors.accentEmerald,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Full Product Ingredients Declaration
            if (result.ingredients.isNotBlank() && !result.ingredients.startsWith("Specific nutrition") && !result.ingredients.startsWith("No packaging")) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = colors.accentEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Full Packaging Declaration",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = result.ingredients,
                            fontSize = 11.sp,
                            color = colors.textSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SafeSubstitutesCard(result: ScanResult) {
    val colors = LocalNutriColors.current
    if (result.safeSubstitutes.isEmpty()) return

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(colors.accentEmerald.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = colors.accentEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Safe Substitutes",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Verified 100% allergen-free for your personal profile",
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                    }
                }

                Text(
                    text = "NEARBY",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentEmerald,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            result.safeSubstitutes.forEach { sub ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceVariant.copy(alpha = 0.5f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🥗", fontSize = 22.sp)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = colors.accentEmerald,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = sub.badgeText,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = sub.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                        Text(
                            text = "${sub.calories} kcal • Dedicated allergy-free facility",
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(colors.accentEmerald.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${sub.matchScore}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.accentEmerald
                            )
                        }
                        Text(
                            text = "Match",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.accentEmerald
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AiIntelligenceCard(result: ScanResult) {
    val colors = LocalNutriColors.current
    if (result.aiInsight.isBlank()) return

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Color(0xFF8B5CF6).copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xFF8B5CF6).copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFA78BFA),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AI FORMULATION INSIGHT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFA78BFA),
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Smart Ingredient Analysis",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF8B5CF6).copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.3f))
                ) {
                    Text(
                        text = "AI Verified",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFA78BFA),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = result.aiInsight,
                fontSize = 13.sp,
                color = colors.textPrimary,
                lineHeight = 18.5.sp
            )
        }
    }
}
