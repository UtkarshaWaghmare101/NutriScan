---
name: NutriScan Design System
colors:
  surface: '#f8faf7'
  surface-dim: '#d9dad8'
  surface-bright: '#f8faf7'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f2f4f2'
  surface-container: '#edeeec'
  surface-container-high: '#e7e9e6'
  surface-container-highest: '#e1e3e1'
  on-surface: '#191c1b'
  on-surface-variant: '#3f4944'
  inverse-surface: '#2e3130'
  inverse-on-surface: '#f0f1ef'
  outline: '#6f7a73'
  outline-variant: '#bec9c2'
  surface-tint: '#0b6b50'
  primary: '#00513b'
  on-primary: '#ffffff'
  primary-container: '#0a6b50'
  on-primary-container: '#96e8c6'
  inverse-primary: '#85d7b5'
  secondary: '#306387'
  on-secondary: '#ffffff'
  secondary-container: '#a4d4fe'
  on-secondary-container: '#295c81'
  tertiary: '#763300'
  on-tertiary: '#ffffff'
  tertiary-container: '#9b4500'
  on-tertiary-container: '#ffceb5'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#a0f3d1'
  primary-fixed-dim: '#85d7b5'
  on-primary-fixed: '#002116'
  on-primary-fixed-variant: '#00513b'
  secondary-fixed: '#cce5ff'
  secondary-fixed-dim: '#9cccf6'
  on-secondary-fixed: '#001e31'
  on-secondary-fixed-variant: '#114b6e'
  tertiary-fixed: '#ffdbca'
  tertiary-fixed-dim: '#ffb68e'
  on-tertiary-fixed: '#331200'
  on-tertiary-fixed-variant: '#763300'
  background: '#f8faf7'
  on-background: '#191c1b'
  surface-variant: '#e1e3e1'
typography:
  display-lg:
    fontFamily: Inter
    fontSize: 40px
    fontWeight: '600'
    lineHeight: 48px
    letterSpacing: -0.02em
  display-lg-mobile:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '600'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '600'
    lineHeight: 36px
    letterSpacing: -0.01em
  headline-md:
    fontFamily: Inter
    fontSize: 22px
    fontWeight: '600'
    lineHeight: 28px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
  title-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '600'
    lineHeight: 22px
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  body-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
  label-lg:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
  label-md:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.01em
  label-sm:
    fontFamily: Inter
    fontSize: 11px
    fontWeight: '600'
    lineHeight: 14px
    letterSpacing: 0.04em
  metric-value:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 28px
    letterSpacing: -0.02em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 1.25rem
  gutter-tablet: 1.5rem
  margin: 1.25rem
  margin-tablet: 2rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.25rem
  space-xl: 1.5rem
  space-2xl: 2rem
---

## Brand & Style

This design system embodies a clinical-organic aesthetic: the rigorous exactitude of a medical instrument paired with the quiet warmth of botanical vitality. Designed for users making high-stakes dietary, metabolic, and allergen choices in real-time, the interface functions as a specialized diagnostic tool rather than an entertainment product. 

The emotional signature is composed, authoritative, and tranquil. The UI prioritizes cognitive efficiency over decorative flair. Visual elements communicate empirical certainty without clinical alienation, rejecting novelty design patterns (such as frosted glass or floating mesh gradients) in favor of structural clarity, unadorned surfaces, and high-density data legibility. Critical safety signals instantly seize visual precedence over nutritional tallies.

## Colors

The color palette translates clinical diagnostics into an organic visual grammar. The core dynamic rests between Botanical Emerald and an architectural neutral ground.

- **Primary (`#0A6B50` / Dark: `#34D399`):** Represents verified safety, standard baseline nutrients, positive health signals, and deliberate system actions.
- **Secondary (`#33658A` / Dark: `#94A3B8`):** Informational callouts, secondary macro markers, and contextual chemical indexes.
- **Neutral Grounds (`#F7F8F6` / Dark: `#0B0F0E`):** A tinted warm-white base resembling unbleached paper, preventing glare in retail lighting environments. Dark mode utilizes an obsidian-charcoal cast (`#0B0F0E`) rather than raw black (`#000000`) to preserve contrast fidelity.
- **Containers & Surfaces:** `#FFFFFF` in standard elevation, `#EFF2EE` for nested containers and auxiliary modules.
- **Outlines (`#DCE5DE` / Dark: `#27322E`):** Structuring lines with deliberate low-chroma warmth.

### Semantic Triage Hierarchy
Color is never decorative; it acts as an immediate risk indicator:
1. **Danger / Allergen Conflict (`#BA1A1A` / Dark: `#FFB4AB`):** Used exclusively for biological and medical contraindications, toxic thresholds, and critical allergen conflicts. This token overrides all competing layouts.
2. **Caution / Advisory (`#B45309` / Dark: `#FBBF24`):** Flags borderline thresholds (e.g., elevated sodium, high glycemic load).
3. **Verified Safe (`#0A6B50` / Dark: `#34D399`):** Confirms alignment with user bio-profiles.
4. **Informational (`#33658A` / Dark: `#94A3B8`):** Unbiased context without prescriptive bias.

## Typography

The type system prioritizes micro-legibility under adverse viewing environments (e.g., scanning barcodes under high supermarket fluorescent glare or one-handed operation). 

