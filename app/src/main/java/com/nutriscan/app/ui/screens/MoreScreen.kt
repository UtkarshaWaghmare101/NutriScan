package com.nutriscan.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.data.NutritionManager
import com.nutriscan.app.ui.theme.LocalNutriColors
import kotlinx.coroutines.launch

@Composable
fun MoreScreen(
    nutritionManager: NutritionManager,
    onTriggerQuery: (String) -> Unit
) {
    val colors = LocalNutriColors.current
    val coroutineScope = rememberCoroutineScope()
    var userQueryText by remember { mutableStateOf("") }
    var aiAnswerText by remember { mutableStateOf<String?>(null) }
    var isThinking by remember { mutableStateOf(false) }

    fun processQuery(query: String) {
        if (query.isBlank()) return
        isThinking = true
        coroutineScope.launch {
            aiAnswerText = nutritionManager.askAiNutritionist(query)
            isThinking = false
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        // Header Title
        item {
            Text(
                text = "Nutrition Intelligence",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary
            )
            Text(
                text = "Smart AI insights, nutrition tips & hydration tracking",
                fontSize = 13.sp,
                color = colors.textMuted
            )
        }

        // 1. Talk to Your AI Coach (Real interactive query response)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.accentEmerald.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✨", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Ask Your Smart Nutritionist",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Cross-referenced with your diet preferences & allergens",
                                fontSize = 11.sp,
                                color = colors.accentEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = userQueryText,
                        onValueChange = { userQueryText = it },
                        placeholder = { Text("e.g. Is Maggi safe? Can I eat bananas with my meds?", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            IconButton(onClick = {
                                processQuery(userQueryText)
                            }) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = colors.accentEmerald)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Popular Questions:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.textMuted)
                    Spacer(modifier = Modifier.height(4.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(
                            listOf(
                                "Grapefruit with Amlodipine?",
                                "Is Maggi healthy?",
                                "High protein foods for gym",
                                "Diabetic sugar spike prevention"
                            )
                        ) { prompt ->
                            AssistChip(
                                onClick = {
                                    userQueryText = prompt
                                    processQuery(prompt)
                                },
                                label = { Text(prompt, fontSize = 11.sp) }
                            )
                        }
                    }

                    // Display AI answer card
                    AnimatedVisibility(visible = aiAnswerText != null) {
                        aiAnswerText?.let { answer ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
                                border = androidx.compose.foundation.BorderStroke(1.dp, colors.accentEmerald.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("🧠", fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Nutri Ai Advice",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.accentEmerald
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = answer,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Interactive Hydration Water Tracker
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("💧", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Daily Hydration Tracker",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            val pct = (nutritionManager.waterMl * 100 / nutritionManager.waterGoalMl).coerceIn(0, 150)
                            Text(
                                text = "${nutritionManager.waterMl}ml / ${nutritionManager.waterGoalMl}ml ($pct%)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.accentBlue
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(
                                onClick = { nutritionManager.addWater(-250) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("-250ml", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { nutritionManager.addWater(250) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accentBlue),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("+250ml", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { (nutritionManager.waterMl.toFloat() / nutritionManager.waterGoalMl.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = colors.accentBlue,
                        trackColor = colors.surfaceVariant
                    )
                }
            }
        }

        // 3. Food-Drug Sentinel Matrix
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🛡️", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Active Drug-Food Safety Sentinel",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                    Text(
                        text = "Native C++ cross-interaction matrix automatically active on all scans.",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ConflictChipRow("Grapefruit", "Statins & Amlodipine (Severe Collision)", onClick = { onTriggerQuery("Grapefruit") })
                    ConflictChipRow("Leafy Spinach / Kale", "Warfarin / Blood Thinners (Vitamin K)", onClick = { onTriggerQuery("Spinach") })
                    ConflictChipRow("Aged Cheese", "MAOI Antidepressants (Tyramine Spike)", onClick = { onTriggerQuery("Cheese") })
                }
            }
        }

        // 4. NOVA Processing Index Guide
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "NOVA Classification Index",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    NovaLevelRow("NOVA 1", "Unprocessed & Whole Foods", colors.accentEmerald, "Apples, Raw Eggs, Oats")
                    NovaLevelRow("NOVA 2", "Processed Culinary Ingredients", colors.accentBlue, "Olive Oil, Butter, Salt")
                    NovaLevelRow("NOVA 3", "Processed Foods", colors.accentAmber, "Fresh Bread, Canned Fish, Cheese")
                    NovaLevelRow("NOVA 4", "Ultra-Processed Formulations", colors.accentRed, "Emulsifiers, Sodas, HFCS Snacks")
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun ConflictChipRow(food: String, warning: String, onClick: () -> Unit) {
    val colors = LocalNutriColors.current
    Surface(
        color = colors.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⚠️", fontSize = 12.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(food, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text(warning, fontSize = 11.sp, color = colors.textMuted)
            }
        }
    }
}

@Composable
fun NovaLevelRow(badge: String, title: String, color: Color, examples: String) {
    val colors = LocalNutriColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = color.copy(alpha = 0.15f),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = badge,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Text(examples, fontSize = 11.sp, color = colors.textMuted)
        }
    }
}
