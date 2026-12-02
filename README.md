<div align="center">

<img src="docs/assets/logo.png" alt="NutriScan Logo" width="96" />

# 🥑 NutriScan

**Autonomous Multi-Modal AI Nutrition, Barcode & Clinical Food-Safety Platform**

*Native Android (Kotlin + Jetpack Compose) · C++17 NDK Clinical Core · Google ML Kit · Cloudflare Workers & D1*

</div>

---

## Overview

**NutriScan** is an offline-first, privacy-focused Android nutrition and food-safety assistant. It evaluates packaged foods, ingredient labels, and daily meals against a user's personal medical profile—checking for **Type-2 Diabetes, Hypertension, Celiac Disease, Veganism, food allergies, and prescription drug-nutrient interactions**.

All clinical scoring and prompt sanitization execute locally inside a compiled **C++17 NDK engine (`libnutriscan_native.so`)**, while all external database lookups and LLM integrations are isolated on a **Cloudflare Workers + D1 edge backend (`backend/worker.js`)** so zero third-party API keys reside inside the Android APK.

---

## App Interface Showcase

| Home Dashboard | Diagnostic Verdict | Weekly Insights | Clinical Profile & Bio-Filters |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/home_redesign.png" alt="Home Dashboard" width="210" /> | <img src="docs/screenshots/scan_detail_goodfit.png" alt="Diagnostic Verdict" width="210" /> | <img src="docs/screenshots/insights_redesign.png" alt="Weekly Insights" width="210" /> | <img src="docs/screenshots/about_screen.png" alt="Clinical Bio-Filters" width="210" /> |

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

### 1. Barcode & Ingredient Scanning
| Capability | Implementation | How It Works |
| :--- | :--- | :--- |
| **Live Barcode Scanner (Mode 0)** | `CameraBarcodeScanner.kt` + ML Kit | 60 FPS CameraX preview with bundled TFLite models (`libbarhopper_v3.so`) decoding EAN-13, EAN-8, UPC-A, UPC-E, and Code 128 barcodes. |
| **Smart OCR Camera (Mode 1)** | `ScanSheet.kt` + ML Kit TextRecognition | Extracts printed ingredient panels and nutrition facts tables live or via manual shutter capture, with local regex table parsing fallback. |
| **Plate Photo Capture** | `FoodPhotoCaptureView` | Captures unpackaged meal photos directly from the scanner sheet with low-light torch control. |
| **3-Tier Product Resolution** | `NutriScanService.kt` + `backend/worker.js` | Checks Cloudflare D1 `products` -> Open Food Facts API v2 -> AI JSON extraction (with kJ-to-kcal normalization) -> offline certified brand catalog fallback. |
| **Live Food Search** | `ScanScreen.kt` + `GET /api/food/search` | Autocomplete product search backed by D1 and Open Food Facts. |

### 2. Allergen, Drug-Nutrient & Medical Profile Matching
- **Native C++17 Scoring Engine (`NutriScorer.cpp` via JNI):** Computes a deterministic `0–100` NutriScore starting from a `70`-point baseline with WHO-aligned adjustments:
  - **Nutrient Penalties:** Sugar (`>22.5g` `-25`, `>10g` `-12`), Sodium (`>800mg` `-20`, `>400mg` `-10`), Saturated Fat (`>5g` `-15`).
  - **Nutrient Bonuses:** Fiber (`>=6g` `+18`, `>=3g` `+10`), Protein (`>=15g` `+16`, `>=8g` `+8`).
  - **NOVA Processing Classification:** Flags ultra-processed additives (`emulsifier`, `preservative`, `artificial flavor`, `high fructose corn syrup`, `hydrogenated`, `maltodextrin`) as **NOVA 4 (`-15`)**, sugar/oil items as **NOVA 3**, and whole foods as **NOVA 1 (`+10`)**.
- **Clinical Bio-Filters:**
  - **Diabetic:** Flags sugar `>5.0g` (`-25 pts`).
  - **Hypertensive:** Flags sodium `>300mg` (`-20 pts`).
  - **Celiac:** Flags `wheat`, `barley`, `gluten`, `rye` (`-40 pts`).
  - **Vegan:** Alerts on `milk`, `gelatin`, `whey`, `egg`.
- **Pharmacological Drug-Nutrient Collision Interceptor:**
  - **Statins / Amlodipine + Grapefruit** (`CYP3A4` enzyme inhibition, `-30 pts`)
  - **Warfarin / Coumadin + Spinach / Kale** (Vitamin K clotting conflict, `-30 pts`)
  - **Paracetamol / Tylenol + Alcohol / Ethanol** (Hepatotoxicity risk, `-30 pts`)
  - **MAOIs + Aged Cheese / Soy Sauce** (Tyramine hypertensive crisis, `-30 pts`)
