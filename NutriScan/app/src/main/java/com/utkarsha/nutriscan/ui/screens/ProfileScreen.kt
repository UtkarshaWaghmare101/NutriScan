package com.utkarsha.nutriscan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarsha.nutriscan.data.NutriSampleData
import com.utkarsha.nutriscan.ui.components.NutriCard
import com.utkarsha.nutriscan.ui.theme.*

@Composable
fun ProfileScreen(
    onSetupWorkflowClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var allergens by remember { mutableStateOf(NutriSampleData.defaultAllergens) }
    var goals by remember { mutableStateOf(NutriSampleData.defaultGoals) }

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
                Text(
                    text = "Health Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "Personalize",
                    style = MaterialTheme.typography.labelMedium,
                    color = NutriGreenPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onSetupWorkflowClicked)
                )
            }
        }

        // User Overview Card
        item {
            NutriCard(cornerRadius = 24.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(NutriGreenBgLight)
                            .border(2.dp, NutriGreenPrimary, RoundedCornerShape(18.dp))
                    ) {
                        Text(text = "🌿", fontSize = 28.sp)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Alex Rivera",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "NutriScan Pro • 42 Days Active",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NutriTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = CircleShape,
                            color = NutriGreenBgLight
                        ) {
                            Text(
                                text = "98% Health Goal Pace",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = NutriGreenDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Allergies & Red Flags (Interactive Chips)
        item {
            NutriCard(cornerRadius = 24.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My Allergies & Red Flags",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Instant warning",
                        fontSize = 10.sp,
                        color = NutriTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allergens.forEach { allergen ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (allergen.isSelected) NutriRedBg else NutriBackground,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (allergen.isSelected) NutriRedAlert.copy(alpha = 0.3f) else NutriCardBorder
                            ),
                            modifier = Modifier.clickable {
                                allergens = allergens.map {
                                    if (it.id == allergen.id) it.copy(isSelected = !it.isSelected) else it
                                }
                            }
                        ) {
                            Text(
                                text = "${allergen.emoji} ${allergen.name}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (allergen.isSelected) NutriRedText else NutriTextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Health Goals Grid
        item {
            NutriCard(cornerRadius = 24.dp) {
                Text(
                    text = "Primary Dietary Goals",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    goals.chunked(2).forEach { rowGoals ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowGoals.forEach { goal ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (goal.isSelected) NutriGreenBgLight else NutriBackground,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (goal.isSelected) NutriGreenPrimary.copy(alpha = 0.4f) else NutriCardBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            goals = goals.map {
                                                if (it.id == goal.id) it.copy(isSelected = !it.isSelected) else it
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(text = goal.emoji, fontSize = 14.sp)
                                        Text(
                                            text = goal.name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (goal.isSelected) NutriGreenDeep else NutriTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
