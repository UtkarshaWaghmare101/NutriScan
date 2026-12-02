<div align="center">

<img src="docs/assets/logo.png" alt="NutriScan Logo" width="96" />

# 🥑 NutriScan

**Autonomous Multi-Modal AI Nutrition, Barcode & Clinical Food-Safety Platform**

*Native Android (Kotlin + Jetpack Compose) · C++17 NDK Clinical Core · Google ML Kit · Cloudflare Workers & D1*

</div>

---

## Overview

**NutriScan** is an offline-first Android nutrition and food-safety platform that evaluates packaged foods, ingredient labels, and daily meals against a user's clinical profile (**Type-2 Diabetes, Hypertension, Celiac Disease, Veganism, food allergies, and prescription drug-nutrient interactions**).

All clinical scoring and prompt sanitization execute locally inside a compiled **C++17 NDK library (`libnutriscan_native.so`)**, while upstream product lookups and LLM integrations are isolated on **Cloudflare Workers + D1 (`backend/worker.js`)** so zero API keys reside in the Android APK.

---

## App Interface Showcase

| Home Dashboard | Diagnostic Verdict | Weekly Insights | Account & Health Profile |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_home_dashboard.png" alt="Home Dashboard" width="210" /> | <img src="docs/screenshots/02_diagnostic_verdict.png" alt="Diagnostic Verdict" width="210" /> | <img src="docs/screenshots/03_weekly_insights.png" alt="Weekly Insights" width="210" /> | <img src="docs/screenshots/04_health_profile.png" alt="Account and Health Profile" width="210" /> |

---

## System Architecture

![NutriScan Multi-Tier System Architecture](docs/architecture.svg)

### End-to-End Scan & AI Resolution Flow

```mermaid
flowchart LR
    A["CameraX + ML Kit\n(Barcode TFLite / OCR / Photo)"] --> B["SecurityQueue.cpp\n(Regex Shield & 8KB Clamp)"]
    C["Universal Search / Nutri AI Chat"] --> B
    B -->|"HTTPS (Zero Client Secrets)"| D["Cloudflare Worker\n(backend/worker.js)"]
    D -->|"Cache Hit"| E["Cloudflare D1 SQL\n(nutriscan-db)"]
    D -->|"D1 Miss"| F["Open Food Facts API v2"]
    D -->|"Unindexed / Chat"| G["3-Tier AI Router\n(TokenHarbor -> Workers AI -> Pollinations)"]
    F -->|"Cache Product"| E
    D --> H["NutriScorer.cpp (JNI)\nScore 0-100 · NOVA · Bio-Filters · Rx Collisions"]
    H --> I["SQLite Vault\n(nutriscan_vault.db)"]
    H --> J["Diagnostic Cards & Meal Diary UI"]
```

---

## Core Features

### 1. Multi-Modal Scanning & Product Resolution

| Feature | Engine / File | How It Works |
| :--- | :--- | :--- |
| **Live Barcode Scanner** | `CameraBarcodeScanner.kt` + ML Kit | 60 FPS CameraX preview with bundled TFLite models (`libbarhopper_v3.so`) decoding EAN-13, EAN-8, UPC-A, UPC-E, and Code 128 barcodes. |
| **Smart OCR Label Reader** | `ScanSheet.kt` + ML Kit OCR | Extracts ingredient panels and nutrition tables live or via manual shutter capture, with local regex table parsing fallback. |
| **Plate Photo Capture** | `FoodPhotoCaptureView` | Captures unpackaged meal photos directly inside the scanner sheet with low-light torch toggle support. |
| **3-Tier Product Lookup** | `NutriScanService.kt` + `backend/worker.js` | Queries Cloudflare D1 `products` -> Open Food Facts API v2 -> AI JSON extraction (kJ-to-kcal normalized) -> offline brand catalog fallback. |
| **Live Autocomplete Search** | `ScanScreen.kt` + `GET /api/food/search` | Instant food search backed by Cloudflare D1 and Open Food Facts. |

---

### 2. Clinical Scoring, Allergen & Drug-Nutrient Shield (`C++17 NDK`)

