# Play Screenshot Harness Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

> **Execution note (2026-11-27):** Task 1 found that AGP test suites register no
> screenshot tasks while `android.newDsl=false`, so the implementation uses the
> standalone `com.android.compose.screenshot` plugin at `0.0.1-alpha16`. Where
> this plan says `app/src/playScreenshots`, read `app/src/screenshotTest`; where
> it says `updatePlayScreenshotsDefaultPlaystoreDebugTestSuite` /
> `testPlayScreenshotsDefaultPlaystoreDebugTestSuite`, read
> `updatePlaystoreDebugScreenshotTest` / `validatePlaystoreDebugScreenshotTest`.
> Reference images land in `app/src/screenshotTestPlaystoreDebug/reference/`.

**Goal:** Restore a committed, reproducible headless capture harness and regenerate the seven stale Play Store screenshots (plus their fastlane copies) from `main`.

**Architecture:** A committed Compose `screenshotTest` source set renders seven production Composables inside a harness-only six-destination frame. A Python export script copies the reference PNGs into the tracked `screenshots/` gallery and composes each onto the existing 1080×1920 Play canvas using the extended `compose_store_screenshot.py`.

**Tech Stack:** AGP 9.5.1, standalone Compose screenshot plugin `0.0.1-alpha16`, Kotlin 2.4.21, JDK 17, Python 3 stdlib + pytest.

**Spec:** `docs/superpowers/specs/2026-11-27-screenshot-harness-design.md`

## Global Constraints

- Work on branch `feat/play-screenshot-harness` created from `main`; never commit to `main`.
- Build-file changes are limited to `gradle.properties`, `app/build.gradle.kts`, and `gradle/libs.versions.toml` (already approved). Nothing else in the build may change.
- Screenshot engine and validation API are pinned to `0.0.1-alpha16`. Do not upgrade to alpha17.
- The harness lives only in `app/src/playScreenshots/kotlin/`. No production UI file may change.
- Captures are light theme at 411 dp width and 891 dp height, except Contribution (1000 dp) and Settings (900 dp). Output is 1079×2339 px.
- `android.builtInKotlin=false` and `android.newDsl=false` must remain in `gradle.properties`.
- Never hand-edit PNGs. Only the scripts may write them.
- Commit messages follow Conventional Commits.
- Python 3.11+ and pytest must be available. On this Alpine host they were installed with `apk add --no-cache python3 py3-pytest`.

## Review Focus

- A layoutlib read of a null `android.os.Build` field aborts composition with an NPE instead of rendering — the first render must succeed with populated string fields.
- Six bottom-navigation labels must each stay on one line at 411 dp; wrapping means the frame's horizontal padding is wrong.
- Long screens are clipped at the bottom — every capture must show its intended bottom content (nav present, matched card fully visible, no cut-off cards).
- The existing 1080×2400 → 823×1788 Stores composition must keep producing byte-identical geometry; a default-argument regression would silently shift the Stores asset.
- A preview rename or a duplicate reference file must fail the export loudly instead of composing the wrong image.
- Settings must render the Play profile, so vanilla-only features appear in the unavailable section rather than looking enabled.

---

### Task 1: Enable the AGP screenshot test suite

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `gradle.properties`
- Modify: `app/build.gradle.kts` (inside `android { }`, after `buildFeatures`)
- Create: `app/src/playScreenshots/kotlin/com/fossscout/app/screenshots/SmokePreview.kt` (deleted at the end of this task)

**Interfaces:**
- Consumes: nothing.
- Produces: Gradle tasks `:app:updatePlayScreenshotsDefaultPlaystoreDebugTestSuite` and `:app:testPlayScreenshotsDefaultPlaystoreDebugTestSuite`; reference directory `app/src/playScreenshotsDefaultPlaystoreDebug/reference/`.

- [ ] **Step 1: Write the failing check**

Create `app/src/playScreenshots/kotlin/com/fossscout/app/screenshots/SmokePreview.kt`:

```kotlin
package com.fossscout.app.screenshots

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.fossscout.core.ui.theme.FossScoutTheme

@PreviewTest
@Preview(widthDp = 411, heightDp = 891)
@Composable
fun SmokePreview() {
    FossScoutTheme {
        Text("FossScout")
    }
}
```

- [ ] **Step 2: Run the update task to verify it does not exist yet**

