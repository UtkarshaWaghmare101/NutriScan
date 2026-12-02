#include "NutriScorer.hpp"
#include <algorithm>
#include <cctype>

namespace nutriscan {

static std::string toLower(const std::string& str) {
    std::string lower = str;
    std::transform(lower.begin(), lower.end(), lower.begin(), [](unsigned char c) {
        return std::tolower(c);
    });
    return lower;
}

NutriResult NutriScorer::calculateScore(
    double caloriesPer100g,
    double sugarGrams,
    double sodiumMg,
    double saturatedFatGrams,
    double proteinGrams,
    double fiberGrams,
    const std::string& ingredientsText,
    const HealthProfile& profile
) {
    NutriResult res;
    double baseScore = 70.0;

    std::string lowerIng = toLower(ingredientsText);

    // Negative penalties
    // 1. Sugar penalty
    if (sugarGrams > 22.5) {
        baseScore -= 25.0;
        res.warnings.push_back("Extreme Sugar: Exceeds 22.5g/100g threshold!");
    } else if (sugarGrams > 10.0) {
        baseScore -= 12.0;
        res.warnings.push_back("High Sugar: Moderate glycemic spike risk.");
    }

    // 2. Sodium penalty
    if (sodiumMg > 800) {
        baseScore -= 20.0;
        res.warnings.push_back("Severe Sodium: >800mg per 100g. High blood pressure risk.");
    } else if (sodiumMg > 400) {
        baseScore -= 10.0;
        res.warnings.push_back("Elevated Sodium content.");
    }

    // 3. Saturated Fat penalty
    if (saturatedFatGrams > 5.0) {
        baseScore -= 15.0;
        res.warnings.push_back("High Saturated Fat: Exceeds heart-safe limit.");
    }

    // Positive points
    // 4. Fiber bonus
    if (fiberGrams >= 6.0) {
        baseScore += 18.0;
    } else if (fiberGrams >= 3.0) {
        baseScore += 10.0;
    }

    // 5. Protein bonus
    if (proteinGrams >= 15.0) {
        baseScore += 16.0;
    } else if (proteinGrams >= 8.0) {
        baseScore += 8.0;
    }

    // 6. NOVA ultra-processed detection based on additives & emulsifiers
    int nova = 1;
    if (lowerIng.find("emulsifier") != std::string::npos ||
        lowerIng.find("preservative") != std::string::npos ||
        lowerIng.find("artificial flavor") != std::string::npos ||
        lowerIng.find("high fructose corn syrup") != std::string::npos ||
        lowerIng.find("hydrogenated") != std::string::npos ||
        lowerIng.find("maltodextrin") != std::string::npos) {
        nova = 4; // Ultra-processed
        baseScore -= 15.0;
        res.warnings.push_back("NOVA 4 Ultra-Processed: Contains industrial additives/syrups.");
    } else if (lowerIng.find("sugar") != std::string::npos || lowerIng.find("oil") != std::string::npos) {
        nova = 3; // Processed
    } else {
        nova = 1; // Unprocessed or minimally processed
        baseScore += 10.0;
    }
    res.novaGroup = nova;

    // Profile-specific penalties
    if (profile.isDiabetic && sugarGrams > 5.0) {
        baseScore -= 25.0;
        res.warnings.push_back("DIABETIC WARNING: High sugar spike for diabetic profile!");
    }

    if (profile.isHypertensive && sodiumMg > 300) {
        baseScore -= 20.0;
        res.warnings.push_back("HYPERTENSION WARNING: Sodium exceeds hypertension ceiling!");
    }

    if (profile.isCeliac) {
        if (lowerIng.find("wheat") != std::string::npos ||
            lowerIng.find("barley") != std::string::npos ||
            lowerIng.find("gluten") != std::string::npos ||
            lowerIng.find("rye") != std::string::npos) {
            baseScore -= 40.0;
            res.warnings.push_back("CELIAC CRITICAL: Contains gluten/wheat derivatives!");
        }
    }

    if (profile.isVegan) {
        if (lowerIng.find("milk") != std::string::npos ||
            lowerIng.find("gelatin") != std::string::npos ||
            lowerIng.find("whey") != std::string::npos ||
            lowerIng.find("egg") != std::string::npos) {
            res.warnings.push_back("VEGAN ALERT: Non-vegan ingredients detected.");
        }
    }

    // Check Medicine conflicts
    res.medicineConflicts = checkMedicineConflicts(lowerIng, profile.userMedicines);
    if (!res.medicineConflicts.empty()) {
        baseScore -= 30.0;
    }

    // Check Allergens
    res.detectedAllergens = detectAllergens(lowerIng, profile.userAllergies);
    if (!res.detectedAllergens.empty()) {
        baseScore -= 35.0;
    }

    // Clamp score 0 - 100
    int finalScore = static_cast<int>(baseScore);
    if (finalScore < 0) finalScore = 0;
    if (finalScore > 100) finalScore = 100;
    res.overallScore = finalScore;

    if (finalScore >= 80) {
        res.summary = "Excellent nutritional balance. Wholesome choice.";
    } else if (finalScore >= 60) {
        res.summary = "Good choice with moderate processing. Safe for general diet.";
    } else if (finalScore >= 40) {
        res.summary = "Caution: Highly processed or elevated in sugars/sodium.";
    } else {
        res.summary = "Critical Alert: Low nutrient density, excessive additives or strict medical conflict.";
    }

    return res;
}

std::vector<std::string> NutriScorer::checkMedicineConflicts(
    const std::string& foodText,
    const std::vector<std::string>& activeMeds
) {
    std::vector<std::string> conflicts;
    std::string lowerFood = toLower(foodText);

    for (const auto& med : activeMeds) {
        std::string lowerMed = toLower(med);

        // Grapefruit conflict with Statins / Calcium Channel Blockers
        if ((lowerMed.find("statin") != std::string::npos || lowerMed.find("amlodipine") != std::string::npos) &&
            lowerFood.find("grapefruit") != std::string::npos) {
            conflicts.push_back("CRITICAL CONFLICT: Grapefruit inhibits CYP3A4 enzyme with " + med + "!");
        }

        // Warfarin / Blood thinners conflict with high Vitamin K (Spinach, Kale)
        if ((lowerMed.find("warfarin") != std::string::npos || lowerMed.find("coumadin") != std::string::npos) &&
            (lowerFood.find("spinach") != std::string::npos || lowerFood.find("kale") != std::string::npos)) {
            conflicts.push_back("CLOTTING CONFLICT: High Vitamin K counters anticoagulant effect of " + med + "!");
        }

        // Paracetamol / Acetaminophen + Alcohol
        if ((lowerMed.find("paracetamol") != std::string::npos || lowerMed.find("tylenol") != std::string::npos) &&
            (lowerFood.find("alcohol") != std::string::npos || lowerFood.find("ethanol") != std::string::npos)) {
            conflicts.push_back("LIVER RISK: Paracetamol combined with alcohol increases hepatotoxicity!");
        }

        // MAO inhibitors + Tyramine (aged cheeses, soy sauce)
        if (lowerMed.find("maoi") != std::string::npos &&
            (lowerFood.find("aged cheese") != std::string::npos || lowerFood.find("soy sauce") != std::string::npos)) {
            conflicts.push_back("HYPERTENSIVE CRISIS: High Tyramine with MAOIs induces severe spike!");
        }
    }

    return conflicts;
}

std::vector<std::string> NutriScorer::detectAllergens(
    const std::string& foodText,
    const std::vector<std::string>& allergies
) {
    std::vector<std::string> matches;
    std::string lowerFood = toLower(foodText);

    for (const auto& allergy : allergies) {
        std::string lowerA = toLower(allergy);
        if (!lowerA.empty() && lowerFood.find(lowerA) != std::string::npos) {
            matches.push_back("ALLERGEN MATCH: " + allergy + " detected!");
        }
    }

    return matches;
}

} // namespace nutriscan
