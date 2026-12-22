# Live Memory: Architectural Decision Records (ADR)

---

## ADR-001: Zero-Cost On-Device AI Architecture
* **Status:** Accepted
* **Context:** The application requires real-time 33-point body landmark detection and background/subject segmentation to guide users into poses without incurring monthly cloud infrastructure costs.
* **Decision:** Utilize Google's **MediaPipe Pose Landmarker** (`pose_landmarker_lite.task`) running completely on-device via GPU/NNAPI delegates.
* **Consequences:** 
  * $0.00 monthly cloud cost.
  * 100% user privacy (no images sent to remote servers).
  * Instant inference (~20–30ms per frame).
  * Model binary (~5.5MB) bundled in `assets/models/`, keeping the total APK size below 25MB.

---

## ADR-002: Vector Dot Product Angle Matching vs. Pixel Coordinates
* **Status:** Accepted
* **Context:** Directly comparing pixel coordinates `(x, y)` between reference images and live camera feeds fails because users stand at varying distances from the camera and have different body heights/proportions.
* **Decision:** Formulate pose alignment purely through normalized interior joint angles using 3D vector dot products ($\angle(\text{joint}_A, \text{joint}_B, \text{joint}_C)$) combined with torso-length normalization ($L_T = \|M_{\text{shoulder}} - M_{\text{hip}}\|$).
* **Consequences:**
  * Scale-invariant, distance-invariant, and translation-invariant matching.
  * Robust alignment scoring regardless of phone distance or focal length.

---

## ADR-003: Frame-Dropping Pipeline via CameraX STRATEGY_KEEP_ONLY_LATEST
* **Status:** Accepted
* **Context:** Slower mobile devices can experience frame queuing lag if ML inference takes longer than frame acquisition time, leading to delayed video feeds and unresponsive viewfinders.
* **Decision:** Configure CameraX `ImageAnalysis` with `STRATEGY_KEEP_ONLY_LATEST`.
* **Consequences:**
  * Dropped frames never queue up in memory.
  * Live viewfinder remains at 60 FPS without memory leaks or stutter.

---

## ADR-004: Dual-Theme Aesthetic Paradigm
* **Status:** Accepted
* **Context:** The design reference illustrates two distinct visual aesthetics: a playful, chic pastel blush theme for library/browsing and a high-contrast dark neon theme for the live camera viewfinder.
* **Decision:** Implement a dual-theme system (`PoseLightColorScheme` - Blush & Ivory and `PoseCameraDarkColorScheme` - Obsidian & Neon) mapped dynamically based on screen context.
* **Consequences:**
  * Maximizes OLED battery life during active camera sessions.
  * Provides high contrast for neon green/pink pose lines against live video feeds.
  * Preserves the playful, friendly brand identity in the library and discovery views.
