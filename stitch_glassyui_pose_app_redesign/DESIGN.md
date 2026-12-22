---
name: Lumina Glass
colors:
  surface: '#fdf9f1'
  surface-dim: '#dddad2'
  surface-bright: '#fdf9f1'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f7f3eb'
  surface-container: '#f1ede6'
  surface-container-high: '#ece8e0'
  surface-container-highest: '#e6e2da'
  on-surface: '#1c1c17'
  on-surface-variant: '#45464d'
  inverse-surface: '#31302b'
  inverse-on-surface: '#f4f0e8'
  outline: '#75777e'
  outline-variant: '#c5c6ce'
  surface-tint: '#525e7d'
  primary: '#000a24'
  on-primary: '#ffffff'
  primary-container: '#14213d'
  on-primary-container: '#7c89aa'
  inverse-primary: '#b9c6ea'
  secondary: '#b62314'
  on-secondary: '#ffffff'
  secondary-container: '#fd5740'
  on-secondary-container: '#5b0200'
  tertiary: '#150900'
  on-tertiary: '#ffffff'
  tertiary-container: '#331d00'
  on-tertiary-container: '#c07905'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#d9e2ff'
  primary-fixed-dim: '#b9c6ea'
  on-primary-fixed: '#0d1b36'
  on-primary-fixed-variant: '#3a4664'
  secondary-fixed: '#ffdad4'
  secondary-fixed-dim: '#ffb4a7'
  on-secondary-fixed: '#400100'
  on-secondary-fixed-variant: '#920600'
  tertiary-fixed: '#ffddb9'
  tertiary-fixed-dim: '#ffb963'
  on-tertiary-fixed: '#2b1700'
  on-tertiary-fixed-variant: '#663e00'
  background: '#fdf9f1'
  on-background: '#1c1c17'
  surface-variant: '#e6e2da'
typography:
  display-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 36px
    fontWeight: '700'
    lineHeight: 44px
    letterSpacing: -0.02em
  display-lg-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 34px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 24px
    fontWeight: '700'
    lineHeight: 32px
    letterSpacing: -0.015em
  headline-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 20px
    fontWeight: '700'
    lineHeight: 26px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
    letterSpacing: -0.005em
  body-lg:
    fontFamily: Nunito Sans
    fontSize: 16px
    fontWeight: '500'
    lineHeight: 24px
  body-md:
    fontFamily: Nunito Sans
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  body-sm:
    fontFamily: Nunito Sans
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
  label-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0.01em
  label-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '700'
    lineHeight: 16px
    letterSpacing: 0.04em
  label-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 11px
    fontWeight: '700'
    lineHeight: 14px
    letterSpacing: 0.06em
rounded:
  sm: 0.5rem
  DEFAULT: 1rem
  md: 1.5rem
  lg: 2rem
  xl: 3rem
  full: 9999px
spacing:
  gutter: 1rem
  margin: 1.25rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
---

## Brand & Style

This design system powers an Android photography pose-guiding application built to make framing, posing, and capturing memorable moments feel effortless and inspiring. The target audience includes solo travelers, couples, friend groups, and casual creators who want intuitive visual guidance without technical intimidation.

The visual language blends **Glassmorphism** with **Airy Minimalism**:
- **Emotional Response:** Warm, inviting, confident, and creatively uplifting.
- **Aesthetic Direction:** A bright, sunlit off-white canvas anchored by deep navy decorative waves and punctuated by energetic tomato-red accents and warm amber-orange tertiary highlights. Pronounced frosted-glass cards float above the background, featuring translucent surfaces, soft backdrop blurs, bright reflective white borders, and gentle ambient shadows that create tactile, layered depth.

## Colors

The palette follows a strict visual proportion to maintain an airy, high-fidelity mobile experience:

- **Neutral (`#F7F3EB`):** A bright, warm off-white cream used for the primary canvas, airy surfaces, and the base tint of translucent glass layers.
- **Primary (`#14213D`):** Deep navy blue reserved strictly for abstract decorative background waves/blobs, primary headings, and core navigation or category icons.
- **Secondary (`#E74732`):** Vibrant tomato red used sparingly for high-priority focal points—specifically the primary Floating Action Button (FAB), `PRO` badges, directional chevrons, and key interactive highlights.
- **Tertiary (`#E2952A`):** Warm amber-orange accent used for status warnings, active states, and secondary highlights.

Secondary body text and muted descriptions use a soft warm charcoal derived from the primary navy at reduced opacity (e.g., `#14213D` at 65%–70% opacity) to preserve legibility without harsh contrast.

## Typography

The typographic pairing combines **Plus Jakarta Sans** for headings and labels with **Nunito Sans** for body copy, delivering a rounded, friendly, and approachable voice.

