#ifndef NUTRISCAN_NUTRI_SCORER_HPP
#define NUTRISCAN_NUTRI_SCORER_HPP

#include <string>
#include <vector>

namespace nutriscan {

struct HealthProfile {
    bool isDiabetic{false};
    bool isHypertensive{false};
    bool isCeliac{false};
    bool isVegan{false};
    std::vector<std::string> userMedicines;
    std::vector<std::string> userAllergies;
};

struct NutriResult {
    int overallScore; // 0 - 100
    int novaGroup;    // 1 - 4
    std::string summary;
    std::vector<std::string> warnings;
    std::vector<std::string> medicineConflicts;
    std::vector<std::string> detectedAllergens;
};

class NutriScorer {
public:
    static NutriResult calculateScore(
        double caloriesPer100g,
        double sugarGrams,
        double sodiumMg,
        double saturatedFatGrams,
        double proteinGrams,
        double fiberGrams,
        const std::string& ingredientsText,
        const HealthProfile& profile
    );

    // Fast C++ conflict matcher for medicines (e.g. Grapefruit + BP pills)
    static std::vector<std::string> checkMedicineConflicts(
        const std::string& foodText,
        const std::vector<std::string>& activeMeds
    );

    // Fast C++ allergen detector
    static std::vector<std::string> detectAllergens(
        const std::string& foodText,
        const std::vector<std::string>& allergies
    );
};

} // namespace nutriscan

#endif // NUTRISCAN_NUTRI_SCORER_HPP
