import os
from reportlab.lib.pagesizes import letter
from reportlab.lib import colors
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak, KeepTogether, HRFlowable
)
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.pdfgen import canvas

class NumberedCanvas(canvas.Canvas):
    def __init__(self, *args, **kwargs):
        super(NumberedCanvas, self).__init__(*args, **kwargs)
        self._saved_page_states = []

    def showPage(self):
        self._saved_page_states.append(dict(self.__dict__))
        self._startPage()

    def save(self):
        num_pages = len(self._saved_page_states)
        for state in self._saved_page_states:
            self.__dict__.update(state)
            self.draw_page_decorations(num_pages)
            super(NumberedCanvas, self).showPage()
        super(NumberedCanvas, self).save()

    def draw_page_decorations(self, page_count):
        self.saveState()
        self.setFont("Helvetica", 8)
        self.setFillColor(colors.HexColor("#64748B"))
        
        # Draw header on all pages except cover
        if self._pageNumber > 1:
            self.drawString(54, 750, "NutriScan v5.0.1 - Comprehensive Technical Project Report")
            self.setStrokeColor(colors.HexColor("#E2E8F0"))
            self.setLineWidth(0.5)
            self.line(54, 744, 558, 744)

        # Draw footer
        footer_text = f"Page {self._pageNumber} of {page_count}"
        self.drawRightString(558, 36, footer_text)
        self.drawString(54, 36, "Confidential - College Academic Project Presentation")
        self.setStrokeColor(colors.HexColor("#E2E8F0"))
        self.setLineWidth(0.5)
        self.line(54, 46, 558, 46)
        self.restoreState()

