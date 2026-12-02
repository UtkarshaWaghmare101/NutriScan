package com.nutriscan.app.data

data class UserMedicalProfile(
    val userName: String = "User",
    val isVerified: Boolean = true,
    val guardTier: String = "Active Food Shield",
    val healthGoals: List<String> = emptyList(),
    val isDiabetic: Boolean = false,
    val isHypertensive: Boolean = false,
    val isCeliac: Boolean = false,
    val isVegan: Boolean = false,
    val activeMedicines: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val dietaryPhilosophy: String = "Standard Balanced",
    val age: Int = 25,
    val gender: String = "Not specified",
    val weightKg: Int = 68,
    val targetCalories: Int = 2000,
    val targetWaterMl: Int = 2500,
    val novaLimitPercent: Int = 15,
    val onDeviceOnly: Boolean = true,
    val healthConnectActive: Boolean = true
)

data class FoodNutrients(
    val calories: Double = 0.0,
    val sugars: Double = 0.0,
    val sodiumMg: Double = 0.0,
    val saturatedFat: Double = 0.0,
    val protein: Double = 0.0,
    val fiber: Double = 0.0,
    val carbohydrates: Double = 0.0,
    val salt: Double = 0.0
)

data class XRayLayer(
    val layerName: String,
    val description: String,
    val percentage: Int,
    val dominantNutrient: String,
    val colorHex: String
)

data class ForensicIngredient(
    val name: String,
    val status: String, // "Verified Pure", "Minimal", "Hazard"
    val description: String,
    val isHazard: Boolean = false
)

data class SafeSubstitute(
    val name: String,
    val calories: Int,
    val badgeText: String,
    val matchScore: Int,
    val imageUrl: String = ""
)

data class ScanResult(
    val productName: String,
    val brand: String = "",
    val barcode: String = "",
    val imageUrl: String = "",
    val servingSize: String = "1 cup (240ml)",
    val ingredients: String = "",
    val nutrients: FoodNutrients = FoodNutrients(),
    val overallScore: Int = 88,
    val nutriScoreGrade: String = "a",
    val novaGroup: Int = 1,
    val summary: String = "",
    val verdict: String = "GOOD_FIT", // "GOOD_FIT", "AVOID_ALLERGEN", "MODERATE"
    val isAllergenConflict: Boolean = false,
    val allergenConflictTitle: String = "",
    val conflictRiskLevel: String = "Acute",
    val cleanLabelPercent: Int = 100,
    val whyMatches: List<String> = emptyList(),
    val forensicIngredients: List<ForensicIngredient> = emptyList(),
    val safeSubstitutes: List<SafeSubstitute> = emptyList(),
    val warnings: List<String> = emptyList(),
    val medicineConflicts: List<String> = emptyList(),
    val detectedAllergens: List<String> = emptyList(),
    val xrayLayers: List<XRayLayer> = emptyList(),
    val isLiveFromNetwork: Boolean = false,
    val isDatabaseMismatch: Boolean = false,
    val aiInsight: String = ""
)

data class MealItem(
    val id: String,
    val mealName: String,       // Breakfast, Lunch, Dinner, Snack
    val foodName: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val time: String,
    val badgeTag: String = "Verified", // "Verified", "Low Glycemic", "High Protein", etc.
    val sodiumMg: Int = 120,
    val iconEmoji: String = "🥗",
    val imageUrl: String = ""
)

data class RecentScanItem(
    val id: String,
    val name: String,
    val brand: String = "",
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val score: Int,
    val time: String,
    val category: String,
    val verdict: String = "GOOD_FIT", // "GOOD_FIT", "AVOID_ALLERGEN", "MODERATE"
    val hazardAlert: String = "",
    val imageEmoji: String = "🥛",
    val imageUrl: String = "",
    val barcode: String = "",
    val servingSize: String = "1 cup (240ml)"
)

data class SearchSuggestion(
    val name: String,
    val brand: String,
    val barcode: String,
    val calories: Int,
    val imageUrl: String = "",
    val scoreGrade: String = "b"
)

data class DailyDeltaBar(
    val dayLabel: String,
    val calories: Int,
    val heightRatio: Float,
    val isSurplus: Boolean = false
)

data class InterceptionEvent(
    val title: String,
    val productOrigin: String,
    val dateLabel: String,
    val status: String = "Blocked"
)

data class WeeklyInsightsData(
    val analysisCycle: String = "Oct 21 – Oct 27",
    val adherencePercent: Int = 94,
    val sodiumVectorText: String = "3 scanned packaged items drove 68% of cumulative weekly sodium exposure over baseline ceiling.",
    val proteinTrajectoryText: String = "+18% net surge relative to 14-day trailing mean; lean muscular preservation zone maintained.",
    val dailyDeltaBars: List<DailyDeltaBar> = listOf(
        DailyDeltaBar("Mon", 2140, 0.77f, false),
        DailyDeltaBar("Tue", 1980, 0.70f, false),
        DailyDeltaBar("Wed", 2050, 0.73f, false),
        DailyDeltaBar("Thu", 1640, 0.56f, false),
        DailyDeltaBar("Fri", 2180, 0.79f, false),
        DailyDeltaBar("Sat", 2340, 0.88f, true),
        DailyDeltaBar("Sun", 2090, 0.74f, false)
    ),
    val novaPercentages: List<Triple<String, Int, String>> = listOf(
        Triple("1. Unprocessed", 62, "#00513B"),
        Triple("2. Culinary", 14, "#85D7B5"),
        Triple("3. Processed", 16, "#A4D4FE"),
        Triple("4. Ultra-Proc.", 8, "#FFCEB5")
    ),
    val proteinConsistencyGrams: Int = 128,
    val addedSugarsGrams: Int = 14,
    val sodiumExposureMg: Int = 2420,
    val immunologicalInterceptions: List<InterceptionEvent> = listOf(
        InterceptionEvent("Peanut protein cross-reactivity", "Packaged energy bar", "Oct 23", "Blocked"),
        InterceptionEvent("Hazelnut paste emulsifier", "Imported confectionery", "Oct 25", "Blocked")
    )
)