Run: `LD_PRELOAD=/lib/libgcompat.so.0 ./gradlew --no-daemon :app:updatePlayScreenshotsDefaultPlaystoreDebugTestSuite`
Expected: FAIL with "Task 'updatePlayScreenshotsDefaultPlaystoreDebugTestSuite' not found".

- [ ] **Step 3: Configure the suite**

In `gradle/libs.versions.toml`:

```toml
[versions]
screenshot = "0.0.1-alpha16"

[libraries]
screenshot-validation-api = { group = "com.android.tools.screenshot", name = "screenshot-validation-api", version.ref = "screenshot" }
```

In `gradle.properties`, append:

```properties
android.experimental.enableScreenshotTest=true
android.experimental.testSuiteSupport=true
```

In `app/build.gradle.kts`, inside `android { ... }`:

```kotlin
testOptions {
    screenshotTests.create("playScreenshots") {
        engineVersion = "0.0.1-alpha16"
        targetVariants.add("playstoreDebug")

        dependencies {
            implementation(libs.androidx.compose.ui.tooling)
            implementation(libs.screenshot.validation.api)
        }
    }
}
```

- [ ] **Step 4: Generate the reference image**

Run: `LD_PRELOAD=/lib/libgcompat.so.0 ./gradlew --no-daemon :app:updatePlayScreenshotsDefaultPlaystoreDebugTestSuite`
Expected: BUILD SUCCESSFUL and exactly one PNG in `app/src/playScreenshotsDefaultPlaystoreDebug/reference/` named `com.fossscout.app.screenshots.SmokePreview_*_0.png`.

If the task name is rejected, run `./gradlew :app:tasks --all | grep -i PlayScreenshots` and use the printed update task name for every later step.

If composition throws a null-pointer error on a `android.os.Build` field, complete Task 2 Step 1 first and return here.

- [ ] **Step 5: Verify the rendered dimensions and run the validation task**

Run: `python3 - <<'PY'` with the composer's `decode_png` on the generated file, printing `width height`.
Expected: `1079 2339`.

Run: `LD_PRELOAD=/lib/libgcompat.so.0 ./gradlew --no-daemon :app:testPlayScreenshotsDefaultPlaystoreDebugTestSuite`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 6: Remove the smoke preview and commit**

Delete `SmokePreview.kt` and its reference PNG, then:

```bash
git add gradle/libs.versions.toml gradle.properties app/build.gradle.kts
git commit -m "build: enable agp screenshot test suite"
```

---

### Task 2: Add the frame, fixtures, and seven previews

**Files:**
- Create: `app/src/playScreenshots/kotlin/com/fossscout/app/screenshots/ScreenshotFrame.kt`
- Create: `app/src/playScreenshots/kotlin/com/fossscout/app/screenshots/ScreenshotFixtures.kt`
- Create: `app/src/playScreenshots/kotlin/com/fossscout/app/screenshots/PlayScreenshots.kt`

**Interfaces:**
- Consumes: `:app:updatePlayScreenshotsDefaultPlaystoreDebugTestSuite`.
- Produces: `ScreenshotFrame(destination: NavDestination, content: @Composable () -> Unit)`, `enum class NavDestination(labelRes: Int, icon: ImageVector)` with `DISCOVER, INVENTORY, SAVED, STORES, SETTINGS, ABOUT`, and `ScreenshotFixtures` state builders. It also produces the preview function names `DiscoverLight`, `DiscoverSearch`, `MatchExact`, `SavedFavourites`, `CollectionsOverview`, `ContributionPreview`, `SettingsBasic`, which Task 4 matches by substring.

- [ ] **Step 1: Create the harness frame**

In `ScreenshotFrame.kt`, implement a harness-only copy of the app shell's bottom navigation:

```kotlin
enum class NavDestination(val labelRes: Int, val icon: ImageVector) {
    DISCOVER(R.string.nav_discover, Icons.Filled.Search),
    INVENTORY(R.string.nav_inventory, Icons.AutoMirrored.Filled.List),
    SAVED(R.string.nav_saved, Icons.Filled.Star),
    STORES(R.string.nav_stores, Icons.Filled.ShoppingCart),
    SETTINGS(R.string.nav_settings, Icons.Filled.Settings),
    ABOUT(R.string.nav_about, Icons.Filled.Info),
}

@Composable
fun ScreenshotFrame(destination: NavDestination, content: @Composable () -> Unit)
```

