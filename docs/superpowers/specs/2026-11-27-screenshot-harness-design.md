# Play screenshot harness restoration

## Intent

The seven headless-derived Play screenshots predate the saved-star icons, the
F20 correction UI, and F04 store health. Recapture them reproducibly from
`main` so the Play listing matches the Play build that will be uploaded.

## Goals

- A committed harness that renders the seven Play source screens from the Play
  build, without a device or emulator.
- One Gradle command regenerates the captures; the existing composition step
  produces the 1080 × 1920 Play and fastlane images.
- The commands and provenance are documented, so a later UI change can rerun
  the captures instead of hand-editing PNGs.

## Non-goals

- Refreshing the other 17 gallery captures in `screenshots/`.
- Real-device or emulator evidence; the captures remain examples.
- Refactoring production UI so the full app shell can be previewed.
- Changing CI workflows.

## Anti-goals

- Hand-edited or invented screenshots.
- Showing vanilla-only F21 trust badges in Play images.

## Constraints

- Approved build-file changes are limited to `gradle.properties`,
  `app/build.gradle.kts`, and `gradle/libs.versions.toml`.
- AGP 9.5.1 deprecates the standalone `com.android.compose.screenshot` plugin,
  but AGP test suites register no screenshot tasks while this project runs with
  `android.newDsl=false`. The standalone plugin at engine `0.0.1-alpha16` is the
  only path that works without the built-in-Kotlin migration (issue #31).
- The Alpine/musl host needs `libgcompat` preloaded for layoutlib, and the
  preview must fill null `android.os.Build` fields.
- Capture geometry stays 411 × 891 dp and Play output stays 1080 × 1920.

## Approaches

1. **Standalone screenshot plugin at engine `0.0.1-alpha16` (chosen).** The
   AGP test-suite path registers no tasks under `android.newDsl=false`, because
   screenshot suites attach through new-DSL variant builders and the Kotlin
   plugin has no suite integration. The legacy plugin renders correctly on this
   AGP/Kotlin combination and keeps the capture committed to the repo.
2. **AGP test-suites screenshot source set.** The supported path on AGP 9.5,
   but it requires enabling the new DSL and the built-in-Kotlin migration
   (issue #31); rejected as out of scope.
3. **Emulator/adb capture in CI.** Real rendering, but brittle navigation
   scripting and slow iteration; rejected for routine recaptures.
4. **Docs-only deferral.** Leaves the Play assets stale; rejected.

## Design

- `app/build.gradle.kts` applies `com.android.compose.screenshot` and adds the
  `screenshotTest` source-set dependencies (`ui-tooling` and the validation
  API); `gradle.properties` enables screenshot tests and keeps unit-test
  components for every variant.
- `app/src/screenshotTest/kotlin/com/fossscout/app/screenshots/` contains:
  - `ScreenshotFrame.kt`: the app's six-destination scaffold, with labels from
    resources, wrapping each screen. It is harness code, not production UI.
  - `ScreenshotFixtures.kt`: static UI states and sample projects for Discover,
    match, favourites, collections, contribution, and settings.
  - `PlayScreenshots.kt`: seven `@PreviewTest` previews, one per Play source.
- Reference images land in
  `app/src/screenshotTestPlaystoreDebug/reference/`; a small committed script
  maps them onto the tracked `screenshots/` file names.
- `compose_store_screenshot.py` gains optional capture geometry arguments with
  the current defaults unchanged, so 1079 × 2339 captures reuse the same
  composition. Each destination uses its current Play PNG as the template, as
  the Stores screenshot already does.
- Docs updated: `SCREENSHOT_CHECKLIST.md`, `docs/play-store/README.md`, and the
  screenshot row in `STATUS.md`.

## Verification

- `LD_PRELOAD=/lib/libgcompat.so.0 ./gradlew :app:updatePlaystoreDebugScreenshotTest`
  renders seven references.
- `./gradlew :app:validatePlaystoreDebugScreenshotTest` validates them.
- `python3 -m pytest .github/scripts/tests` still passes.
- Visual inspection, 1080 × 1920 output check, and `./gradlew test lint` plus
  `assemblePlaystoreDebug`.

## Risks

- The screenshot engine renders on this AGP/Kotlin combination with
  `LD_PRELOAD=/lib/libgcompat.so.0`; a verified smoke preview produced a
  1079 × 2339 capture. If a future AGP upgrade drops the plugin, the fallback is
  CI emulator capture, which is a scope change and will come back for a decision.
- Preview fixtures can drift from production state. The previews consume the
  real UI-state classes, so a model change fails compilation rather than
  silently rendering the wrong data. The capture and validation tasks run
  manually, not in CI, so a renamed preview is caught only when someone runs
  the exporter (it rejects unreferenced and unexpected captures).
