package com.nutriscan.app.ui.screens

import android.content.Context
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriscan.app.auth.GoogleAuthManager
import com.nutriscan.app.data.NutriDatabase
import com.nutriscan.app.data.UserMedicalProfile

enum class OnboardingStep(val stepNumber: Int, val title: String, val subtitle: String) {
    HEALTH_GOALS(1, "Health Goals", "Select conditions or targets to monitor"),
    ALLERGIES(2, "Allergens & Flags", "Ingredients NutriScan will intercept"),
    DIET_STYLE(3, "Dietary Lifestyle", "Your nutritional eating philosophy"),
    BIOMETRICS(4, "Biometrics & Targets", "Personalize daily caloric and water limits"),
    REVIEW(5, "Profile Verification", "Review and activate your health shield")
}

data class OnboardingPalette(
    val bg: Color,
    val topBarBg: Color,
    val cardBg: Color,
    val cardSelectedBg: Color,
    val cardBorder: Color,
    val cardSelectedBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val surfaceInput: Color,
    val accentEmerald: Color = Color(0xFF10B981)
)

val LocalOnboardingPalette = compositionLocalOf {
    OnboardingPalette(
        bg = Color(0xFFF4F8F3),
        topBarBg = Color(0xFFFFFFFF),
        cardBg = Color(0xFFFFFFFF),
        cardSelectedBg = Color(0xFFE8F5E9),
        cardBorder = Color(0xFFDCE6DC),
        cardSelectedBorder = Color(0xFF10B981),
        textPrimary = Color(0xFF141A16),
        textSecondary = Color(0xFF425246),
        textMuted = Color(0xFF758579),
        surfaceInput = Color(0xFFFFFFFF)
    )
}

