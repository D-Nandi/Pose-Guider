# ✨ PoseGuider

> **100% offline AI pose-guiding camera & photography studio for Android.**  
> Project real-time artistic silhouettes onto your live camera viewfinder, align your posture with on-device MediaPipe pose tracking, and shoot magazine-ready portraits effortlessly.

---

## Key Features

* **Curated Pose Lookbooks (146 Bundled Poses):**
  * **Solo Studio** — Men's Lookbook (**62 poses**, 11 locations) & Women's Lookbook (**56 poses**, 12 locations) with illustrated pose cards, framing tips, and matched line-art contours.
  * **Couple & BFF** — **8** duo poses across 5 locations.
  * **Crew & Squad** — **20** group compositions across 7 locations.
* **Live Viewfinder & Silhouette Projection (`CameraX` + `MediaPipe`):**
  * Real-time on-device pose landmark matching (`pose_landmarker_lite.task`) with **electric neon-green lock** and haptic feedback (`PoseHaptics`) when aligned.
  * Interactive contour controls: **Outline / Photo / Both** overlay modes, opacity slider, pinch/drag scaling, front/back camera flip, rule-of-thirds grid, tap-to-focus, zoom presets, portrait blur, live camera filters, and series timer.
* **Custom Reference Pose Import:** Pick any photo via Android PhotoPicker (zero storage permissions), extract & refine the subject silhouette (`PortraitMaskRefiner`, `MaskBrushEditor`), and project it directly in the viewfinder.
* **Photo Guides & Filter Studio:** **15** interactive photography, modeling, and lighting tips (`PhotoGuidesScreen`), side-by-side **Shot Check** (`QuickCompareSheet`), and manual enhancement / trending filters (`FilterStudioScreen`, `PhotoEnhancerProcessor`).
* **Privacy-First & Offline:** Zero `INTERNET` permission and zero external storage permissions — saves directly to `Pictures/PoseCamera` via scoped `MediaStore`.

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language & Build** | Kotlin `2.0.21`, Android Gradle Plugin `8.7.2`, KSP `2.0.21-1.0.28`, JVM 17 |
| **UI & Design** | Jetpack Compose (BOM `2024.11.00`), Material 3, Custom Liquid-Glass (`Lumina`) theme |
| **Camera** | AndroidX CameraX `1.4.0` (`camera-core`, `camera2`, `lifecycle`, `view`) |
| **On-Device ML / Vision** | Google MediaPipe `tasks-vision` `0.10.14` (`pose_landmarker_lite.task`) |
| **Architecture & DI** | MVVM + Clean Domain Use Cases, Dagger Hilt `2.52`, Kotlin Coroutines `1.9.0` |
| **Local Persistence** | Room SQLite `2.6.1` (`room-runtime`, `room-ktx`) + Android `MediaStore` |
| **Testing** | JUnit `4.13.2`, Google Truth `1.4.4`, Turbine `1.2.0`, `kotlinx-coroutines-test` |

*Targets Android `minSdk 26` → `targetSdk 35` (`compileSdk 35`).*

---

## Project Structure

```text
app/src/main/
├── assets/
│   ├── models/pose_landmarker_lite.task   # Bundled MediaPipe Pose Landmarker model
│   └── poses/                             # JSON pose definitions
├── java/com/poseguider/app/
│   ├── data/
│   │   ├── local/                         # Room DB, DAO, AssetPoseDataSource
│   │   ├── poses/                         # Per-section pose catalogs (Men, Women, Couples, Crew)
│   │   └── repository/                    # PoseRepositoryImpl & scoped MediaStore PhotoSaver
│   ├── di/                                # Hilt dependency injection module
│   ├── domain/                            # Models, PoseRepository, PoseMatch & Extraction use cases
│   ├── ml/                                # MediaPipe helper, mask refiner, brush editor, focus tracker
│   └── ui/
│       ├── camera/                        # CameraX viewfinder, silhouette overlay, portrait blur, filters
│       ├── editor/                        # Filter Studio & PhotoEnhancerProcessor
│       ├── library/                       # Home, Pose Selection grid, Photo Guides & Tips
│       ├── onboarding/                    # Custom reference pose tracing & mask fine-tuning
│       ├── review/                        # QuickCompareSheet (before/after shot check)
│       └── theme/                         # Lumina typography, colors & glassmorphic components
└── res-poses/                             # Modular drawables grouped by Men / Women / Couples / Crew / Guides
```

---

## Quick Start

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest

# Install on connected Android device
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
