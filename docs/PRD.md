# Product Requirement Document (PRD): PoseGuider Camera (Production Grade)

**Document Version:** 1.0.0  
**Target Platform:** Android (API Level 26+ / Android 8.0 Oreo through Android 15+)  
**Architecture:** Clean Architecture + MVVM + MVI-style UI State  
**Infrastructure Cost:** $0.00 / month (100% On-Device, Offline-First)  
**Document Status:** Approved for Engineering & Production Implementation  

---

## 1. Executive Summary & Product Vision

### 1.1 Executive Summary
**PoseGuider** is an offline-first, privacy-respecting Android camera application designed to eliminate posing awkwardness and bad photo framing. By projecting semi-transparent, neon-glowing vector silhouettes and photo reference guides directly onto a 60 FPS live camera viewfinder, PoseGuider guides solo travelers, couples, content creators, and casual photographers into perfect postures before the shutter snaps. 

Unlike subscription-gated apps with heavy cloud backends, PoseGuider executes all computer vision (33-point body landmark extraction, segmentation, and vector angle pose matching) completely on-device using Google's **MediaPipe Pose Landmarker** and **Android CameraX**. It incurs **\$0.00 monthly infrastructure cost**, collects zero user metrics or photos, requires no account creation, and complies strictly with Google Play zero-storage-permission standards via Android's native Photo Picker and MediaStore scoped storage APIs.

### 1.2 Product Vision & Value Proposition
* **Effortless Solo & Couple Photography:** Take professional, flattering portraits without needing an external photographer or endlessly re-taking photos.
* **Instant Visual & Haptic Alignment:** The camera guides users intuitively with dynamic visual cues (neon pink to electric green lock) and tactile feedback when alignment passes the ≥85% threshold.
* **Zero Cost & Zero Lag:** No servers, no subscriptions, no ads in v1. Instant startup, sub-30ms frame analysis, and butter-smooth 60 FPS Compose Canvas rendering.
* **100% Data Privacy:** Photos and reference images never leave the user's phone.

---

## 2. Target Audience & User Personas

### 2.1 Primary Personas

#### Persona A: "The Solo Traveler & Content Creator" (Maya, 24)
* **Context:** Travels alone or explores aesthetic cafes; uses a tripod or props the phone against objects.
* **Pain Points:** Hard to know if she is standing in frame correctly; walks back and forth checking the camera; photos look stiff or poorly framed.
* **Needs:** Hands-free countdown timer with Series Burst capture (3 or 5 shots spaced 3 seconds apart), smart pose library organized by context ("just me", "cafe"), and real-time audio/visual alignment cues so she knows when she has matched the pose.

#### Persona B: "The Reluctant Instagram Boyfriend / Best Friend" (Alex, 27)
* **Context:** Asked to take photos of friends or partners; struggles with framing, angles, and posture directions.
* **Pain Points:** "Just make me look natural" instructions are vague; framing is either cut off at the knees or has too much headroom.
* **Needs:** Clear silhouette overlay showing exact body placement, framing brackets ("✨ keep the feet close to the bottom frame"), and instant comparison sheet after snapping.

#### Persona C: "The Aesthetic Explorer / Couple" (Liam & Chloe, 22)
* **Context:** Exploring scenic spots; want synchronized, dynamic poses without looking awkward.
* **Needs:** Pre-bundled "me + someone" templates, custom gallery import where they can extract a pose from an Instagram or Pinterest screenshot in < 400ms.

---

## 3. Core Architectural Principles

