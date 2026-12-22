# PoseGuider Design System & Style Specification

**Document Version:** 1.0.0  
**Design Paradigm:** Dual-Theme (Blush & Ivory / Obsidian & Neon)  
**Target Platform:** Jetpack Compose (Material 3 Foundations + Custom Aesthetic Tokens)  
**Status:** Approved Reference Specification  

---

## 1. Visual Identity & Design Philosophy

PoseGuider adopts a modern, playful, yet ultra-precise "Aesthetic Creator Studio" aesthetic directly derived from the design references. The design balances two distinct emotional modes:
1. **The Discovery & Preparation Experience (Light Theme — "Blush & Ivory"):** Warm, welcoming, friendly, and chic. Utilizes soft pastel creams, blush pinks, playful cursive headers ("*who's in the photo?*"), cute hand-drawn mascot motifs, and rounded card containers.
2. **The Viewfinder & Alignment Studio (Dark Theme — "Obsidian & Neon"):** Professional, distraction-free, high-contrast camera workspace. Deep obsidian blacks minimize battery consumption on OLED displays, while vibrant neon magenta/pink (`#FF2D7A`) and electric alignment green (`#00E676`) provide laser-focused visual guidance over live camera frames.

---

## 2. Color System & Design Tokens

### 2.1 Core Palette Tokens

| Token Name | Hex Code | Compose Color | Purpose & Semantic Usage |
|---|---|---|---|
| `PrimaryPink` | `#FF2D7A` | `Color(0xFFFF2D7A)` | Active states, main shutter outer ring, category pill selections, active switches |
| `PrimaryPinkHover` | `#E02068` | `Color(0xFFE02068)` | Pressed states, active outline border strokes |
| `SecondaryNeonPink` | `#FF337F` | `Color(0xFFFF337F)` | Viewfinder neon silhouette outline, glowing guidance markers |
| `NeonGreenLock` | `#00E676` | `Color(0xFF00E676)` | Pose alignment match lock (≥85%), visual confirmation feedback |
| `BlushBackground` | `#FFF3F6` | `Color(0xFFFFF3F6)` | Light mode main canvas background for Library and Onboarding |
| `BlushSurface` | `#FFFFFF` | `Color(0xFFFFFFFF)` | Light mode elevated cards, bottom sheets, dialogs |
| `BlushCardBorder` | `#FFE1EA` | `Color(0xFFFFE1EA)` | Subtle decorative stroke on category cards and pill outlines |
| `TextDarkBurgundy` | `#2D121B` | `Color(0xFF2D121B)` | High-contrast primary headings, card titles in light mode |
| `TextMutedPlum` | `#8C707B` | `Color(0xFF8C707B)` | Subtitles ("solo poses", "best friends or couple poses") |
| `ObsidianCameraBg` | `#0E0B12` | `Color(0xFF0E0B12)` | Dark mode camera control bar background, bottom container |
| `CameraSurfaceGlass`| `rgba(26,20,31,0.72)` | `Color(0xB81A141F)` | Floating toolbars, guide banner pills with backdrop blur |
| `CameraGridLine` | `rgba(255,255,255,0.22)`| `Color(0x38FFFFFF)` | Rule-of-thirds grid overlay lines |
| `GradientCyanPink` | `#4DEEEA -> #E60067` | *Brush* | Color filter pill button, aesthetic highlights |

### 2.2 Dual-Theme Semantic Mappings

```kotlin
// Material 3 ColorScheme Mappings

val PoseLightColorScheme = lightColorScheme(
    primary = Color(0xFFFF2D7A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE6EE),
    onPrimaryContainer = Color(0xFF5D0025),
    secondary = Color(0xFF8C707B),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFFFF3F6),
    onBackground = Color(0xFF2D121B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2D121B),
    surfaceVariant = Color(0xFFFFF0F4),
    onSurfaceVariant = Color(0xFF8C707B),
    outline = Color(0xFFFFE1EA)
)

val PoseCameraDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF2D7A),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF00E676),      // Alignment lock
    background = Color(0xFF0E0B12),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1A141F),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0x991A141F),  // Glassmorphic translucent
    outline = Color(0x33FFFFFF)
)
```