- **Font Selection:** Built entirely upon **Inter** to leverage its uniform proportions, neutral structure, and expansive OpenType feature sets.
- **Tabular Figures (`tnum`):** All numerical readings, macro percentages, gram weights, and caloric values MUST use OpenType tabular lining figures (`font-feature-settings: "tnum" 1`). This eliminates jitter during continuous sensor feeds and keeps vertical data columns aligned.
- **Hierarchy & Case:** Labels conveying diagnostic states (e.g., `ALLERGEN DETECTED`, `STABLE FIT`) use `label-sm` set to uppercase with expanded letter-spacing (`0.04em`) to establish visual separation from prose data.

## Layout & Spacing

A strict 4dp/8dp incremental rhythm underpins the layout architecture, providing a consistent cadence across screen dimensions.

- **Horizontal Gutters:** Mobile form factors use a 20dp (`1.25rem`) fixed outer edge margin, ensuring touch targets remain clear of curved screen edges and Android gesture navigation strips. Tablets scale to 24dp/32dp margins.
- **Vertical Rhythm:** Stacked data groups (such as ingredient lists and nutritional tables) rely on structural hairline dividers or 8dp/12dp spacing increments, rather than isolating every row inside an independent card enclosure.
- **Adaptive Breakpoints:**
  - **Phone (<600dp):** Single-column layout with high vertical continuity. Data meters span the primary container width.
  - **Foldable / Tablet (600dp - 1024dp):** Dual-pane master-detail view. Left pane: live camera or real-time scan buffer; Right pane: persistent diagnostic telemetry and ingredient breakdown.

## Elevation & Depth

This system avoids heavy drop shadows, blurred neomorphic highlights, and artificial ambient halos. Depth is articulated through **tonal layering and structural line discipline**:

- **Ground (0dp):** Base canvas surface (`#F7F8F6`).
- **Container Level 1 (Flat Tonal Offset):** Pure white (`#FFFFFF`) or pale tone (`#EFF2EE`), framed with a precise, razor-sharp 1dp outline (`#DCE5DE`). Shadows are strictly 0px.
- **Container Level 2 (Diagnostic Focus):** Applied to floating bottom sheets, scanner controls, or direct safety notifications. Achieved with a low-dispersal physical drop: `0px 4px 12px rgba(10, 34, 25, 0.05)`.
- **Alert Priority Plane:** Danger states require no drop shadow; they announce elevation via high-contrast, flat field fills (`#BA1A1A` text with an explicit `#FFEDEA` container tint) that instantly anchor visual attention.

## Shapes

The geometric framework builds on Material Design 3 geometry while enforcing disciplined, non-arbitrary corner radii based on component scale:

- **Compact Controls (10dp - 12dp):** Chips, metric tags, input cells, segmented buttons. Provides ergonomic containment without excess softening.
- **Standard Surfaces (16dp):** Embedded data modules, dialog windows, analytical charts.
- **Major Containers (20dp):** Persistent bottom sheets, scanner card overlays, safety banner wraps.
- **Fully Circular (`rounded-full`):** Floating scanning triggers, primary icon actions, calibration counters.

## Components

### Buttons
- **Primary:** Botanical Emerald (`#0A6B50`) fill with on-primary white (`#FFFFFF`) text, 12dp corner radius, height of 48dp to satisfy accessibility standards. No gradient; disabled states shift to `#E1E4E0` with `#8C938E` text.
- **Tonal / Secondary:** `#EFF2EE` fill, `#0A6B50` text, 0dp border.
- **Critical Action:** Crimson (`#BA1A1A`) fill, pure white text, invoked solely for medical disclaimers or hazardous ingredient overrides.

### Chips & Badges
- **Status Chips:** Height 32dp, radius 10dp. Outlined by default with 1dp `#DCE5DE`.
- **Diagnostic Safety Badges:** Filled state using low-chroma backgrounds with high-contrast text:
  - *Conflict/Danger:* `#FDE8E8` fill, `#BA1A1A` text, 1dp border `#F8B4B4`.
  - *Warning/Caution:* `#FEF3C7` fill, `#92400E` text, 1dp border `#FCD34D`.
  - *Optimal Fit:* `#DEF7EC` fill, `#0A6B50` text, 1dp border `#BCF0DA`.

### Data Lists & Ingredient Breakdowns
- Elements must not be wrapped inside floating, rounded pill cards.
- Rows align flush to the grid using hairline bottom dividers (`#DCE5DE`).
- Left column: Plain ingredient name (`body-md`, `#191C1B`).
- Right column: Tabular metric or risk symbol (`metric-value` or `label-md`).

### Input Fields
- Underlined or outlined surface with 12dp radius, background `#FFFFFF`, border `#DCE5DE`. Active focus states transition the border to 2dp `#0A6B50` without outer glow.

### Cards & Grouping Structures
- Limit cards strictly to parent contextual blocks. Never nest cards inside cards.
- Outer borders maintain 1dp `#DCE5DE` on top of white canvas elements.

### Camera Viewfinder & Barcode Reticle
- Uncluttered viewport. Target brackets use 2dp solid lines (`#0A6B50`) with an 8dp corner radius at screen center. Data updates appear locked to an anchored bottom sheet rather than floating alongside camera tracking pins.