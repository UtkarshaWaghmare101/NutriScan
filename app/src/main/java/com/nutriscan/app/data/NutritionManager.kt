package com.nutriscan.app.data

import android.content.Context
import androidx.compose.runtime.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class NutritionManager(private val context: Context) {
    private val db = NutriDatabase.getInstance(context)

    // 1. Logged meals for the day (persisted in SQLite)
    var loggedMeals = mutableStateListOf<MealItem>()

    // 2. Recent Checks Timeline (persisted in SQLite)
    var recentScans = mutableStateListOf<RecentScanItem>()

    // 3. Hydration state
    var waterMl by mutableIntStateOf(0)
    var waterGoalMl by mutableIntStateOf(2800)

    // 4. Health profile (persisted in SQLite)
    var userProfile by mutableStateOf(UserMedicalProfile())

    // 4.1. UNIFIED NUTRI AI CHAT HISTORY (Synchronized between HomeScreen Mini Card & Fullscreen Chat)
    val aiChatHistory = mutableStateListOf<com.nutriscan.app.ui.screens.ChatMessage>().apply {
        add(
            com.nutriscan.app.ui.screens.ChatMessage(
                sender = com.nutriscan.app.ui.screens.MessageSender.AI,
                text = "Hello! I am **Nutri Ai**, your personal food & nutrition guide.\n\nAsk me anything about:\n• Food safety, ingredients & allergens\n• Macros, calorie goals & healthy swaps\n• Packaged foods, snacks & quick recipes\n\nHow can I help you eat healthier today?"
            )
        )
    }

    // 5. Dark mode setting
    var isDarkMode by mutableStateOf(false)

    // 6. Weekly Insights State
    var weeklyInsights by mutableStateOf(WeeklyInsightsData())

    // 7. Selected calendar date for date filtering
    var selectedDateString by mutableStateOf(
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    )
    var selectedDateDisplay by mutableStateOf(
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
    )

    fun selectDate(dateKey: String, displayStr: String) {
        selectedDateString = dateKey
        selectedDateDisplay = displayStr
    }

    val isSelectedDateToday: Boolean
        get() {
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            return selectedDateString == todayKey
        }

    // Dynamic Goals from Design System
    var calorieGoal by mutableIntStateOf(2100)
    val activeBurn = 380
    val proteinGoal = 140
    val carbsGoal = 220
    val fatGoal = 65
    val sodiumCeilingMg = 2000

    init {
        // Load persistent data from SQLite Vault (strictly real user records)
        val loadedMeals = db.getAllMeals().filterNot { it.id in listOf("meal_1", "meal_2", "meal_3") }
        val loadedScans = db.getAllRecentScans().filterNot { it.id in listOf("sc_1", "sc_2", "sc_3", "sc_4", "sc_5") }
        loggedMeals.addAll(loadedMeals)
        recentScans.addAll(loadedScans)
        waterMl = db.getWaterMl()
        userProfile = db.getUserProfile()
        calorieGoal = userProfile.targetCalories
        waterGoalMl = userProfile.targetWaterMl
        isDarkMode = db.getDarkMode()
        recalculateWeeklyInsights()
    }

    // Dynamic Computed Sums
    val totalCalories: Int
        get() = loggedMeals.sumOf { it.calories }

    val totalProtein: Int
        get() = loggedMeals.sumOf { it.protein }

    val totalCarbs: Int
        get() = loggedMeals.sumOf { it.carbs }

    val totalFat: Int
        get() = loggedMeals.sumOf { it.fat }

    val totalSodiumMg: Int
        get() = loggedMeals.sumOf { it.sodiumMg }

    val netRemaining: Int
        get() = (calorieGoal - totalCalories).coerceAtLeast(0)

    val calorieProgress: Float
        get() = (totalCalories.toFloat() / calorieGoal.toFloat()).coerceIn(0f, 1f)

    val proteinProgress: Float
        get() = (totalProtein.toFloat() / proteinGoal.toFloat()).coerceIn(0f, 1f)

    val carbsProgress: Float
        get() = (totalCarbs.toFloat() / carbsGoal.toFloat()).coerceIn(0f, 1f)

    val fatProgress: Float
        get() = (totalFat.toFloat() / fatGoal.toFloat()).coerceIn(0f, 1f)

    val waterProgress: Float
        get() = (waterMl.toFloat() / waterGoalMl.toFloat()).coerceIn(0f, 1f)

    val healthInsightText: String
        get() {
            val sodiumPct = ((totalSodiumMg.toFloat() / sodiumCeilingMg.toFloat()) * 100).toInt()
            return if (totalProtein >= 100) {
                "Protein pace is on track. Sodium is currently at $sodiumPct% of your daily limit following lunch."
            } else {
                "Protein intake is currently pacing below daily target. Sodium is at $sodiumPct% of ceiling limit."
            }
        }

    fun logFood(
        result: ScanResult,
        mealName: String = "Lunch",
        customBadge: String = "Verified"
    ) {
        val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val cal = result.nutrients.calories.toInt().coerceAtLeast(1)
        val pro = result.nutrients.protein.toInt()
        val carb = result.nutrients.carbohydrates.toInt()
        val fat = result.nutrients.saturatedFat.toInt() + 2
        val sodium = result.nutrients.sodiumMg.toInt().coerceAtLeast(20)

        val emoji = when {
            result.productName.contains("Almond", true) || result.productName.contains("Milk", true) -> "🥛"
            result.productName.contains("Salmon", true) || result.productName.contains("Fish", true) -> "🐟"
            result.productName.contains("Oat", true) || result.productName.contains("Cereal", true) -> "🥣"
            result.productName.contains("Salad", true) || result.productName.contains("Bowl", true) -> "🥗"
            result.productName.contains("Chocolate", true) || result.productName.contains("Bar", true) -> "🍫"
            result.productName.contains("Egg", true) -> "🥚"
            result.productName.contains("Hummus", true) || result.productName.contains("Dip", true) -> "🧆"
            result.productName.contains("Latte", true) || result.productName.contains("Tea", true) -> "🍵"
            else -> "🍱"
        }

        // Add to logged meals
        val newMeal = MealItem(
            id = UUID.randomUUID().toString(),
            mealName = mealName,
            foodName = result.productName,
            calories = cal,
            protein = pro,
            carbs = carb,
            fat = fat,
            time = timeStr,
            badgeTag = customBadge,
            sodiumMg = sodium,
            iconEmoji = emoji,
            imageUrl = result.imageUrl
        )
        loggedMeals.add(newMeal)
        db.insertMeal(newMeal)

        // Prepend to recent scans timeline
        val verdictStr = if (result.isAllergenConflict) "AVOID_ALLERGEN" else if (result.overallScore >= 80) "GOOD_FIT" else "MODERATE"
        val newRecent = RecentScanItem(
            id = UUID.randomUUID().toString(),
            name = result.productName,
            brand = result.brand.ifEmpty { "Verified Nutrition Entry" },
            calories = cal,
            protein = pro,
            carbs = carb,
            fat = fat,
            score = result.overallScore,
            time = "Just now",
            category = if (result.isAllergenConflict) "Hazard Alert" else "Scanned Barcode",
            verdict = verdictStr,
            hazardAlert = if (result.isAllergenConflict) result.allergenConflictTitle else "",
            imageEmoji = emoji,
            imageUrl = result.imageUrl,
            barcode = result.barcode.ifEmpty { "041383090128" },
            servingSize = result.servingSize
        )
        recentScans.add(0, newRecent)
        db.insertRecentScan(newRecent)
        recalculateWeeklyInsights()
    }

    fun logRecentScan(result: ScanResult) {
        val cal = result.nutrients.calories.toInt().coerceAtLeast(1)
        val pro = result.nutrients.protein.toInt()
        val carb = result.nutrients.carbohydrates.toInt()
        val fat = result.nutrients.saturatedFat.toInt() + 2
        val emoji = when {
            result.productName.contains("Almond", true) || result.productName.contains("Milk", true) -> "🥛"
            result.productName.contains("Salmon", true) || result.productName.contains("Fish", true) -> "🐟"
            result.productName.contains("Oat", true) || result.productName.contains("Cereal", true) -> "🥣"
            result.productName.contains("Salad", true) || result.productName.contains("Bowl", true) -> "🥗"
            result.productName.contains("Chocolate", true) || result.productName.contains("Bar", true) -> "🍫"
            result.productName.contains("Egg", true) -> "🥚"
            result.productName.contains("Hummus", true) || result.productName.contains("Dip", true) -> "🧆"
            result.productName.contains("Latte", true) || result.productName.contains("Tea", true) -> "🍵"
            else -> "🍱"
        }
        val verdictStr = if (result.isAllergenConflict) "AVOID_ALLERGEN" else if (result.overallScore >= 80) "GOOD_FIT" else "MODERATE"
        val newRecent = RecentScanItem(
            id = UUID.randomUUID().toString(),
            name = result.productName,
            brand = result.brand.ifEmpty { "Verified Nutrition Entry" },
            calories = cal,
            protein = pro,
            carbs = carb,
            fat = fat,
            score = result.overallScore,
            time = "Just now",
            category = if (result.isAllergenConflict) "Hazard Alert" else "Scanned Barcode",
            verdict = verdictStr,
            hazardAlert = if (result.isAllergenConflict) result.allergenConflictTitle else "",
            imageEmoji = emoji,
            imageUrl = result.imageUrl,
            barcode = result.barcode.ifEmpty { "041383090128" },
            servingSize = result.servingSize
        )
        // Check if item already exists recently; if so, update timestamp, else add to front
        recentScans.removeAll { it.name.equals(newRecent.name, ignoreCase = true) || (it.barcode.isNotBlank() && it.barcode == newRecent.barcode) }
        recentScans.add(0, newRecent)
        db.insertRecentScan(newRecent)
        recalculateWeeklyInsights()
    }

    fun removeMeal(mealId: String) {
        loggedMeals.removeAll { it.id == mealId }
        db.deleteMeal(mealId)
        recalculateWeeklyInsights()
    }

    fun addWater(delta: Int) {
        waterMl = (waterMl + delta).coerceIn(0, 6000)
        db.saveWaterMl(waterMl)
    }

    fun updateUserProfile(newProfile: UserMedicalProfile) {
        userProfile = newProfile
        db.saveUserProfile(newProfile)
        calorieGoal = newProfile.targetCalories
        waterGoalMl = newProfile.targetWaterMl
        recalculateWeeklyInsights()
    }

    fun toggleDarkMode(enabled: Boolean) {
        isDarkMode = enabled
        db.saveDarkMode(enabled)
    }

    fun refreshData() {
        loggedMeals.clear()
        loggedMeals.addAll(db.getAllMeals())
        recentScans.clear()
        recentScans.addAll(db.getAllRecentScans())
        waterMl = db.getWaterMl()
        userProfile = db.getUserProfile()
    }

    fun resetToDefaults() {
        db.resetAllData()
        loggedMeals.clear()
        loggedMeals.addAll(db.getAllMeals())
        recentScans.clear()
        recentScans.addAll(db.getAllRecentScans())
        waterMl = db.getWaterMl()
        userProfile = db.getUserProfile()
    }

    fun recalculateWeeklyInsights() {
        val totalCals = totalCalories
        val totalSod = totalSodiumMg
        val totalProt = totalProtein
        val adherence = if (totalCals > 0) {
            if (totalCals in (calorieGoal - 400)..(calorieGoal + 200) && totalSod <= sodiumCeilingMg) 95 else 80
        } else {
            0
        }
        val interceptions = recentScans.filter { it.verdict == "AVOID_ALLERGEN" }.map { scan ->
            InterceptionEvent(scan.hazardAlert.ifEmpty { "Immunological Cross-Reactivity" }, scan.name, scan.time, "Blocked")
        }
        val calFraction = if (calorieGoal > 0) (totalCals.toFloat() / calorieGoal.toFloat()).coerceIn(0f, 1f) else 0f
        val bars = listOf(
            DailyDeltaBar("Mon", 0, 0f, false),
            DailyDeltaBar("Tue", 0, 0f, false),
            DailyDeltaBar("Wed", totalCals, calFraction, totalCals > calorieGoal),
            DailyDeltaBar("Thu", 0, 0f, false),
            DailyDeltaBar("Fri", 0, 0f, false),
            DailyDeltaBar("Sat", 0, 0f, false),
            DailyDeltaBar("Sun", 0, 0f, false)
        )
        val targetProt = if (proteinGoal > 0) proteinGoal else 140
        weeklyInsights = WeeklyInsightsData(
            analysisCycle = "Current Week ($selectedDateDisplay)",
            adherencePercent = adherence,
            sodiumVectorText = if (totalSod > 0) {
                if (totalSod > 1800) "$totalSod mg cumulative daily sodium logged; close to daily target limit." else "Cumulative sodium exposure at $totalSod mg is well within healthy balance."
            } else {
                "No sodium intake logged yet today."
            },
            proteinTrajectoryText = if (totalProt > 0) {
                if (totalProt >= targetProt) "Target protein achieved for optimal metabolic balance." else "Total protein logged at ${totalProt}g of ${targetProt}g target."
            } else {
                "No protein intake logged yet today."
            },
            dailyDeltaBars = bars,
            proteinConsistencyGrams = totalProt,
            addedSugarsGrams = (totalCarbs * 0.12).toInt(),
            sodiumExposureMg = totalSod,
            immunologicalInterceptions = interceptions
        )
    }

    fun deleteScan(id: String) {
        recentScans.removeAll { it.id == id }
        db.deleteRecentScan(id)
        recalculateWeeklyInsights()
    }

    fun deleteRecentScan(id: String) {
        deleteScan(id)
    }

    fun clearAllScans() {
        recentScans.clear()
        db.clearRecentScans()
        recalculateWeeklyInsights()
    }

    fun loadSampleScans() {
        if (recentScans.isNotEmpty()) return
        val samples = listOf(
            RecentScanItem(
                id = UUID.randomUUID().toString(),
                name = "Quaker Rolled White Oats",
                brand = "PepsiCo India",
                calories = 389,
                protein = 13,
                carbs = 66,
                fat = 6,
                score = 94,
                time = "Today, 8:30 AM",
                category = "Scanned Barcode",
                verdict = "GOOD_FIT",
                hazardAlert = "",
                imageEmoji = "🥣",
                barcode = "8901491103053",
                servingSize = "100g"
            ),
            RecentScanItem(
                id = UUID.randomUUID().toString(),
                name = "Greek Plain Yogurt (Zero Added Sugar)",
                brand = "Epigamia Artisan",
                calories = 98,
                protein = 10,
                carbs = 4,
                fat = 3,
                score = 92,
                time = "Yesterday, 3:15 PM",
                category = "Manual Search",
                verdict = "GOOD_FIT",
                hazardAlert = "",
                imageEmoji = "🥛",
                barcode = "",
                servingSize = "100g"
            ),
            RecentScanItem(
                id = UUID.randomUUID().toString(),
                name = "Maggi 2-Minute Masala Noodles",
                brand = "Nestlé India",
                calories = 389,
                protein = 8,
                carbs = 60,
                fat = 14,
                score = 38,
                time = "2 days ago",
                category = "Scanned Barcode",
                verdict = "MODERATE",
                hazardAlert = "High Sodium: 1,020mg & Refined Palm Oil",
                imageEmoji = "🍜",
                barcode = "8901030383748",
                servingSize = "70g pack"
            )
        )
        recentScans.addAll(samples)
        samples.forEach { db.insertRecentScan(it) }
        recalculateWeeklyInsights()
    }

    suspend fun askAiNutritionist(query: String): String {
        return com.nutriscan.app.network.CloudflareClient.querySmartAdvisor(query, userProfile)
    }

    fun clearAiChatHistory() {
        aiChatHistory.clear()
        aiChatHistory.add(
            com.nutriscan.app.ui.screens.ChatMessage(
                sender = com.nutriscan.app.ui.screens.MessageSender.AI,
                text = "Hello! I am **Nutri Ai**, your personal food & nutrition guide.\n\nAsk me anything about:\n• Food safety, ingredients & allergens\n• Macros, calorie goals & healthy swaps\n• Packaged foods, snacks & quick recipes\n\nHow can I help you eat healthier today?"
            )
        )
        val activeUserId = userProfile.userName.ifBlank { "default" }
        db.clearAiChatHistory(activeUserId)
    }
}