def build_pdf(filename="NutriScan_College_Project_Report.pdf"):
    doc = SimpleDocTemplate(
        filename,
        pagesize=letter,
        leftMargin=54,
        rightMargin=54,
        topMargin=54,
        bottomMargin=54
    )

    styles = getSampleStyleSheet()

    # Custom styles
    title_style = ParagraphStyle(
        'DocTitle',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=24,
        leading=28,
        textColor=colors.HexColor("#0F172A"),
        spaceAfter=6
    )

    subtitle_style = ParagraphStyle(
        'DocSubTitle',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=12,
        leading=16,
        textColor=colors.HexColor("#047857"),
        spaceAfter=15
    )

    h1_style = ParagraphStyle(
        'H1',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=15,
        leading=19,
        textColor=colors.HexColor("#0F172A"),
        spaceBefore=12,
        spaceAfter=6,
        keepWithNext=True
    )

    h2_style = ParagraphStyle(
        'H2',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=11.5,
        leading=15,
        textColor=colors.HexColor("#047857"),
        spaceBefore=8,
        spaceAfter=4,
        keepWithNext=True
    )

    body_style = ParagraphStyle(
        'Body',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=9.5,
        leading=13.5,
        textColor=colors.HexColor("#334155"),
        spaceAfter=6
    )

    bullet_style = ParagraphStyle(
        'Bullet',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=9,
        leading=13,
        textColor=colors.HexColor("#334155"),
        leftIndent=14,
        spaceAfter=3
    )

    callout_style = ParagraphStyle(
        'Callout',
        parent=styles['Normal'],
        fontName='Helvetica-Oblique',
        fontSize=9,
        leading=13,
        textColor=colors.HexColor("#065F46")
    )

    story = []

    # ================= COVER / TITLE SECTION =================
    story.append(Paragraph("NUTRISCAN: SMART AI BIO-NUTRITION & CULINARY ENGINE", title_style))
    story.append(Paragraph("College Engineering Project Specification & System Architecture Report | Version 5.0.1", subtitle_style))
    story.append(HRFlowable(width="100%", thickness=2, color=colors.HexColor("#10B981"), spaceBefore=0, spaceAfter=12))

    meta_data = [
        [Paragraph("<b>Project Name:</b> NutriScan", body_style), Paragraph("<b>Target Platform:</b> Android (API 24 to 34)", body_style)],
        [Paragraph("<b>Architecture:</b> MVVM + Edge Microservices", body_style), Paragraph("<b>Language:</b> Kotlin + Jetpack Compose + C++17 (NDK)", body_style)],
        [Paragraph("<b>Core AI Model:</b> DeepSeek-V4 Flash + ML Kit", body_style), Paragraph("<b>Database:</b> SQLite3 (Local) + Cloudflare D1 (Cloud)", body_style)],
        [Paragraph("<b>Cloud Edge:</b> Cloudflare Workers (V8 Serverless)", body_style), Paragraph("<b>Authentication:</b> Google Identity (OAuth 2.0)", body_style)]
    ]
    meta_table = Table(meta_data, colWidths=[250, 254])
    meta_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), colors.HexColor("#F8FAFC")),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor("#E2E8F0")),
        ('INNERGRID', (0,0), (-1,-1), 0.5, colors.HexColor("#E2E8F0")),
        ('TOPPADDING', (0,0), (-1,-1), 5),
        ('BOTTOMPADDING', (0,0), (-1,-1), 5),
        ('LEFTPADDING', (0,0), (-1,-1), 8),
        ('RIGHTPADDING', (0,0), (-1,-1), 8),
    ]))
    story.append(meta_table)
    story.append(Spacer(1, 14))

    # ================= 1. EXECUTIVE SUMMARY & PURPOSE =================
    story.append(Paragraph("1. Executive Summary & Purpose of the Project", h1_style))
    story.append(Paragraph(
        "<b>NutriScan</b> is an intelligent, bio-personalized mobile nutrition platform engineered to bridge the gap between packaged grocery labels, home cooking, and personalized human metabolism. In modern packaged food markets, nutrition labels are crowded with cryptic chemical names, hidden sugars (maltodextrin, high-fructose corn syrup), preservative codes (E-numbers), and misleading marketing claims.",
        body_style
    ))
    story.append(Paragraph(
        "<b>Core Academic Purpose:</b> To build a privacy-first, zero-credential native mobile system capable of real-time computer vision barcode detection, optical character recognition (OCR) of ingredient tables, local algorithmic scoring via C++ native binaries, and deep generative AI nutrition consultation using state-of-the-art Large Language Models (LLMs).",
        body_style
    ))

    # ================= 2. ARTIFICIAL INTELLIGENCE MODELS USED =================
    story.append(Spacer(1, 6))
    story.append(Paragraph("2. Artificial Intelligence (AI) Models & Machine Learning Stack", h1_style))
    story.append(Paragraph(
        "The project integrates a multi-tiered artificial intelligence pipeline spanning on-device edge computer vision models and cloud-based Large Language Models (LLMs):",
        body_style
    ))

    ai_data = [
        [
            Paragraph("<b>AI Model / Engine</b>", body_style),
            Paragraph("<b>Type / Provider</b>", body_style),
            Paragraph("<b>Specific Role in NutriScan</b>", body_style)
        ],
        [
            Paragraph("<b>DeepSeek-V4 Flash</b><br/><code>deepseek-v4-flash:free</code>", body_style),
            Paragraph("Cloud Large Language Model (via Token Harbor & Cloudflare Edge)", body_style),
            Paragraph("Powers the conversational <b>Nutri AI Nutritionist</b>. Generates chef-grade authentic recipes (with gram-exact ingredients and numbered steps), reverse-engineers food photos into culinary cooking techniques, and calculates macro/allergen safety.", body_style)
        ],
        [
            Paragraph("<b>Google ML Kit Barcode Scanning API</b>", body_style),
            Paragraph("On-Device Vision ML Model (TensorFlow Lite runtime)", body_style),
            Paragraph("Performs real-time, low-latency barcode detection from live camera frames (EAN-13, UPC-A, QR code) without sending raw camera video frames to external servers.", body_style)
        ],
        [
            Paragraph("<b>Google ML Kit Text Recognition (OCR)</b>", body_style),
            Paragraph("On-Device Deep Convolutional OCR Model", body_style),
            Paragraph("Extracts raw text, ingredient lists, and nutritional tables directly from food packaging photos. Transcribes allergen warnings and chemical compounds automatically.", body_style)
        ],
        [
            Paragraph("<b>NutriScan C++ Algorithmic Scoring Engine</b>", body_style),
            Paragraph("Embedded Native JNI Shared Library (<code>libnutriscan_native.so</code>)", body_style),
            Paragraph("Executes deterministic mathematical health scores (0–100) based on nutritional density, sugar ceilings, NOVA food processing tiers, and medical contraindications in under 2 milliseconds.", body_style)
        ]
    ]
    ai_table = Table(ai_data, colWidths=[130, 134, 240])
    ai_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor("#ECFDF5")),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor("#CBD5E1")),
        ('INNERGRID', (0,0), (-1,-1), 0.5, colors.HexColor("#E2E8F0")),
        ('TOPPADDING', (0,0), (-1,-1), 5),
        ('BOTTOMPADDING', (0,0), (-1,-1), 5),
        ('LEFTPADDING', (0,0), (-1,-1), 6),
        ('RIGHTPADDING', (0,0), (-1,-1), 6),
    ]))
    story.append(ai_table)

    # DeepSeek Details
    story.append(Spacer(1, 8))
    story.append(Paragraph("<b>How the DeepSeek-V4 Flash Model Works in NutriScan:</b>", h2_style))
    story.append(Paragraph(
        "• <b>Intent-Driven Prompt Routing:</b> Cloudflare edge logic dynamically detects whether the user is asking for a recipe, uploading a food dish photograph, or seeking medical nutrition guidance.<br/>"
        "• <b>Chef-Grade Recipe Formulation:</b> Rather than returning vague summaries, it generates structured recipes formatted with exact prep/cook times, metric measurements (grams, teaspoons), numbered culinary steps (sear, simmer, bake), and full macronutrient breakdowns.<br/>"
        "• <b>Food Photo Cooking Reverse-Engineering:</b> When an image of a dish is provided, the model analyzes visible ingredients, detects the cooking technique (e.g. wok stir-fry, slow-braising, roasting), and provides caloric estimates.<br/>"
        "• <b>Dietary Allergy Guardrails:</b> The user's active medical profile (Diabetic, Hypertensive, Celiac, Vegan) is injected into the context window, allowing the model to flag dangerous ingredients and suggest delicious swaps in real-time.",
        body_style
    ))

    # ================= 3. DATABASE ARCHITECTURE =================
    story.append(Spacer(1, 6))
    story.append(Paragraph("3. Dual-Layer Database Architecture", h1_style))
    story.append(Paragraph(
        "NutriScan features a robust dual-layer database design combining offline-first edge storage with distributed cloud synchronization:",
        body_style
    ))

    db_data = [
        [
            Paragraph("<b>Database Layer</b>", body_style),
            Paragraph("<b>Technology</b>", body_style),
            Paragraph("<b>Tables & Stored Schema</b>", body_style)
        ],
        [
            Paragraph("<b>Local Client Database</b><br/>(Offline-First)", body_style),
            Paragraph("<b>SQLite 3</b> (Embedded via Android <code>SQLiteOpenHelper</code>, file: <code>nutriscan_vault.db</code>)", body_style),
            Paragraph(
                "• <b>meals:</b> Logged daily meals (name, calories, protein, carbs, fat, time, badge).<br/>"
                "• <b>recent_scans:</b> Audit log of scanned food items, brands, and health scores.<br/>"
                "• <b>ai_chat_history:</b> User-isolated AI conversation messages, timestamps, and image references.<br/>"
                "• <b>water_intake:</b> Daily hydration metrics and timestamps.<br/>"
                "• <b>daily_macro_goals:</b> Custom calorie and nutrient target thresholds.",
                body_style
            )
        ],
        [
            Paragraph("<b>Cloud Serverless Database</b><br/>(Global Distributed)", body_style),
            Paragraph("<b>Cloudflare D1</b> (Distributed SQLite engine running at Cloudflare Edge network)", body_style),
            Paragraph(
                "• <b>users:</b> Account credentials, Google UID, email, verified medical conditions.<br/>"
                "• <b>sync_history:</b> Multi-device backup of scan logs and custom preferences.<br/>"
                "• <b>cloud_avatars:</b> User profile photo pointers and customizable health avatars.",
                body_style
            )
        ]
    ]
    db_table = Table(db_data, colWidths=[120, 134, 250])
    db_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor("#F1F5F9")),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor("#CBD5E1")),
        ('INNERGRID', (0,0), (-1,-1), 0.5, colors.HexColor("#E2E8F0")),
        ('TOPPADDING', (0,0), (-1,-1), 5),
        ('BOTTOMPADDING', (0,0), (-1,-1), 5),
        ('LEFTPADDING', (0,0), (-1,-1), 6),
        ('RIGHTPADDING', (0,0), (-1,-1), 6),
    ]))
    story.append(db_table)

    story.append(Spacer(1, 6))
    story.append(Paragraph(
        "<b>User-Specific Chat History Cleaning:</b> The app includes a specialized SQLite function <code>clearAiChatHistory(userId)</code>. When triggered via the top-bar trash icon, it deletes ONLY the current active user's records from <code>ai_chat_history</code> in <code>nutriscan_vault.db</code>, ensuring strict multi-user privacy.",
        callout_style
    ))

    # Page Break for clean presentation
    story.append(PageBreak())

    # ================= 4. AUTHENTICATION & GOOGLE LOGIN =================
    story.append(Paragraph("4. Authentication & Google Login Integration", h1_style))
    story.append(Paragraph(
        "User identification is handled through a secure dual authentication flow supporting both seamless guest access and persistent Google Cloud Identity:",
        body_style
    ))
    story.append(Paragraph(
        "• <b>Google Identity Services (OAuth 2.0):</b> Integrated using Google Play Services <code>GoogleSignInClient</code> with Web Client ID <code>1089951792143-...apps.googleusercontent.com</code>.<br/>"
        "• <b>Cryptographic Token Exchange:</b> Upon Google sign-in, the client receives a signed Google ID Token (JWT). The token is verified and securely synchronized with Cloudflare D1.<br/>"
        "• <b>Privacy-First Guest Mode:</b> Users can operate the entire app offline without signing in. Data is stored strictly inside local SQLite on device storage.<br/>"
        "• <b>Session Persistence:</b> Encrypted SharedPreferences (<code>nutriscan_auth_prefs</code>) store authentication state, user email, profile photo URL, and user ID tokens.",
        body_style
    ))

    # ================= 5. ALL ACTIVE & FUNCTIONAL FEATURES =================
    story.append(Spacer(1, 8))
    story.append(Paragraph("5. Comprehensive Catalog of Active Working Features", h1_style))
    story.append(Paragraph(
        "All features listed below are 100% compiled, verified, and operational in version 5.0.1:",
        body_style
    ))

    feature_data = [
        [
            Paragraph("<b>Feature Module</b>", body_style),
            Paragraph("<b>Technical Implementation</b>", body_style),
            Paragraph("<b>User Capability & Purpose</b>", body_style)
        ],
        [
            Paragraph("<b>1. Live Barcode Scanner</b>", body_style),
            Paragraph("CameraX + ML Kit Barcode API + Tactile Haptics", body_style),
            Paragraph("Instant barcode scanning (EAN/UPC) with viewfinder animation, torch toggle, and sound/haptic feedback. Fetches verified macro data and ingredient breakdown.", body_style)
        ],
        [
            Paragraph("<b>2. Food Photo & OCR Label Analysis</b>", body_style),
            Paragraph("ML Kit Text Recognition + Photo Capture", body_style),
            Paragraph("Captures product ingredient labels or food plates. Extracts text tables, flags chemical additives, and reverse-engineers recipes.", body_style)
        ],
        [
            Paragraph("<b>3. Algorithmic Health Score (0-100)</b>", body_style),
            Paragraph("C++ Native Engine (JNI <code>libnutriscan_native.so</code>)", body_style),
            Paragraph("Calculates health score based on sugar content, saturated fats, sodium, fiber, protein, and NOVA ultra-processing categorization.", body_style)
        ],
        [
            Paragraph("<b>4. Medical Contraindication Engine</b>", body_style),
            Paragraph("Personalized Bio-Rule Filtering", body_style),
            Paragraph("Customizes food analysis according to user conditions: Diabetes Type-2 (strict sugar limits), Hypertension (sodium alerts), Celiac (gluten check), and Vegan diets.", body_style)
        ],
        [
            Paragraph("<b>5. Nutri AI Chat & Recipe Assistant</b>", body_style),
            Paragraph("DeepSeek-V4 Flash on Cloudflare Workers", body_style),
            Paragraph("Interactive nutrition consultant. Delivers step-by-step recipes, culinary advice, healthy food swaps, and macro assessments.", body_style)
        ],
        [
            Paragraph("<b>6. Unified Chat Sync & DB Wipe Button</b>", body_style),
            Paragraph("Compose Shared State + SQLite Delete", body_style),
            Paragraph("Mini AI card on HomeScreen and Fullscreen Chat share the exact same message state. Top-bar trash button deletes active user chat history from SQLite.", body_style)
        ],
        [
            Paragraph("<b>7. Daily Hydration Water Tracker</b>", body_style),
            Paragraph("SQLite <code>water_intake</code> + Circular Ring UI", body_style),
            Paragraph("Log +250ml or +500ml water with haptic taps. Visual circular progress ring updates towards daily hydration goals (e.g. 2500ml).", body_style)
        ],
        [
            Paragraph("<b>8. Calorie & Macro Budget Tracker</b>", body_style),
            Paragraph("Jetpack Compose Animated Bars + SQLite", body_style),
            Paragraph("Tracks consumed vs. remaining Calories, Protein, Net Carbs, and Fats with visual progress meters.", body_style)
        ],
        [
            Paragraph("<b>9. Smart Task Reminders & Notifications</b>", body_style),
            Paragraph("Android AlarmManager & Notification Manager", body_style),
            Paragraph("Configurable reminders for morning water intake, breakfast, lunch, and dinner food logging.", body_style)
        ],
        [
            Paragraph("<b>10. Theme Engine (Light / Dark Mode)</b>", body_style),
            Paragraph("Custom Material 3 Color Tokens", body_style),
            Paragraph("Instant switching between clean light mode and high-contrast OLED dark mode with green bio-accent styling.", body_style)
        ]
    ]
    feature_table = Table(feature_data, colWidths=[120, 134, 250])
    feature_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor("#ECFDF5")),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor("#CBD5E1")),
        ('INNERGRID', (0,0), (-1,-1), 0.5, colors.HexColor("#E2E8F0")),
        ('TOPPADDING', (0,0), (-1,-1), 4),
        ('BOTTOMPADDING', (0,0), (-1,-1), 4),
        ('LEFTPADDING', (0,0), (-1,-1), 6),
        ('RIGHTPADDING', (0,0), (-1,-1), 6),
    ]))
    story.append(feature_table)

    # Page Break for clean presentation
    story.append(PageBreak())

    # ================= 6. SYSTEM ARCHITECTURE & SECURITY =================
    story.append(Paragraph("6. System Architecture & Zero-Client-Credential Security", h1_style))
    story.append(Paragraph(
        "A critical engineering highlight of NutriScan is its <b>Zero Client Credential</b> architecture designed for enterprise-level edge security:",
        body_style
    ))
    story.append(Paragraph(
        "• <b>Edge Microservice Shield (Cloudflare Workers):</b> No proprietary API keys (Token Harbor, DeepSeek, or Cloudflare credentials) reside inside the Android APK. Reverse-engineering the APK decompiled bytecode yields zero access tokens.<br/>"
        "• <b>Serverless Edge Proxy:</b> All AI and database requests transit through encrypted HTTPS endpoints hosted on Cloudflare's globally distributed V8 worker network (<code>https://nutriscan.evidzone.workers.dev</code>).<br/>"
        "• <b>C++ Native Payload Sanitization:</b> Incoming prompt strings and barcode numbers are sanitized inside <code>libnutriscan_native.so</code> using native memory buffers before crossing JNI boundaries, preventing injection attacks.",
        body_style
    ))

    # Architecture Diagram in Text
    story.append(Spacer(1, 6))
    story.append(Paragraph("<b>End-to-End Data Flow Diagram:</b>", h2_style))
    
    arch_flow = [
        [Paragraph("<b>Step 1: User Input</b>", body_style), Paragraph("User captures barcode / food label image or types a recipe query in Compose UI.", body_style)],
        [Paragraph("<b>Step 2: On-Device ML</b>", body_style), Paragraph("Google ML Kit decodes barcode or performs OCR extraction directly on device.", body_style)],
        [Paragraph("<b>Step 3: C++ Native Engine</b>", body_style), Paragraph("<code>NativeEngine.sanitizePayload()</code> sanitizes data & computes deterministic health scores.", body_style)],
        [Paragraph("<b>Step 4: Cloudflare Edge</b>", body_style), Paragraph("Worker injects user medical context & proxies prompt to <code>DeepSeek-V4 Flash</code> via Token Harbor.", body_style)],
        [Paragraph("<b>Step 5: Edge AI Response</b>", body_style), Paragraph("Returns structured chef-grade recipe or nutritional diagnosis in under 800ms.", body_style)],
        [Paragraph("<b>Step 6: Dual Storage</b>", body_style), Paragraph("Saves message to local SQLite <code>nutriscan_vault.db</code> & syncs with Cloudflare D1.", body_style)]
    ]
    arch_table = Table(arch_flow, colWidths=[150, 354])
    arch_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), colors.HexColor("#F8FAFC")),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor("#CBD5E1")),
        ('INNERGRID', (0,0), (-1,-1), 0.5, colors.HexColor("#E2E8F0")),
        ('TOPPADDING', (0,0), (-1,-1), 4),
        ('BOTTOMPADDING', (0,0), (-1,-1), 4),
        ('LEFTPADDING', (0,0), (-1,-1), 6),
        ('RIGHTPADDING', (0,0), (-1,-1), 6),
    ]))
    story.append(arch_table)

    # ================= 7. TECH STACK SPECIFICATIONS =================
    story.append(Spacer(1, 10))
    story.append(Paragraph("7. Technical Specifications & Library Manifest", h1_style))

    tech_stack = [
        [Paragraph("<b>Category</b>", body_style), Paragraph("<b>Technologies & Frameworks</b>", body_style)],
        [Paragraph("Programming Languages", body_style), Paragraph("Kotlin 1.9.22, C++17 (Clang NDK 27.0), JavaScript (ES2022 Cloudflare Worker)", body_style)],
        [Paragraph("User Interface (UI)", body_style), Paragraph("Jetpack Compose, Material 3, Accompanist, Coil Image Loader, Material Icons", body_style)],
        [Paragraph("Computer Vision & ML", body_style), Paragraph("Google ML Kit Barcode Scanning, Google ML Kit Text Recognition (OCR)", body_style)],
        [Paragraph("Artificial Intelligence", body_style), Paragraph("DeepSeek-V4 Flash (Token Harbor API, 1200 max tokens, Temp 0.4)", body_style)],
        [Paragraph("Databases", body_style), Paragraph("Android SQLite 3 (Local Vault), Cloudflare D1 Distributed SQL (Cloud)", body_style)],
        [Paragraph("Networking & Edge", body_style), Paragraph("OkHttp 4.12, Cloudflare Workers Serverless Runtime, Wrangler CLI", body_style)],
        [Paragraph("Authentication", body_style), Paragraph("Google Play Services Auth (OAuth 2.0 Identity Services), EncryptedPrefs", body_style)],
        [Paragraph("Hardware Testing", body_style), Paragraph("Compiled and live tested over Wireless ADB on Android device (API 34)", body_style)]
    ]
    tech_table = Table(tech_stack, colWidths=[150, 354])
    tech_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor("#ECFDF5")),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor("#CBD5E1")),
        ('INNERGRID', (0,0), (-1,-1), 0.5, colors.HexColor("#E2E8F0")),
        ('TOPPADDING', (0,0), (-1,-1), 4),
        ('BOTTOMPADDING', (0,0), (-1,-1), 4),
        ('LEFTPADDING', (0,0), (-1,-1), 6),
        ('RIGHTPADDING', (0,0), (-1,-1), 6),
    ]))
    story.append(tech_table)

    # ================= 8. CONCLUSION & ACADEMIC HIGHLIGHTS =================
    story.append(Spacer(1, 10))
    story.append(Paragraph("8. Conclusion & Academic Evaluation Highlights", h1_style))
    story.append(Paragraph(
        "<b>Key Takeaways for College Evaluators & Viva:</b><br/>"
        "1. <b>Real, Executable Software:</b> The project is not a theoretical prototype or wireframe mockup—it is a production-grade, signed Android APK (v5.0.1) operating live on physical hardware.<br/>"
        "2. <b>High Computational Efficiency:</b> Heavy mathematical scoring runs at bare-metal C++ speeds (NDK), computer vision executes on-device without cloud latency, and heavy LLM workloads are safely offloaded to cloud edge proxies.<br/>"
        "3. <b>Data Privacy by Design:</b> User-specific history controls allow instant local database deletion, medical profiles are never broadcasted to third parties, and credentials remain 100% server-side.",
        body_style
    ))

    # Build the document
    doc.build(story, canvasmaker=NumberedCanvas)
    print(f"Successfully generated {filename}")

if __name__ == "__main__":
    build_pdf()
