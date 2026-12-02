package com.nutriscan.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject

class NutriDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "nutriscan_vault.db"
        private const val DATABASE_VERSION = 2

        @Volatile
        private var instance: NutriDatabase? = null

        fun getInstance(context: Context): NutriDatabase {
            return instance ?: synchronized(this) {
                instance ?: NutriDatabase(context.applicationContext).also { instance = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Table Meals
        db.execSQL(
            """
            CREATE TABLE meals (
                id TEXT PRIMARY KEY,
                meal_name TEXT NOT NULL,
                food_name TEXT NOT NULL,
                calories INTEGER NOT NULL,
                protein INTEGER NOT NULL,
                carbs INTEGER NOT NULL,
                fat INTEGER NOT NULL,
                time TEXT NOT NULL,
                badge_tag TEXT DEFAULT 'Verified',
                sodium_mg INTEGER DEFAULT 120,
                icon_emoji TEXT NOT NULL,
                image_url TEXT
            )
            """.trimIndent()
        )

        // 2. Table Recent Scans Audit Log
        db.execSQL(
            """
            CREATE TABLE recent_scans (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                brand TEXT,
                calories INTEGER NOT NULL,
                protein INTEGER NOT NULL,
                carbs INTEGER NOT NULL,
                fat INTEGER NOT NULL,
                score INTEGER NOT NULL,
                time TEXT NOT NULL,
                category TEXT NOT NULL,
                verdict TEXT DEFAULT 'GOOD_FIT',
                hazard_alert TEXT,
                image_emoji TEXT NOT NULL,
                image_url TEXT,
                barcode TEXT,
                serving_size TEXT DEFAULT '100g'
            )
            """.trimIndent()
        )

        // 3. Table Hydration & Settings
        db.execSQL(
            """
            CREATE TABLE app_state (
                key TEXT PRIMARY KEY,
                value TEXT NOT NULL
            )
            """.trimIndent()
        )

        seedInitialRecords(db)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        purgeDummyRecords(db)
    }

    private fun purgeDummyRecords(db: SQLiteDatabase) {
        try {
            db.delete("meals", "id IN ('meal_1', 'meal_2', 'meal_3')", null)
            db.delete("recent_scans", "id IN ('sc_1', 'sc_2', 'sc_3', 'sc_4', 'sc_5')", null)
            // Purge obsolete hardcoded dummy profile if it contains fake medicines/allergies
            val cursor = db.rawQuery("SELECT value FROM app_state WHERE key = 'user_profile'", null)
            cursor.use {
                if (it.moveToFirst()) {
                    val raw = it.getString(0)
                    if (raw.contains("Lisinopril") || raw.contains("Class IV IgE") || raw.contains("Elena Rostova")) {
                        val cleanJson = org.json.JSONObject(raw).apply {
                            if (optString("userName") == "Elena Rostova") put("userName", "User")
                            if (raw.contains("Lisinopril")) put("medicines", org.json.JSONArray())
                            if (raw.contains("Class IV IgE")) put("allergies", org.json.JSONArray())
                            if (optString("guardTier") == "Strict (L4)") put("guardTier", "Active Food Shield")
                            if (raw.contains("\"isHypertensive\":true") && raw.contains("Lisinopril")) put("isHypertensive", false)
                        }
                        val values = android.content.ContentValues().apply {
                            put("key", "user_profile")
                            put("value", cleanJson.toString())
                        }
                        db.insertWithOnConflict("app_state", null, values, SQLiteDatabase.CONFLICT_REPLACE)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS meals")
        db.execSQL("DROP TABLE IF EXISTS recent_scans")
        db.execSQL("DROP TABLE IF EXISTS app_state")
        onCreate(db)
    }

    private fun seedInitialRecords(db: SQLiteDatabase) {
        // App starts clean with 0 dummy records - only real user logged data
        db.execSQL("INSERT INTO app_state (key, value) VALUES ('water_ml', '0')")
        db.execSQL("INSERT INTO app_state (key, value) VALUES ('water_goal_ml', '2500')")
        db.execSQL("INSERT INTO app_state (key, value) VALUES ('active_burn', '0')")
        db.execSQL("INSERT INTO app_state (key, value) VALUES ('calorie_goal', '2000')")
        db.execSQL("INSERT INTO app_state (key, value) VALUES ('dark_mode', '0')")
        db.execSQL(
            """
            INSERT INTO app_state (key, value) VALUES ('user_profile', 
            '{"userName":"User","isVerified":true,"guardTier":"Active Food Shield","isDiabetic":false,"isHypertensive":false,"isCeliac":false,"isVegan":false,"medicines":[],"allergies":[],"dietaryPhilosophy":"Standard Balanced","age":25,"gender":"Not specified","weightKg":68,"targetCalories":2000,"targetWaterMl":2500}')
            """.trimIndent()
        )
    }

    // -------------------------------------------------------------
    // MEALS CRUD
    // -------------------------------------------------------------
    fun getAllMeals(): List<MealItem> {
        val list = mutableListOf<MealItem>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id, meal_name, food_name, calories, protein, carbs, fat, time, badge_tag, sodium_mg, icon_emoji, image_url FROM meals",
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    MealItem(
                        id = it.getString(0),
                        mealName = it.getString(1),
                        foodName = it.getString(2),
                        calories = it.getInt(3),
                        protein = it.getInt(4),
                        carbs = it.getInt(5),
                        fat = it.getInt(6),
                        time = it.getString(7),
                        badgeTag = it.getString(8) ?: "Verified",
                        sodiumMg = it.getInt(9),
                        iconEmoji = it.getString(10),
                        imageUrl = it.getString(11) ?: ""
                    )
                )
            }
        }
        return list
    }

    fun insertMeal(meal: MealItem) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id", meal.id)
            put("meal_name", meal.mealName)
            put("food_name", meal.foodName)
            put("calories", meal.calories)
            put("protein", meal.protein)
            put("carbs", meal.carbs)
            put("fat", meal.fat)
            put("time", meal.time)
            put("badge_tag", meal.badgeTag)
            put("sodium_mg", meal.sodiumMg)
            put("icon_emoji", meal.iconEmoji)
            put("image_url", meal.imageUrl)
        }
        db.insertWithOnConflict(
            "meals",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun deleteMeal(id: String) {
        val db = writableDatabase
        db.delete("meals", "id = ?", arrayOf(id))
    }

    // -------------------------------------------------------------
    // RECENT SCANS
    // -------------------------------------------------------------
    fun getAllRecentScans(): List<RecentScanItem> {
        val list = mutableListOf<RecentScanItem>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id, name, brand, calories, protein, carbs, fat, score, time, category, verdict, hazard_alert, image_emoji, image_url, barcode, serving_size FROM recent_scans",
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    RecentScanItem(
                        id = it.getString(0),
                        name = it.getString(1),
                        brand = it.getString(2) ?: "",
                        calories = it.getInt(3),
                        protein = it.getInt(4),
                        carbs = it.getInt(5),
                        fat = it.getInt(6),
                        score = it.getInt(7),
                        time = it.getString(8),
                        category = it.getString(9),
                        verdict = it.getString(10) ?: "GOOD_FIT",
                        hazardAlert = it.getString(11) ?: "",
                        imageEmoji = it.getString(12),
                        imageUrl = it.getString(13) ?: "",
                        barcode = it.getString(14) ?: "",
                        servingSize = it.getString(15) ?: "100g"
                    )
                )
            }
        }
        return list
    }

    fun insertRecentScan(item: RecentScanItem) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id", item.id)
            put("name", item.name)
            put("brand", item.brand)
            put("calories", item.calories)
            put("protein", item.protein)
            put("carbs", item.carbs)
            put("fat", item.fat)
            put("score", item.score)
            put("time", item.time)
            put("category", item.category)
            put("verdict", item.verdict)
            put("hazard_alert", item.hazardAlert)
            put("image_emoji", item.imageEmoji)
            put("image_url", item.imageUrl)
            put("barcode", item.barcode)
            put("serving_size", item.servingSize)
        }
        db.insertWithOnConflict(
            "recent_scans",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun deleteRecentScan(id: String) {
        val db = writableDatabase
        db.delete("recent_scans", "id = ?", arrayOf(id))
    }

    fun clearRecentScans() {
        val db = writableDatabase
        db.delete("recent_scans", null, null)
    }

    // -------------------------------------------------------------
    // HYDRATION & SETTINGS
    // -------------------------------------------------------------
    fun getWaterMl(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT value FROM app_state WHERE key = 'water_ml'", null)
        cursor.use {
            if (it.moveToFirst()) {
                return it.getString(0).toIntOrNull() ?: 0
            }
        }
        return 0
    }

    fun saveWaterMl(ml: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("key", "water_ml")
            put("value", ml.toString())
        }
        db.insertWithOnConflict(
            "app_state",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getDarkMode(): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT value FROM app_state WHERE key = 'dark_mode'", null)
        cursor.use {
            if (it.moveToFirst()) {
                return it.getString(0) == "1"
            }
        }
        return false // Default Light Mode from design system
    }

    fun saveDarkMode(isDark: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("key", "dark_mode")
            put("value", if (isDark) "1" else "0")
        }
        db.insertWithOnConflict(
            "app_state",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getUserProfile(): UserMedicalProfile {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT value FROM app_state WHERE key = 'user_profile'", null)
        cursor.use {
            if (it.moveToFirst()) {
                try {
                    val json = JSONObject(it.getString(0))
                    val userName = json.optString("userName", "User")
                    val isVerified = json.optBoolean("isVerified", true)
                    val guardTier = json.optString("guardTier", "Active Food Shield")
                    val isDiabetic = json.optBoolean("isDiabetic", false)
                    val isHypertensive = json.optBoolean("isHypertensive", false)
                    val isCeliac = json.optBoolean("isCeliac", false)
                    val isVegan = json.optBoolean("isVegan", false)
                    val dietaryPhilosophy = json.optString("dietaryPhilosophy", "Standard Balanced")
                    val age = json.optInt("age", 25)
                    val gender = json.optString("gender", "Not specified")
                    val weightKg = json.optInt("weightKg", 68)
                    val targetCalories = json.optInt("targetCalories", 2000)
                    val targetWaterMl = json.optInt("targetWaterMl", 2500)

                    val goalsArray = json.optJSONArray("healthGoals") ?: JSONArray()
                    val goals = mutableListOf<String>()
                    for (i in 0 until goalsArray.length()) goals.add(goalsArray.getString(i))

                    val medArray = json.optJSONArray("medicines") ?: JSONArray()
                    val meds = mutableListOf<String>()
                    for (i in 0 until medArray.length()) meds.add(medArray.getString(i))

                    val allArray = json.optJSONArray("allergies") ?: JSONArray()
                    val allergies = mutableListOf<String>()
                    for (i in 0 until allArray.length()) allergies.add(allArray.getString(i))

                    return UserMedicalProfile(
                        userName = userName,
                        isVerified = isVerified,
                        guardTier = guardTier,
                        healthGoals = goals,
                        isDiabetic = isDiabetic,
                        isHypertensive = isHypertensive,
                        isCeliac = isCeliac,
                        isVegan = isVegan,
                        activeMedicines = meds,
                        allergies = allergies,
                        dietaryPhilosophy = dietaryPhilosophy,
                        age = age,
                        gender = gender,
                        weightKg = weightKg,
                        targetCalories = targetCalories,
                        targetWaterMl = targetWaterMl
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        return UserMedicalProfile()
    }

    fun saveUserProfile(profile: UserMedicalProfile) {
        val db = writableDatabase
        try {
            val json = JSONObject().apply {
                put("userName", profile.userName)
                put("isVerified", profile.isVerified)
                put("guardTier", profile.guardTier)
                put("healthGoals", JSONArray(profile.healthGoals))
                put("isDiabetic", profile.isDiabetic)
                put("isHypertensive", profile.isHypertensive)
                put("isCeliac", profile.isCeliac)
                put("isVegan", profile.isVegan)
                put("medicines", JSONArray(profile.activeMedicines))
                put("allergies", JSONArray(profile.allergies))
                put("dietaryPhilosophy", profile.dietaryPhilosophy)
                put("age", profile.age)
                put("gender", profile.gender)
                put("weightKg", profile.weightKg)
                put("targetCalories", profile.targetCalories)
                put("targetWaterMl", profile.targetWaterMl)
            }
            val values = ContentValues().apply {
                put("key", "user_profile")
                put("value", json.toString())
            }
            db.insertWithOnConflict(
                "app_state",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun resetAllData() {
        val db = writableDatabase
        db.delete("meals", null, null)
        db.delete("recent_scans", null, null)
        db.delete("app_state", null, null)
        seedInitialRecords(db)
    }

    fun clearAiChatHistory(userId: String = "default") {
        try {
            val db = writableDatabase
            db.delete("app_state", "key = ?", arrayOf("ai_chat_history_$userId"))
            db.delete("app_state", "key = ?", arrayOf("ai_chat_history"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