- **Allergen Matching & Prompt Shield:** Scans lowercased ingredient lists against user allergies (`-35 pts` on match), while `SecurityQueue.cpp` strips prompt-injection/SQLi markers (`[REDACTED_BY_SHIELD]`), removes unprintable control characters, clamps payloads to `8,192` bytes, and bounds queued scans to `100` items.

### 3. Live Calorie, Macro & Hydration Tracking
- **240° Calorie Speedometer Gauge (`HomeScreen.kt`):** Custom Jetpack Compose `Canvas` arc displaying live consumed vs. remaining calories against daily goals, alongside Protein, Carbs, and Fat progress bars and live sodium pacing alerts.
- **15-Day Slidable Calendar:** Interactive `-7` to `+7` day strip with quick navigation buttons for date-filtered tracking.
- **Daily Meal Diary:** Logs Breakfast, Lunch, Snack, and Dinner entries atomically into SQLite (`nutriscan_vault.db`) with instant macro rollups and one-tap deletion.
- **Hydration Tracker:** Real-time water progress bar with `+250ml` and `+500ml` quick-add actions persisted in SQLite.
- **Scheduled Health Reminders (`NotificationReminderScreen.kt`):** Manages Meal, Hydration, Audit, and Custom timed reminders with `All` / `Pending` / `Completed` filters.
- **Weekly Metabolic Insights (`InsightsScreen.kt`):** Visualizes weekly scan counts, allergens avoided, 4-layer caloric trajectory bars, NOVA 1–4 distribution, sodium exposure benchmarks, and Dietitian Report export.

### 4. Product Nutritional Comparison & Diagnostic Cards
- **Modular Diagnostic Suite (`DiagnosticCards.kt`):**
  - `DiagnosticVerdictBanner` & `ScoreDialCard` (`GOOD_FIT` / `CAUTION` / `AVOID` + NOVA badge)
  - `WhyThisMatchesCard` (profile-specific medical rationale)
  - `NutritionalAnalysisDeck` (Calories, Sugars, Protein, Sodium per 100g)
  - `XRayCard` (layer-by-layer nutrient density breakdown)
  - `ForensicIngredientsBreakdown` & `AiIntelligenceCard`
- **Healthier Alternative Comparison (`SafeSubstitutesCard`):** Recommends clean-label swaps alongside explicit nutritional deltas (calories, sugar, sodium, protein, and NOVA group) when scanning processed or flagged items.

### 5. AI Nutrition Chat & Recipe Advisor
- **Synchronized Inline & Fullscreen Chat:** `MorphingSearchAiCard` on the Home screen and fullscreen `NutriAiChatScreen.kt` share a unified `aiChatHistory` state with Markdown formatting (`MarkdownText.kt`).
- **Privacy-Preserving Clinical Context:** `CloudflareClient.querySmartAdvisor()` sanitizes queries in C++ and attaches only anonymized health goals, conditions, allergies, and prescriptions (zero device IDs or PII).
- **3-Tier Edge AI Fallback (`backend/worker.js`):**
  1. **Primary:** TokenHarbor (`deepseek-v4-flash:free`)
  2. **Secondary:** Cloudflare Workers AI (`@cf/meta/llama-3.2-3b-instruct`, `@cf/meta/llama-3-8b-instruct`, `@cf/mistral/mistral-7b-instruct-v0.2`)
  3. **Tertiary:** Pollinations AI (`openai-fast`)

### 6. Authentication, Onboarding & Cloud Sync
- **Flexible Entry & Login (`SplashScreen.kt`, `GoogleAuthManager.kt`):**
  - **Google Sign-In (OAuth 2.0):** Authenticates via Google Play Services Auth and syncs user sessions to Cloudflare D1 (`POST /api/user/sync`).
  - **Automatic Session Persistence:** Resumes returning Google sessions seamlessly from `nutriscan_auth_prefs`.
  - **Guest / Skip Mode:** Allows immediate offline/local entry without creating an account.
  - **Sign Out & Account Deletion:** Clears local credentials and deletes cloud user records via `DELETE /api/user/profile`.
- **4-Step Permission Gate & 5-Step Health Onboarding (`PermissionGate.kt`, `HealthOnboardingScreen.kt`):** Guides users through Storage, Notification, Location, and Camera permissions, followed by Health Goals, Allergens, Dietary Style, Biometrics, and Profile Verification.
- **Account Hub (`ProfileScreen.kt`):** Includes Personal Info & Avatar Picker (`GET /api/avatars`), Health Profile editor, Data & Storage management, Dark/Light Mode toggle, In-App Notifications, Privacy Policy, and Terms & Conditions.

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
│   └── screenshots/                         # Production UI screenshots
│       ├── home_redesign.png
│       ├── scan_detail_goodfit.png
│       ├── insights_redesign.png
│       └── about_screen.png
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
3. For production Cloudflare Workers deployment, store the secret securely from `backend/`:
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
2. Navigate to `backend/`, initialize the D1 database schema (`nutriscan-db` in `backend/wrangler.toml`), and apply optional seed data:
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