1. **Zero-Cost Infrastructure ($0/month):** All computation (machine learning inference, vector angle mathematics, silhouette generation, and storage) runs locally on the client. No backend servers, databases, or cloud APIs.
2. **Offline-First & Fully Functional Disconnected:** Complete functionality in airplane mode or remote locations with zero cellular reception.
3. **Privacy by Design:** Zero analytics SDKs, zero telemetry, zero network permissions (`android.permission.INTERNET` is omitted from the Manifest).
4. **Zero-Permission Gallery Integration:** Leverages Android's modern `ActivityResultContracts.PickVisualMedia` (Photo Picker) to eliminate `READ_MEDIA_IMAGES` and `READ_EXTERNAL_STORAGE` permission prompts.
5. **Frame-Drop Resilient Pipeline:** Camera pipeline strictly decouples preview rendering from ML inference. `ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST` prevents buffer backpressure and eliminates frame lag.
6. **Hardware-Accelerated Vector Graphics:** Silhouette rendering utilizes Jetpack Compose hardware-accelerated `Canvas` operations with Skia path rendering and glow shaders.

---

## 4. Detailed Functional Specifications

### F-01: Bundled Pose Library & Categorization
* **Objective:** Provide a rich, offline catalog of curated silhouette poses stored in the APK's `assets/` directory.
* **Taxonomy & Hierarchy:**
  * **"just me" (Solo):** Standing casual, walking, cafe seated, sitting cross-legged, leaning against wall, close-up portrait, dynamic fashion. (15+ templates).
  * **"me + someone" (Couples & Besties):** Hand-in-hand walking, back-to-back, forehead touch, playful piggyback, cafe conversation, height-offset portraits. (12+ templates).
  * **"group shot" (3+ People):** Triangular composition, casual bench sit, walking abreast, dynamic cheer. (8+ templates).
  * **"photo guides" (Framing & Composition):** Rule-of-thirds grid anchors, leading lines, golden ratio framing cards with aesthetic preview cards.
* **Asset Format:** Each pose template consists of:
  * Vector silhouette Path data (`SVG` or normalized vector path coordinates).
  * Key landmark definition JSON (`33 landmarks` with normalized `(x, y, z)` and baseline joint angles).
  * Framing guidance metadata (e.g., `"keep the feet close to the bottom frame"`, target aspect ratio, recommended focal length/zoom).
* **Performance:** Instant categorized browsing (< 16ms render), zero memory footprint when unselected, cached vector geometries.

### F-02: Custom Reference Photo Import & On-Device Subject Extraction
* **Objective:** Enable users to import any photo from their gallery and generate an overlay silhouette in under 400ms.
* **Workflow:**
  1. User taps "Import Photo" in the Library or Camera screen.
  2. Android native `PhotoPicker` opens (zero permission dialog).
  3. Image decoded locally into an Android `Bitmap` clamped to a maximum 1024x1024 resolution.
  4. MediaPipe Pose Landmarker runs in `IMAGE` mode on the input bitmap:
     * Extracts 33 3D normalized pose landmarks (`PoseLandmarkerResult`).
     * Extracts confidence segmentation mask if subject segmentation is available.
  5. Vector outline extraction: Computes convex hull / smoothed alpha contour from landmark skeleton or segmentation mask to generate a clean, sticker-like outline.
  6. "Prepare Your Pose" verification screen: Displays the imported photo with the extracted glowing white outline overlaid, toggle switch ("Outline On/Off"), and two actions:
     * `Refine Subject`: Allows manual adjustment of scale/offset or toggling between Full Photo vs Outline.
     * `Skip — Looks Good`: Confirms and stores the pose into local Room database (`PoseGuideEntity`), then transitions immediately to CameraX viewfinder with the new guide activated.
* **Latency SLA:** Complete pipeline (Picker result -> MediaPipe inference -> Vector generation -> Room insert) in `< 400ms` on mid-tier Android devices (Snapdragon 680 / Helio G99).

