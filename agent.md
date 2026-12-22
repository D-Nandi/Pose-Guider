# Agent Operating Manual & Live Memory Architecture

> **Notice:** The canonical documentation is located at [docs/agent.md](file:///e:/D%20drive/coding/html%20css%20projects/Pose-Guider/docs/agent.md). This root copy is provided for top-level agent discovery.

**Document Version:** 1.0.0  
**Project:** PoseGuider (Production Grade Offline Camera App)  
**Objective:** Enforce zero-redundancy engineering, test-driven development (TDD), live memory synchronization, and clean architectural integrity across all development sessions.

---

## 1. Core Operating Principles

1. **Single Source of Truth (SSOT):**
   * Specifications in `docs/PRD.md` and `docs/DESIGN_SYSTEM.md` are binding. Never improvise conflicting layouts, color tokens, or mathematical formulas.
   * Project status and memory registers reside exclusively under `docs/memory/`.

2. **Zero Redundancy & Anti-Duplication Protocol:**
   * Before creating any class, function, or file, query the codebase to verify whether equivalent functionality exists.
   * Never duplicate constants, math logic, or UI components. Consolidate into domain models, utility mappers, or theme design tokens.
   * Avoid copy-pasting code blocks; employ functional composition and Kotlin extension functions.

3. **Strict Test-Driven Development (TDD):**
   * **Rule of First Test:** No domain use case, coordinate transform, or pose matching logic shall be committed without a corresponding failing unit test written and verified first.
   * Target **100% unit test coverage** on mathematical algorithms in `domain/usecase/` and `ml/CoordinateMapper.kt`.

4. **Zero-Allocation in Hot Loops (60 FPS Performance Mandate):**
   * Code executed inside CameraX `ImageAnalysis.analyze()` and Compose `Canvas.drawBehind()` / `drawWithContent()` runs 30 to 60 times per second.
   * **Never** instantiate objects, allocate new `Path` instances, create temporary `ArrayList`s, or trigger autoboxing inside these hot loops. Pre-allocate and mutate reusable buffers.

5. **Lifecycle & Resource Leak Defense:**
   * Hardware delegates (MediaPipe GPU delegate, CameraX lifecycle use cases, Bitmaps, and SoundPool instances) must be explicitly disposed of during lifecycle transitions (`onCleared()`, `ON_PAUSE`, `ON_DESTROY`).

---

## 2. Live Memory Architecture

To ensure continuity across multiple sessions, avoid duplicate work, and keep context fresh without token bloat, the agent maintains a live memory state machine in the `docs/memory/` directory:

```text
docs/memory/
├── active_context.md       # Current operational focus, active tasks, blockers
├── system_patterns.md      # Architectural patterns, data models, coding conventions
├── progress.md             # Milestone checklist, test passes, completion metrics
└── decisions.md            # Architectural Decision Records (ADRs) with rationale
```

### 2.1 Live Memory Synchronization Workflow

```mermaid
flowchart TD
    Start([Session Starts]) --> ReadMem[Read docs/memory/active_context.md]
    ReadMem --> VerifyState[Verify Existing Codebase & Git Status]
    VerifyState --> ExecuteWork[Execute Task via TDD: Red -> Green -> Refactor]
    ExecuteWork --> RunTests[Run Test Suite & Linters]
    RunTests --> UpdateMem[Update docs/memory/ Progress & Context]
    UpdateMem --> End([Turn Complete])
```

1. **Session Bootstrapping:** At the beginning of any development task, read `docs/memory/active_context.md` and `docs/memory/progress.md` to establish the exact state of work.
2. **Change Verification:** Inspect existing directories and files before performing any write operations to avoid overwriting or creating redundant classes.
3. **Session Checkpoint:** At the end of every task or milestone, update:
   * `active_context.md`: Record what was modified, immediate next step, and any known blockers.
   * `progress.md`: Check off completed items with timestamps and test validation evidence.
   * `decisions.md`: Document any significant architectural choices or design trade-offs.

---

## 3. Test-Driven Development (TDD) Protocols

### 3.1 The TDD Cadence
1. **Red Phase:**
   * Create test file under `app/src/test/java/com/poseguider/app/...`
   * Define assertions for expected behavior, edge cases (e.g. angle normalization across $180^\circ$ boundary, occluded joints with zero confidence, selfie camera mirroring).
   * Run the test suite: verify that the test fails for the expected reason (class or method missing or returning stub default).
2. **Green Phase:**
   * Write the minimum production code necessary to pass the failing test.
   * Avoid premature optimization or unneeded feature creep.
3. **Refactor Phase:**
   * Eliminate code duplication, improve naming, optimize vector math, and ensure zero-allocation compliance.
   * Re-run tests to confirm 100% pass rate.

### 3.2 Testing Boundaries & Test Types

| Test Layer | Framework / Tools | Scope | SLA |
|---|---|---|---|
| **Domain Math Tests** | JUnit 5 / JUnit 4, Truth | Vector dot products, interior joint angles, torso length normalization, score clamping, EMA smoothing | Fast (< 50ms per test) |
| **Pipeline Coordinate Tests** | JUnit 4, Mockito/Mockk | Lens rotation, front camera mirror flip, aspect ratio bounding box mapping | Fast (< 50ms per test) |
| **Data / Room Tests** | Room In-Memory DB, Robolectric | SQLite DAO inserts, queries, asset preload parsing | Medium (< 500ms) |
| **ViewModel State Tests** | Kotlinx Coroutines Test, Turbine | `StateFlow` emissions, timer countdowns, series burst state transitions | Fast (< 200ms) |
| **UI Component Previews** | Jetpack Compose `@Preview`, Robolectric | Visual alignment of Category cards, Shutter button, Opacity slider | Snapshot validation |

---

## 4. Coding Standards & Architectural Boundaries

### 4.1 Clean Architecture Layering

```
[ UI Layer (Jetpack Compose + ViewModels) ]
                     │  Depends on (Interfaces & UseCases)
                     ▼
[ Domain Layer (Models, UseCases, Math) ]  <-- Pure Kotlin (Zero Android Framework dependencies)
                     ▲
                     │  Implements
[ Data & ML Layer (Room, CameraX, MediaPipe, Assets) ]
```

* **Domain Layer Purity:** Classes in `domain/` must **never** import `android.*` packages (with the sole exception of standard annotations like `@Keep` if needed). Use pure Kotlin data classes and interfaces.
* **Repository Pattern:** `PoseRepository` interface lives in `domain/repository/`. Implementation `PoseRepositoryImpl` lives in `data/repository/` and mediates between Room DB and APK assets.
* **MVI-style State Flow:** ViewModels expose a single immutable `StateFlow<ScreenUiState>` and accept actions via a sealed `ScreenUiEvent`.

### 4.2 Kotlin Best Practices
* Use immutable properties (`val`) by default.
* Use `data class` for domain entities and UI states.
* Use `sealed interface` for UI states and user interactions.
* Use Kotlin Coroutines and `Flow` for asynchronous streams.
* Keep functions small, focused, and pure where practical.
* Never swallow exceptions; propagate domain-specific `Result<T>` types.

---

## 5. Prevention of Redundancy & Duplication Checklist

Before submitting code, verify each item:
- [ ] No duplicate model classes (e.g. only one `PoseGuide` domain model, mapped cleanly to/from `PoseGuideEntity`).
- [ ] No duplicate color or typography definitions; all UI elements reference `PoseTheme` tokens.
- [ ] No hardcoded string literals in UI; all strings reside in `res/values/strings.xml`.
- [ ] No duplicate vector math methods; all angle and distance calculations reside in `CalculatePoseMatchUseCase.kt` and its companion math helpers.
- [ ] No redundant CameraX or MediaPipe initializations; delegates are managed as Hilt singletons or lifecycle-scoped components.
- [ ] Memory state files in `docs/memory/` reflect the current state.
