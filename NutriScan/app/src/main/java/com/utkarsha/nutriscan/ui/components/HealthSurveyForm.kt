package com.utkarsha.nutriscan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.utkarsha.nutriscan.model.PrimaryGoalTag
import com.utkarsha.nutriscan.model.UserProfile
import com.utkarsha.nutriscan.ui.theme.*

@Composable
fun HealthSurveyForm(
    initialProfile: UserProfile,
    isFirstTimeOnboarding: Boolean,
    onSaveProfile: (UserProfile) -> Unit,
    onBackClicked: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf(initialProfile.name) }
    var age by remember { mutableStateOf(initialProfile.age.toString()) }
    var gender by remember { mutableStateOf(initialProfile.gender) }
    var height by remember { mutableStateOf(initialProfile.heightCm.toString()) }
    var weight by remember { mutableStateOf(initialProfile.weightKg.toString()) }

    var selectedConditions by remember { mutableStateOf(initialProfile.conditions.toSet()) }
    var selectedAllergies by remember { mutableStateOf(initialProfile.allergies.toSet()) }
    var selectedDiet by remember { mutableStateOf(initialProfile.dietaryPreference) }
    var selectedGoal by remember { mutableStateOf(initialProfile.primaryGoal) }

    var customConditionInput by remember { mutableStateOf("") }
    var customAllergyInput by remember { mutableStateOf("") }

    val conditionOptions = listOf(
        "Diabetes", "Hypertension", "Heart Condition", 
        "Celiac Disease", "Kidney Health", "None"
    )
    val allergyOptions = listOf(
        "Peanuts", "Tree Nuts", "Dairy / Lactose", 
        "Gluten", "Shellfish", "Eggs", "Soy", "None"
    )
    val dietOptions = listOf(
        "Vegetarian", "Vegan", "Non-Vegetarian", 
        "Keto / Low Carb", "Low Sugar", "No preference"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NutriBackground)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header and UX Framing Message
        item {
            if (isFirstTimeOnboarding) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PERSONAL HEALTH SURVEY",
                            style = MaterialTheme.typography.labelSmall,
                            color = NutriTextMuted,
                            letterSpacing = 1.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NutriGreenBgLight
                        ) {
                            Text(
                                text = "Step 1 of 1",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NutriGreenDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = "Tell Us About Your Health",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = NutriTextPrimary
                    )

                    // Single-sentence brief UX framing message
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = NutriGreenBgLight,
                        border = androidx.compose.foundation.BorderStroke(1.dp, NutriGreenPrimary.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(text = "💡", fontSize = 16.sp)
                            Text(
                                text = "This takes about a minute and helps us calibrate the AI Analysis Engine to personalize every health score and trigger instant allergy alerts for you.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NutriGreenDeep,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBackClicked != null) {
                        Text(
                            text = "← Back",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = NutriGreenPrimary,
                            modifier = Modifier.clickable(onClick = onBackClicked)
                        )
                    }
                    Text(
                        text = "Edit Health Profile",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(40.dp))
                }
            }
        }

        // Section 1: Basic Profile & Name
        item {
            NutriCard(cornerRadius = 22.dp) {
                Text(
                    text = "1. Basic Profile",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("Age") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = gender,
                        onValueChange = { gender = it },
                        label = { Text("Gender") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = it },
                        label = { Text("Height (cm)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Weight (kg)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // Section 2: Health Conditions & Diseases
        item {
            NutriCard(cornerRadius = 22.dp) {
                Text(
                    text = "2. Health Conditions & Diseases",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select any conditions you are managing (Multi-select)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NutriTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                ChipGrid(
                    options = conditionOptions,
                    selectedSet = selectedConditions,
                    onToggle = { item ->
                        selectedConditions = if (selectedConditions.contains(item)) {
                            selectedConditions - item
                        } else {
                            if (item == "None") setOf("None") else (selectedConditions - "None") + item
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customConditionInput,
                    onValueChange = { customConditionInput = it },
                    label = { Text("Other condition / disease (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // Section 3: Allergies & Intolerances
        item {
            NutriCard(cornerRadius = 22.dp) {
                Text(
                    text = "3. Food Allergies & Intolerances",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "The AI will flag these ingredients in red automatically (Multi-select)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NutriTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                ChipGrid(
                    options = allergyOptions,
                    selectedSet = selectedAllergies,
                    onToggle = { item ->
                        selectedAllergies = if (selectedAllergies.contains(item)) {
                            selectedAllergies - item
                        } else {
                            if (item == "None") setOf("None") else (selectedAllergies - "None") + item
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customAllergyInput,
                    onValueChange = { customAllergyInput = it },
                    label = { Text("Other allergy / red-flag (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // Section 4: Dietary Preference
        item {
            NutriCard(cornerRadius = 22.dp) {
                Text(
                    text = "4. Dietary Preference",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                ChipGrid(
                    options = dietOptions,
                    selectedSet = setOf(selectedDiet),
                    onToggle = { selectedDiet = it }
                )
            }
        }

        // Section 5: Primary Goal (Single-select, Required)
        item {
            NutriCard(cornerRadius = 22.dp) {
                Text(
                    text = "5. Primary Health Goal (Required)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Customizes your dashboard scoring focus and tips.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NutriTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryGoalTag.values().forEach { goal ->
                        val isSelected = selectedGoal == goal
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) NutriGreenBgLight else NutriCardSurface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (isSelected) NutriGreenPrimary else NutriCardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedGoal = goal }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(text = goal.emoji, fontSize = 20.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = goal.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) NutriGreenDeep else NutriTextPrimary
                                    )
                                    Text(
                                        text = goal.focusDescription,
                                        fontSize = 11.sp,
                                        color = if (isSelected) NutriGreenDark else NutriTextSecondary
                                    )
                                }
                                if (isSelected) {
                                    Surface(
                                        shape = CircleShape,
                                        color = NutriGreenPrimary,
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(text = "✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Save / Complete CTA Button
        item {
            Button(
                onClick = {
                    val finalConditions = selectedConditions.toMutableList().apply {
                        if (customConditionInput.isNotBlank()) add(customConditionInput.trim())
                    }
                    val findAllergies = selectedAllergies.toMutableList().apply {
                        if (customAllergyInput.isNotBlank()) add(customAllergyInput.trim())
                    }

                    val updated = initialProfile.copy(
                        name = if (name.isNotBlank()) name else "Alex Rivera",
                        age = age.toIntOrNull() ?: 26,
                        gender = gender,
                        heightCm = height.toIntOrNull() ?: 175,
                        weightKg = weight.toIntOrNull() ?: 68,
                        conditions = finalConditions,
                        allergies = findAllergies,
                        dietaryPreference = selectedDiet,
                        primaryGoal = selectedGoal,
                        isSetupCompleted = true
                    )
                    onSaveProfile(updated)
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NutriGreenPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = if (isFirstTimeOnboarding) "Complete Survey & Open App →" else "Save Changes",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ChipGrid(
    options: List<String>,
    selectedSet: Set<String>,
    onToggle: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Group in rows of 2 or 3
        options.chunked(2).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowOptions.forEach { option ->
                    val isSelected = selectedSet.contains(option)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) NutriGreenPrimary else NutriBackground,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) NutriGreenPrimary else NutriCardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onToggle(option) }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = if (isSelected) "✓ $option" else option,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else NutriTextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