### F-03: Real-Time Live Camera & Silhouette Overlay Engine
* **Objective:** Provide a stutter-free 60 FPS camera preview with customizable silhouette overlay modes.
* **CameraX Integration:**
  * Uses `PreviewView` with `ImplementationMode.PERFORMANCE` (SurfaceView preferred for lowest latency and battery drain).
  * `ImageAnalysis` running on a dedicated single-thread executor with `STRATEGY_KEEP_ONLY_LATEST`.
  * Support for lens switching (Front / Back camera), pinch-to-zoom (0.5x ultra-wide, 1.0x wide, 2.0x telephoto, 3.0x digital zoom), tap-to-focus with visual ring.
  * Aspect Ratio switching: `1:1` (Square), `4:5` (Instagram Portrait), `9:16` (Story/Reel), Full Screen.
* **Overlay Modes (Three-way Segmented Control):**
  1. **Photo Mode:** Semi-transparent reference photo overlaid at variable opacity.
  2. **Outline Mode:** High-contrast neon vector silhouette outline with soft glow.
  3. **Both Mode:** Ghosted reference photo with a highlighted vector contour border.
* **Overlay Controls:**
  * **Opacity Slider:** Continuous slider bounded between 20% and 80% (default 40%) with real-time numeric badge.
  * **Silhouette Mirror Toggle:** Flips horizontal orientation for selfie reflection vs rear composition.
  * **Repositioning & Scale:** Two-finger pinch and drag to scale or reposition silhouette if user wants to match frame at a specific distance.
  * **Reset Button:** Re-centers and normalizes silhouette to default framing coordinates.
  * **Framing Guide Pill:** Floating contextual hint (e.g., `"✨ keep the feet close to the bottom frame"`).

### F-04: Real-Time Pose Alignment Engine & Feedback Loop
* **Objective:** Evaluate user's live posture against the reference guide in real-time, delivering immediate visual and haptic confirmation upon matching.
* **Inference Pipeline:**
  * CameraX sends `ImageProxy` frames to `PoseLandmarkerHelper` configured in `LIVE_STREAM` mode with rotation compensation.
  * MediaPipe delegates: GPU delegate prioritized; automatic graceful fallback to CPU/NNAPI if GPU initialization fails.
  * Coordinates mapped from sensor space to Compose screen space via `CoordinateMapper.kt` (with horizontal flip when `lensFacing == FRONT`).
* **Scale- & Translation-Invariant Angle Matching Algorithm:**
  * Compares 12 core articulation angles:
    * Left / Right Elbows: $\angle(\text{Shoulder}, \text{Elbow}, \text{Wrist})$
    * Left / Right Shoulders: $\angle(\text{Elbow}, \text{Shoulder}, \text{Hip})$
    * Left / Right Hips: $\angle(\text{Shoulder}, \text{Hip}, \text{Knee})$
    * Left / Right Knees: $\angle(\text{Hip}, \text{Knee}, \text{Ankle})$
    * Torso inclination: $\angle(\text{Mid-Shoulder}, \text{Mid-Hip}, \text{Vertical Axis})$
  * Normalized angular error calculation:
    $$\text{Score}_{\text{angle}} = \max\left(0, 100 - \frac{|\theta_{\text{live}} - \theta_{\text{ref}}|}{\text{Tolerance}} \times 100\right)$$
  * Overall alignment score computed as a weighted harmonic mean of active visible joints (ignoring occluded joints with visibility $< 0.5$).
* **Temporal Debouncing & State Gating:**
  * Instantaneous scores are smoothed via Exponential Moving Average (EMA, $\alpha = 0.35$).
  * **Alignment Lock Trigger:** Match score must remain $\ge 85\%$ for $\ge 300\text{ ms}$ (approx. 8–10 consecutive frames).
  * **Visual State Change:** Outline transitions smoothly from Neon Pink (`#FF337F`) or Pure White (`#FFFFFF`) to Electric Vibrant Green (`#00E676`) with an expanding pulse glow.
  * **Haptic Confirmation:** Triggers a defined haptic pulse (`HapticFeedbackType.LongPress` or dual vibration pattern `[0, 40, 60, 40]ms`).

