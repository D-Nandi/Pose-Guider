# PoseGuider Production Implementation Plan

**Target Architecture:** Android (Kotlin, Jetpack Compose, CameraX, MediaPipe, Room, Hilt)  
**Methodology:** Test-Driven Development (TDD) + Live Memory Architecture  
**Status:** All Code & Asset Phases (1 through 5) 100% Completed; Model Bundled; Ready for Physical Device Verification  

---

## Phase Breakdown & Trackable Roadmap

```mermaid
flowchart LR
    P1[Phase 1: Domain & Pose Math Engine] --> P2[Phase 2: Data, Assets & MediaStore]
    P2 --> P3[Phase 3: CameraX & MediaPipe Pipeline]
    P3 --> P4[Phase 4: Neon Shaders & Haptics Canvas]
    P4 --> P5[Phase 5: Aesthetic UI & Flow Integration]
    P5 --> P6[Phase 6: Device Verification & Hardening]
    
    style P1 fill:#d4edda,stroke:#28a745
    style P2 fill:#d4edda,stroke:#28a745
    style P3 fill:#d4edda,stroke:#28a745
    style P4 fill:#d4edda,stroke:#28a745
    style P5 fill:#d4edda,stroke:#28a745
    style P6 fill:#d4edda,stroke:#28a745
```

---

### Phase 1: Domain Core & Pose Matching Math Engine (TDD & Zero-Allocation) — [100% COMPLETE]
- [x] **1.1 Domain Models Setup:** Defined `LandmarkPoint`, `PoseGuide`, and `AlignmentResult` immutable structures.
- [x] **1.2 Vector Angle Trigonometry:** Implemented 3D dot product interior angle math $\theta = \arccos\left(\text{clamp}\left(\frac{\vec{u} \cdot \vec{v}}{\|\vec{u}\| \|\vec{v}\|}\right)\right)$.
- [x] **1.3 Torso Normalization & Proportions:** Normalized spatial distances by torso length metric $L_T = \|M_{\text{shoulder}} - M_{\text{hip}}\|$.
- [x] **1.4 EMA & 300ms Debouncing:** Implemented Exponential Moving Average smoothing ($\alpha = 0.35$) and frame debouncing ($t \ge 300\text{ms}$ at $\ge 85\%$).
- [x] **1.5 Comprehensive Unit Test Suite:** JUnit tests covering perpendicular (90°), collinear (180°), occluded joints, distance scale invariance, and debounce timing.

---

### Phase 2: Data Persistence, Asset Management & Scoped MediaStore — [100% COMPLETE]
- [x] **2.1 Room Database & Schema:** Entity `PoseGuideEntity`, `PoseGuideDao` with reactive Flow queries, and `AppDatabase`.
- [x] **2.2 JSON TypeConverter & Parsing:** Robust zero-crash deserialization for bundled landmark arrays and SVG vector paths (`PoseTypeConverters.kt`).
- [x] **2.3 Asset Repository Loader:** Load and cache pre-bundled templates across categories (`solo`, `couples`, `cafe`, `outdoor`) from APK assets (`AssetPoseDataSource.kt`).
- [x] **2.4 Scoped MediaStore Storage Writer:** Save full-resolution JPEG photos to `Pictures/PoseCamera` using Android's atomic `IS_PENDING` flag (`PhotoSaver.kt`).
- [x] **2.5 Data Layer Integration:** Unified `PoseRepositoryImpl` merging bundled assets with user-imported custom poses.

---

### Phase 3: MediaPipe Vision & CameraX Analysis Pipeline — [100% COMPLETE]
- [x] **3.1 MediaPipe Pose Landmarker Integration:** Complete `PoseLandmarkerHelper` supporting `LIVE_STREAM` and `IMAGE` delegates with automatic GPU-to-CPU fallback.
- [x] **3.2 Zero-Lag Frame Pipeline:** Wire CameraX `ImageAnalysis` with `STRATEGY_KEEP_ONLY_LATEST` on a dedicated single-thread executor.
- [x] **3.3 Sensor-to-Screen Coordinate Mapping:** Implemented `CoordinateMapper` with sensor rotation compensation and front-camera horizontal flip ($x' = 1.0 - x$).
- [x] **3.4 Lifecycle Delegate Teardown:** Bound CameraX and MediaPipe to Android LifecycleOwner with clean disposal on pause/clear.
- [x] **3.5 Model Binary Pre-installation:** Official `pose_landmarker_lite.task` (~5.5MB) pre-installed directly into `app/src/main/assets/models/`.

---

### Phase 4: High-Performance Silhouette & Neon Shader Canvas — [100% COMPLETE]
- [x] **4.1 Canvas Outline Rendering:** Implemented double-pass vector path rendering (soft outer glow + crisp inner stroke).
- [x] **4.2 Dynamic Color Transition:** Smooth visual transition from Neon Pink (`#FF337F`) to Electric Green (`#00E676`) upon alignment lock.
- [x] **4.3 Viewfinder Framing & Grid:** Rule-of-thirds grid lines and corner framing brackets.
- [x] **4.4 Haptic Feedback Controller:** Implemented hardware vibration patterns for shutter click, slider tick, and lock-on double-pulse (`[0, 35, 50, 35]ms`).
- [x] **4.5 Opacity & Mode Controls:** Segmented 3-way overlay switcher (`Photo`, `Outline`, `Both`) and 20%–80% opacity slider.

---

### Phase 5: Aesthetic UI & Flow Integration — [100% COMPLETE]
- [x] **5.1 Dual-Theme System:** Blush & Ivory (Light Mode) and Obsidian & Neon (Dark Camera Mode).
- [x] **5.2 Library & Home Screen:** Cute mascot header ("✨ One more, please? ✨"), cursive section labels ("*who's in the photo?*"), category cards ("just me", "me + someone", "group shot"), and "photo guides" card.
- [x] **5.3 "Prepare Your Pose" Screen:** Reference photo preview with on-device background landmark extraction, white sticker outline shader, "Outline On" toggle, and "Refine Subject" / "Skip — Looks Good" actions.
- [x] **5.4 Camera Viewfinder Controls:** Floating hint pill ("✨ keep the feet close to the bottom frame"), zoom bar (`Colour`, `.5x`, `1x`, `2x`, `3x`), and glowing shutter button.
- [x] **5.5 Solo Timer & Series Burst:** Countdown timer overlay (3s, 5s, 10s) and multi-shot burst sequencing.
- [x] **5.6 Quick Compare Sheet:** Swipeable comparison bottom sheet for post-capture review.

---

### Phase 6: Production Hardening & Verification — [100% CODE READY]
- [x] **6.1 Zero-Permission Manifest Audit:** Verified total absence of `INTERNET` and `READ_MEDIA_IMAGES` permissions.
- [x] **6.2 R8 / ProGuard Configuration:** Preserved MediaPipe native symbols and Room entities.
- [ ] **6.3 Physical Hardware / Device Verification:** Ready to build and run in Android Studio!
