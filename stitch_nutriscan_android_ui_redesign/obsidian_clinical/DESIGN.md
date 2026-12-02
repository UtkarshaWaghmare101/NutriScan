---
name: Obsidian Clinical
colors:
  surface: '#101413'
  surface-dim: '#101413'
  surface-bright: '#363a39'
  surface-container-lowest: '#0b0f0e'
  surface-container-low: '#16201D'
  surface-container: '#1C2824'
  surface-container-high: '#23322D'
  surface-container-highest: '#323634'
  on-surface: '#e0e3e1'
  on-surface-variant: '#bbcac0'
  inverse-surface: '#e0e3e1'
  inverse-on-surface: '#2d3130'
  outline: '#85948b'
  outline-variant: '#3c4a42'
  surface-tint: '#45dfa4'
  primary: '#5af0b3'
  on-primary: '#003825'
  primary-container: '#34d399'
  on-primary-container: '#00563b'
  inverse-primary: '#006c4b'
  secondary: '#b9c8de'
  on-secondary: '#233143'
  secondary-container: '#39485a'
  on-secondary-container: '#a7b6cc'
  tertiary: '#53eed8'
  on-tertiary: '#003731'
  tertiary-container: '#27d1bc'
  on-tertiary-container: '#00554b'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#68fcbf'
  primary-fixed-dim: '#45dfa4'
  on-primary-fixed: '#002114'
  on-primary-fixed-variant: '#005137'
  secondary-fixed: '#d4e4fa'
  secondary-fixed-dim: '#b9c8de'
  on-secondary-fixed: '#0d1c2d'
  on-secondary-fixed-variant: '#39485a'
  tertiary-fixed: '#62fae3'
  tertiary-fixed-dim: '#3cddc7'
  on-tertiary-fixed: '#00201c'
  on-tertiary-fixed-variant: '#005047'
  background: '#101413'
  on-background: '#e0e3e1'
  surface-variant: '#323634'
  obsidian-base: '#0B0F0E'
  obsidian-raised: '#111715'
  emerald-accent: '#2DD4BF'
  emerald-vivid: '#10B981'
  text-crisp: '#ECFDF5'
  text-muted: '#94A3B8'
  text-accent: '#A7F3D0'
  warning-crimson: '#F87171'
  critical-crimson: '#EF4444'
  crimson-tint: '#3B1212'
  outline-clinical: '#2B3A34'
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
---

## Brand & Style

This design system synthesizes deep clinical diagnostics with an organic dark palette. Crafted for rapid dietary inspection, allergen detection, and metabolic telemetry, the interface operates with the rigor of a laboratory spectrometer and the intuitive legibility of modern bio-monitoring instrumentation.

The brand tone is authoritative, analytical, and uncompromisingly direct. Rather than decorative consumer wellness aesthetics or noisy game-like health loops, the interface projects empirical certainty through dark slate backgrounds, radiant emerald signals, and sharp crimson alerts. Visual clutter is eliminated; cognitive load is minimal. Users scanning food components under compromised conditions (supermarket lighting, low-light kitchens, high-glare environments) immediately distinguish non-negotiable health warnings from baseline nutritional data.

## Colors

The dark mode palette utilizes deep obsidian foundations rooted in green-tinted charcoal rather than pure `#000000`, preserving pixel-level edge definition and preventing optical fatigue during continuous inspection.

- **Obsidian Foundations (`#0B0F0E` & `#111715`):** The foundational canvas and primary screen backgrounds. They anchor high-contrast organic layers while eliminating backlight bleed.
- **Tonal Surface System:** Nested depth transitions upward via `#16201D` (container low), `#1C2824` (container default), and `#23322D` (container high/interactive active tiers).
- **Emerald Primary Axis (`#34D399`, `#2DD4BF`, `#10B981`):** Represents certified nutritional safety, metabolic alignment, and system execution. The luminous green tones cut cleanly through obsidian grounds without causing chromatic distortion.
- **Crisp Data Typography (`#ECFDF5` & `#A7F3D0`):** Dominates high-priority figures, titles, and diagnostic metrics. Secondary annotations, contextual units, and inactive labels shift to `#94A3B8`.

### Clinical Triage Palette
Color encodes direct physical impact:
1. **Critical Allergen / Toxicity Flag (`#EF4444` / `#F87171`):** Set against a contained dark crimson base (`#3B1212`) with a hairline `#F87171` border. Overrides all active UI hierarchies.
2. **Optimal Bio-Alignment (`#34D399` / `#10B981`):** Indicates verifiable safety against user profile constraints.
3. **Contextual Diagnostic Reference (`#94A3B8` / `#2DD4BF`):** Secondary chemical compositions, non-reactive minerals, and contextual footnotes.

## Typography

The typography uses Inter across all levels to maintain crisp, mechanical legibility across real-time sensor loops and nutritional charts.

- **Tabular Lining Figures:** All numerical readings, macro percentages, glycemic scores, and molecular weights must enforce OpenType tabular figures (`font-feature-settings: "tnum" 1`). This prevents optical shaking during live barcode tracking or camera stream decoding.
- **Diagnostic Badges & Caps:** High-priority category flags (`label-sm`) require uppercase styling with deliberate tracking (`0.04em`) to cleanly contrast with sentence-case diagnostic descriptions.
- **Contrast Integrity:** Body text defaults to `#ECFDF5` on deep surfaces. Secondary data strings and timestamps use `#94A3B8` to maintain clear hierarchical separation without dropping below WCAG AA contrast thresholds.

