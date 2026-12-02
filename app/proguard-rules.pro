# NutriScan ProGuard Rules
-keep class com.nutriscan.app.nativecore.** { *; }
-keep class com.nutriscan.app.data.** { *; }

# ML Kit Barcode Scanning
-keep class com.google.mlkit.vision.** { *; }
-dontwarn com.google.mlkit.vision.**

# OkHttp & Coroutines
-dontwarn okhttp3.**
-dontwarn okio.**

# Google Play Services Auth
-keep class com.google.android.gms.auth.api.** { *; }
-dontwarn com.google.android.gms.auth.api.**