@Composable
fun HealthOnboardingScreen(
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val user = remember { GoogleAuthManager.getSavedUser(context) }
    val initialName = user?.displayName ?: "User"

    val db = remember { NutriDatabase.getInstance(context) }
    var isDark by remember { mutableStateOf(db.getDarkMode()) }

    val palette = if (isDark) {
        OnboardingPalette(
            bg = Color(0xFF141A16),
            topBarBg = Color(0xFF19221C),
            cardBg = Color(0xFF1E2821),
            cardSelectedBg = Color(0xFF27382B),
            cardBorder = Color(0xFF2E3E33),
            cardSelectedBorder = Color(0xFF10B981),
            textPrimary = Color(0xFFF1F5F2),
            textSecondary = Color(0xFF98A69C),
            textMuted = Color(0xFF708075),
            surfaceInput = Color(0xFF1E2821)
        )
    } else {
        OnboardingPalette(
            bg = Color(0xFFEAF0E9), // Clean soft sage canvas matching rest of app
            topBarBg = Color(0xFFFFFFFF),
            cardBg = Color(0xFFFFFFFF),
            cardSelectedBg = Color(0xFFE8F5E9),
            cardBorder = Color(0xFFDBE5D9),
            cardSelectedBorder = Color(0xFF10B981),
            textPrimary = Color(0xFF141A16),
            textSecondary = Color(0xFF425246),
            textMuted = Color(0xFF758579),
            surfaceInput = Color(0xFFFFFFFF)
        )
    }

    var currentStep by remember { mutableStateOf(OnboardingStep.HEALTH_GOALS) }

    // State collections - All unselected by default so users choose for themselves
    var isDiabetic by remember { mutableStateOf(false) }
    var isHypertensive by remember { mutableStateOf(false) }
    var isWeightLoss by remember { mutableStateOf(false) }
    var isMuscleGain by remember { mutableStateOf(false) }
    var isCeliac by remember { mutableStateOf(false) }
    var isHeartHealth by remember { mutableStateOf(false) }
    var isNoneGoals by remember { mutableStateOf(false) }

    val selectedAllergies = remember { mutableStateListOf<String>() }
    var selectedDiet by remember { mutableStateOf("") }

    var userAge by remember { mutableStateOf("") }
    var userGender by remember { mutableStateOf("") }
    var userWeightKg by remember { mutableStateOf("") }
    var targetCalories by remember { mutableStateOf("") }
    var targetWaterMl by remember { mutableStateOf("") }

    fun saveAndFinish() {
        val goalsList = mutableListOf<String>()
        if (isWeightLoss) goalsList.add("Weight Loss & Caloric Deficit")
        if (isDiabetic) goalsList.add("Blood Sugar & Diabetic Management")
        if (isHypertensive) goalsList.add("Hypertension & Low Sodium")
        if (isMuscleGain) goalsList.add("Muscle Gain & High Protein")
        if (isCeliac) goalsList.add("Celiac Disease / Strict Gluten-Free")
        if (isHeartHealth) goalsList.add("Heart Health & Cardio")
        if (isNoneGoals && goalsList.isEmpty()) goalsList.add("Healthy Nutrition Baseline")

        val parsedAge = userAge.toIntOrNull() ?: 25
        val parsedWeight = userWeightKg.toIntOrNull() ?: 68
        val parsedCalories = targetCalories.toIntOrNull() ?: 2000
        val parsedWater = targetWaterMl.toIntOrNull() ?: 2500
        val finalGender = if (userGender.isNotBlank()) userGender else "Not specified"
        val finalDiet = if (selectedDiet.isNotBlank()) selectedDiet else "Standard Balanced"
        val cleanAllergies = if (selectedAllergies.contains("None")) emptyList() else selectedAllergies.toList()

        val profile = UserMedicalProfile(
            userName = initialName,
            isVerified = true,
            guardTier = "Active Food Shield",
            healthGoals = if (goalsList.isNotEmpty()) goalsList else listOf("Healthy Nutrition Baseline"),
            isDiabetic = isDiabetic,
            isHypertensive = isHypertensive,
            isCeliac = isCeliac,
            isVegan = selectedDiet == "Vegan",
            activeMedicines = emptyList(),
            allergies = cleanAllergies,
            dietaryPhilosophy = finalDiet,
            age = parsedAge,
            gender = finalGender,
            weightKg = parsedWeight,
            targetCalories = parsedCalories,
            targetWaterMl = parsedWater
        )
        db.saveUserProfile(profile)

        val calGoal = parsedCalories
        val waterGoal = parsedWater

        db.writableDatabase.apply {
            execSQL("INSERT OR REPLACE INTO app_state (key, value) VALUES ('calorie_goal', '$calGoal')")
            execSQL("INSERT OR REPLACE INTO app_state (key, value) VALUES ('water_goal_ml', '$waterGoal')")
        }

        context.getSharedPreferences("nutriscan_prefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("health_profile_onboarded", true)
            .putString("user_gender", userGender)
            .putString("user_age", userAge)
            .putString("user_weight", userWeightKg)
            .apply()

        // Sync with Cloudflare in background
        if (user != null) {
            coroutineScope.launch(Dispatchers.IO) {
                com.nutriscan.app.network.CloudflareClient.syncUserSession(user)
            }
        }

        onFinished()
    }

    CompositionLocalProvider(LocalOnboardingPalette provides palette) {
        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.topBarBg)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentStep != OnboardingStep.HEALTH_GOALS) {
                            IconButton(
                                onClick = {
                                    currentStep = when (currentStep) {
                                        OnboardingStep.ALLERGIES -> OnboardingStep.HEALTH_GOALS
                                        OnboardingStep.DIET_STYLE -> OnboardingStep.ALLERGIES
                                        OnboardingStep.BIOMETRICS -> OnboardingStep.DIET_STYLE
                                        OnboardingStep.REVIEW -> OnboardingStep.BIOMETRICS
                                        else -> OnboardingStep.HEALTH_GOALS
                                    }
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(palette.cardSelectedBg)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            // Quick Theme Toggle Button right on Onboarding Header
                            IconButton(
                                onClick = {
                                    val next = !isDark
                                    isDark = next
                                    db.saveDarkMode(next)
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(palette.cardSelectedBg)
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle Theme",
                                    tint = if (isDark) Color(0xFFF59E0B) else Color(0xFF4B5563),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = "Step ${currentStep.stepNumber} of 5",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accentEmerald
                        )

                        TextButton(
                            onClick = { saveAndFinish() }
                        ) {
                            Text("Skip", fontSize = 13.sp, color = palette.textMuted)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress Bar
                    LinearProgressIndicator(
                        progress = { currentStep.stepNumber / 5f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = palette.accentEmerald,
                        trackColor = palette.cardBorder
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = currentStep.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = currentStep.subtitle,
                        fontSize = 12.sp,
                        color = palette.textMuted
                    )
                }
            },
            bottomBar = {
                Surface(
                    color = palette.topBarBg,
                    border = BorderStroke(0.5.dp, palette.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Button(
                            onClick = {
                                when (currentStep) {
                                    OnboardingStep.HEALTH_GOALS -> currentStep = OnboardingStep.ALLERGIES
                                    OnboardingStep.ALLERGIES -> currentStep = OnboardingStep.DIET_STYLE
                                    OnboardingStep.DIET_STYLE -> currentStep = OnboardingStep.BIOMETRICS
                                    OnboardingStep.BIOMETRICS -> currentStep = OnboardingStep.REVIEW
                                    OnboardingStep.REVIEW -> saveAndFinish()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentEmerald),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (currentStep == OnboardingStep.REVIEW) "Activate NutriScan Shield" else "Continue",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            containerColor = palette.bg
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(palette.bg)
            ) {
                when (currentStep) {
                    OnboardingStep.HEALTH_GOALS -> {
                        HealthGoalsStep(
                            isDiabetic = isDiabetic,
                            onToggleDiabetic = { 
                                isDiabetic = !isDiabetic 
                                if (isDiabetic) isNoneGoals = false
                            },
                            isHypertensive = isHypertensive,
                            onToggleHypertensive = { 
                                isHypertensive = !isHypertensive 
                                if (isHypertensive) isNoneGoals = false
                            },
                            isWeightLoss = isWeightLoss,
                            onToggleWeightLoss = { 
                                isWeightLoss = !isWeightLoss 
                                if (isWeightLoss) isNoneGoals = false
                            },
                            isMuscleGain = isMuscleGain,
                            onToggleMuscleGain = { 
                                isMuscleGain = !isMuscleGain 
                                if (isMuscleGain) isNoneGoals = false
                            },
                            isCeliac = isCeliac,
                            onToggleCeliac = { 
                                isCeliac = !isCeliac 
                                if (isCeliac) isNoneGoals = false
                            },
                            isHeartHealth = isHeartHealth,
                            onToggleHeartHealth = { 
                                isHeartHealth = !isHeartHealth 
                                if (isHeartHealth) isNoneGoals = false
                            },
                            isNoneGoals = isNoneGoals,
                            onToggleNoneGoals = {
                                if (isNoneGoals) {
                                    isNoneGoals = false
                                } else {
                                    isNoneGoals = true
                                    isWeightLoss = false
                                    isDiabetic = false
                                    isHypertensive = false
                                    isMuscleGain = false
                                    isCeliac = false
                                    isHeartHealth = false
                                }
                            }
                        )
                    }
                    OnboardingStep.ALLERGIES -> {
                        AllergiesStep(
                            selected = selectedAllergies,
                            onToggle = { item ->
                                if (item == "None") {
                                    if (selectedAllergies.contains("None")) {
                                        selectedAllergies.remove("None")
                                    } else {
                                        selectedAllergies.clear()
                                        selectedAllergies.add("None")
                                    }
                                } else {
                                    selectedAllergies.remove("None")
                                    if (selectedAllergies.contains(item)) {
                                        selectedAllergies.remove(item)
                                    } else {
                                        selectedAllergies.add(item)
                                    }
                                }
                            }
                        )
                    }
                    OnboardingStep.DIET_STYLE -> {
                        DietStyleStep(
                            selectedDiet = selectedDiet,
                            onSelectDiet = { chosen ->
                                selectedDiet = if (selectedDiet == chosen) "" else chosen
                            }
                        )
                    }
                    OnboardingStep.BIOMETRICS -> {
                        BiometricsStep(
                            age = userAge,
                            onAgeChange = { userAge = it.filter { ch -> ch.isDigit() }.take(3) },
                            gender = userGender,
                            onGenderChange = { chosen ->
                                userGender = if (userGender == chosen) "" else chosen
                            },
                            weight = userWeightKg,
                            onWeightChange = { userWeightKg = it.filter { ch -> ch.isDigit() }.take(3) },
                            calories = targetCalories,
                            onCaloriesChange = { targetCalories = it.filter { ch -> ch.isDigit() }.take(5) },
                            water = targetWaterMl,
                            onWaterChange = { targetWaterMl = it.filter { ch -> ch.isDigit() }.take(5) }
                        )
                    }
                    OnboardingStep.REVIEW -> {
                        ReviewStep(
                            userName = initialName,
                            isDiabetic = isDiabetic,
                            isHypertensive = isHypertensive,
                            allergies = selectedAllergies,
                            diet = selectedDiet,
                            calories = targetCalories,
                            water = targetWaterMl
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// STEP 1: HEALTH GOALS
// -------------------------------------------------------------
@Composable
private fun HealthGoalsStep(
    isDiabetic: Boolean,
    onToggleDiabetic: () -> Unit,
    isHypertensive: Boolean,
    onToggleHypertensive: () -> Unit,
    isWeightLoss: Boolean,
    onToggleWeightLoss: () -> Unit,
    isMuscleGain: Boolean,
    onToggleMuscleGain: () -> Unit,
    isCeliac: Boolean,
    onToggleCeliac: () -> Unit,
    isHeartHealth: Boolean,
    onToggleHeartHealth: () -> Unit,
    isNoneGoals: Boolean,
    onToggleNoneGoals: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GoalSelectionCard(
                icon = "✨",
                title = "None (Healthy Baseline)",
                subtitle = "Standard balanced nutrition with no specific medical flags or restrictions",
                isSelected = isNoneGoals,
                onClick = onToggleNoneGoals
            )
        }
        item {
            GoalSelectionCard(
                icon = "⚖️",
                title = "Weight Loss & Caloric Deficit",
                subtitle = "Flags high energy-density snacks and excess fats",
                isSelected = isWeightLoss,
                onClick = onToggleWeightLoss
            )
        }
        item {
            GoalSelectionCard(
                icon = "🩸",
                title = "Blood Sugar & Diabetic Management",
                subtitle = "Strictly intercepts added sugars, maltodextrin & high GI carbs",
                isSelected = isDiabetic,
                onClick = onToggleDiabetic
            )
        }
        item {
            GoalSelectionCard(
                icon = "❤️",
                title = "Hypertension & Low Sodium",
                subtitle = "Enforces sodium ceiling of 2,000 mg/day across scanned items",
                isSelected = isHypertensive,
                onClick = onToggleHypertensive
            )
        }
        item {
            GoalSelectionCard(
                icon = "💪",
                title = "Muscle Gain & High Protein",
                subtitle = "Highlights protein density and bioavailable amino acid profiles",
                isSelected = isMuscleGain,
                onClick = onToggleMuscleGain
            )
        }
        item {
            GoalSelectionCard(
                icon = "🌾",
                title = "Celiac Disease / Strict Gluten-Free",
                subtitle = "Zero-tolerance allergen filter for wheat, barley, rye & derivatives",
                isSelected = isCeliac,
                onClick = onToggleCeliac
            )
        }
        item {
            GoalSelectionCard(
                icon = "🫀",
                title = "Heart & Cardiovascular Health",
                subtitle = "Monitors saturated fats, trans fats and cholesterol",
                isSelected = isHeartHealth,
                onClick = onToggleHeartHealth
            )
        }
    }
}

@Composable
private fun GoalSelectionCard(
    icon: String,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalOnboardingPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) palette.cardSelectedBg else palette.cardBg,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 0.8.dp,
            color = if (isSelected) palette.cardSelectedBorder else palette.cardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.cardBorder.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = palette.textMuted,
                    lineHeight = 15.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) palette.accentEmerald else Color.Transparent)
                    .border(1.2.dp, if (isSelected) palette.accentEmerald else palette.cardBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// STEP 2: ALLERGIES
// -------------------------------------------------------------
@Composable
private fun AllergiesStep(
    selected: List<String>,
    onToggle: (String) -> Unit
) {
    val palette = LocalOnboardingPalette.current
    val options = listOf(
        Pair("✨", "None"),
        Pair("🥜", "Peanuts"),
        Pair("🌰", "Tree Nuts"),
        Pair("🥛", "Dairy / Lactose"),
        Pair("🌾", "Gluten / Wheat"),
        Pair("🌱", "Soy"),
        Pair("🥚", "Eggs"),
        Pair("🦐", "Shellfish"),
        Pair("🐟", "Fish")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(options) { (emoji, label) ->
            val isChecked = selected.contains(label) || (label.startsWith("None") && selected.any { it.startsWith("None") })
            val checkColor = if (label.startsWith("None")) palette.accentEmerald else Color(0xFFEF4444)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isChecked) palette.cardSelectedBg else palette.cardBg,
                border = BorderStroke(
                    width = if (isChecked) 1.5.dp else 0.8.dp,
                    color = if (isChecked) checkColor else palette.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(label) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(emoji, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (isChecked) checkColor else Color.Transparent)
                            .border(1.2.dp, if (isChecked) checkColor else palette.cardBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isChecked) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// STEP 3: DIET STYLE
// -------------------------------------------------------------
@Composable
private fun DietStyleStep(
    selectedDiet: String,
    onSelectDiet: (String) -> Unit
) {
    val palette = LocalOnboardingPalette.current
    val diets = listOf(
        Triple("🥗", "Clean Mediterranean", "Whole foods, olive oil, lean proteins, high fiber"),
        Triple("🥦", "Vegetarian", "Plant-based foods + dairy, no poultry or meat"),
        Triple("🌱", "Vegan", "100% plant-based, zero animal or dairy ingredients"),
        Triple("🥩", "Non-Vegetarian", "Balanced animal proteins, grains & vegetables"),
        Triple("🍳", "Eggetarian", "Vegetarian plus whole farm eggs"),
        Triple("🥑", "Keto / Low Carb", "High healthy fats, moderate protein, <25g carbs"),
        Triple("☪️", "Halal Compliant", "Strict adherence to certified halal nutritional guidelines")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(diets) { (icon, name, desc) ->
            val isSelected = selectedDiet == name
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) palette.cardSelectedBg else palette.cardBg,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 0.8.dp,
                    color = if (isSelected) palette.cardSelectedBorder else palette.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectDiet(name) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(icon, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = name,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = desc,
                            fontSize = 11.sp,
                            color = palette.textMuted,
                            lineHeight = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) palette.accentEmerald else Color.Transparent)
                            .border(1.2.dp, if (isSelected) palette.accentEmerald else palette.cardBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// STEP 4: BIOMETRICS & TARGETS
// -------------------------------------------------------------
@Composable
private fun BiometricsStep(
    age: String,
    onAgeChange: (String) -> Unit,
    gender: String,
    onGenderChange: (String) -> Unit,
    weight: String,
    onWeightChange: (String) -> Unit,
    calories: String,
    onCaloriesChange: (String) -> Unit,
    water: String,
    onWaterChange: (String) -> Unit
) {
    val palette = LocalOnboardingPalette.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Gender", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Male", "Female", "Other").forEach { g ->
                    val isSelected = gender == g
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) palette.accentEmerald else palette.cardBg,
                        border = BorderStroke(1.dp, if (isSelected) palette.accentEmerald else palette.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onGenderChange(g) }
                    ) {
                        Text(
                            text = g,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else palette.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Age (years)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = age,
                        onValueChange = onAgeChange,
                        placeholder = { Text("e.g. 25", color = palette.textMuted.copy(alpha = 0.5f), fontSize = 13.5.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            focusedBorderColor = palette.accentEmerald,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedContainerColor = palette.surfaceInput,
                            unfocusedContainerColor = palette.surfaceInput
                        )
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text("Weight (kg)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = weight,
                        onValueChange = onWeightChange,
                        placeholder = { Text("e.g. 70", color = palette.textMuted.copy(alpha = 0.5f), fontSize = 13.5.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            focusedBorderColor = palette.accentEmerald,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedContainerColor = palette.surfaceInput,
                            unfocusedContainerColor = palette.surfaceInput
                        )
                    )
                }
            }
        }

        item {
            Text("Daily Caloric Ceiling", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = calories,
                onValueChange = onCaloriesChange,
                placeholder = { Text("e.g. 2000", color = palette.textMuted.copy(alpha = 0.5f), fontSize = 13.5.sp) },
                suffix = { Text("kcal", color = palette.textMuted) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedBorderColor = palette.accentEmerald,
                    unfocusedBorderColor = palette.cardBorder,
                    focusedContainerColor = palette.surfaceInput,
                    unfocusedContainerColor = palette.surfaceInput
                )
            )
        }

        item {
            Text("Daily Hydration Target", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = water,
                onValueChange = onWaterChange,
                placeholder = { Text("e.g. 2500", color = palette.textMuted.copy(alpha = 0.5f), fontSize = 13.5.sp) },
                suffix = { Text("ml", color = palette.textMuted) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedBorderColor = palette.accentEmerald,
                    unfocusedBorderColor = palette.cardBorder,
                    focusedContainerColor = palette.surfaceInput,
                    unfocusedContainerColor = palette.surfaceInput
                )
            )
        }
    }
}

// -------------------------------------------------------------
// STEP 5: REVIEW & VERIFY
// -------------------------------------------------------------
@Composable
private fun ReviewStep(
    userName: String,
    isDiabetic: Boolean,
    isHypertensive: Boolean,
    allergies: List<String>,
    diet: String,
    calories: String,
    water: String
) {
    val palette = LocalOnboardingPalette.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.accentEmerald.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(palette.accentEmerald.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = palette.accentEmerald, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "Health Guard Profile", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text(text = "Personalized for $userName", fontSize = 11.5.sp, color = palette.textMuted)
                        }
                    }

                    HorizontalDivider(color = palette.cardBorder, thickness = 0.8.dp)

                    ReviewRow("Health Tier", "Active Food Shield")
                    ReviewRow("Dietary Philosophy", if (diet.isNotBlank()) diet else "Standard Balanced")
                    ReviewRow("Daily Caloric Ceiling", "${if (calories.isNotBlank()) calories else "2000"} kcal")
                    ReviewRow("Hydration Goal", "${if (water.isNotBlank()) water else "2500"} ml")
                    ReviewRow(
                        "Allergen Interceptions",
                        if (allergies.isEmpty() || allergies.contains("None")) "No active allergen alerts" else allergies.joinToString(", ")
                    )
                    ReviewRow(
                        "Health Flags",
                        buildString {
                            val flags = mutableListOf<String>()
                            if (isDiabetic) flags.add("Diabetic Protocol")
                            if (isHypertensive) flags.add("Hypertension Guard")
                            if (flags.isEmpty()) append("Healthy Baseline")
                            else append(flags.joinToString(", "))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    val palette = LocalOnboardingPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 11.5.sp, color = palette.textMuted)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
    }
}