`ScreenshotFrame` wraps `content` in `FossScoutTheme` and `Scaffold(bottomBar = { NavigationBar { ... } })`, using `NavigationBarItem` with `selected = item == destination`, a no-op `onClick`, `stringResource(item.labelRes)` as both label and icon content description, and `Modifier.padding(innerPadding)` on the content. Add a KDoc note that this duplicates the shell for capture only; production navigation stays in `FossScoutApp.kt`.

If the first render fails with an NPE on `android.os.Build.FINGERPRINT` (or another null `Build` string field), add a top-level `private val buildFields = initializeBuildFields()` in `PlayScreenshots.kt` that reflectively sets `FINGERPRINT`, `MANUFACTURER`, `MODEL`, `DEVICE`, `BRAND`, `PRODUCT`, `ID`, `TAGS`, `TYPE`, and `HARDWARE` to non-null strings. Do not change `Build.VERSION.SDK_INT`.

- [ ] **Step 2: Create the fixture states**

In `ScreenshotFixtures.kt`, expose `object ScreenshotFixtures` with these builders. Use named arguments; read each state class for required parameters.

- `projects = ProjectRepository().getAll()` (12 bundled projects). `savedIds = setOf("signal", "joplin", "organic-maps", "f-droid")`.
- `discover()` → `DiscoverUiState(projects = projects, savedIds = savedIds, isSavedStateLoading = false)`.
- `discoverSearch()` → same plus `query = "privacy"` and `category = ProjectCategory.PRIVACY`.
- `match()` → a `MatchUiState` whose decision is:

```kotlin
val primary = MatchCandidate(
    appKey = "org.thoughtcrime.securesms",
    level = MatchLevel.L1,
    storeId = BuiltInStores.FDROID_ID,
    storeName = "F-Droid",
    packageName = "org.thoughtcrime.securesms",
    displayName = "Signal",
    summary = "Private messenger with end-to-end encryption.",
    license = "AGPL-3.0",
    sourceUrl = "https://github.com/signalapp/Signal-Android",
    versionName = "7.20.1",
    versionCode = 120001,
    confidence = ConfidenceLabel.HIGH,
    reasons = listOf("Package identity matches exactly"),
    categories = listOf("Internet", "Security"),
)
val decision = MatchDecision(
    appKey = "org.thoughtcrime.securesms",
    label = "Signal",
    packageName = "org.thoughtcrime.securesms",
    level = MatchLevel.L1,
    outcome = MatchOutcome.MATCH,
    confidence = ConfidenceLabel.HIGH,
    primary = primary,
    coverage = CoverageSnapshot(
        checkedAtEpochMillis = 1_790_000_000_000L,
        stores = listOf(
            StoreCoverage(BuiltInStores.FDROID_ID, "F-Droid", CoverageStatus.CHECKED),
            StoreCoverage(BuiltInStores.IZZY_ON_DROID_ID, "IzzyOnDroid", CoverageStatus.CHECKED),
        ),
    ),
    reasons = listOf("Package identity matches exactly"),
)
MatchUiState(query = "org.thoughtcrime.securesms", decision = decision)
```

- `favourites()` → `FavouritesUiState` with four `Favourite` entries (`signal`, `joplin`, `organic-maps`, `f-droid`), `displayName` matching the catalog, `preferredStoreId = StoreId(BuiltInStores.FDROID_ID)` on two, one note on Joplin, tags `setOf("privacy")`, `setOf("notes")`, `setOf("offline")`; `storeOptions = listOf(FavouriteStoreOption(StoreId(BuiltInStores.FDROID_ID), "F-Droid"), FavouriteStoreOption(StoreId(BuiltInStores.IZZY_ON_DROID_ID), "IzzyOnDroid"))`; `installedStates = mapOf(AppKey("signal") to InstalledState.INSTALLED, AppKey("joplin") to InstalledState.NOT_INSTALLED, AppKey("organic-maps") to InstalledState.INSTALLED, AppKey("f-droid") to InstalledState.INSTALLED)`; `isInstalledStateLoading = false`; `isLoading = false`.
- `collections()` → `CollectionsUiState` with two `AppCollection`s: "Privacy toolkit" (signal, f-droid) and "Offline essentials" (joplin, organic-maps, kiwix), `favourites = favourites().favourites`, `selectedCollectionId = null`, `isLoading = false`.
- `contributionPreview()` → build the report with the real builder:

