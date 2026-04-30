# Closet Media Entry Polish Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add real camera/gallery entry points for garment photos, collapse Home filters by default, and Chinese-localize visible tags.

**Architecture:** Keep media orchestration in the Compose app layer using Android activity-result contracts. Keep image persistence in `GarmentImageStorage`, and keep `ClosetViewModel` responsible only for saving a complete `GarmentDraft` through repository busy/error handling. Keep UI state local where it is purely presentational, such as filter expansion.

**Tech Stack:** Kotlin, Jetpack Compose, Activity Result APIs, Room, app-private file storage, JUnit, Compose Android tests.

---

### Task 1: Image Storage And ViewModel Boundary

**Files:**
- Modify: `app/src/main/java/li/imvanessa/ohmycloset/storage/GarmentImageStorage.kt`
- Modify: `app/src/main/java/li/imvanessa/ohmycloset/ui/ClosetViewModel.kt`
- Test: `app/src/test/java/li/imvanessa/ohmycloset/ui/ClosetViewModelTest.kt`

- [ ] **Step 1: Write the failing unit test**

Add or update a test named `addGarmentStoresProvidedLocalImagePath` that calls `viewModel.addGarment(draft)` with `imagePath = "/local/camera.png"` and asserts the repository receives that same path.

- [ ] **Step 2: Run the test to verify RED**

Run:

```bash
./gradlew :app:testDebugUnitTest --tests 'li.imvanessa.ohmycloset.ui.ClosetViewModelTest.addGarmentStoresProvidedLocalImagePath'
```

Expected: fail because `addGarment` still requires an image-path supplier or overwrites the draft image path.

- [ ] **Step 3: Implement minimal boundary change**

Change `ClosetViewModel.addGarment` so it accepts a complete `GarmentDraft` and calls `repository.addGarment(draft)` inside the existing busy/error wrapper.

- [ ] **Step 4: Add image persistence helpers**

Extend `FileGarmentImageStorage` with:
- a method to create a camera capture target returning a `Uri` and local path.
- a method to copy a selected gallery `Uri` into app-private garment storage.

- [ ] **Step 5: Verify GREEN**

Run:

```bash
./gradlew :app:testDebugUnitTest
```

Expected: pass.

### Task 2: Add Screen Media Actions And Chinese Tags

**Files:**
- Modify: `app/src/main/java/li/imvanessa/ohmycloset/OhMyClosetApp.kt`
- Modify: `app/src/main/java/li/imvanessa/ohmycloset/domain/ClosetModels.kt`
- Modify: `app/src/main/java/li/imvanessa/ohmycloset/domain/ClosetStatsCalculator.kt`
- Modify: `app/src/main/java/li/imvanessa/ohmycloset/ui/ClosetScreens.kt`
- Modify: `app/src/main/AndroidManifest.xml`
- Create if needed: `app/src/main/res/xml/file_paths.xml`
- Test: `app/src/androidTest/java/li/imvanessa/ohmycloset/ui/ClosetFlowTest.kt`

- [ ] **Step 1: Write failing Compose assertions**

Update the smoke test to expect Chinese labels such as `下装`, `黑色`, `冬季`, `正式`, and assert `保存衣物` is disabled before selecting an image. The media picker itself can be represented in tests by an injected add-screen selected-image path if direct system picker automation is not practical.

- [ ] **Step 2: Run androidTest compile for RED**

Run:

```bash
./gradlew :app:compileDebugAndroidTestKotlin
```

Expected: fail before the UI APIs and Chinese labels exist.

- [ ] **Step 3: Implement media actions**

Use `rememberLauncherForActivityResult` with `ActivityResultContracts.TakePicture` and `ActivityResultContracts.PickVisualMedia`. Wire `拍照` and `从相册选择` buttons to update the selected local image path passed into `AddScreen`.

- [ ] **Step 4: Chinese-localize tag source values**

Replace visible system tag values with Chinese values in `SystemTags`, update defaults to first list entries, and update generated draft defaults for style/scene/material/note to Chinese.

- [ ] **Step 5: Verify UI compile and unit tests**

Run:

```bash
./gradlew :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin
```

Expected: pass.

### Task 3: Collapsible Home Filters And APK

**Files:**
- Modify: `app/src/main/java/li/imvanessa/ohmycloset/ui/ClosetScreens.kt`
- Test: `app/src/androidTest/java/li/imvanessa/ohmycloset/ui/ClosetFlowTest.kt`

- [ ] **Step 1: Add failing filter collapse assertions**

Update the smoke test to assert `展开筛选` is visible by default, category chips are not visible until expanded, and `收起筛选` collapses them again.

- [ ] **Step 2: Implement collapsible filter UI**

Add `rememberSaveable` filter expansion state in `HomeScreen`. Show a compact summary row by default and only render the `FlowRow` chips when expanded.

- [ ] **Step 3: Run full verification**

Run:

```bash
./gradlew --rerun-tasks :app:testDebugUnitTest :app:assembleDebug :app:compileDebugAndroidTestKotlin
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 4: Generate local APK copy**

Copy:

```bash
cp app/build/outputs/apk/debug/app-debug.apk /Users/blue/Desktop/code/oh_my_closet/oh-my-closet-m1-media-debug.apk
```

Expected: APK exists and is installable as a debug build.