| Feature | Engine / File | How It Works |
| :--- | :--- | :--- |
| **Composite NutriScore (0–100)** | `NutriScorer.cpp` via `NativeEngine.kt` | Starts at `70` pts; penalizes sugar (`>22.5g` `-25`, `>10g` `-12`), sodium (`>800mg` `-20`, `>400mg` `-10`), sat fat (`>5g` `-15`); rewards fiber (`+10/+18`) and protein (`+8/+16`). |
| **NOVA 1 / 3 / 4 Classification** | `NutriScorer.cpp` | Flags industrial additives (`emulsifier`, `preservative`, `artificial flavor`, `HFCS`, `hydrogenated`, `maltodextrin`) as NOVA 4 (`-15`); whole foods as NOVA 1 (`+10`). |
| **Medical Bio-Filters** | `NutriScorer.cpp` + `UserMedicalProfile` | Applies Diabetic (`sugar >5g` `-25`), Hypertensive (`sodium >300mg` `-20`), Celiac (`wheat/barley/gluten/rye` `-40`), and Vegan (`milk/gelatin/whey/egg`) alerts. |
| **Drug-Nutrient Collisions** | `NutriScorer::checkMedicineConflicts` | Intercepts **Statin/Amlodipine + Grapefruit** (`CYP3A4`), **Warfarin + Spinach/Kale** (`Vit K`), **Paracetamol + Alcohol**, and **MAOI + Tyramine** (`-30 pts`). |
| **Allergen Interception** | `NutriScorer::detectAllergens` | Matches user allergies against lowercased ingredient declarations and applies a `-35 pt` hazard deduction. |
| **Adversarial Prompt Shield** | `SecurityQueue.cpp` | Strips prompt-injection/SQLi patterns (`[REDACTED_BY_SHIELD]`), removes control chars, clamps payloads to `8,192` bytes, and caps scan queue at `100` tasks. |

---

### 3. Live Calorie, Macro & Hydration Tracking

| Feature | Engine / File | How It Works |
| :--- | :--- | :--- |
| **240° Calorie Speedometer** | `HomeScreen.kt` + `NutritionManager.kt` | Custom Compose `Canvas` arc showing consumed vs. remaining kcal alongside live Protein, Carbs, Fat bars, and sodium pacing callouts. |
| **15-Day Slidable Calendar** | `HomeScreen.kt` | Interactive `-7` to `+7` day horizontal date strip with quick-scroll arrows for date-filtered tracking. |
| **Daily Meal Diary** | `NutriDatabase.kt` (`meals`) | Logs Breakfast, Lunch, Snack, and Dinner entries atomically into SQLite with live macro rollups and one-tap deletion. |
| **Hydration Tracker** | `NutritionManager.kt` (`app_state`) | Tracks daily water intake against target goal with `+250ml` and `+500ml` quick-add actions persisted locally. |
| **Scheduled Health Reminders** | `NotificationReminderScreen.kt` | Persists Meal, Hydration, Audit, and Custom timed reminders in `TaskReminderStorage` with `All` / `Pending` / `Completed` filters. |
| **Weekly Metabolic Insights** | `InsightsScreen.kt` | Renders weekly scan counts, allergens avoided, 4-layer caloric trajectory bars, NOVA 1–4 distribution, sodium benchmarks, and report export. |

---

### 4. Diagnostic Verdict Cards, AI Chat & Cloud Sync

| Feature | Engine / File | How It Works |
| :--- | :--- | :--- |
| **Diagnostic Breakdown Suite** | `DiagnosticCards.kt` + `ScanSheet.kt` | Displays `DiagnosticVerdictBanner` (`GOOD FIT` / `CAUTION` / `AVOID`), `WhyThisMatchesCard`, `NutritionalAnalysisDeck`, `XRayCard`, and `ForensicIngredientsBreakdown`. |
| **Healthier Swap Comparison** | `SafeSubstitutesCard` | Recommends clean-label product alternatives with explicit calorie, sugar, sodium, and protein deltas. |
| **AI Nutrition & Recipe Chat** | `NutriAiChatScreen.kt` + `HomeScreen.kt` | Synchronizes `aiChatHistory` across inline and fullscreen chat; renders formatted advice via `MarkdownText.kt` using anonymized clinical context. |
| **3-Tier Edge AI Router** | `backend/worker.js` (`getAiTextResponse`) | Routes prompts across **TokenHarbor** (`deepseek-v4-flash:free`) -> **Workers AI** (`llama-3.2-3b`, `llama-3-8b`, `mistral-7b`) -> **Pollinations AI** (`openai-fast`). |
| **Auth & Guest Entry** | `SplashScreen.kt` + `GoogleAuthManager.kt` | Supports Google Sign-In OAuth 2.0 (`POST /api/user/sync`), silent session persistence, offline Guest/Skip mode, Sign Out, and Account Deletion. |
| **Onboarding & Account Hub** | `PermissionGate.kt` + `HealthOnboardingScreen.kt` + `ProfileScreen.kt` | 4-step Permission Gate, 5-step Health Wizard, Avatar Picker (`GET /api/avatars`), Dark/Light Mode toggle, Notification Center, and D1 sync. |

