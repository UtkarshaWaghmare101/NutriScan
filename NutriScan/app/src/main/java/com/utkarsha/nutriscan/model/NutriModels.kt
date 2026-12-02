package com.utkarsha.nutriscan.model

enum class RiskLevel {
    OPTIMAL,
    MODERATE,
    HIGH_RISK
}

enum class PrimaryGoalTag(
    val title: String,
    val emoji: String,
    val focusDescription: String,
    val secondaryStatTitle: String,
    val secondaryStatBadge: String,
    val secondaryStatValue: String
) {
    QUICK_SCAN(
        title = "Quick Ingredient Scanning",
        emoji = "⚡",
        focusDescription = "Fast ingredient parsing and instant safety checks on the go.",
        secondaryStatTitle = "Scans logged",
        secondaryStatBadge = "+4 today",
        secondaryStatValue = "19"
    ),
    MANAGING_CONDITION(
        title = "Managing a Health Condition",
        emoji = "🩺",
        focusDescription = "Instant alerts for Peanuts, Gluten & glycemic cross-contamination.",
        secondaryStatTitle = "Allergens avoided",
        secondaryStatBadge = "Saved 6x",
        secondaryStatValue = "6"
    ),
    WEIGHT_FITNESS(
        title = "Weight & Fitness Goals",
        emoji = "💪",
        focusDescription = "Zero refined sugars, low saturated fat & high protein density prioritized.",
        secondaryStatTitle = "Sugar avoided",
        secondaryStatBadge = "42g saved",
        secondaryStatValue = "42g"
    )
}

data class UserProfile(
    val name: String = "Alex Rivera",
    val email: String = "alex.rivera@gmail.com",
    val age: Int = 26,
    val gender: String = "Male",
    val heightCm: Int = 175,
    val weightKg: Int = 68,
    val conditions: List<String> = listOf("None"),
    val allergies: List<String> = listOf("Peanuts", "Gluten"),
    val dietaryPreference: String = "No preference",
    val primaryGoal: PrimaryGoalTag = PrimaryGoalTag.MANAGING_CONDITION,
    val isSetupCompleted: Boolean = true
)

data class ProductScan(
    val id: String,
    val name: String,
    val brandAndSize: String,
    val score: Int,
    val emoji: String,
    val category: String,
    val timestamp: String,
    val caloriesKcal: Int,
    val proteinGrams: Int,
    val sugarGrams: Int,
    val sodiumMg: Int,
    val riskSummary: String,
    val safeAllergens: List<String> = emptyList(),
    val flaggedIngredients: List<String> = emptyList(),
    val positiveFactors: List<String> = emptyList(),
    val negativeFactors: List<String> = emptyList(),
    val alternativeName: String? = null,
    val alternativeScore: Int? = null,
    val alternativeEmoji: String? = null,
    val alternativeReason: String? = null
)

data class AllergenItem(
    val id: String,
    val name: String,
    val emoji: String,
    val isSelected: Boolean = false,
    val isRedFlag: Boolean = false
)

data class HealthGoalItem(
    val id: String,
    val name: String,
    val emoji: String,
    val isSelected: Boolean = false
)

data class DayTimeline(
    val dayOfWeek: String,
    val dateNumber: Int,
    val score: Int,
    val isToday: Boolean = false,
    val isFuture: Boolean = false,
    val hasScans: Boolean = true
)

data class NutrientStatItem(
    val day: String,
    val score: Int,
    val riskLevel: RiskLevel,
    val isToday: Boolean = false
)
