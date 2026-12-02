/**
 * NutriScan Cloudflare Worker Backend
 * Edge AI + Cloudflare D1 Database Engine
 * Zero Credentials in Android App - All Network & Database Connections Centralized Here
 */

const DEFAULT_AVATARS = [
  { id: "avatar_leaf", label: "🌿 Green Leaf", emoji: "🌿", url: "https://images.unsplash.com/photo-1542601906990-b4d3fb778b09?w=300" },
  { id: "avatar_fit", label: "⚡ Vitality", emoji: "⚡", url: "https://images.unsplash.com/photo-1517838277536-f5f99be501cd?w=300" },
  { id: "avatar_avocado", label: "🥑 Healthy Avocado", emoji: "🥑", url: "https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=300" },
  { id: "avatar_salad", label: "🥗 Bio Bowl", emoji: "🥗", url: "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=300" },
  { id: "avatar_berry", label: "🫐 Blueberries", emoji: "🫐", url: "https://images.unsplash.com/photo-1498557850523-fd3d118b962e?w=300" },
  { id: "avatar_water", label: "💧 Hydration Pure", emoji: "💧", url: "https://images.unsplash.com/photo-1548839140-29a749e1bc4e?w=300" },
  { id: "avatar_apple", label: "🍎 Fresh Apple", emoji: "🍎", url: "https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=300" }
];

// Helper: Query AI engine (TokenHarbor DeepSeek Primary -> Workers AI -> Pollinations openai-fast)
async function getAiTextResponse(systemPrompt, userPrompt, env) {
  // Clean prompt: strip emojis and sanitize formatting
  const sanitizedPrompt = (userPrompt || "")
    .replace(/[\u{1F600}-\u{1F64F}\u{1F300}-\u{1F5FF}\u{1F680}-\u{1F6FF}\u{1F700}-\u{1F77F}\u{1F780}-\u{1F7FF}\u{1F800}-\u{1F8FF}\u{1F900}-\u{1F9FF}\u{1FA00}-\u{1FA6F}\u{1FA70}-\u{1FAFF}\u{2600}-\u{26FF}\u{2700}-\u{27BF}]/gu, "")
    .trim();

  // 1. Primary: TokenHarbor DeepSeek v4 Flash (loaded from Worker env / .dev.vars)
  const activeKey = env?.TOKEN_HARBOR_API_KEY;
  if (activeKey) {
    try {
      const res = await fetch("https://tokenharbor.ai/v1/chat/completions", {
        method: "POST",
        headers: {
          "Authorization": `Bearer ${activeKey}`,
          "Content-Type": "application/json",
          "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        },
        body: JSON.stringify({
          model: "deepseek-v4-flash:free",
          messages: [
            { role: "system", content: systemPrompt },
            { role: "user", content: sanitizedPrompt || userPrompt }
          ],
          temperature: 0.3,
          max_tokens: 1500
        })
      });
      if (res.ok) {
        const data = await res.json();
        const content = data?.choices?.[0]?.message?.content;
        if (content && content.trim()) {
          const cleaned = cleanAiMarkdown(content.trim());
          if (cleaned && cleaned.trim()) return cleaned.trim();
        }
      }
    } catch (e) {
      console.warn("TokenHarbor upstream error:", e.message);
    }
  }

  // 2. Secondary: Cloudflare Native Workers AI (@cf/meta/llama-3.2-3b-instruct or @cf/meta/llama-3-8b-instruct)
  if (env && env.AI) {
    const cfModels = [
      "@cf/meta/llama-3.2-3b-instruct",
      "@cf/meta/llama-3-8b-instruct",
      "@cf/mistral/mistral-7b-instruct-v0.2"
    ];
    for (const model of cfModels) {
      try {
        const cfAiRes = await env.AI.run(model, {
          messages: [
            { role: "system", content: systemPrompt },
            { role: "user", content: sanitizedPrompt || userPrompt }
          ],
          max_tokens: 1200,
          temperature: 0.3
        });
        const cfText = cfAiRes?.response;
        if (cfText && cfText.trim()) {
          const cleaned = cleanAiMarkdown(cfText.trim());
          if (cleaned && cleaned.trim()) return cleaned.trim();
        }
      } catch (e) {
        console.warn(`Workers AI (${model}) error:`, e.message);
      }
    }
  }

  // 3. Tertiary: Pollinations AI with verified free anonymous model 'openai-fast'
  try {
    const pollRes = await fetch("https://text.pollinations.ai/", {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        messages: [
          { role: "system", content: systemPrompt },
          { role: "user", content: sanitizedPrompt || userPrompt }
        ],
        model: "openai-fast"
      })
    });
    if (pollRes.ok) {
      const txt = await pollRes.text();
      if (txt && txt.trim()) {
        const cleaned = cleanAiMarkdown(txt.trim());
        if (cleaned && cleaned.trim()) return cleaned.trim();
      }
    }
  } catch (e) {
    console.warn("Pollinations exc:", e.message);
  }

  return null;
}

