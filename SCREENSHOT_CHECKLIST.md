# Screenshot workflow

The Play listing screenshots and their fastlane copies are generated from a
committed headless Compose harness. The older gallery captures in
`screenshots/` that the harness does not cover are examples only and are not
reproducible from this repository yet.

## Harness

- Source set: `app/src/screenshotTest/kotlin/com/fossscout/app/screenshots/`
  - `ScreenshotFrame.kt` — six-destination shell used only by captures.
  - `ScreenshotFixtures.kt` — static sample state built from the real models.
  - `PlayScreenshots.kt` — the seven `@PreviewTest` previews.
- Renderer: `com.android.compose.screenshot` `0.0.1-alpha16`, enabled by
  `android.experimental.enableScreenshotTest=true` in `gradle.properties`.
- References: `app/src/screenshotTestPlaystoreDebug/reference/`, checked in.
- Standard capture: 411 dp wide, 891 dp tall (1079 × 2339 px at density 2.625).
  Contribution preview uses 1000 dp and Settings 900 dp.
- On Alpine/musl, preload `/lib/libgcompat.so.0` so layoutlib loads.

## Commands

```bash
# Render the previews and update the checked-in references.
LD_PRELOAD=/lib/libgcompat.so.0 ./gradlew :app:updatePlaystoreDebugScreenshotTest

# Compare the current code against the references.
LD_PRELOAD=/lib/libgcompat.so.0 ./gradlew :app:validatePlaystoreDebugScreenshotTest

# Publish captures into screenshots/, docs/play-store, and fastlane.
python3 .github/scripts/update_play_screenshots.py

# Composer and export tests.
cd .github/scripts && python3 -m pytest tests
```

`update_play_screenshots.py` copies each capture into its tracked
`screenshots/` path, then composes the Play and fastlane image using the
existing Play PNG as the frame template, with `capture_top=0` and
`capture_bottom` set to the capture height.

## Capture set

| Preview | Tracked capture | Play asset | fastlane |
| --- | --- | --- | --- |
| `DiscoverLight` | `screenshots/01-discover-light.png` | `01-discover.png` | `1.png` |
| `DiscoverSearch` | `screenshots/02-discover-search.png` | `02-search.png` | `2.png` |
| `MatchExact` | `screenshots/07-match-exact-result.png` | `03-foss-match.png` | `3.png` |
| `SavedFavourites` | `screenshots/13-saved-favourites.png` | `05-saved-projects.png` | `5.png` |
| `CollectionsOverview` | `screenshots/15-collections.png` | `06-collections.png` | `6.png` |
| `ContributionPreview` | `screenshots/21-contribution-preview.png` | `07-contribution-preview.png` | `7.png` |
| `SettingsBasic` | `screenshots/22-settings-basic.png` | `08-settings.png` | `8.png` |

`04-stores.png` / `4.png` is not part of this harness. It is composed from the
main-branch Device Smoke Test; see
[`docs/play-store/README.md`](docs/play-store/README.md).

The remaining gallery captures (`03`, `04`, `05`, `06`, `08`–`12`, `14`, `16`–
`20`, `23`, `24`) predate the committed harness. Port them to
`PlayScreenshots.kt` before relying on them for a release.

## Verification

- [ ] Visually inspect every generated image.
- [ ] Confirm dimensions: 1079 × 2339 for standard captures, taller only for
      Contribution and Settings, 1080 × 1920 for every Play asset.
- [ ] Confirm the six-destination bottom navigation is present and the correct
      destination is highlighted.
- [ ] Confirm saved items show a filled star and unsaved items an outlined star.
- [ ] Confirm the contribution preview shows a real report built by
      `ContributionReportBuilder`.
- [ ] Confirm `git status` shows only the expected captures and assets.

## Observed UI notes

- [ ] Six bottom-navigation labels wrap at 360 dp. They fit at the 411 dp
      capture width. Needs a release UX decision, not changed in this task.
- [ ] Long package names wrap onto two lines in Saved-project cards at 411 dp.
      Needs a layout decision, not changed in this task.
- [ ] The backup restore preview sits below the export/import cards, so that
      capture is intentionally tall.

## Not verified

- [ ] Real device/emulator rendering, PackageManager, intents, clipboard, share
      sheet, document picker, QR scanning, and browser fallback
- [ ] Live F-Droid/IzzyOnDroid network sync