```kotlin
val report = ContributionReportBuilder().build(
    ContributionRequest(
        environment = ContributionEnvironment(appVersionName = "0.1.1", appVersionCode = 2, profile = "playstore"),
        context = ContributionContext(
            kind = ReportKind.WRONG_MATCH,
            featureId = FeatureId.MATCHING,
            operation = ReportOperation.MATCH_APP,
            packageName = "org.thoughtcrime.securesms",
            expectedStore = "Signal",
            observedResult = "Matched to a different app",
        ),
        createdAtEpochMillis = 1_790_000_000_000L,
    ),
)
ContributionUiState(preview = report)
```

Read `ContributionContext` for any additional required parameters before writing this.

- `settings()` → use `FeatureRegistry(BuildProfile("playstore", setOf(Capability.MANUAL_PACKAGE_SELECTION, Capability.STORE_INDEX_NETWORK, Capability.SHARE_IMPORT_EXPORT, Capability.CUSTOM_STORE_ADAPTERS)), FeatureCatalog.all)` to produce `states = FeatureCatalog.all.map { registry.state(it.id) }`, then mirror `FeatureSettingsViewModel.buildUiState` (read it) to fill `basicItems`, `advancedItems`, and `unavailableStates`. Set `isLoading = false`, `showAdvanced = false`.

- [ ] **Step 3: Add the seven preview functions**

In `PlayScreenshots.kt`, add one `@PreviewTest @Preview(widthDp = 411, heightDp = …)` per screen. Every preview calls `ScreenshotFrame(destination) { Screen(...) }` with no-op lambdas for callbacks.

| Function | Destination | Screen | Height | State |
| --- | --- | --- | --- | --- |
| `DiscoverLight` | DISCOVER | `DiscoverScreen` | 891 | `discover()` |
| `DiscoverSearch` | DISCOVER | `DiscoverScreen` | 891 | `discoverSearch()` |
| `MatchExact` | INVENTORY | `MatchScreen` | 891 | `match()`, `onBack = {}` |
| `SavedFavourites` | SAVED | `FavouritesScreen` | 891 | `favourites()`, `showSharing = true` |
| `CollectionsOverview` | SAVED | `CollectionsScreen` | 891 | `collections()`, `showSharing = true` |
| `ContributionPreview` | SETTINGS | `ContributionScreen` | 1000 | `contributionPreview()` |
| `SettingsBasic` | SETTINGS | `FeatureSettingsScreen` | 900 | `settings()` |

`MatchScreen` receives `showTrustBadges = false` so the capture represents the Play build. `FeatureSettingsScreen` receives `onOpenBackup = {}` and `onOpenContribution = {}`.

- [ ] **Step 4: Render and inspect**

Run: `LD_PRELOAD=/lib/libgcompat.so.0 ./gradlew --no-daemon :app:updatePlayScreenshotsDefaultPlaystoreDebugTestSuite`
Expected: BUILD SUCCESSFUL and exactly 7 PNGs in the reference directory.

Run: `python3 - <<'PY'` with `decode_png` to print every file's `width height`.
Expected: each is `1079 2339`.

Open each PNG and confirm: nav is present with the intended destination highlighted, six labels are each on one line, no card is clipped mid-content, light theme colors match the app, and Settings shows trust badges under unavailable (Play profile).

- [ ] **Step 5: Run the validation task and commit**

Run: `LD_PRELOAD=/lib/libgcompat.so.0 ./gradlew --no-daemon :app:testPlayScreenshotsDefaultPlaystoreDebugTestSuite`
Expected: BUILD SUCCESSFUL.

```bash
git add app/src/playScreenshots app/src/playScreenshotsDefaultPlaystoreDebug
git commit -m "test(screenshots): add committed play capture harness"
```

---

### Task 3: Support 411×891 captures in the composer

**Files:**
- Modify: `.github/scripts/compose_store_screenshot.py`
- Test: `.github/scripts/tests/test_compose_store_screenshot.py`