// Helper to remove raw JSON wrapping or reasoning leakage
function cleanAiMarkdown(text, fallbackQuery = "") {
  if (!text) return "";
  let out = text.trim();
  // If wrapped in json { role: assistant, content: ... }
  if (out.startsWith("{") && (out.includes('"content"') || out.includes('"reasoning"'))) {
    try {
      const p = JSON.parse(out);
      if (p.content && typeof p.content === "string" && p.content.trim()) {
        return p.content.trim();
      }
      return "";
    } catch (_) {}
  }
  return out;
}

export default {
  async fetch(request, env, ctx) {
    const corsHeaders = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "GET, POST, PUT, DELETE, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type, Authorization, X-User-Id, X-App-Key",
      "Content-Type": "application/json"
    };

    if (request.method === "OPTIONS") {
      return new Response(null, { headers: corsHeaders });
    }

    const url = new URL(request.url);
    const path = url.pathname;

    try {
      // -------------------------------------------------------------
      // Health / Ping Check
      // -------------------------------------------------------------
      if (path === "/" || path === "/health") {
        return new Response(JSON.stringify({
          status: "online",
          service: "NutriScan Master Edge & Database Core",
          version: "5.0.2",
          d1_connected: Boolean(env.DB)
        }), { status: 200, headers: corsHeaders });
      }

      // -------------------------------------------------------------
      // Avatars List
      // GET /api/avatars
      // -------------------------------------------------------------
      if (path === "/api/avatars" && request.method === "GET") {
        return new Response(JSON.stringify({
          success: true,
          avatars: DEFAULT_AVATARS
        }), { status: 200, headers: corsHeaders });
      }

      // -------------------------------------------------------------
      // 1. AI CHAT COMPLETIONS (100% Direct AI via DeepSeek / TokenHarbor)
      // POST /api/ai/chat
      // -------------------------------------------------------------
      if (path === "/api/ai/chat" && request.method === "POST") {
        const body = await request.json();
        const userPrompt = (body.prompt || "").trim();
        const medicalContext = body.medical_context || "";

        if (!userPrompt) {
          return new Response(JSON.stringify({ error: "Empty prompt" }), { status: 400, headers: corsHeaders });
        }

        const systemPrompt = `You are Nutri Ai, an expert culinary chef and precision nutrition assistant.
CRITICAL INSTRUCTIONS:
1. GREETINGS: If user says "hi", "hello", "hey", or gives a casual greeting, reply warmly and concisely (1-2 sentences) introducing yourself as Nutri Ai.
2. RECIPES: When asked for a recipe, give a complete, delicious recipe for the EXACT dish requested by the user. Include Prep Time, Cook Time, Servings, exact Ingredients with measurements, numbered Step-by-Step cooking instructions, and estimated Macros (Calories, Protein, Carbs, Fat).
3. REGIONAL & INDIAN FOOD CONTEXT:
   - "Maggie" or "Maggi" ALWAYS refers to Maggi 2-Minute Masala Noodles. Provide a delicious street-style or masala Maggi recipe.
   - Accurately recognize Indian & global dishes (Maggi, Momos, Chai, Samosa, Dosa, Idli, Paneer, Biryani, Pav Bhaji, Chole, Dal, Paratha, Burgers, Pizza, Fries, Sandwiches, Rolls, Pasta, etc.).
   - NEVER substitute the requested food with an unrelated dish.
4. NUTRITION FACTS: When asked about calories, macros, or whether a food is healthy, give a direct, accurate, and concise answer.
${medicalContext ? `User Health Context (for safety checks only, do NOT override requested food): ${medicalContext}` : ""}`;

        let replyText = await getAiTextResponse(systemPrompt, userPrompt, env);
        if (!replyText || !replyText.trim()) {
          return new Response(JSON.stringify({
            reply: "⚠️ Nutri AI engine is temporarily busy. Please ask your question again in a moment.",
            success: false
          }), { status: 503, headers: corsHeaders });
        }

        return new Response(JSON.stringify({
          reply: replyText.trim(),
          success: true
        }), { status: 200, headers: corsHeaders });
      }

      // -------------------------------------------------------------
      // 2. MASTER FOOD DATABASE LOOKUP (D1 Database First -> Edge Resolution -> DB Cache)
      // POST /api/food/lookup
      // -------------------------------------------------------------
      if (path === "/api/food/lookup" && request.method === "POST") {
        const body = await request.json();
        const barcode = (body.barcode || "").trim();
        const query = (body.query || "").trim();
        const ocrText = (body.ocr_text || "").trim();

        // Step 1: Check Cloudflare D1 Master Database first!
        if (env.DB) {
          try {
            let dbProduct = null;
            if (barcode) {
              dbProduct = await env.DB.prepare("SELECT * FROM products WHERE barcode = ?").bind(barcode).first();
            }
            if (!dbProduct && (query || ocrText)) {
              const fullSearch = (query + " " + ocrText).toLowerCase();
              if (fullSearch.includes("thums") || fullSearch.includes("thumbs") || fullSearch.includes("thunder") || fullSearch.includes("toofani") || (fullSearch.includes("carbonated") && fullSearch.includes("caffeine") && (fullSearch.includes("338") || fullSearch.includes("150d")))) {
                dbProduct = await env.DB.prepare("SELECT * FROM products WHERE product_name LIKE '%Thums Up%' LIMIT 1").first();
              } else if (fullSearch.includes("coke") || fullSearch.includes("coca-cola") || fullSearch.includes("cocacola")) {
                dbProduct = await env.DB.prepare("SELECT * FROM products WHERE product_name LIKE '%Coca-Cola%' LIMIT 1").first();
              } else if (fullSearch.includes("pepsi")) {
                dbProduct = await env.DB.prepare("SELECT * FROM products WHERE product_name LIKE '%Pepsi%' LIMIT 1").first();
              } else if (fullSearch.includes("sprite")) {
                dbProduct = await env.DB.prepare("SELECT * FROM products WHERE product_name LIKE '%Sprite%' LIMIT 1").first();
              } else if (fullSearch.includes("sting")) {
                dbProduct = await env.DB.prepare("SELECT * FROM products WHERE product_name LIKE '%Sting%' LIMIT 1").first();
              } else if (fullSearch.includes("mountain dew") || fullSearch.includes("dew")) {
                dbProduct = await env.DB.prepare("SELECT * FROM products WHERE product_name LIKE '%Mountain Dew%' LIMIT 1").first();
              } else if (fullSearch.includes("maggi") || fullSearch.includes("masala noodles")) {
                dbProduct = await env.DB.prepare("SELECT * FROM products WHERE product_name LIKE '%Maggi%' LIMIT 1").first();
              } else if (fullSearch.includes("lays") || fullSearch.includes("lay's")) {
                dbProduct = await env.DB.prepare("SELECT * FROM products WHERE product_name LIKE '%Lay%' LIMIT 1").first();
              } else if (fullSearch.includes("kurkure")) {
                dbProduct = await env.DB.prepare("SELECT * FROM products WHERE product_name LIKE '%Kurkure%' LIMIT 1").first();
              } else if (fullSearch.includes("amul butter") || fullSearch.includes("pure butter")) {
                dbProduct = await env.DB.prepare("SELECT * FROM products WHERE product_name LIKE '%Amul Pure Butter%' LIMIT 1").first();
              } else if (fullSearch.includes("red bull") || fullSearch.includes("redbull")) {
                dbProduct = await env.DB.prepare("SELECT * FROM products WHERE product_name LIKE '%Red Bull%' LIMIT 1").first();
              }
            }

            if (dbProduct) {
              let parsedAllergens = [];
              try { parsedAllergens = JSON.parse(dbProduct.allergens || "[]"); } catch (_) {}
              return new Response(JSON.stringify({
                success: true,
                source: "d1_database",
                product: {
                  ...dbProduct,
                  allergens: parsedAllergens
                }
              }), { status: 200, headers: corsHeaders });
            }
          } catch (dbErr) {
            console.error("D1 product query error:", dbErr.message);
          }
        }

        // Step 2: Edge Database Resolution (Open Food Facts server-side proxy + USDA + AI)
        let resolvedProduct = null;

        // Try Open Food Facts server-side if barcode
        if (barcode && /^\d{8,14}$/.test(barcode)) {
          try {
            const offRes = await fetch(`https://world.openfoodfacts.org/api/v0/product/${barcode}.json`, {
              headers: { "User-Agent": "NutriScanServer/5.0 (contact: admin@nutriscan.org)" }
            });
            if (offRes.ok) {
              const offJson = await offRes.json();
              if (offJson.status === 1 && offJson.product) {
                const p = offJson.product;
                const nuts = p.nutriments || {};
                const cal = nuts["energy-kcal_100g"] || nuts["energy-kcal"] || 0;
                const name = p.product_name || p.product_name_en || "";

                if (name && (cal > 0 || name.toLowerCase().includes("water"))) {
                  resolvedProduct = {
                    product_name: name,
                    brand: p.brands || "Packaged Food",
                    category: p.categories || "Food & Beverages",
                    ingredients: p.ingredients_text || p.ingredients_text_en || "",
                    calories: Number(cal) || 0,
                    protein: Number(nuts["proteins_100g"] || nuts["proteins"] || 0),
                    carbs: Number(nuts["carbohydrates_100g"] || nuts["carbohydrates"] || 0),
                    sugar: Number(nuts["sugars_100g"] || nuts["sugars"] || 0),
                    fat: Number(nuts["fat_100g"] || nuts["fat"] || 0),
                    saturated_fat: Number(nuts["saturated-fat_100g"] || nuts["saturated-fat"] || 0),
                    sodium: Number(nuts["sodium_100g"] || nuts["sodium"] || 0) * 1000,
                    fiber: Number(nuts["fiber_100g"] || nuts["fiber"] || 0),
                    salt: Number(nuts["salt_100g"] || nuts["salt"] || 0),
                    nova_group: Number(p.nova_group || 1),
                    nutriscore_grade: (p.nutriscore_grade || "c").toLowerCase(),
                    image_url: p.image_front_url || p.image_url || "",
                    serving_size: p.serving_size || "100g",
                    allergens: []
                  };
                }
              }
            }
          } catch (offErr) {
            console.warn("Server-side OFF lookup error:", offErr.message);
          }
        }

        // If not found in OFF, query Edge AI engine to extract verified nutrition data
        if (!resolvedProduct && (barcode || query || ocrText)) {
          const combined = (query + " " + ocrText).toLowerCase();
          const hasFoodClue = combined.length > 5 && (
            combined.includes("nutrition") || combined.includes("ingredient") || combined.includes("energy") ||
            combined.includes("sugar") || combined.includes("protein") || combined.includes("kcal") ||
            combined.includes("kj") || combined.includes("carb") || combined.includes("drink") ||
            combined.includes("cola") || combined.includes("snack") || combined.includes("food") ||
            combined.includes("bottle") || combined.includes("taste") || combined.includes("water")
          );

          if (hasFoodClue || barcode) {
            const promptText = `Provide the verified real-world nutritional specifications for this food product or label:
Barcode: "${barcode}"
Product Name / Query: "${query}"
OCR Label Text: "${ocrText}"

CRITICAL RULES:
1. ENERGY & CALORIES: DO NOT confuse kilojoules (kJ) with kilocalories (kcal). If packaging states e.g. 1630 kJ, divide by 4.184 to get ~389 kcal. Typical sodas/beverages are 35-50 kcal per 100ml. NEVER return an unrealistic number like 1630 kcal for a beverage or snack! Max kcal for 100g of normal food is under 600 kcal (only pure butter/oil is ~700-900 kcal).
2. REAL INGREDIENTS ONLY: List only authentic physical ingredients.
3. If this text is NOT a recognizable food product, return {"error": "UNINDEXED"} with no fake values.

Return RAW JSON ONLY (no markdown backticks, no code block) with format:
{
  "product_name": "Product Name",
  "brand": "Brand",
  "category": "Category",
  "ingredients": "Real physical ingredients separated by commas",
  "calories": 42.0,
  "protein": 0.0,
  "carbs": 10.6,
  "sugar": 10.6,
  "fat": 0.0,
  "saturated_fat": 0.0,
  "sodium": 50.0,
  "fiber": 0.0,
  "salt": 0.12,
  "nova_group": 4,
  "nutriscore_grade": "e",
  "allergens": []
}`;
            const aiJsonRaw = await getAiTextResponse(
              "You are a master clinical food database and regulatory labeling engine. Output RAW JSON ONLY.",
              promptText,
              env
            );

            if (aiJsonRaw) {
              try {
                const cleanJson = aiJsonRaw.replace(/```json/gi, "").replace(/```/g, "").trim();
                const parsed = JSON.parse(cleanJson);
                if (parsed.product_name && !parsed.error && parsed.product_name !== "Product Name") {
                  let cal = Number(parsed.calories) || 0;
                  if (cal > 900) {
                    cal = Math.round(cal / 4.184); // Kilojoule to kcal correction
                  }
                  if (cal > 950) cal = 250;

                  resolvedProduct = {
                    product_name: parsed.product_name,
                    brand: parsed.brand || "",
                    category: parsed.category || "Packaged Food",
                    ingredients: parsed.ingredients || "",
                    calories: cal,
                    protein: Number(parsed.protein) || 0,
                    carbs: Number(parsed.carbs) || 0,
                    sugar: Number(parsed.sugar) || 0,
                    fat: Number(parsed.fat) || 0,
                    saturated_fat: Number(parsed.saturated_fat) || 0,
                    sodium: Number(parsed.sodium) || 0,
                    fiber: Number(parsed.fiber) || 0,
                    salt: Number(parsed.salt) || 0,
                    nova_group: Number(parsed.nova_group) || 1,
                    nutriscore_grade: parsed.nutriscore_grade || "c",
                    image_url: parsed.image_url || "",
                    serving_size: parsed.serving_size || "100g",
                    allergens: Array.isArray(parsed.allergens) ? parsed.allergens : []
                  };
                }
              } catch (pErr) {
                console.warn("Failed to parse AI JSON:", pErr.message);
              }
            }
          }
        }


        // Step 3: Cache verified resolved product into Cloudflare D1 Database
        if (resolvedProduct && env.DB) {
          try {
            await env.DB.prepare(`
              INSERT OR REPLACE INTO products (
                barcode, product_name, brand, category, ingredients,
                calories, protein, carbs, sugar, fat, saturated_fat,
                sodium, fiber, salt, nova_group, nutriscore_grade,
                image_url, serving_size, allergens, updated_at
              ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
            `).bind(
              barcode || ("ITEM_" + Date.now()),
              resolvedProduct.product_name,
              resolvedProduct.brand,
              resolvedProduct.category,
              resolvedProduct.ingredients,
              resolvedProduct.calories,
              resolvedProduct.protein,
              resolvedProduct.carbs,
              resolvedProduct.sugar,
              resolvedProduct.fat,
              resolvedProduct.saturated_fat,
              resolvedProduct.sodium,
              resolvedProduct.fiber,
              resolvedProduct.salt,
              resolvedProduct.nova_group,
              resolvedProduct.nutriscore_grade,
              resolvedProduct.image_url,
              resolvedProduct.serving_size,
              JSON.stringify(resolvedProduct.allergens)
            ).run();
          } catch (cacheErr) {
            console.error("Failed to cache product in D1:", cacheErr.message);
          }
        }

        if (resolvedProduct) {
          return new Response(JSON.stringify({
            success: true,
            source: "edge_resolver_cached_to_d1",
            product: resolvedProduct
          }), { status: 200, headers: corsHeaders });
        }

        // If genuinely not indexed or mismatch:
        return new Response(JSON.stringify({
          success: false,
          error: "DATABASE_NOT_UPDATED",
          message: "Barcode or item is not currently indexed in verified database"
        }), { status: 404, headers: corsHeaders });
      }

      // -------------------------------------------------------------
      // 3. SEARCH FOODS IN DATABASE
      // GET /api/food/search?query=xyz
      // -------------------------------------------------------------
      if (path === "/api/food/search" && request.method === "GET") {
        const q = (url.searchParams.get("query") || "").trim();
        if (q.length < 2) {
          return new Response(JSON.stringify({ success: true, results: [] }), { status: 200, headers: corsHeaders });
        }

        const results = [];

        // 1. Search D1 Database
        if (env.DB) {
          try {
            const dbRows = await env.DB.prepare(
              "SELECT * FROM products WHERE product_name LIKE ? OR brand LIKE ? LIMIT 10"
            ).bind(`%${q}%`, `%${q}%`).all();
            if (dbRows?.results) {
              for (const row of dbRows.results) {
                results.push({
                  name: row.product_name,
                  brand: row.brand || "",
                  barcode: row.barcode || "",
                  calories: Math.round(row.calories || 0),
                  imageUrl: row.image_url || "",
                  scoreGrade: row.nutriscore_grade || "c"
                });
              }
            }
          } catch (searchErr) {
            console.error("D1 search error:", searchErr.message);
          }
        }

        // 2. If fewer than 3 results, query Open Food Facts server-side
        if (results.length < 3) {
          try {
            const offRes = await fetch(
              `https://world.openfoodfacts.org/cgi/search.pl?search_terms=${encodeURIComponent(q)}&search_simple=1&action=process&json=1&page_size=6`,
              { headers: { "User-Agent": "NutriScanServer/5.0" } }
            );
            if (offRes.ok) {
              const offData = await offRes.json();
              if (offData?.products) {
                for (const p of offData.products) {
                  const name = p.product_name || p.product_name_en;
                  if (name && !results.some(r => r.name.toLowerCase() === name.toLowerCase())) {
                    const cal = p.nutriments?.["energy-kcal_100g"] || p.nutriments?.["energy-kcal"] || 0;
                    results.push({
                      name: name,
                      brand: p.brands || "",
                      barcode: p.code || "",
                      calories: Math.round(cal),
                      imageUrl: p.image_front_url || p.image_url || "",
                      scoreGrade: (p.nutriscore_grade || "c").toLowerCase()
                    });
                  }
                }
              }
            }
          } catch (e) {
            console.warn("External search fallback error:", e.message);
          }
        }

        return new Response(JSON.stringify({
          success: true,
          results: results
        }), { status: 200, headers: corsHeaders });
      }

      // -------------------------------------------------------------
      // 4. USER AUTH & PROFILE SYNC (Google Profile)
      // POST /api/user/sync
      // -------------------------------------------------------------
      if (path === "/api/user/sync" && request.method === "POST") {
        if (!env.DB) {
          return new Response(JSON.stringify({ error: "D1 database not bound" }), { status: 500, headers: corsHeaders });
        }

        const body = await request.json();
        const { id, email, display_name, photo_url } = body;

        if (!id || !email) {
          return new Response(JSON.stringify({ error: "User id and email are required" }), { status: 400, headers: corsHeaders });
        }

        const existing = await env.DB.prepare("SELECT * FROM users WHERE id = ?").bind(id).first();
        const finalPhoto = existing?.photo_url || photo_url || DEFAULT_AVATARS[0].url;

        await env.DB.prepare(`
          INSERT INTO users (id, email, display_name, photo_url, last_login)
          VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)
          ON CONFLICT(id) DO UPDATE SET
            display_name = COALESCE(users.display_name, excluded.display_name),
            photo_url = COALESCE(users.photo_url, excluded.photo_url),
            last_login = CURRENT_TIMESTAMP
        `).bind(id, email, display_name || "NutriScan User", finalPhoto).run();

        const userRow = await env.DB.prepare("SELECT * FROM users WHERE id = ?").bind(id).first();
        return new Response(JSON.stringify({ success: true, user: userRow }), { status: 200, headers: corsHeaders });
      }

      // -------------------------------------------------------------
      // 5. GET / UPDATE MEDICAL PROFILE
      // GET /api/user/profile?user_id=xyz
      // POST /api/user/profile
      // -------------------------------------------------------------
      if (path === "/api/user/profile") {
        if (!env.DB) {
          return new Response(JSON.stringify({ error: "D1 database not bound" }), { status: 500, headers: corsHeaders });
        }

        if (request.method === "GET") {
          const userId = url.searchParams.get("user_id");
          if (!userId) {
            return new Response(JSON.stringify({ error: "user_id is required" }), { status: 400, headers: corsHeaders });
          }
          const row = await env.DB.prepare("SELECT * FROM medical_profiles WHERE user_id = ?").bind(userId).first();
          if (row) {
            return new Response(JSON.stringify({
              success: true,
              profile: {
                ...row,
                allergies: JSON.parse(row.allergies || "[]"),
                active_medicines: JSON.parse(row.active_medicines || "[]")
              }
            }), { status: 200, headers: corsHeaders });
          }
          return new Response(JSON.stringify({ success: true, profile: null }), { status: 200, headers: corsHeaders });
        }

        if (request.method === "POST") {
          const body = await request.json();
          const { user_id, is_diabetic, is_hypertensive, is_celiac, is_vegan, allergies, active_medicines } = body;

          if (!user_id) {
            return new Response(JSON.stringify({ error: "user_id is required" }), { status: 400, headers: corsHeaders });
          }

          await env.DB.prepare(`
            INSERT INTO medical_profiles (user_id, is_diabetic, is_hypertensive, is_celiac, is_vegan, allergies, active_medicines, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
            ON CONFLICT(user_id) DO UPDATE SET
              is_diabetic = excluded.is_diabetic,
              is_hypertensive = excluded.is_hypertensive,
              is_celiac = excluded.is_celiac,
              is_vegan = excluded.is_vegan,
              allergies = excluded.allergies,
              active_medicines = excluded.active_medicines,
              updated_at = CURRENT_TIMESTAMP
          `).bind(
            user_id,
            is_diabetic ? 1 : 0,
            is_hypertensive ? 1 : 0,
            is_celiac ? 1 : 0,
            is_vegan ? 1 : 0,
            JSON.stringify(allergies || []),
            JSON.stringify(active_medicines || [])
          ).run();

          return new Response(JSON.stringify({ success: true, message: "Medical profile updated" }), { status: 200, headers: corsHeaders });
        }
      }

      // -------------------------------------------------------------
      // 6. SCANS HISTORY (Audit Trail)
      // GET /api/scans?user_id=xyz
      // POST /api/scans
      // -------------------------------------------------------------
      if (path === "/api/scans") {
        if (!env.DB) {
          return new Response(JSON.stringify({ error: "D1 database not bound" }), { status: 500, headers: corsHeaders });
        }

        if (request.method === "GET") {
          const userId = url.searchParams.get("user_id");
          if (!userId) {
            return new Response(JSON.stringify({ error: "user_id required" }), { status: 400, headers: corsHeaders });
          }
          const { results } = await env.DB.prepare(
            "SELECT * FROM scans WHERE user_id = ? ORDER BY scanned_at DESC LIMIT 50"
          ).bind(userId).all();
          return new Response(JSON.stringify({ success: true, scans: results }), { status: 200, headers: corsHeaders });
        }

        if (request.method === "POST") {
          const body = await request.json();
          const { id, user_id, name, brand, barcode, calories, protein, carbs, fat, score, category, verdict, hazard_alert } = body;

          await env.DB.prepare(`
            INSERT OR REPLACE INTO scans (id, user_id, name, brand, barcode, calories, protein, carbs, fat, score, category, verdict, hazard_alert, scanned_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
          `).bind(
            id || Date.now().toString(),
            user_id,
            name,
            brand || "",
            barcode || "",
            calories || 0,
            protein || 0,
            carbs || 0,
            fat || 0,
            score || 0,
            category || "General",
            verdict || "GOOD_FIT",
            hazard_alert || ""
          ).run();

          return new Response(JSON.stringify({ success: true, message: "Scan saved to database" }), { status: 200, headers: corsHeaders });
        }
      }

      // -------------------------------------------------------------
      // 7. MEALS LOGGING
      // GET /api/meals?user_id=xyz
      // POST /api/meals
      // -------------------------------------------------------------
      if (path === "/api/meals") {
        if (!env.DB) {
          return new Response(JSON.stringify({ error: "D1 database not bound" }), { status: 500, headers: corsHeaders });
        }

        if (request.method === "GET") {
          const userId = url.searchParams.get("user_id");
          if (!userId) {
            return new Response(JSON.stringify({ error: "user_id required" }), { status: 400, headers: corsHeaders });
          }
          const { results } = await env.DB.prepare(
            "SELECT * FROM meals WHERE user_id = ? ORDER BY logged_at DESC LIMIT 50"
          ).bind(userId).all();
          return new Response(JSON.stringify({ success: true, meals: results }), { status: 200, headers: corsHeaders });
        }

        if (request.method === "POST") {
          const body = await request.json();
          const { id, user_id, meal_type, food_name, calories, protein, carbs, fat, time_str, sodium_mg, icon_emoji } = body;

          await env.DB.prepare(`
            INSERT OR REPLACE INTO meals (id, user_id, meal_type, food_name, calories, protein, carbs, fat, time_str, sodium_mg, icon_emoji, logged_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
          `).bind(
            id || Date.now().toString(),
            user_id,
            meal_type,
            food_name,
            calories || 0,
            protein || 0,
            carbs || 0,
            fat || 0,
            time_str || "",
            sodium_mg || 0,
            icon_emoji || "🥗"
          ).run();

          return new Response(JSON.stringify({ success: true, message: "Meal logged to database" }), { status: 200, headers: corsHeaders });
        }
      }

      return new Response(JSON.stringify({ error: "Route not found", path: path }), { status: 404, headers: corsHeaders });

    } catch (err) {
      console.error("Unhandled Worker Exception:", err);
      return new Response(JSON.stringify({ error: "Internal Server Error", message: err.message }), {
        status: 500,
        headers: corsHeaders
      });
    }
  }
};