---

## Backend API Endpoints & Database Schema

### Cloudflare Worker Endpoints (`backend/worker.js`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/` or `/health` | Service health check returning worker status and runtime metadata. |
| `GET` | `/api/avatars` | Returns curated healthy profile avatar presets. |
| `POST` | `/api/ai/chat` | Proxies sanitized nutrition and recipe prompts through the 3-tier AI router. |
| `POST` | `/api/food/lookup` | Resolves barcodes, OCR text, or queries via D1 cache -> Open Food Facts v2 -> AI JSON fallback, caching results into D1. |
| `GET` | `/api/food/search` | Searches D1 `products` by name or brand with Open Food Facts fallback. |
| `POST` | `/api/user/sync` | Upserts Google Sign-In user profile (`id`, `email`, `display_name`, `photo_url`) into D1 `users`. |
| `GET / POST / DELETE` | `/api/user/profile` | Reads, upserts, or deletes clinical `medical_profiles` and user records in D1. |
| `GET / POST` | `/api/scans` & `/api/meals` | Fetches or persists cloud-synced scan audit logs and daily meal entries in D1. |

### Database Tables

<details>
<summary><strong>Cloudflare D1 Schema (<code>backend/cloudflare_d1_schema.sql</code>) &amp; Local SQLite Vault (<code>NutriDatabase.kt</code>)</strong></summary>

#### Cloudflare D1 (`nutriscan-db`)
| Table | Purpose | Key Columns |
| :--- | :--- | :--- |
| `users` | Authenticated Google accounts | `id`, `email`, `display_name`, `photo_url`, `created_at`, `last_login` |
| `medical_profiles` | Clinical bio-filters & prescriptions | `user_id`, `is_diabetic`, `is_hypertensive`, `is_celiac`, `is_vegan`, `allergies`, `active_medicines` |
| `scans` | Cloud-synced scan audit history | `id`, `user_id`, `name`, `brand`, `barcode`, `calories`, `protein`, `carbs`, `fat`, `score`, `verdict`, `hazard_alert` |
| `meals` | Cloud-synced daily meal logs | `id`, `user_id`, `meal_type`, `food_name`, `calories`, `protein`, `carbs`, `fat`, `sodium_mg`, `logged_at` |
| `products` | Master cached nutrition catalog | `barcode`, `product_name`, `brand`, `ingredients`, `calories`, `sugar`, `sodium`, `nova_group`, `nutriscore_grade` |

#### On-Device SQLite (`nutriscan_vault.db`)
| Table | Purpose |
| :--- | :--- |
| `meals` | Offline-first daily meal diary entries (`id`, `meal_name`, `food_name`, `calories`, `protein`, `carbs`, `fat`, `sodium_mg`, `time`). |
| `recent_scans` | Local scan audit trail (`id`, `name`, `brand`, `score`, `verdict`, `hazard_alert`, `barcode`, `serving_size`). |
| `app_state` | Key-value vault storing `user_profile`, `water_ml`, `water_goal_ml`, `calorie_goal`, `active_burn`, and `dark_mode`. |

</details>

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Android UI** | Kotlin `1.9.24`, Jetpack Compose (BOM `2024.09.03`), Material 3, Coil `2.7.0` |
| **Camera & Vision** | CameraX `1.3.4`, Google ML Kit Barcode Scanning `17.3.0` (TFLite) & Text Recognition `19.0.1` |
| **Native Core** | C++17, Android NDK (`27.0.12077973`), CMake `3.22.1+` (`-O3`), JNI (`libnutriscan_native.so`) |
| **Auth & Networking** | Google Play Services Auth `21.2.0`, OkHttp `4.12.0`, Kotlin Coroutines `1.8.1` |
| **Local Storage** | Android `SQLiteOpenHelper` (`nutriscan_vault.db`) |
| **Edge Backend** | Cloudflare Workers (`backend/worker.js`), Wrangler CLI |
| **Cloud Database** | Cloudflare D1 (`backend/cloudflare_d1_schema.sql`, `backend/seed_products.sql`) |
| **AI Providers** | TokenHarbor (`deepseek-v4-flash:free`), Cloudflare Workers AI, Pollinations AI |