**Interfaces:**
- Consumes: `compose(template, capture, capture_top, capture_bottom, target_x, target_y, target_width, target_height, radius)`.
- Produces: `compose_store_screenshot(capture_path, template_path, play_out, fastlane_out, *, capture_top=CAPTURE_TOP, capture_bottom=CAPTURE_BOTTOM)` and CLI flags `--capture-top` and `--capture-bottom`.

- [ ] **Step 1: Write the failing tests**

Add to `ComposeTests`:

```python
def test_custom_capture_bounds_use_full_height(self) -> None:
    frame = (10, 20, 30)
    template = solid_image(32, 32, 3, frame)
    pixels = bytearray()
    for y in range(30):
        color = (255, 0, 0) if y == 0 else (0, 0, 255) if y == 29 else (0, 255, 0)
        pixels.extend(bytes(color) * 20)
    capture = compose_module.PngImage(20, 30, 3, bytes(pixels))

    output = compose_module.compose(
        template, capture,
        capture_top=0, capture_bottom=30,
        target_x=4, target_y=4, target_width=24, target_height=24, radius=4,
    )

    self.assertEqual(output.pixel(16, 4), (255, 0, 0))
    self.assertEqual(output.pixel(16, 27), (0, 0, 255))
```

Add to a new `ComposeStoreScreenshotArgsTests`:

```python
def test_defaults_preserve_emulator_geometry(self) -> None:
    args = compose_module.parse_args(["--capture", "c.png", "--template", "t.png", "--play-out", "p.png", "--fastlane-out", "f.png"])
    self.assertEqual((args.capture_top, args.capture_bottom), (84, 2274))

def test_custom_capture_geometry_is_parsed(self) -> None:
    args = compose_module.parse_args(["--capture", "c.png", "--template", "t.png", "--play-out", "p.png", "--fastlane-out", "f.png", "--capture-top", "0", "--capture-bottom", "2339"])
    self.assertEqual((args.capture_top, args.capture_bottom), (0, 2339))

def test_store_composition_accepts_non_emulator_dimensions(self) -> None:
    template = solid_image(1080, 1920, 3, (10, 20, 30))
    capture = solid_image(1079, 60, 3, (200, 100, 50))
    with tempfile.TemporaryDirectory() as directory:
        root = Path(directory)
        template_path, capture_path = root / "t.png", root / "c.png"
        compose_module.encode_png(template_path, template)
        compose_module.encode_png(capture_path, capture)
        result = compose_module.compose_store_screenshot(
            capture_path, template_path, root / "p.png", root / "f.png",
            capture_top=0, capture_bottom=60,
        )
    self.assertEqual((result["width"], result["height"]), (1080, 1920))
```

- [ ] **Step 2: Run the tests to verify they fail**

Run: `python3 -m pytest .github/scripts/tests/test_compose_store_screenshot.py -q`
Expected: FAIL — `parse_args` returns no `capture_top`; unexpected keyword argument `capture_top`.

- [ ] **Step 3: Implement the geometry arguments**

Remove the two hard dimension checks in `compose_store_screenshot`. Replace them with a bounds check:

```python
if not 0 <= capture_top < capture_bottom <= capture.height:
    raise ValueError(
        f"capture rows {capture_top}..{capture_bottom} are outside "
        f"a {capture.height}-row capture"
    )
```

Add keyword-only `capture_top`/`capture_bottom` parameters defaulting to the module constants and pass them to `compose`. Add the matching `parse_args` options with the same defaults and forward them from `main`.

- [ ] **Step 4: Run the tests to verify they pass**

Run: `python3 -m pytest .github/scripts/tests/test_compose_store_screenshot.py -q`
Expected: all tests pass.

- [ ] **Step 5: Commit**

```bash
git add .github/scripts/compose_store_screenshot.py .github/scripts/tests/test_compose_store_screenshot.py
git commit -m "feat(scripts): allow custom capture bounds for store composition"
```

---

### Task 4: Export reference captures to tracked and Play assets

**Files:**
- Create: `.github/scripts/update_play_screenshots.py`
- Test: `.github/scripts/tests/test_update_play_screenshots.py`

**Interfaces:**
- Consumes: `compose_store_screenshot(capture, template, play_out, fastlane_out, capture_top=…, capture_bottom=…)` from Task 3.
- Produces: `CAPTURES: tuple[Capture, ...]` where `Capture` is a frozen dataclass with `preview: str`, `tracked: Path`, `play: Path`, `fastlane: Path`; `match_reference(reference_dir: Path, preview: str) -> Path`; `run(reference_dir: Path, *, compose=compose_store_screenshot) -> list[str]`.

