# 🥑 NutriScan

NutriScan is a native Android nutrition, barcode scanning, and clinical food-safety assistant powered by a C++ NDK core, local SQLite storage, and a Cloudflare Workers + D1 edge backend.

---

## Overview

NutriScan evaluates packaged foods and meals against a user's personal health profile—including conditions such as Type-2 Diabetes, Hypertension, Celiac Disease, Veganism, food allergies, and active medications. All sensitive API credentials and upstream AI integrations are isolated on the Cloudflare Workers edge rather than embedded in the Android client.

---

## Key Features

- **Barcode & Ingredient Scanning**: Real-time camera scanning with CameraX and Google ML Kit (Barcode Scanning & Text Recognition / OCR) to instantly decode nutrition facts and ingredient lists.
- **Live Calorie & Daily Water Tracking**: Interactive daily meal logging (Breakfast, Lunch, Snack, Dinner) and hydration tracking with real-time macro and calorie progress stored in the local SQLite vault and synced to Cloudflare D1.
- **Side-by-Side Product Nutritional Comparison**: Compare two food products head-to-head across calories, macros, sugar, sodium, NOVA processing group, and Nutri-Score to make healthier swaps.
- **Personalized Dietary Guidance**: Tailored clinical scoring and AI nutrition/recipe advice adapted to the user's medical profile—including Type-2 Diabetes, Hypertension, Celiac Disease, Veganism, food allergies, and active medication interactions.
- **Clinical C++ Scoring & Prompt Sanitization (`app/src/main/cpp/`)**: Evaluates nutrition against medical constraints (`NutriScorer`) and scrubs PII/injection markers (`SecurityQueue`) via JNI (`NativeEngine`) before requests reach the Cloudflare Worker (`worker.js`).
- **Google Sign-In & Cloud Sync**: Authentication via Google Play Services Auth (`GoogleAuthManager.kt`) with cloud-synced scan history and user profiles on Cloudflare D1.

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Android UI** | Kotlin, Jetpack Compose, Material 3, Coil |
| **Camera & Vision** | CameraX, Google ML Kit (Barcode & OCR) |
| **Native Core** | C++17, Android NDK, CMake, JNI |
| **Networking** | OkHttp 4.12, Kotlin Coroutines |
| **Local Storage** | Android `SQLiteOpenHelper` |
| **Edge Backend** | Cloudflare Workers (`worker.js`), Wrangler |
| **Cloud Database** | Cloudflare D1 (`cloudflare_d1_schema.sql`) |
| **AI Providers** | TokenHarbor (DeepSeek v4 Flash), Cloudflare Workers AI, Pollinations AI |

---

## Folder Structure

```text
nutriscan/
├── app/
│   ├── build.gradle                         # Android app module configuration
│   └── src/main/
│       ├── cpp/                             # Native C++17 NDK engine (NutriScorer, SecurityQueue)
│       └── java/com/nutriscan/app/
│           ├── MainActivity.kt              # App entry point
│           ├── auth/                        # Google Sign-In management
│           ├── data/                        # Local SQLite vault & data models
│           ├── nativecore/                  # JNI bridge (NativeEngine)
│           ├── network/                     # CloudflareClient edge API client
│           └── ui/                          # Jetpack Compose screens & components
├── gradle/                                  # Gradle wrapper
├── build.gradle                             # Root Gradle build configuration
├── settings.gradle                          # Gradle project settings
├── worker.js                                # Cloudflare Worker backend & AI router
├── wrangler.toml                            # Cloudflare Worker & D1 configuration
├── cloudflare_d1_schema.sql                 # Cloudflare D1 SQL schema
├── seed_products.sql                        # Sample product seed data for D1
├── .env.example                             # Environment variable template
├── .gitignore                               # Git ignore rules (Android, Gradle, Node, Wrangler)
└── README.md                                # Project documentation
```

---

## Setup Instructions

### 1. Environment Variables & Secrets

1. Copy `.env.example` to `.env` and `.dev.vars` (for local Cloudflare Wrangler development):
   ```bash
   cp .env.example .env
   cp .env.example .dev.vars
   ```
2. Set `TOKEN_HARBOR_API_KEY` in `.env` and `.dev.vars`.
3. For production Cloudflare deployment, push the secret to your Worker:
   ```bash
   npx wrangler secret put TOKEN_HARBOR_API_KEY
   ```

> **Note:** `.env`, `.dev.vars`, and `local.properties` are excluded from version control via `.gitignore`.

### 2. Cloudflare Worker & D1 Backend

1. Install Wrangler (if not already installed):
   ```bash
   npm install -g wrangler
   ```
2. Authenticate with Cloudflare:
   ```bash
   wrangler login
   ```
3. Initialize the D1 database schema (and optional seed data):
   ```bash
   wrangler d1 execute nutriscan-db --file=./cloudflare_d1_schema.sql
   wrangler d1 execute nutriscan-db --file=./seed_products.sql
   ```
4. Run locally or deploy:
   ```bash
   wrangler dev
   wrangler deploy
   ```

### 3. Android App

1. Open the root `nutriscan/` directory in **Android Studio** (JDK 17, Android SDK 34, NDK `27.0.12077973`, CMake `3.22.1+`).
2. Ensure `local.properties` points to your local Android SDK (`sdk.dir=...`).
3. Update `BASE_URL` in `app/src/main/java/com/nutriscan/app/network/CloudflareClient.kt` if deploying your own Cloudflare Worker URL.
4. Build and install via Gradle:
   ```bash
   ./gradlew assembleDebug
   ```