---

## Repository Structure

```text
nutriscan/
├── app/                                     # Native Android Client (Gradle Application Module)
│   ├── build.gradle                         # SDK 24-34, CMake/NDK, Compose & ML Kit dependencies
│   ├── proguard-rules.pro                   # Release shrinking & obfuscation rules
│   └── src/main/
│       ├── AndroidManifest.xml              # App permissions & MainActivity configuration
│       ├── cpp/                             # Native C++17 NDK engine (NutriScorer, SecurityQueue, JNI)
│       └── java/com/nutriscan/app/
│           ├── MainActivity.kt              # App entry point
│           ├── auth/                        # GoogleAuthManager (OAuth 2.0 & session persistence)
│           ├── data/                        # NutriDatabase (SQLite), NutritionManager, FoodModels
│           ├── nativecore/                  # NativeEngine JNI wrapper
│           ├── network/                     # CloudflareClient & NutriScanService
│           └── ui/                          # Compose screens, SplashScreen, PermissionGate, components
├── backend/                                 # Cloudflare Workers & D1 Edge Layer
│   ├── worker.js                            # Edge API router & 3-tier AI fallback
│   ├── wrangler.toml                        # Cloudflare Worker, AI & D1 database bindings
│   ├── cloudflare_d1_schema.sql             # Cloudflare D1 relational schema
│   └── seed_products.sql                    # Sample product seed data for D1
├── docs/                                    # Architecture Diagrams & Visual Showcase
│   ├── architecture.svg                     # Multi-tier system architecture diagram
│   ├── assets/
│   │   └── logo.png                         # NutriScan brand icon
│   └── screenshots/                         # Live app UI captures
│       ├── 01_home_dashboard.png
│       ├── 02_diagnostic_verdict.png
│       ├── 03_weekly_insights.png
│       └── 04_health_profile.png
├── gradle/                                  # Gradle wrapper binaries & properties
├── build.gradle                             # Root Gradle build configuration
├── settings.gradle                          # Gradle project settings
├── gradle.properties                        # JVM & AndroidX configuration
├── gradlew / gradlew.bat                    # Gradle wrapper scripts
├── .env.example                             # Environment variable template
├── .gitignore                               # Git exclusions for secrets, builds, APKs & scratch files
└── README.md                                # Project documentation
```

---

## Setup Instructions

### 1. Environment Variables & Secrets

1. Copy `.env.example` to `.env` at the root and `backend/.dev.vars` for local Cloudflare Wrangler development:
   ```bash
   cp .env.example .env
   cp .env.example backend/.dev.vars
   ```
2. Set your API key in `.env` and `backend/.dev.vars`:
   ```env
   TOKEN_HARBOR_API_KEY=your_token_harbor_api_key_here
   ```
3. For production Cloudflare Workers deployment, push the secret securely from `backend/`:
   ```bash
   cd backend
   npx wrangler secret put TOKEN_HARBOR_API_KEY
   ```

> **Security Note:** `.env`, `.dev.vars`, and `local.properties` are ignored in `.gitignore` and must never be committed.

### 2. Cloudflare Worker & D1 Backend (`backend/`)

1. Install Wrangler CLI and authenticate:
   ```bash
   npm install -g wrangler
   wrangler login
   ```
2. Navigate to `backend/`, initialize the D1 schema (`nutriscan-db` in `backend/wrangler.toml`), and apply optional seed data:
   ```bash
   cd backend
   wrangler d1 execute nutriscan-db --file=./cloudflare_d1_schema.sql
   wrangler d1 execute nutriscan-db --file=./seed_products.sql
   ```
3. Run locally or deploy to Cloudflare's edge network:
   ```bash
   wrangler dev
   wrangler deploy
   ```

### 3. Android App (`app/`)

1. Open the root `nutriscan/` directory in **Android Studio** (JDK 17, Android SDK 34, NDK `27.0.12077973`, CMake `3.22.1+`).
2. Ensure `local.properties` points to your local Android SDK path (`sdk.dir=...`).
3. If using your own deployed Worker, update `BASE_URL` in `app/src/main/java/com/nutriscan/app/network/CloudflareClient.kt`.
4. Build the debug APK from the repository root:
   ```bash
   ./gradlew assembleDebug
   ```
