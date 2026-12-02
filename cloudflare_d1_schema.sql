-- NutriScan Cloudflare D1 Database Schema
-- Master Database: All connections, APIs, and product lookups route here

-- 1. Users table (Stores Google profiles, login timestamps)
CREATE TABLE IF NOT EXISTS users (
    id TEXT PRIMARY KEY,
    email TEXT UNIQUE NOT NULL,
    display_name TEXT NOT NULL,
    photo_url TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. User Medical Profiles (Clinical constraints, allergies, conditions)
CREATE TABLE IF NOT EXISTS medical_profiles (
    user_id TEXT PRIMARY KEY,
    is_diabetic INTEGER DEFAULT 0,
    is_hypertensive INTEGER DEFAULT 0,
    is_celiac INTEGER DEFAULT 0,
    is_vegan INTEGER DEFAULT 0,
    allergies TEXT DEFAULT '[]', -- JSON array
    active_medicines TEXT DEFAULT '[]', -- JSON array
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. Scans table (Cloud-synced scan history & hazard audits)
CREATE TABLE IF NOT EXISTS scans (
    id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    name TEXT NOT NULL,
    brand TEXT,
    barcode TEXT,
    calories INTEGER DEFAULT 0,
    protein INTEGER DEFAULT 0,
    carbs INTEGER DEFAULT 0,
    fat INTEGER DEFAULT 0,
    score INTEGER DEFAULT 0,
    category TEXT,
    verdict TEXT DEFAULT 'GOOD_FIT',
    hazard_alert TEXT,
    scanned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 4. Meals table (Daily food logging)
CREATE TABLE IF NOT EXISTS meals (
    id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    meal_type TEXT NOT NULL, -- Breakfast, Lunch, Snack, Dinner
    food_name TEXT NOT NULL,
    calories INTEGER NOT NULL,
    protein INTEGER NOT NULL,
    carbs INTEGER NOT NULL,
    fat INTEGER NOT NULL,
    time_str TEXT,
    sodium_mg INTEGER DEFAULT 0,
    icon_emoji TEXT DEFAULT '🥗',
    logged_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 5. Products table (Master Cloud Nutrition Database - Verified barcodes & authentic ingredients)
CREATE TABLE IF NOT EXISTS products (
    barcode TEXT PRIMARY KEY,
    product_name TEXT NOT NULL,
    brand TEXT DEFAULT '',
    category TEXT DEFAULT '',
    ingredients TEXT DEFAULT '',
    calories REAL DEFAULT 0,
    protein REAL DEFAULT 0,
    carbs REAL DEFAULT 0,
    sugar REAL DEFAULT 0,
    fat REAL DEFAULT 0,
    saturated_fat REAL DEFAULT 0,
    sodium REAL DEFAULT 0,
    fiber REAL DEFAULT 0,
    salt REAL DEFAULT 0,
    nova_group INTEGER DEFAULT 1,
    nutriscore_grade TEXT DEFAULT 'c',
    image_url TEXT DEFAULT '',
    serving_size TEXT DEFAULT '100g',
    allergens TEXT DEFAULT '[]',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for lightning fast lookups
CREATE INDEX IF NOT EXISTS idx_scans_user ON scans(user_id);
CREATE INDEX IF NOT EXISTS idx_meals_user ON meals(user_id);
CREATE INDEX IF NOT EXISTS idx_products_name ON products(product_name);