- [ ] **Step 1: Write the failing tests**

```python
import tempfile
import unittest
from pathlib import Path

import update_play_screenshots as module


class MatchReferenceTests(unittest.TestCase):
    def test_finds_the_single_reference_for_a_preview(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            expected = root / "com.fossscout.app.screenshots.DiscoverLight_ab12_0.png"
            expected.write_bytes(b"png")
            self.assertEqual(module.match_reference(root, "DiscoverLight"), expected)

    def test_missing_reference_fails_loudly(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            with self.assertRaises(SystemExit):
                module.match_reference(Path(directory), "DiscoverLight")

    def test_ambiguous_reference_fails_loudly(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            (root / "DiscoverLight_a_0.png").write_bytes(b"a")
            (root / "DiscoverLight_b_0.png").write_bytes(b"b")
            with self.assertRaises(SystemExit):
                module.match_reference(root, "DiscoverLight")


class RunTests(unittest.TestCase):
    def test_copies_every_capture_and_composes_each_target(self) -> None:
        calls = []
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            reference_dir = root / "reference"
            reference_dir.mkdir()
            for capture in module.CAPTURES:
                (reference_dir / f"com.fossscout.app.screenshots.{capture.preview}_x_0.png").write_bytes(b"raw")
            module.run(reference_dir, compose=lambda *a, **k: calls.append((a, k)))
        self.assertEqual(len(calls), len(module.CAPTURES))
        self.assertEqual({call[1]["capture_top"] for call in calls}, {0})
        self.assertEqual({call[1]["capture_bottom"] for call in calls}, {2339})
        self.assertEqual(len(module.CAPTURES), 7)
```

- [ ] **Step 2: Run the tests to verify they fail**

Run: `python3 -m pytest .github/scripts/tests/test_update_play_screenshots.py -q`
Expected: FAIL with `ModuleNotFoundError: No module named 'update_play_screenshots'`.

- [ ] **Step 3: Implement the script**

The script resolves the repository root from `__file__`, then for each entry in `CAPTURES`: `match_reference`, `shutil.copyfile` to the tracked gallery path, and call `compose(reference, template=<current Play PNG>, play_out=<Play PNG>, fastlane_out=<fastlane PNG>, capture_top=0, capture_bottom=<capture height>)`. Print `preview → tracked / play / fastlane` lines. The `compose` callable is a keyword argument defaulting to the imported function so tests can stub it.

`CAPTURES` is exactly:

| preview | tracked | play | fastlane |
| --- | --- | --- | --- |
| `DiscoverLight` | `screenshots/01-discover-light.png` | `docs/play-store/graphics/phone-screenshots/01-discover.png` | `fastlane/metadata/android/en-US/images/phoneScreenshots/1.png` |
| `DiscoverSearch` | `screenshots/02-discover-search.png` | `docs/play-store/graphics/phone-screenshots/02-search.png` | `fastlane/metadata/android/en-US/images/phoneScreenshots/2.png` |
| `MatchExact` | `screenshots/07-match-exact-result.png` | `docs/play-store/graphics/phone-screenshots/03-foss-match.png` | `fastlane/metadata/android/en-US/images/phoneScreenshots/3.png` |
| `SavedFavourites` | `screenshots/13-saved-favourites.png` | `docs/play-store/graphics/phone-screenshots/05-saved-projects.png` | `fastlane/metadata/android/en-US/images/phoneScreenshots/5.png` |
| `CollectionsOverview` | `screenshots/15-collections.png` | `docs/play-store/graphics/phone-screenshots/06-collections.png` | `fastlane/metadata/android/en-US/images/phoneScreenshots/6.png` |
| `ContributionPreview` | `screenshots/21-contribution-preview.png` | `docs/play-store/graphics/phone-screenshots/07-contribution-preview.png` | `fastlane/metadata/android/en-US/images/phoneScreenshots/7.png` |
| `SettingsBasic` | `screenshots/22-settings-basic.png` | `docs/play-store/graphics/phone-screenshots/08-settings.png` | `fastlane/metadata/android/en-US/images/phoneScreenshots/8.png` |