---

## 3. Typography System

### 3.1 Font Families
* **Display & Heading:** `Fredoka` or `Nunito` (Rounded Sans-Serif, ExtraBold/Bold 700–800) for friendly, energetic titles like `"One more, please?"`, `"just me"`, and `"We found your subject!"`.
* **Cursive Accent:** `Caveat` or `Dancing Script` (Handwritten/Cursive Regular 400–600) for playful section accents like `who's in the photo?` and `pose · capture · style · create carousels`.
* **UI & Numeric Data:** `Plus Jakarta Sans` or `Inter` (Clean Sans-Serif, Medium 500 & SemiBold 600) for control labels (`Photo`, `Outline`, `Both`, `40%`, `.5x`, `1x`, `2x`).

### 3.2 Typography Scale

| Style Token | Font Family | Weight | Size (sp) | Line Height (sp) | Usage in Design |
|---|---|---|---|---|---|
| `HeaderHero` | Rounded Sans | 800 (ExtraBold) | 28 | 34 | `"✨ One more, please? ✨"` |
| `HeaderCursive` | Cursive Script | 600 (SemiBold) | 22 | 28 | `"*who's in the photo?*"` |
| `CardTitle` | Rounded Sans | 700 (Bold) | 20 | 24 | `"just me"`, `"me + someone"`, `"group shot"` |
| `CardSubtitle` | Clean Sans | 400 (Regular) | 14 | 18 | `"solo poses"`, `"3 or more people"` |
| `SectionHeading` | Rounded Sans | 700 (Bold) | 16 | 20 | `"✨ everything for the perfect photo ✨"` |
| `GuideBanner` | Clean Sans | 600 (SemiBold) | 14 | 18 | `"✨ keep the feet close to the bottom frame"` |
| `CameraControl` | Clean Sans | 600 (SemiBold) | 13 | 16 | Segmented buttons (`Photo`, `Outline`), Zoom (`1x`) |
| `ShutterBadge` | Clean Sans | 700 (Bold) | 11 | 14 | `"PHOTO"` / `"VIDEO"`, `"NEW"` badge |

---

## 4. Component Design Specifications (Based on Visual References)

### 4.1 Home & Pose Library Components (Ref: Image 4)

#### 4.1.1 Top App Bar & Mascot
* **Height:** 64dp
* **Title:** Centered `"✨ One more, please? ✨"` in `PrimaryPink` with gold sparkles (`#FFD54F`).
* **Mascot Icon:** Positioned top-right; cute 40x40dp bear illustration holding a donut/camera.
* **Subtitle:** Centered cursive `"*who's in the photo?*"` in `TextDarkBurgundy` with 12dp top padding.

#### 4.1.2 Category Selection Cards ("just me", "me + someone", "group shot")
* **Height:** 88dp
* **Corner Radius:** `28dp` (extra rounded pill card)
* **Background:** Solid Pure White (`#FFFFFF`) with 1.5dp border in `#FFE1EA`
* **Elevation / Shadow:** 3dp soft drop shadow: `box-shadow: 0px 8px 20px rgba(255, 45, 122, 0.08)`
* **Layout:** Horizontal Row:
  * Left illustration container: 72x72dp circular/freeform vector graphic of stylish characters.
  * Middle Column: Title in Bold 20sp `TextDarkBurgundy`, Subtitle in 13sp `TextMutedPlum`.
  * Right: Trailing chevron icon (`Icons.Rounded.ChevronRight`) in `PrimaryPink`.

#### 4.1.3 "Photo Guides" & Aesthetic Carousel Cards
* **Width:** Full width card (Photo Guides) and horizontal scrolling carousel (85% screen width cards).
* **Corner Radius:** `24dp`
* **Badge:** `"NEW"` pill badge top-right in `PrimaryPink` with white bold text (9sp).
* **Card Imagery:** Rounded square preview thumbnail with rule-of-thirds grid overlay lines showing framing composition.

---

### 4.2 Subject Extraction & Onboarding Screen (Ref: Image 2)

