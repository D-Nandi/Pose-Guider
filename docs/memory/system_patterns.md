# Live Memory: System Patterns & Architectural Conventions

**Project:** PoseGuider  
**Pattern:** Clean Architecture + MVVM + MVI StateFlow  

---

## 1. Directory & Package Topology

```text
app/src/main/
├── assets/
│   ├── models/
│   │   └── pose_landmarker_lite.task       # On-device MediaPipe model (~5.5 MB)
│   └── poses/
│       ├── solo/                           # Bundled vector pose JSON/SVG templates
│       ├── couples/                        # Best friends & couples templates
│       ├── cafe/                           # Aesthetic cafe & seated templates
│       └── outdoor/                        # Outdoor & travel templates
├── java/com/poseguider/app/
│   ├── MainActivity.kt                     # Single Activity, edge-to-edge Compose container
│   ├── di/                                 # Hilt DI modules (DatabaseModule, MlModule)
│   ├── data/
│   │   ├── local/                          # Room Entity, DAO, AppDatabase
│   │   └── repository/                     # PoseRepositoryImpl (Room + Assets)
│   ├── domain/
│   │   ├── model/                          # PoseGuide, LandmarkPoint, AlignmentResult
│   │   ├── repository/                     # PoseRepository Interface
│   │   └── usecase/                        # Pure Kotlin UseCases (Pose Matching, Extraction)
│   ├── ml/                                 # MediaPipe PoseLandmarkerHelper, CoordinateMapper
│   └── ui/
│       ├── camera/                         # CameraScreen, CameraViewModel, SilhouetteOverlay
│       ├── library/                        # LibraryScreen, LibraryViewModel, CategoryCard
│       ├── review/                         # QuickCompareSheet
│       └── theme/                          # Color, Type, Shape, Theme (Blush & Obsidian)
└── res/
    ├── drawable/                           # App icons, vectors
    └── values/
        ├── strings.xml                     # Localized UI string resources
        ├── colors.xml                      # Fallback / splash colors
        └── themes.xml                      # Edge-to-edge window style
```

---

## 2. Key Architectural Decisions & Conventions

### 2.1 Pure Domain Layer
* Zero `android.*` dependencies inside `domain/model/` and `domain/usecase/`.
* Data structures use normalized Cartesian coordinates `(x, y, z)` in $[0.0, 1.0]$.
* Visibility scores are stored as Float $[0.0, 1.0]$.

### 2.2 Mathematical Pose Matching Engine
* Calculates 3D vector interior angles using Euclidean dot product:
  $$\cos\theta = \frac{\vec{u} \cdot \vec{v}}{\|\vec{u}\| \|\vec{v}\|}$$
* Spatial proportions normalized to torso length $L_T = \|M_{\text{shoulder}} - M_{\text{hip}}\|$.
* Frame debouncing: Score $\ge 85\%$ sustained for $\ge 300\text{ ms}$ (Exponential Moving Average smoothing with $\alpha = 0.35$).

### 2.3 CameraX Pipeline & Concurrency
* `ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST` prevents frame backlog.
* Background processing runs on `Executors.newSingleThreadExecutor()`.
* Front-camera reflection handled in `CoordinateMapper`: $x_{\text{screen}} = 1.0 - x_{\text{sensor}}$ when `lensFacing == FRONT`.

### 2.4 Data Persistence & Zero Permission
* User reference photos imported via Android `PhotoPicker` (zero permissions).
* Output captured photos saved to `MediaStore.Images.Media.EXTERNAL_CONTENT_URI` under relative path `Pictures/PoseCamera` using atomic `IS_PENDING` flag.