## Layout & Spacing

Layout geometry follows an 8dp spatial grid (with a 4dp micro-step for compact badges and indicators). The architecture prioritizes data density while preserving tap ergonomics for one-handed operational workflows.

- **Grid Geometry:** Fluid mobile views maintain a strict `1.25rem` (`20px`) boundary margin, safeguarding touch elements from peripheral hardware and edge swipes. Tablet and split-screen setups step up to `1.5rem` / `2rem` margins.
- **Component Padding:** Standard cards and diagnostic blocks enforce internal padding using `space-md` (`1rem`) and `space-lg` (`1.25rem`), preserving visual isolation between nutrient groups.
- **Adaptive Architecture:**
  - **Mobile (<600dp):** Single-column layout. The live scanning reticle occupies the upper viewport, paired with an anchored collapsible bottom drawer displaying parsed food items.
  - **Tablet & Foldable (>=600dp):** Side-by-side split screen. The left console hosts real-time camera visual feeds, while the right console maintains continuous analytical readouts and allergen breakdowns.

## Elevation & Depth

This design system avoids blurry drop shadows, colored ambient glows, and skeumorphic bevels. Visual depth is established purely through **controlled tonal layering and low-contrast borders**:

- **Ground Zero (Canvas):** Base background set to `#0B0F0E`.
- **Level 1 (Structural Panels):** Embedded inspection modules and lists utilize `#16201D` bordered by a 1px razor stroke of `#2B3A34`.
- **Level 2 (Active Cards & Drawers):** Modals, persistent scanning summaries, and floating controls elevate to `#1C2824` with `#2B3A34` boundaries.
- **Level 3 (Focused Overlays & Menus):** High-priority contextual popovers adopt `#23322D`. A subtle, highly-focused occlusion shadow may be applied: `0px 4px 16px rgba(0, 0, 0, 0.45)`.
- **Alert Plane (Critical State):** Immediate warnings do not rely on elevation or shadow blur; they surface via `#3B1212` backgrounds framed with `#EF4444` structural strokes, cutting through all background planes.

## Shapes

The shape hierarchy aligns with Material Design 3 geometry, enforcing balanced radiuses that maintain structural precision rather than playful softness.

- **Micro Controls (8px - 10px):** Chips, metric tags, pill toggles, and table filters use controlled corners that preserve internal data density.
- **Interactive Controls (12px):** Action buttons, input containers, and text fields standardize on 12px corners for predictable touch targeting.
- **Containers & Surfaces (16px):** Standard analytical cards, bio-profile tiles, and ingredient panels use 16px corners (`rounded-lg`).
- **Surface Drawers & Viewfinder (24px):** Persistent bottom sheets and active camera framing reticles utilize 24px corners (`rounded-xl`).
- **Telemetry Indicators (Full Round):** Dynamic health score badges, calibration rings, and scanning trigger buttons adopt fully circular boundaries (`rounded-full`).

## Components

### Buttons
- **Primary:** High-luminance Emerald (`#34D399`) background with deep obsidian (`#0B0F0E`) bold typography. Minimum height 48px, corner radius 12px. Active states shift to `#2DD4BF`. Disabled states drop to `#1C2824` with `#94A3B8` text.
- **Secondary / Tonal:** Surface container `#1C2824` with crisp `#ECFDF5` text and 1px `#2B3A34` border. Hover/active shifts to `#23322D`.
- **Critical Action:** Background `#EF4444` with `#0B0F0E` text for hard allergen dismissals or data wipes.

### Diagnostic Chips & Tags
- **Dimension:** Height 32px, corner radius 8px, 1px border.
- **Standard Tag:** `#16201D` surface, `#94A3B8` text, `#2B3A34` border.
- **Safe State:** `#16201D` surface, `#34D399` text, `#10B981` 1px border.
- **Allergen Alert:** `#3B1212` surface, `#F87171` text, `#EF4444` 1px border.

### Nutrition & Chemical Lists
- Rows align directly to the grid without nested floating cards.
- Separators use 1px hairline horizontal rules in `#2B3A34`.
- Left-aligned item name set in `body-md` (`#ECFDF5`). Right-aligned numeric metrics use `metric-value` or `label-md` with tabular numerals (`#A7F3D0` or `#94A3B8`).

### Input Fields & Search Bars
- Background surface `#111715`, height 48px, corner radius 12px, border 1px `#2B3A34`.
- Focused state transitions the border to 1.5px `#34D399` without outer glow halos. Placeholder text utilizes `#94A3B8`.

### Inspection Cards
- Structured inside surface `#16201D` or `#1C2824` with a 1px `#2B3A34` stroke. No drop shadows. Nested cards inside cards are strictly prohibited; visual groupings must use divider lines or flat background shifts.

### Camera Viewfinder & Barcode Scanner
- Viewport retains an unobstructed darkened glass frame. 
- Center target bounding box utilizes 2px solid `#34D399` corner brackets with an 8px radius.
- Live scan status feeds directly into a docked bottom sheet (`#111715`), leaving the scanning plane clean and legible.