#### 4.2.1 Navigation & Title Bar
* **Left:** Circular back button (40dp) with left chevron in `PrimaryPink`.
* **Center Title:** `"Prepare Your Pose ..."` in bold rounded 18sp `TextDarkBurgundy`.
* **Right Toggle:** Segmented switch labeled `"Outline On"` with `PrimaryPink` track and white pill thumb.

#### 4.2.2 Subject Card & Sticker Contour Shader
* **Card Container:** Rounded `32dp` clip container displaying the imported user photo.
* **Extracted Sticker Stroke:**
  * Double-layered Skia path outline around detected subject segmentation mask.
  * **Stroke Width:** 4.5dp solid Pure White (`#FFFFFF`).
  * **Outer Glow Effect:** 3dp blur radius with `rgba(255, 45, 122, 0.35)` to create a sticker-cutout glow.

#### 4.2.3 Bottom Action Controls
* **Status Headline:** `"We found your subject!"` in bold 20sp `PrimaryPink`.
* **Help Caption:** `"Turn on outline toggle to see the outline in the camera."` in 13sp `TextDarkBurgundy`.
* **Action Buttons (Row, 16dp spacing):**
  * `Refine Subject`: Outlined Button, height 52dp, rounded `26dp` pill, 2dp border in `PrimaryPink`, text in `PrimaryPink`.
  * `Skip — Looks Good`: Filled Button, height 52dp, rounded `26dp` pill, background in `PrimaryPink`, text in Pure White with soft shadow.

---

### 4.3 Live Camera Studio & Viewfinder Controls (Ref: Images 1 & 3)

#### 4.3.1 Top Viewfinder Toolbar
* **Background:** Floating glassmorphic pill or individual circular buttons (height 44dp).
* **Left:** Circular back / library button (40dp).
* **Center Segmented Pill:** 
  * Three options: `Photo` | `Outline` | `Both`.
  * Active item: Solid `PrimaryPink` rounded capsule pill with bold white text.
  * Inactive items: Muted light gray/white text (`#D0C7D5`).
* **Utility Icons (Right):**
  * `Eye` icon: Toggles overlay visibility on/off.
  * `Aspect Ratio` icon: Toggles between 1:1, 4:5, 9:16.
  * `Camera Flip` icon: Toggles front/rear camera.

#### 4.3.2 Opacity & Secondary Controls Bar
* **Slider:** Horizontal slider with 4dp `PrimaryPink` active track, 20dp white capsule thumb with drop shadow.
* **Value Indicator:** Real-time text label (e.g. `"40%"`).
* **Settings & Quick Buttons:**
  * `⚙ Guide`: Opens guide configuration drawer.
  * `⏱ Timer`: Quick toggle for 3s / 5s / 10s / Series Burst.
  * `⚡ Flash`: Flash mode toggle (Auto / On / Off).

#### 4.3.3 Live Guidance Pill & Framing Brackets
* **Framing Brackets:** Neon pink (`#FF337F`) corner bracket lines (24dp length, 2dp stroke) highlighting active framing boundary.
* **Guidance Pill Banner:**
  * Centered above bottom zoom bar: `"✨ keep the feet close to the bottom frame"`.
  * Background: Glassmorphic dark charcoal `rgba(26, 20, 31, 0.85)` with 20dp corner radius and 1dp border `rgba(255, 45, 122, 0.3)`.
  * Typography: 13sp bold white text with gold sparkles.

#### 4.3.4 Zoom & Filter Controls
* **Row Elements (Centered above shutter panel):**
  * `Colour` Gradient Pill: 36dp height capsule with Cyan-to-Pink gradient background (`#4DEEEA -> #E60067`).
  * Zoom Factor Buttons: `.5x`, `1x`, `2x`, `3x`. Active zoom factor highlighted with circular `PrimaryPink` badge (36dp diameter).

