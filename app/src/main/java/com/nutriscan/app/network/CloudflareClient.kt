package com.nutriscan.app.network

import android.content.Context
import android.util.Log
import com.nutriscan.app.auth.GoogleAuthManager
import com.nutriscan.app.auth.GoogleUserData
import com.nutriscan.app.data.RecentScanItem
import com.nutriscan.app.data.UserMedicalProfile
import com.nutriscan.app.nativecore.NativeEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * NutriScan Cloudflare Core Client
 * 100% Zero Client Credentials - All Secrets Secured at Cloudflare Edge
 */
object CloudflareClient {
    private const val TAG = "CloudflareClient"
    const val BASE_URL = "https://nutriscan.anshpandey919.workers.dev"

    // High performance privacy client
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * AI Nutrition Query via Cloudflare Edge Worker
     */
    suspend fun askAiAdvisor(
        userPrompt: String,
        profile: UserMedicalProfile
    ): String = querySmartAdvisor(userPrompt, profile)

    suspend fun querySmartAdvisor(
        userPrompt: String,
        profile: UserMedicalProfile
    ): String = withContext(Dispatchers.IO) {
        val sanitizedPrompt = NativeEngine.sanitizePayload(userPrompt).trim()
        if (sanitizedPrompt.isBlank()) {
            return@withContext "Please provide a valid nutrition or ingredient query."
        }

        // Comprehensive health & nutrition context for deep AI analysis
        val healthContext = buildString {
            if (profile.healthGoals.isNotEmpty()) {
                append("Primary Health Goals: ${profile.healthGoals.joinToString(", ")}. ")
            }
            if (profile.isDiabetic) append("[Diabetic Type-2: Prioritize Low GI, strict sugar ceiling] ")
            if (profile.isHypertensive) append("[Hypertension: DASH Sodium Ceiling <1,500mg] ")
            if (profile.isCeliac) append("[Celiac Disease: Zero-Tolerance Gluten-Free] ")
            if (profile.isVegan) append("[Diet: Strict Vegan] ")
            if (profile.dietaryPhilosophy.isNotBlank()) {
                append("Dietary Philosophy: ${profile.dietaryPhilosophy}. ")
            }
            append("Biometrics & Targets: Age ${profile.age}, Weight ${profile.weightKg}kg, Calorie Goal ${profile.targetCalories} kcal, Daily Water ${profile.targetWaterMl}ml. ")
            if (profile.allergies.isNotEmpty()) {
                append("CRITICAL ALLERGIES & SENSITIVITIES (Flag & Block immediately): ${profile.allergies.joinToString(", ")}. ")
            }
            if (profile.activeMedicines.isNotEmpty()) {
                append("Active Prescriptions & Medications (Evaluate drug-food interactions): ${profile.activeMedicines.joinToString(", ")}. ")
            }
            append("Health Shield Tier: ${profile.guardTier}.")
        }

        // 1. Detect Intent: Greetings, Recipe Request, Photo Dish breakdown, or Direct Nutrition Inquiry
        val qTrim = sanitizedPrompt.trim()
        val qLower = qTrim.lowercase()

        val greetingsList = setOf("hi", "hello", "hey", "hii", "hiii", "namaste", "halo", "heya", "howdy", "sup")
        val isGreeting = greetingsList.contains(qLower) ||
                qLower.startsWith("hi ") || qLower.startsWith("hello ") || qLower.startsWith("hey ") ||
                qLower == "who are you" || qLower == "who are you?" || qLower == "what can you do" || qLower == "what can you do?" ||
                qLower.startsWith("good morning") || qLower.startsWith("good afternoon") || qLower.startsWith("good evening") ||
                qLower == "thanks" || qLower == "thank you" || qLower.startsWith("thanks ") || qLower.startsWith("thank you ") ||
                qLower == "kaise ho" || qLower == "kaise ho?" || qLower == "how are you" || qLower == "how are you?"

        val isRecipeIntent = !isGreeting && (qLower.contains("recipe") || qLower.contains("kaise banta") ||
                qLower.contains("kaise banaye") || qLower.contains("banae") || qLower.contains("banau") ||
                qLower.contains("cook") || qLower.contains("vidhi") || qLower.contains("ingredients needed") ||
                qLower.contains("how to make") || qLower.contains("how to prepare") || qLower.contains("dish"))

        val isPhotoDishIntent = sanitizedPrompt.contains("[Food Photo Attached]") ||
                sanitizedPrompt.contains("Food Label / Nutrition Facts OCR Extracted") ||
                qLower.contains("kaise bna hoga") || qLower.contains("kaise bana hoga") ||
                qLower.contains("kya kya dala") || qLower.contains("kya ingredients")

        // Enforce clean, smart NutriScan response schema based on exact user need
        val structuredPrompt = when {
            isGreeting -> sanitizedPrompt

            isRecipeIntent -> buildString {
                append("User Query: \"$sanitizedPrompt\"\n\n")
                append("The user is asking for a RECIPE for this exact dish. Provide a complete, mouth-watering cooking recipe with Prep Time, Cook Time, Servings, exact Ingredients with measurements, numbered Step-by-Step cooking instructions, and estimated nutritional macros.\n")
            }

            isPhotoDishIntent -> buildString {
                append("User Query: \"$sanitizedPrompt\"\n\n")
                append("The user shared a photo or food query asking how this dish was likely cooked and what is in it. Break it down intelligently:\n\n")
                append("### 🍽️ Dish Breakdown & Identification\n")
                append("Identify the likely dish, its culinary style, and taste profile.\n\n")
                append("### 🥣 Likely Ingredients & Base\n")
                append("List the key ingredients, spices, and base oils/sauces typically used to prepare it.\n\n")
                append("### 👨‍🍳 How It Was Likely Cooked\n")
                append("Explain the cooking technique with step-by-step reproduction instructions.\n\n")
                append("### 📊 Estimated Nutrition & Health Quality\n")
                append("Estimated calories, macros, and tips to make it healthier.\n")
            }

            else -> buildString {
                append("User Query: \"$sanitizedPrompt\"\n\n")
                append("Answer directly and accurately without unnecessary boilerplate. If it is a brief query, answer concisely in 1-3 clear sentences. If it is a food/nutrition question, provide a direct verdict and relevant macro or health facts.\n")
            }
        }

        try {
            val requestBodyJson = JSONObject().apply {
                put("prompt", structuredPrompt)
                put("medical_context", healthContext)
            }

            val request = Request.Builder()
                .url("$BASE_URL/api/ai/chat")
                .header("Content-Type", "application/json")
                .header("User-Agent", "NutriScanApp-CloudflareSecure/5.0.1")
                .post(requestBodyJson.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            val responseBytes = response.body?.bytes()
            val responseBody = if (responseBytes != null) String(responseBytes, Charsets.UTF_8) else null

            if (response.isSuccessful && !responseBody.isNullOrBlank()) {
                val json = JSONObject(responseBody)
                val isSuccess = json.optBoolean("success", true)
                val reply = json.optString("reply")
                if (isSuccess && reply.isNotBlank() && !reply.contains("analyzing nutrition data", ignoreCase = true)) {
                    return@withContext reply.trim()
                }
            } else {
                Log.e(TAG, "Worker returned error: ${response.code} $responseBody")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Cloudflare AI query exception: ${e.localizedMessage}", e)
        }

        // Local emergency fallback if offline or timeout
        return@withContext fallbackLocalAdvice(sanitizedPrompt, profile)
    }

    /**
     * Syncs Logged-in Google User Profile & Session into Cloudflare D1
     */
    suspend fun syncUserSession(user: GoogleUserData): Boolean = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().apply {
                put("id", user.id)
                put("email", user.email)
                put("display_name", user.displayName)
                put("photo_url", user.photoUrl ?: "")
            }

            val request = Request.Builder()
                .url("$BASE_URL/api/user/sync")
                .header("Content-Type", "application/json")
                .post(body.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            val isOk = response.isSuccessful
            Log.d(TAG, "User session sync result: $isOk")
            isOk
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync user session to D1: ${e.localizedMessage}")
            false
        }
    }

    /**
     * Updates User Profile (Name & Avatar/Photo) in Cloudflare D1
     */
    suspend fun updateUserProfile(userId: String, displayName: String, photoUrl: String?): Boolean = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().apply {
                put("id", userId)
                put("display_name", displayName)
                put("photo_url", photoUrl ?: "")
            }

            val request = Request.Builder()
                .url("$BASE_URL/api/user/update")
                .header("Content-Type", "application/json")
                .post(body.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            response.isSuccessful
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update user profile in D1: ${e.localizedMessage}")
            false
        }
    }