Never touch `04-stores.png` or `4.png`; those stay owned by the Device Smoke Test.

- [ ] **Step 4: Run the tests to verify they pass**

Run: `python3 -m pytest .github/scripts/tests/test_update_play_screenshots.py -q`
Expected: all tests pass.

- [ ] **Step 5: Commit**

```bash
git add .github/scripts/update_play_screenshots.py .github/scripts/tests/test_update_play_screenshots.py
git commit -m "feat(scripts): export play screenshots from capture harness"
```

---

### Task 5: Regenerate the assets and document the workflow

**Files:**
- Modify: `screenshots/01-discover-light.png`, `02-discover-search.png`, `07-match-exact-result.png`, `13-saved-favourites.png`, `15-collections.png`, `21-contribution-preview.png`, `22-settings-basic.png`
- Modify: `docs/play-store/graphics/phone-screenshots/01-discover.png`, `02-search.png`, `03-foss-match.png`, `05-saved-projects.png`, `06-collections.png`, `07-contribution-preview.png`, `08-settings.png`
- Modify: `fastlane/metadata/android/en-US/images/phoneScreenshots/1.png`, `2.png`, `3.png`, `5.png`, `6.png`, `7.png`, `8.png`
- Modify: `SCREENSHOT_CHECKLIST.md`
- Modify: `docs/play-store/README.md`
- Modify: `docs/superpowers/specs/features/STATUS.md`

**Interfaces:**
- Consumes: Task 2's reference images and Task 4's script.
- Produces: refreshed gallery, Play listing, and fastlane images.

- [ ] **Step 1: Capture and export**

Run, in order:

```bash
LD_PRELOAD=/lib/libgcompat.so.0 ./gradlew --no-daemon :app:updatePlayScreenshotsDefaultPlaystoreDebugTestSuite
python3 .github/scripts/update_play_screenshots.py
```

Expected: 7 lines printed, each naming a tracked, Play, and fastlane path.

- [ ] **Step 2: Verify dimensions and spot-check the output**

Run: `python3 - <<'PY'` printing every touched file's dimensions. Expected: all seven `screenshots/*.png` are `1079 2339`; all fourteen Play/fastlane files are `1080 1920`.

Open the seven Play PNGs and confirm the framed canvas is intact, content fills the rounded panel, and no old icon (heart) or old badge remains.

- [ ] **Step 3: Rewrite `SCREENSHOT_CHECKLIST.md`**

Replace the "restore/remove temporary harness" items with the committed workflow: suite flags, `LD_PRELOAD` command, the seven previews and their heights, the export command, and the Play/fastlane mapping. Keep the environment notes (Alpine, layoutlib, `Build` fields) and the open UI observations. Add a "Regenerate after a UI change" section containing the two commands plus `python3 -m pytest .github/scripts/tests -q`.

- [ ] **Step 4: Update `docs/play-store/README.md`**

Remove the 2026-11-25 release warning. State that all seven headless-derived screenshots are regenerated from `main` by the committed harness and `update_play_screenshots.py`, name the preview that feeds each Play slot, and keep the Stores row unchanged.

- [ ] **Step 5: Update `STATUS.md`**

Remove the "seven other Play screenshots still need recapture" sentence and note that the harness is committed and the Play assets are regenerated. Leave the device-verification and Play Console items unchanged.

- [ ] **Step 6: Run the full verification**

```bash
python3 -m pytest .github/scripts/tests -q
LD_PRELOAD=/lib/libgcompat.so.0 ./gradlew --no-daemon :app:testPlayScreenshotsDefaultPlaystoreDebugTestSuite
./gradlew test lint assemblePlaystoreDebug assembleVanillaDebug
```

Expected: pytest passes; screenshot validation passes; unit tests, lint, and both debug APKs succeed.

- [ ] **Step 7: Commit and open the PR**

```bash
git add screenshots docs/play-store fastlane SCREENSHOT_CHECKLIST.md docs/superpowers/specs/features/STATUS.md
git commit -m "docs(screenshots): refresh play assets from committed harness"
gh pr create --title "Restore the Play screenshot harness" --body "Restores a committed AGP test-suite capture harness, regenerates the seven stale Play and fastlane screenshots, and documents the workflow. Verified with the screenshot suite, pytest, unit tests, lint, and both debug APKs."
```