#### 4.3.5 Shutter Panel & Bottom Bar
* **Background Panel:** Deep obsidian `#0E0B12` with rounded top corners (`32dp`).
* **Control Layout (Horizontal Row):**
  * **Left:** Gallery thumbnail preview (52x52dp rounded square with 14dp radius) displaying the last captured photo.
  * **Center:** Triple-Ring Shutter Button:
    * Outer Ring: 88dp diameter, glowing neon halo (`#FF2D7A` at 40% alpha).
    * Middle Ring: 76dp diameter, solid 3dp `PrimaryPink` stroke.
    * Inner Core: 64dp diameter, Pure White circle containing a centered `PrimaryPink` camera glyph.
    * Pressed State: Springs down to 0.92x scale with increased glow radius.
  * **Right 1:** `#` Grid toggle button (44dp circular button).
  * **Right 2:** `Cameras` lens selector with device glyph.
* **Mode Switcher (Bottom):**
  * Segmented row with `VIDEO` and `PHOTO`.
  * Active `PHOTO` highlighted in a `PrimaryPink` rounded pill.

---

## 5. Overlay Graphics & Shader Specifications

### 5.1 Neon Vector Outline Shader (Outline Mode)
```kotlin
// Skia Paint configuration for high-contrast neon pose outline
val neonOutlinePaint = Paint().apply {
    color = if (isAligned) Color(0xFF00E676) else Color(0xFFFF337F)
    style = PaintingStyle.Stroke
    strokeWidth = 3.5f
    strokeCap = StrokeCap.Round
    strokeJoin = StrokeJoin.Round
}

// Outer Bloom/Glow Paint
val neonGlowPaint = Paint().apply {
    color = if (isAligned) Color(0x6600E676) else Color(0x66FF337F)
    style = PaintingStyle.Stroke
    strokeWidth = 9.0f
    strokeCap = StrokeCap.Round
    maskFilter = MaskFilter.blur(BlurStyle.Normal, 6.0f)
}
```

### 5.2 Alignment Feedback Transition (Visual + Haptic)
```mermaid
stateDiagram-v2
    [*] --> Searching: Frame Received
    Searching --> NearMatch: Angle Score >= 70%
    NearMatch --> Searching: Score Drops < 70%
    NearMatch --> AlignedLocked: Score >= 85% for >= 300ms
    
    state AlignedLocked {
        [*] --> NeonGreenTransition: Smooth 150ms Spring
        NeonGreenTransition --> HapticPulse: Vibrates [40ms, 60ms, 40ms]
        HapticPulse --> PulseGlowRing: Expanding 1.2x Alpha Ring
    }
    
    AlignedLocked --> NearMatch: Score Drops < 80% (Hysteresis)
```

---

## 6. Haptic Feedback Specifications

| Event | Haptic Pattern / Effect | Duration | Sensation |
|---|---|---|---|
| **Shutter Click** | `VibrationEffect.createPredefined(EFFECT_CLICK)` | 20ms | Crisp physical shutter release |
| **Slider Step / Zoom** | `VibrationEffect.createPredefined(EFFECT_TICK)` | 8ms | Subtle mechanical gear notch |
| **Pose Alignment Lock** | Dual pulse: `[0, 35, 50, 35]ms` at amplitude 220 | 120ms total | Satisfying, distinctive "lock-on" confirmation |
| **Timer Countdown Beep**| `VibrationEffect.createOneShot(25, 100)` | 25ms | Synchronized rhythmic countdown pulse |
| **Series Burst Complete**| Triple pulse: `[0, 40, 40, 40, 40, 40]ms` | 200ms total | Celebration / sequence complete |

---

## 7. Motion & Micro-Interactions

1. **Category Card Press:** Scale dampening from `1.0f` to `0.97f` on touch down using `spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy)`.
2. **Alignment Lock Pulse:** When alignment hits 85%, the outline path animates an outwards glow ripple from stroke width `3.5dp` to `12dp` with alpha fading from `0.8f` to `0.0f` over 400ms.
3. **Countdown Overlay:** Circular countdown ring shrinks smoothly over the duration with numeric typography scaling with a subtle bounce on each integer decrement.
4. **Compare Sheet Slide:** Interactive bottom sheet with zero-latency swipe drag revealing before/after split with a vertical hairline divider.