- **Headlines & Titles (`Plus Jakarta Sans`):** Set in bold and semi-bold weights with tight negative letter-spacing to give category titles and screen headers a crisp, modern presence.
- **Body & Subtitles (`Nunito Sans`):** Used for descriptive subtitles, pose instructions, and micro-copy. Its open, humanist proportions ensure effortless readability over translucent glass surfaces.
- **Labels & Badges (`Plus Jakarta Sans`):** Uppercase or bolded for `PRO` badges, action chips, and button labels with slightly expanded tracking for clarity at small sizes.

## Layout & Spacing

The layout uses a **fluid grid** tailored for Android mobile viewports, prioritizing generous breathing room so decorative background waves and frosted-glass cards never feel cramped.

- **Mobile (< 600dp):** 4-column fluid grid with `20px` (`1.25rem`) outer margins and `16px` (`1rem`) gutters. Primary pose-category cards span all 4 columns, stacked vertically with `16px` (`space-md`) gaps.
- **Tablet (600dp – 839dp):** 8-column fluid grid with `24px` outer margins. Category cards reflow into a 2-column grid, each spanning 4 columns.
- **Desktop / Foldables Expanded (≥ 840dp):** 12-column fluid grid with `32px` outer margins, centering content within a comfortable maximum reading width while allowing background waves to bleed edge-to-edge.

## Elevation & Depth

Visual hierarchy is achieved through **layered Glassmorphism** rather than heavy drop shadows or opaque tonal blocks:

- **Frosted-Glass Surfaces:** Cards use a translucent white/cream fill (`rgba(255, 255, 255, 0.65)` to `0.78`) paired with a soft `16px–24px` backdrop blur so underlying navy waves softly diffuse through the surface.
- **Reflective Borders & Inner Highlights:** Every glass container is framed by a crisp `1px`–`1.5px` semi-transparent pure white border (`rgba(255, 255, 255, 0.85)`) and a subtle top-left inner highlight to simulate light catching a beveled glass edge.
- **Ambient Shadows:** Cards float above the canvas using extra-diffused, low-opacity shadows tinted with warm navy (`rgba(20, 33, 61, 0.06)` with a `24px–32px` blur radius and `8px` vertical offset).
- **Floating Action Layer:** The primary tomato-red FAB sits at the highest elevation tier with a slightly stronger, warm-tinted ambient shadow (`rgba(231, 71, 50, 0.28)`) to anchor the bottom-right corner.

## Shapes

This design system adopts a **pill-shaped** (`3`) geometry to reinforce a soft, friendly, and tactile mobile experience:

- **Base Elements (`1rem` / `16px`):** Used for inner icon containers, small badges, and compact input fields.
- **Large Surfaces (`2rem` / `32px`):** Applied to primary frosted-glass category cards and modal sheets, creating smooth, pebble-like silhouettes.
- **Full Pills & Circles (`3rem` / `48px` or `9999px`):** Used for the primary FAB, `PRO` status badges, and filter chips.

## Components

- **Frosted-Glass Cards:** The signature component. Each card combines a translucent cream-white surface, backdrop blur, reflective white border, and `2rem` corner radius. Inside, a `1rem`-rounded frosted icon tile sits on the left, paired with a navy `headline-sm` title, muted `body-md` subtitle, and a tomato-red directional chevron on the right.
- **Buttons & Primary FAB:** Primary actions use a solid `#E74732` (tomato red) fill with pure white icons or `label-lg` text. The main Floating Action Button is a `56dp`–`64dp` circle positioned in the bottom-right safe area. Secondary buttons use frosted-glass pills with navy text and a reflective white border.
- **Chips & Badges:** Filter chips use pill-shaped translucent surfaces; active chips shift to a `#14213D` navy fill with white text. The `PRO` badge is a compact pill in `#E74732` with bold white `label-sm` text. Tertiary accents incorporate `#E2952A` for alternative status markers.
- **Lists:** Pose lists and settings rows sit within grouped frosted-glass containers separated by subtle `1px` white/cream hairlines rather than dark dividers.
- **Input Fields:** Search bars and custom contour inputs use pill-shaped (`2rem`) glass containers with `1px` reflective white borders, `#14213D` input text, and muted navy placeholders.
- **Checkboxes & Radio Buttons:** Rounded-square checkboxes (`0.5rem` radius) and circular radio buttons use `#14213D` outlines when unselected and fill with `#E74732` when active.
- **Pose-Guiding Overlays:** Live camera views feature ultra-thin, high-contrast white and `#E74732` silhouette contours, rule-of-thirds alignment grids, and floating frosted-glass control pills at the bottom edge.