    /**
     * Permanently purges user account and all personal scan/medical records from Cloudflare D1
     */
    suspend fun deleteUserAccount(userId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().apply {
                put("id", userId)
            }

            val request = Request.Builder()
                .url("$BASE_URL/api/user/delete")
                .header("Content-Type", "application/json")
                .post(body.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            response.isSuccessful
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete user account from D1: ${e.localizedMessage}")
            false
        }
    }

    /**
     * Syncs Medical Profile into Cloudflare D1
     */
    suspend fun syncMedicalProfile(userId: String, profile: UserMedicalProfile): Boolean = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().apply {
                put("user_id", userId)
                put("is_diabetic", profile.isDiabetic)
                put("is_hypertensive", profile.isHypertensive)
                put("is_celiac", profile.isCeliac)
                put("is_vegan", profile.isVegan)
                put("allergies", JSONArray(profile.allergies))
                put("active_medicines", JSONArray(profile.activeMedicines))
            }

            val request = Request.Builder()
                .url("$BASE_URL/api/user/profile")
                .header("Content-Type", "application/json")
                .post(body.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            response.isSuccessful
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync medical profile: ${e.localizedMessage}")
            false
        }
    }

    /**
     * Uploads Scan Audit to Cloudflare D1
     */
    suspend fun uploadScanAudit(userId: String, scan: RecentScanItem): Boolean = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().apply {
                put("id", scan.id)
                put("user_id", userId)
                put("name", scan.name)
                put("brand", scan.brand)
                put("barcode", scan.barcode)
                put("calories", scan.calories)
                put("protein", scan.protein)
                put("carbs", scan.carbs)
                put("fat", scan.fat)
                put("score", scan.score)
                put("category", scan.category)
                put("verdict", scan.verdict)
                put("hazard_alert", scan.hazardAlert)
            }

            val request = Request.Builder()
                .url("$BASE_URL/api/scans")
                .header("Content-Type", "application/json")
                .post(body.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            response.isSuccessful
        } catch (e: Exception) {
            Log.e(TAG, "Failed to upload scan audit: ${e.localizedMessage}")
            false
        }
    }

    /**
     * Look up product details, barcode, or OCR label via Cloudflare Edge AI
     */
    suspend fun lookupProductViaAi(
        barcode: String = "",
        query: String = "",
        ocrText: String = ""
    ): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().apply {
                put("barcode", barcode)
                put("query", query)
                put("ocr_text", ocrText)
            }

            val request = Request.Builder()
                .url("$BASE_URL/api/food/lookup")
                .header("Content-Type", "application/json")
                .post(body.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            val resBody = response.body?.string()
            if (response.isSuccessful && !resBody.isNullOrBlank()) {
                val json = JSONObject(resBody)
                if (json.optBoolean("success", false)) {
                    return@withContext json.optJSONObject("product")
                }
            }
            null
        } catch (e: Exception) {
            Log.e(TAG, "Edge AI food lookup failed: ${e.localizedMessage}")
            null
        }
    }

    /**
     * Search foods directly from Cloudflare D1 Database & verified catalog
     */
    suspend fun searchFoodsViaDatabase(query: String): List<com.nutriscan.app.data.SearchSuggestion> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.length < 2) return@withContext emptyList()
        val suggestions = mutableListOf<com.nutriscan.app.data.SearchSuggestion>()
        try {
            val encoded = java.net.URLEncoder.encode(q, "UTF-8")
            val request = Request.Builder()
                .url("$BASE_URL/api/food/search?query=$encoded")
                .header("User-Agent", "NutriScanApp/5.0.1")
                .get()
                .build()

            val response = client.newCall(request).execute()
            val resBody = response.body?.string()
            if (response.isSuccessful && !resBody.isNullOrBlank()) {
                val json = JSONObject(resBody)
                val array = json.optJSONArray("results")
                if (array != null) {
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        suggestions.add(
                            com.nutriscan.app.data.SearchSuggestion(
                                name = obj.optString("name"),
                                brand = obj.optString("brand"),
                                barcode = obj.optString("barcode"),
                                calories = obj.optInt("calories", 0),
                                imageUrl = obj.optString("imageUrl"),
                                scoreGrade = obj.optString("scoreGrade", "c")
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Search foods via database error: ${e.localizedMessage}")
        }
        suggestions
    }

    fun fallbackLocalAdvice(query: String, profile: UserMedicalProfile): String {
        return "⚠️ Nutri AI engine is temporarily busy or unreachable. Please ensure you have an active internet connection and ask your question again."
    }
}