### F-05: Solo Timer & Series Burst Capture System
* **Objective:** Empower hands-free solo shooting with intelligent countdown and multi-shot burst sequences.
* **Timer Configurations:** Off, 3s, 5s, 10s.
* **Series Burst Modes:**
  * Single Shot (1 photo)
  * 3-Shot Series (3 photos, spaced 3.0 seconds apart)
  * 5-Shot Series (5 photos, spaced 3.0 seconds apart)
* **Execution Flow:**
  1. User triggers countdown (either manually via Shutter button or hands-free via Sustained Pose Lock).
  2. Large, high-visibility circular countdown timer displays over viewfinder.
  3. Audio countdown beeps (accent tone on final second) + screen edge flash pulse.
  4. Frame captures via `ImageCapture.takePicture()` at full camera sensor resolution.
  5. If Series Burst is active:
     * App emits audio confirmation click.
     * Starts intermediate 3-second recovery countdown for subtle pose variations.
     * Captures remaining shots in sequence without requiring user to touch the phone.

### F-06: Local MediaStore Save & Quick Compare Sheet
* **Objective:** Store captured images securely in the device's native gallery and offer instant visual verification against the target pose.
* **Scoped Storage Pipeline:**
  * Uses Android `MediaStore.Images.Media.EXTERNAL_CONTENT_URI`.
  * Relative path: `Pictures/PoseCamera`.
  * `IS_PENDING` flag set to `1` during file write, cleared to `0` upon completion to guarantee atomic gallery indexation without corrupt partial files.
  * Zero permissions requested on Android 10+ (API 29+); Android 8–9 handles legacy writes via scoped helper.
* **Quick Compare Bottom Sheet:**
  * Immediately displays the captured photo beside or overlaid with the reference pose.
  * Interactive slider or swipe divider allowing before/after comparison.
  * Quick actions: "Keep & Next Pose", "Retake", "Share".

---

## 5. Mathematical Formulation: Real-Time Pose Matching

To ensure accurate alignment regardless of whether the user stands 5 feet or 15 feet from the lens, PoseGuider completely rejects absolute pixel coordinate comparisons in favor of normalized vector trigonometry.

### 5.1 Joint Angle Calculation
Let three consecutive landmarks defining a joint be $A$ (proximal), $B$ (vertex), and $C$ (distal).  
Vectors $\vec{u}$ and $\vec{v}$ originating at $B$ are defined as:
$$\vec{u} = A - B = (x_A - x_B, y_A - y_B, z_A - z_B)$$
$$\vec{v} = C - B = (x_C - x_B, y_C - y_B, z_C - z_B)$$

The interior angle $\theta \in [0^\circ, 180^\circ]$ is calculated using the dot product and Euclidean norms:
$$\cos\theta = \frac{\vec{u} \cdot \vec{v}}{\|\vec{u}\| \|\vec{v}\|} = \frac{u_x v_x + u_y v_y + u_z v_z}{\sqrt{u_x^2 + u_y^2 + u_z^2}\sqrt{v_x^2 + v_y^2 + v_z^2}}$$
$$\theta = \arccos\left(\text{clamp}(\cos\theta, -1.0, 1.0)\right)$$

### 5.2 Torso-Normalized Spatial Proportions
To verify body orientation and lean without being disrupted by limb flex:
1. Mid-Shoulder Landmark: $M_S = \frac{S_{\text{left}} + S_{\text{right}}}{2}$
2. Mid-Hip Landmark: $M_H = \frac{H_{\text{left}} + H_{\text{right}}}{2}$
3. Torso Vector: $\vec{T} = M_S - M_H$
4. Torso Length Metric: $L_T = \|\vec{T}\|$

All spatial offsets $\Delta P$ are normalized by dividing by $L_T$:
$$\widetilde{\Delta P} = \frac{\Delta P}{L_T}$$
This makes limb reach, head tilt, and foot spacing invariant to distance from the camera sensor.

