#include <jni.h>
#include <string>
#include "SecurityQueue.hpp"
#include "NutriScorer.hpp"

extern "C" {

JNIEXPORT jstring JNICALL
Java_com_nutriscan_app_nativecore_NativeEngine_sanitizePayload(
    JNIEnv* env,
    jobject /* this */,
    jstring input
) {
    if (!input) return env->NewStringUTF("");
    const char* nativeInput = env->GetStringUTFChars(input, nullptr);
    std::string sanitized = nutriscan::SecurityQueue::getInstance().sanitizePayload(nativeInput);
    env->ReleaseStringUTFChars(input, nativeInput);
    return env->NewStringUTF(sanitized.c_str());
}

JNIEXPORT jboolean JNICALL
Java_com_nutriscan_app_nativecore_NativeEngine_enqueueScanTask(
    JNIEnv* env,
    jobject /* this */,
    jstring taskId,
    jstring payload
) {
    if (!taskId || !payload) return JNI_FALSE;
    const char* nativeId = env->GetStringUTFChars(taskId, nullptr);
    const char* nativePayload = env->GetStringUTFChars(payload, nullptr);

    bool ok = nutriscan::SecurityQueue::getInstance().enqueueScan(nativeId, nativePayload);

    env->ReleaseStringUTFChars(taskId, nativeId);
    env->ReleaseStringUTFChars(payload, nativePayload);
    return ok ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jint JNICALL
Java_com_nutriscan_app_nativecore_NativeEngine_getQueueDepth(
    JNIEnv* /* env */,
    jobject /* this */
) {
    return static_cast<jint>(nutriscan::SecurityQueue::getInstance().getPendingCount());
}

JNIEXPORT jstring JNICALL
Java_com_nutriscan_app_nativecore_NativeEngine_calculateNativeHealthScore(
    JNIEnv* env,
    jobject /* this */,
    jdouble calories,
    jdouble sugar,
    jdouble sodium,
    jdouble saturatedFat,
    jdouble protein,
    jdouble fiber,
    jstring ingredients,
    jboolean isDiabetic,
    jboolean isHypertensive,
    jboolean isCeliac,
    jboolean isVegan,
    jobjectArray medicines,
    jobjectArray allergies
) {
    const char* ingStr = ingredients ? env->GetStringUTFChars(ingredients, nullptr) : "";

    nutriscan::HealthProfile profile;
    profile.isDiabetic = isDiabetic;
    profile.isHypertensive = isHypertensive;
    profile.isCeliac = isCeliac;
    profile.isVegan = isVegan;

    if (medicines) {
        jsize medCount = env->GetArrayLength(medicines);
        for (jsize i = 0; i < medCount; ++i) {
            auto jStr = (jstring)env->GetObjectArrayElement(medicines, i);
            if (jStr) {
                const char* chars = env->GetStringUTFChars(jStr, nullptr);
                profile.userMedicines.emplace_back(chars);
                env->ReleaseStringUTFChars(jStr, chars);
                env->DeleteLocalRef(jStr);
            }
        }
    }

    if (allergies) {
        jsize allergyCount = env->GetArrayLength(allergies);
        for (jsize i = 0; i < allergyCount; ++i) {
            auto jStr = (jstring)env->GetObjectArrayElement(allergies, i);
            if (jStr) {
                const char* chars = env->GetStringUTFChars(jStr, nullptr);
                profile.userAllergies.emplace_back(chars);
                env->ReleaseStringUTFChars(jStr, chars);
                env->DeleteLocalRef(jStr);
            }
        }
    }

    auto result = nutriscan::NutriScorer::calculateScore(
        calories, sugar, sodium, saturatedFat, protein, fiber, ingStr, profile
    );

    if (ingredients) {
        env->ReleaseStringUTFChars(ingredients, ingStr);
    }

    // Build JSON output string
    std::string json = "{";
    json += "\"score\":" + std::to_string(result.overallScore) + ",";
    json += "\"novaGroup\":" + std::to_string(result.novaGroup) + ",";
    json += "\"summary\":\"" + result.summary + "\",";

    json += "\"warnings\":[";
    for (size_t i = 0; i < result.warnings.size(); ++i) {
        json += "\"" + result.warnings[i] + "\"" + (i + 1 < result.warnings.size() ? "," : "");
    }
    json += "],";

    json += "\"medicineConflicts\":[";
    for (size_t i = 0; i < result.medicineConflicts.size(); ++i) {
        json += "\"" + result.medicineConflicts[i] + "\"" + (i + 1 < result.medicineConflicts.size() ? "," : "");
    }
    json += "],";

    json += "\"detectedAllergens\":[";
    for (size_t i = 0; i < result.detectedAllergens.size(); ++i) {
        json += "\"" + result.detectedAllergens[i] + "\"" + (i + 1 < result.detectedAllergens.size() ? "," : "");
    }
    json += "]";

    json += "}";

    return env->NewStringUTF(json.c_str());
}

} // extern "C"
