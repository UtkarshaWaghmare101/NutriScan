package com.utkarsha.nutriscan.data

import com.utkarsha.nutriscan.model.*

object NutriSampleData {
    val sampleScans = listOf(
        ProductScan(
            id = "1",
            name = "Chobani Greek Yogurt",
            brandAndSize = "Plain Non-Fat • 150g • 0g Sugar",
            score = 92,
            emoji = "🥣",
            category = "Cultured Dairy",
            timestamp = "10:30 AM",
            caloriesKcal = 90,
            proteinGrams = 16,
            sugarGrams = 0,
            sodiumMg = 55,
            riskSummary = "High protein density & zero artificial sweeteners or gums.",
            safeAllergens = listOf("Live Probiotics", "Non-GMO", "Gluten Free", "Peanut Free"),
            flaggedIngredients = listOf("Dairy / Lactose"),
            positiveFactors = listOf(
                "High Protein Density (16g per 90 kcal) supports recovery and satiety.",
                "Zero ultra-processed additives, thickeners, or artificial sweetening agents."
            ),
            negativeFactors = listOf(
                "Minor whey straining reduces natural calcium levels slightly."
            ),
            alternativeName = "Siggi's Simple Plant Protein",
            alternativeScore = 96,
            alternativeEmoji = "🌱",
            alternativeReason = "Dairy-free live active cultures with higher organic fiber."
        ),
        ProductScan(
            id = "2",
            name = "Oatly Barista Edition",
            brandAndSize = "Contains Dipotassium Phosphate • 240ml",
            score = 68,
            emoji = "🥛",
            category = "Plant Beverage",
            timestamp = "Yesterday, 3:15 PM",
            caloriesKcal = 140,
            proteinGrams = 3,
            sugarGrams = 7,
            sodiumMg = 100,
            riskSummary = "Contains emulsifying phosphates and added vegetable oils.",
            safeAllergens = listOf("Vegan", "Nut Free", "Dairy Free"),
            flaggedIngredients = listOf("Dipotassium Phosphate", "Rapeseed Oil"),
            positiveFactors = listOf(
                "Enriched with Vitamin D2, B12, and Calcium Carbonate.",
                "Naturally sweet through enzymatic hydrolysis."
            ),
            negativeFactors = listOf(
                "Added dipotassium phosphate may impact gut flora over long term.",
                "Contains 7g naturally occurring simple sugars per serving."
            ),
            alternativeName = "Malk Organic Clean Oat",
            alternativeScore = 94,
            alternativeEmoji = "🌿",
            alternativeReason = "Zero phosphates, 3 pure organic ingredients: Oats, Water, Sea Salt."
        ),
        ProductScan(
            id = "3",
            name = "Clif Chocolate Energy Bar",
            brandAndSize = "21g Cane Sugar • Palm Oil • 68g",
            score = 42,
            emoji = "🍫",
            category = "Energy Bar",
            timestamp = "Oct 25, 4:00 PM",
            caloriesKcal = 260,
            proteinGrams = 10,
            sugarGrams = 21,
            sodiumMg = 150,
            riskSummary = "High glycemic load with palm kernel oil and high added sugar.",
            safeAllergens = listOf("Vegan", "Non-GMO"),
            flaggedIngredients = listOf("Palm Oil", "High Cane Sugar", "Soy Lecithin"),
            positiveFactors = listOf(
                "10g protein and 11 essential vitamins added."
            ),
            negativeFactors = listOf(
                "21g added sugar exceeds 45% daily recommended limit.",
                "Contains palm oil which raises saturated fat ratio."
            ),
            alternativeName = "RXBAR Dark Chocolate Sea Salt",
            alternativeScore = 88,
            alternativeEmoji = "🥚",
            alternativeReason = "3 Egg whites, 6 almonds, 4 cashews, 2 dates, zero added sugar."
        )
    )

    val sampleTimeline = listOf(
        DayTimeline("Mon", 24, 88),
        DayTimeline("Tue", 25, 68),
        DayTimeline("Wed", 26, 92),
        DayTimeline("Thu", 27, 88, isToday = true),
        DayTimeline("Fri", 28, 0, isFuture = true),
        DayTimeline("Sat", 29, 0, isFuture = true),
        DayTimeline("Sun", 30, 0, isFuture = true)
    )

    val sampleWeeklyStats = listOf(
        NutrientStatItem("Mon", 88, RiskLevel.OPTIMAL),
        NutrientStatItem("Tue", 65, RiskLevel.MODERATE),
        NutrientStatItem("Wed", 94, RiskLevel.OPTIMAL),
        NutrientStatItem("Thu", 42, RiskLevel.HIGH_RISK),
        NutrientStatItem("Fri", 82, RiskLevel.OPTIMAL),
        NutrientStatItem("Sat", 89, RiskLevel.OPTIMAL),
        NutrientStatItem("Sun", 92, RiskLevel.OPTIMAL, isToday = true)
    )

    val defaultAllergens = listOf(
        AllergenItem("1", "Peanuts", "🥜", isSelected = true, isRedFlag = true),
        AllergenItem("2", "Gluten / Celiac", "🌾", isSelected = true, isRedFlag = true),
        AllergenItem("3", "Lactose / Dairy", "🥛", isSelected = true, isRedFlag = false),
        AllergenItem("4", "Eggs", "🥚", isSelected = false, isRedFlag = false),
        AllergenItem("5", "Shellfish", "🦐", isSelected = false, isRedFlag = false),
        AllergenItem("6", "Soy", "🌱", isSelected = false, isRedFlag = false)
    )

    val defaultGoals = listOf(
        HealthGoalItem("1", "Cut Added Sugar", "📉", isSelected = true),
        HealthGoalItem("2", "High Protein", "💪", isSelected = true),
        HealthGoalItem("3", "Low Sodium", "❤️", isSelected = false),
        HealthGoalItem("4", "Zero Palm Oil", "🌿", isSelected = true),
        HealthGoalItem("5", "Keto Diet", "🥑", isSelected = false),
        HealthGoalItem("6", "Clean Probiotics", "🥣", isSelected = true)
    )
}