### 5.3 Aggregate Alignment Score & Confidence Weighting
Each joint $i$ with calculated angle $\theta_{\text{live}, i}$ and reference angle $\theta_{\text{ref}, i}$ is assigned a confidence weight $w_i = \min(\text{vis}_{\text{live}, i}, \text{vis}_{\text{ref}, i})$.
Joint error is bounded by tolerance threshold $\tau_i$ (typically $20^\circ$ for elbows/knees, $15^\circ$ for spine):
$$S_i = \max\left(0.0, 1.0 - \frac{|\theta_{\text{live}, i} - \theta_{\text{ref}, i}|}{\tau_i}\right)$$

The aggregate composite score is:
$$\text{Composite Score} = \frac{\sum_{i=1}^N w_i S_i}{\sum_{i=1}^N w_i} \times 100\%$$

---

## 6. Technical Architecture & Component Flow

```mermaid
flowchart TD
    subgraph UI_Layer ["UI Layer (Jetpack Compose)"]
        CameraScreen["CameraScreen (Compose + PreviewView)"]
        CanvasOverlay["SilhouetteOverlay (Hardware Canvas)"]
        Controls["SeriesTimer & Shutter Controls"]
        LibraryScreen["LibraryScreen (Category Grid)"]
        ReviewSheet["QuickCompareSheet"]
    end

    subgraph ViewModel_Layer ["ViewModel / MVI Layer"]
        CameraVM["CameraViewModel"]
        LibraryVM["LibraryViewModel"]
    end

    subgraph Domain_Layer ["Domain Layer (Clean Architecture)"]
        MatchUseCase["CalculatePoseMatchUseCase"]
        ExtractUseCase["ExtractPoseFromImageUseCase"]
        PoseGuide["PoseGuide Domain Model"]
        AlignResult["AlignmentResult State"]
    end

    subgraph ML_Camera_Layer ["ML & CameraX Pipeline"]
        CameraX["CameraX (Preview, ImageCapture, ImageAnalysis)"]
        PoseHelper["PoseLandmarkerHelper (MediaPipe LIVE_STREAM)"]
        CoordMapper["CoordinateMapper (Sensor to Screen + Mirror)"]
    end

    subgraph Data_Layer ["Data & Storage Layer"]
        Repo["PoseRepositoryImpl"]
        RoomDB["AppDatabase (Room SQLite)"]
        Assets["Assets/poses (SVG / JSON Bundles)"]
        MediaStore["Android MediaStore Scoped Storage"]
    end

    CameraX -->|ImageProxy (STRATEGY_KEEP_ONLY_LATEST)| PoseHelper
    PoseHelper -->|Landmarks (33 Points)| CoordMapper
    CoordMapper -->|Normalized Coords| MatchUseCase
    MatchUseCase -->|Score >= 85% Debounced| CameraVM
    CameraVM -->|State (Score, Alignment, Timer)| CameraScreen
    CameraVM -->|State| CanvasOverlay

    LibraryScreen -->|Select / Import| LibraryVM
    LibraryVM -->|Extract Request| ExtractUseCase
    ExtractUseCase -->|MediaPipe IMAGE Mode| Repo
    Repo -->|Persist Custom Guide| RoomDB
    Repo -->|Load Bundled| Assets

    Controls -->|Trigger Capture| CameraX
    CameraX -->|Full Res JPEG| MediaStore
    MediaStore -->|Saved URI| ReviewSheet
```

---

## 7. Non-Functional Requirements & Performance SLOs

