package com.nutriscan.app.auth

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

data class GoogleUserData(
    val id: String,
    val displayName: String,
    val email: String,
    val photoUrl: String? = null,
    val idToken: String? = null
)

object GoogleAuthManager {
    private const val TAG = "GoogleAuthManager"
    const val CLIENT_ID = "1089951792143-3476s9hv266ku9k7p98vnld953b48jdm.apps.googleusercontent.com"
    private const val PREFS_NAME = "nutriscan_auth_prefs"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_PHOTO = "user_photo"
    private const val KEY_ID_TOKEN = "id_token"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getGoogleSignInClient(context: Context): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .build()
        return GoogleSignIn.getClient(context, gso)
    }

    fun getSignInIntent(context: Context): Intent {
        val client = getGoogleSignInClient(context)
        // Sign out client first to ensure account chooser appears if needed
        return client.signInIntent
    }

    fun parseSignInResult(data: Intent?): Result<GoogleUserData> {
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account: GoogleSignInAccount = task.getResult(ApiException::class.java)
            val user = GoogleUserData(
                id = account.id ?: "",
                displayName = account.displayName ?: (account.givenName ?: "NutriScan User"),
                email = account.email ?: "",
                photoUrl = account.photoUrl?.toString(),
                idToken = account.idToken
            )
            Log.d(TAG, "Successfully authenticated Google account: ${user.email} (${user.displayName})")
            Result.success(user)
        } catch (e: ApiException) {
            Log.e(TAG, "Google sign-in failed with status code ${e.statusCode}: ${e.localizedMessage}", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected sign-in exception: ${e.localizedMessage}", e)
            Result.failure(e)
        }
    }

    private const val KEY_ORIGINAL_GMAIL_PHOTO = "original_gmail_photo"

    fun saveOriginalGmailPhoto(context: Context, photoUrl: String?) {
        if (!photoUrl.isNullOrBlank() && (photoUrl.contains("googleusercontent.com") || photoUrl.contains("lh3.google") || photoUrl.contains("android.google"))) {
            getPrefs(context).edit().putString(KEY_ORIGINAL_GMAIL_PHOTO, photoUrl).apply()
        }
    }

    fun getOriginalGmailPhoto(context: Context): String? {
        val fromGoogleAccount = try {
            GoogleSignIn.getLastSignedInAccount(context)?.photoUrl?.toString()
        } catch (e: Exception) { null }
        if (!fromGoogleAccount.isNullOrBlank()) {
            saveOriginalGmailPhoto(context, fromGoogleAccount)
            return fromGoogleAccount
        }
        val cached = getPrefs(context).getString(KEY_ORIGINAL_GMAIL_PHOTO, null)
        if (!cached.isNullOrBlank() && (cached.contains("googleusercontent.com") || cached.contains("lh3.google"))) {
            return cached
        }
        return null
    }

    fun saveUser(context: Context, user: GoogleUserData) {
        if (!user.photoUrl.isNullOrBlank() && (user.photoUrl.contains("googleusercontent.com") || user.photoUrl.contains("lh3.google"))) {
            saveOriginalGmailPhoto(context, user.photoUrl)
        }
        getPrefs(context).edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_USER_ID, user.id)
            putString(KEY_USER_NAME, user.displayName)
            putString(KEY_USER_EMAIL, user.email)
            putString(KEY_USER_PHOTO, user.photoUrl)
            putString(KEY_ID_TOKEN, user.idToken)
            apply()
        }
    }

    fun getSavedUser(context: Context): GoogleUserData? {
        val prefs = getPrefs(context)
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) return null
        val id = prefs.getString(KEY_USER_ID, "") ?: ""
        val name = prefs.getString(KEY_USER_NAME, "NutriScan User") ?: "NutriScan User"
        val email = prefs.getString(KEY_USER_EMAIL, "") ?: ""
        val photo = prefs.getString(KEY_USER_PHOTO, null)
        val token = prefs.getString(KEY_ID_TOKEN, null)
        return GoogleUserData(id, name, email, photo, token)
    }

    fun isLoggedIn(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun signOut(context: Context, onComplete: () -> Unit = {}) {
        getPrefs(context).edit().clear().apply()
        try {
            getGoogleSignInClient(context).signOut().addOnCompleteListener {
                onComplete()
            }
        } catch (e: Exception) {
            onComplete()
        }
    }
}