| Category | Metric / Requirement | Target / SLA | Validation Method |
|---|---|---|---|
| **Frame Rate** | Camera Preview & Canvas | Stable 60 FPS (≥ 58 FPS p95) | Android Studio Profiler / Macrobenchmark |
| **ML Inference** | `pose_landmarker_lite.task` | $\le 28\text{ ms}$ on Mid-tier (Snapdragon 680) | MediaPipe benchmark timers |
| **Memory Footprint**| RAM consumption | $< 130\text{ MB}$ steady state | Heap dump inspection / LeakCanary |
| **Memory Leaks** | ML delegates & camera bindings | Zero activity or bitmap leaks | Strict lifecycle unbinding in `onCleared` |
| **App Startup** | Cold start time | $< 800\text{ ms}$ to camera ready | Android Baseline Profiles |
| **APK Size** | Release APK size | $< 25\text{ MB}$ total download | ProGuard/R8 + WebP/Vector asset compression |
| **Battery Impact** | Continuous camera operation | $< 1.2\%\text{ per minute}$ active session | Battery Historian analysis |
| **Permissions** | Storage permissions required | 0 permissions (`READ_MEDIA_IMAGES` NOT needed) | Manifest audit |
| **Compatibility** | Minimum Android OS | Android 8.0 (API Level 26) through Android 15 | Android Emulator Matrix |

---

## 8. Error Handling & Edge Case Resilience Matrix

| Error Scenario | Root Cause | User Impact | Mitigation / System Action |
|---|---|---|---|
| **Poor Lighting / Low Contrast** | Underexposed sensor feed | MediaPipe landmark visibility drops below 0.3 | Show subtle floating hint: *"Low lighting: Move to a brighter spot or turn on light"*. Suppress false green locks. |
| **Partial Occlusion (e.g. Waist-up shot)** | Lower body limbs out of camera frame | Leg landmarks invisible | Dynamically ignore occluded joints in score computation; normalize weights based only on visible joints ($w_i > 0.5$). |
| **Front Camera Inverted Pose** | Selfie mirror flip | User tilts left, silhouette shows right | `CoordinateMapper.kt` applies horizontal inversion (`x' = 1.0 - x`) automatically when `CameraSelector.LENS_FACING_FRONT` is active. |
| **Memory Pressure / Backgrounding** | User locks phone or answers call | App pushed to background | CameraX and `PoseLandmarker` immediately unbind and close in `onStop()`; GPU delegate released. Clean rebind in `onStart()`. |
| **Corrupted Gallery File** | Selected image invalid or unreadable | Crash during decode | Guarded decode inside `ExtractPoseFromImageUseCase` with `Result.failure()` returning graceful UI error snackbar. |
| **Rapid Orientation Changes** | Phone rotated 90 degrees | Camera sensor rotation mismatch | Listen to `OrientationEventListener` and update `ImageAnalysis.targetRotation` dynamically. |

---

## 9. Release Phases & Engineering Milestones

* **Milestone 1: Scaffold, Core Architecture & TDD Foundation**
  * Android project setup, Gradle Kotlin DSL, Jetpack Compose, Hilt DI, Room DB.
  * Mathematical unit tests for `CalculatePoseMatchUseCase` (TDD verification of dot products, angular normalization, and debouncing).
* **Milestone 2: CameraX & MediaPipe On-Device Pipeline**
  * `PoseLandmarkerHelper` integration with `pose_landmarker_lite.task`.
  * CameraX preview with `ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST`.
  * Compose `SilhouetteOverlay` canvas with Skia glowing path rendering.
* **Milestone 3: UI Implementation Matching Aesthetic Design Specifications**
  * Light Blush & Ivory theme for Library, Pose Selector, and Subject Extraction.
  * Dark Obsidian & Neon theme for Camera Studio.
  * Interactive Opacity slider, segmented mode toggles, Shutter ring with outer glow.
* **Milestone 4: Storage, Series Timer & Gallery Compare**
  * Scoped MediaStore photo saver.
  * Series timer (1, 3, 5 shots spaced 3s) with audio-haptic cues.
  * Side-by-side Quick Compare sheet.
* **Milestone 5: Production Hardening, Profiling & Release Packaging**
  * R8/ProGuard configuration, APK size optimization under 25 MB, baseline profiles.
  * Zero-leak verification with LeakCanary.
