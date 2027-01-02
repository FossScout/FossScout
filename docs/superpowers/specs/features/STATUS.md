# FossScout Implementation Status

Last updated: **2026-12-01**
Feature baseline: `main` at `dc44f0c`; F18 unified store search, the F19 permission comparison, tracker signatures, local alternative-APK manifest analysis, and audit export, F20 matching correction and store-scoped overrides, F21 trust badges and badge filters, F22 support link, the vanilla flavor rename, F19 emulator coverage, the dependency updates, the standardized Stores screenshot workflow, the Play/F-Droid submission package, F04-R8 store health, and F04-R9 shared-descriptor import preview are merged. Current GitHub beta `v0.1.0-beta.4`; the F-Droid source tag `v0.1.1-vanilla` (version `0.1.1`/code `2`) is created.
Pending: real-device/UI verification tracked in [`docs/DEVICE_SMOKE_TEST.md`](../../../DEVICE_SMOKE_TEST.md); the latest CI emulator baseline passed on `2915f4b` (run [45629123988](https://github.com/FossScout/FossScout/actions/runs/45629123988)) for version `0.1.1`, including the refreshed Stores screenshot. The Play screenshots are now generated from the committed headless harness in `app/src/screenshotTest/`; only the Stores screenshot comes from the Device Smoke Test. The `fdroiddata` fork branch and pipeline are green. Play upload secrets and the signed AAB are ready; the Play Console app entry, internal track, and F-Droid merge request remain pending. The F-Droid buildserver API 37 check is complete.
Delivery: Toolchain upgraded to Gradle 9.9.2, AGP 9.5.1, Kotlin 2.4.21, Compose BOM 2026.09.00, and `compileSdk = 37`; Play upload secrets and the signed AAB are ready; Play Console setup and upload remain pending.
Feature sessions: [`docs/superpowers/sessions/README.md`](../../sessions/README.md)
Requirements: [`README.md`](README.md), [`F01`](F01-app-inventory.md) through [`F22`](F22-support-and-donations.md)

This file is the **implementation** tracker. The feature matrix in `README.md`
records planned availability; it does not mean a feature is built. Update this
file after every feature session with the new commit, test result, and status.

## Status legend

| Status | Meaning |
| --- | --- |
| **Done** | Implemented, tested, and matches the v1 scope of its spec. |
| **Partial** | A usable subset exists; at least one MUST or acceptance criterion is still missing. |
| **Registered** | A feature descriptor/profile entry exists, but there is no feature behavior. |
| **Model only** | A data class exists, but there is no repository, UI, or behavior. |
| **Deferred** | Intentionally outside v1 and excluded from the v1 profiles. |
| **Spec only** | Post-v1 design; no feature ID or implementation. |

## Summary

| Area | Status |
| --- | --- |
| Modular foundation | **Done** |
| Build profiles (`playstore`, `vanilla`) | **Done** for these two; `direct`/`custom` not implemented |
| CI and beta release pipeline | **Done for GitHub beta** (`v0.1.0-beta.4` prerelease); latest `main` CI and Device Smoke Test pass. F-Droid tag `v0.1.1-vanilla` created, fork pipeline passed, and API 37 confirmed; the signed Play internal AAB is ready, while Play Console setup and the F-Droid merge request remain pending |
| Local favourites, tags, search, installed badge, and collections | **Done** (device badge refresh pending) |
| Feature configuration | **Done** |
| Store registry and installed inventory | **Partial** |
| Index sync and offline cache | **Done** (live network/device verification pending) |
| Matching, alternatives, coverage | **Done** (device/index verification pending) |
| Replacement guidance and companion handoff | **Done** (device/store-client verification pending) |
| Security details and trust audit | **Done** (S10; APK checks deferred with F09) |
| Sharing, backup, contribution | **Done** (sharing/import, backup, and reviewed contribution reports; device checks pending) |
| Support and donations | **Done** (About support entry point; verified Liberapay team URL configured) |
| Feature completion | **16 of 21 done; F01 partial; F21 implemented with device/UI checks pending; 3 deferred (F09, F10, F15)** (F22 support link is Done outside the v1 map) |

**Recommended next session:** complete the remaining real-device checks in the [device smoke test](../../../DEVICE_SMOKE_TEST.md), especially the F19 tracker section, local APK picker, F19 audit export, F14 verification-audit export, and the F21 trust-badge/profile-gating checks. The latest CI emulator baseline passes for version `0.1.1`, including the F19 fixtures; the Stores screenshot from run [45629123988](https://github.com/FossScout/FossScout/actions/runs/45629123988) is current, while the seven other Play screenshots still need recapture. The Play upload secrets are configured and the signed AAB is ready; create the Play Console app entry and internal testing track, then open the F-Droid metadata merge request for `v0.1.1-vanilla`. The F-Droid buildserver API 37 check is complete, and the first fork pipeline resolved `android-37` without the documented workaround. F18 unified store search, F20 matching correction, F21 trust badges, and F22 support link are implemented; F21 and the other new UI paths still need real-device smoke checks. [S12](../../sessions/S12-post-v1-backlog.md) is the post-v1 backlog.

### Current verification baseline (2026-11-25)

| Check | Result |
| --- | --- |
| `main` CI | `dc44f0c`, run [45662693172](https://github.com/FossScout/FossScout/actions/runs/45662693172) passed in 5m51s after the Gradle wrapper 9.9.2 merge: screenshot composition tests, unit tests, lint, and both debug APK builds. |
| Device Smoke Test | `2915f4b`, run [45629123988](https://github.com/FossScout/FossScout/actions/runs/45629123988) passed in 18m47s for version `0.1.1`, including both flavors, the F19 fixture store, tracker match/no-match, local APK manifest import and package-mismatch rejection, audit JSON export, and the refreshed Stores screenshot. |
| Local rerun | `./gradlew test --rerun-tasks` passed: 654 tests across 92 result files, 0 failures/errors/skipped; 315 tasks in 9m04s. |
| Play Internal AAB | `f9de6cf`, run [45251114616](https://github.com/FossScout/FossScout/actions/runs/45251114616) passed in 3m55s; signed `0.1.1`/code `2` AAB, SHA-256 `eac35b4d6acb610cf24c1867fe0b675e191f299253cab65fcb913cb5af973da8`; signer certificate SHA-256 `74:C6:CD:F3:6A:57:6B:A5:3C:F7:60:86:75:CD:C3:A5:3C:CF:DD:E5:6E:22:8B:EB:BB:99:78:08:F5:55:3F:E4`. |
| F-Droid fork pipeline | `0939a9b`, pipeline [#3077952136](https://gitlab.com/kanzel88/fdroiddata/-/pipelines/3077952136) passed all 9 jobs on 2026-11-17, including `fdroid build` and `check apk`; `android-37` resolved normally. |
| Stores screenshot | `aca77068d460c366e5528cf37fc56fca777a1d73529faa14a514208959ecbd34`, generated from run [45629123988](https://github.com/FossScout/FossScout/actions/runs/45629123988) at `2915f4b` and committed in `e6d5bee`. |

### F21 verification (2026-11-20)

| Check | Result |
| --- | --- |
| `./gradlew test --rerun-tasks` | Passed: 646 tests across 92 result files, 0 failures/errors/skipped; 315 tasks in 6m51s. |
| `./gradlew assemblePlaystoreDebug assembleVanillaDebug :app:lintPlaystoreDebug :app:lintVanillaDebug` | Passed: both debug APKs assembled and both lint variants succeeded; 528 tasks in 2m17s. |

### F21-R8 badge filters (2026-11-20)

| Check | Result |
| --- | --- |
| `./gradlew test --rerun-tasks` | Passed: 649 tests across 92 result files, 0 failures/errors/skipped; 315 tasks in 7m32s. |
| `./gradlew assemblePlaystoreDebug assembleVanillaDebug :app:lintPlaystoreDebug :app:lintVanillaDebug` | Passed: both debug APKs assembled and both lint variants succeeded; 528 tasks in 6m05s. |

Real-device F21 smoke checks and the privacy-policy deployment remain pending.

## What works today

- Bundled project catalog with multi-keyword search across names, taglines,
  descriptions, and tags, plus category filters and project detail screens with
  license, stars, tags, website, and save actions.
- Locally persisted favourites with private notes, duplicate handling, note
  length validation, and visible read/write error states.
- Runtime feature toggles backed by a versioned DataStore envelope, with
  migration from the legacy `disabled_features` preference.
- Descriptor-declared feature settings (boolean, text, and integer) with
  defaults and validation, plus basic/advanced sections, per-feature reset,
  global reset, and a read-only versioned snapshot for F13.
- `FeatureRegistry` is the single source of availability and enabled state;
  build profiles supply capabilities only.
- Capability-based `playstore` and `vanilla` profiles with separate application
  IDs (`com.fossscout.app`, `com.fossscout.app.vanilla`).
- Local store registry with verified F-Droid and IzzyOnDroid descriptors,
  custom-store add/edit/enable/reorder/delete, link-only fallback, explicit
  HTTP opt-in, and versioned descriptor export.
- Verified F-Droid v2 index sync: signed `entry.jar` and signer-fingerprint
  checks, signed index/diff SHA-256 and size checks, HTTPS-by-default, ETag/diff
  reuse, streaming parse into bounded local snapshots, cancellation-safe atomic
  replacement, freshness/last-sync state, and a 16–2048 MB storage-budget
  setting.
- Unified store search launched from Stores: offline cached-index results across
  every enabled indexed store, duplicate-package grouping with every store and
  version retained, per-store cache age and trust, anti-feature labels,
  store/trust/availability filters including signer-change and stale-cache
  badges, explicit link-only homepage handoffs, and local favourites without an
  install action.
- Local installed-app inventory with manual package/label/store-link lookup on
  both profiles, vanilla full scan, persisted complete snapshots, stale
  marking, system/disabled/work-profile/hide filters, and production
  FOSS/Unknown/Unavailable classification through the matching engine.
- FOSS matching over cached indexes: exact package L1, signer/source-derived
  L2, functional alternatives L3, missing-metadata L0, evidence cards, offline
  operation, and inventory classification integration.
- Permission comparison with installed `PackageManager` data and cached store
  metadata, plus local-only tracker-signature matching over the installed app's
  DEX files using the bundled Exodus ETIP snapshot. The UI shows dataset
  name/version/license, match confidence, matched signature, explicit
  unavailable/incomplete states, and a local JSON audit export.
- Permission comparison from a match result: installed `PackageManager`
  permissions against the alternative's cached index metadata, with
  added/removed/shared counts, a grouped detail view, readable dangerous and
  special permission explanations, and unknown store metadata kept distinct
  from “none”. An optional local APK manifest can replace the store permission
  metadata after its package name is checked.
- Local match correction: search cached enabled-store catalogs, replace a match
  or mark no suitable match, add a private note, see a corrected badge, undo, and
  keep the automatic result inspectable. Overrides survive index refreshes and
  profile backup (schema v2); v1 backups migrate. Target availability is checked
  against the selected target store (F20-R8). Sharing corrections,
  low-confidence prompts, and profile-scoped duplicates remain deferred.
- Coverage and confidence: per-store checked/stale/failed/skipped reasons,
  24-hour freshness, conclusive “not found” only when every enabled non-disabled
  store was checked, and explicit “incomplete” results otherwise.
- Alternative suggestions with visible category/tag/description reasons, a cap
  of five, relevance ranking, and session-only hide/undo.
- Guidance-only replacement comparison: package/signer/version/installer
  checks, update/replace/alternative/no-update/cannot-verify labels, explicit
  data-loss/uninstall/system/other-store/cross-store warnings, and a required
  confirmation for signer-mismatch replacements.
- Companion handoff: explicit F-Droid/Droid-ify/Neo Store detection, an explicit
  `market://` app page, one canonical repository descriptor for add/QR/copy,
  separate URL and fingerprint copy, per-app preferred-client persistence, and a
  browser fallback with no install or uninstall path.
- Favourites tags, local search across names/notes/tags, optional preferred
  store, a read-time installed badge with an explanation, versioned collections,
  and local JSON/text/file sharing and import with notes excluded by default.
- Versioned full-profile backup and migration: visible included/excluded
  manifest, SHA-256 integrity check, merge/replace/skip restore preview,
  custom-store fingerprint/trust preservation, optional PBKDF2/AES-GCM
  passphrase encryption, share-sheet export, document-picker import, and
  DataStore-aware Android auto-backup rules.
- Store security details and trust audit: distinct verified/unverified/failed/
  rotation/not-checked states, pinned and last-verified fingerprints, index
  signer/signature/SHA-256/version, verification and index sources, HTTP opt-in
  state, last successful sync, failure reason, and a bounded 100-entry local
  verification history. A changed or removed pin, or a signer mismatch, blocks
  sync until the user approves the new fingerprint or removes the store.
  Match/detail evidence shows index trust and explicitly says APK hash and
  signer continuity are not checked in v1.
- Reviewed contribution reports for missing stores, wrong matches, and adapter
  requests: a preview gate, redacted payload and issue URL, offline clipboard
  and share actions, opt-in redacted debug JSON, and no automatic upload or new
  network permission.
- Optional About-screen support entry point behind a single validated Liberapay
  URL constant, enabled with the verified team URL. The guard still hides the
  section if the constant is blank or invalid. There is no payment SDK, new
  permission, account, tracking, or feature gating.
- Policy-safe “unavailable in this build” explanations and capability labels for
  restricted features.
- Play-safe manifest: no install-packages permission, broad package visibility,
  or accessibility service. A launcher-intent query exposes user-facing apps to
  manual checks; explicit package queries cover the supported store clients, and
  broad package visibility is confined to the vanilla flavor.
- Material 3 UI, light/dark theme, About screen, and unit tests for the current
  data/domain/settings/store/inventory/favourites/index/matching/share/handoff/
  backup/contribution behaviour.

## Feature status

| ID | Feature | Status | What exists / what is missing | Planned session |
| --- | --- | --- | --- | --- |
| F01 | Installed app inventory | **Partial** | Manual package/label/store-link lookup, vanilla full scan, `PackageManager` source, persisted complete snapshots, stale marking, filters, hide list, and inventory UI exist. Production classification selects `FOSS` only for an exact package with license and source evidence; a curated catalog with vendor terms marks known proprietary apps; missing FOSS evidence and unlisted apps stay `UNKNOWN`; missing packages are `UNAVAILABLE`. Real device/emulator `PackageManager`, installer/signer/work-profile, shared-intent, and process-restart checks remain. | S04, S05 |
| F02 | FOSS matching | **Done** | Pure-JVM matching engine with L0–L3, package identity first, source-URL/signer-derived L2, missing-metadata L0, offline cached indexes, evidence cards (store, package, license, source, version, signer), and inventory classification integration. Report-wrong-match (R7) is covered by the S11 contribution action; pinned source (R8) remains deferred. | S05, S11 |
| F03 | Alternative suggestions | **Done** | Alternatives only when no L1/L2 exists, always labelled as a different app, with category/tag/description reasons, enabled-store and coverage awareness, relevance ranking, a cap of five, and session-only hide/undo. Side-by-side comparison (R7 MAY) is deferred. | S05 |
| F04 | Store registry and adapters | **Done** | Pure-Kotlin store/adapter contracts, verified built-in F-Droid and IzzyOnDroid descriptors, versioned registry persistence, custom-store CRUD, link-only fallback, HTTP opt-in, descriptor export, shared-descriptor import with preview/confirmation, Stores UI, real cached-index adapter, post-sync usability, and current health details (last successful sync, item count, sync duration, and error) exist. Live device/emulator sync remains outstanding. | S02, S03 |
| F05 | Index sync and offline cache | **Done** | Signed F-Droid v2 sync, signer/hash/size verification, HTTPS policy, ETag/diff reuse, streaming parse, atomic snapshot replacement, cancellation safety, freshness/last-sync state, and bounded storage with a real integer setting. Live network and device/UI verification remain outstanding. | S03 |
| F06 | Coverage and confidence | **Done** | Per-store coverage snapshot with checked/stale/failed/skipped reasons, 24-hour freshness, explicit incomplete results, a checked-vs-required summary, and label-first confidence. “Not found” is blocked by any enabled non-disabled store that was not checked. Shared-report coverage (R4) is included in S11 contribution payloads; targeted refresh (R5) is implemented from the match coverage card for gaps that a store sync can fix. | S05, S11 |
| F07 | Replacement guidance | **Done** | Pure-JVM assessment compares package, signer, version code, and installer. UI shows update/replace/alternative/no-update/cannot-verify, installed and candidate versions, installer, data-loss/uninstall/system/other-store/cross-store/work-profile/disabled warnings, and requires explicit confirmation for `REPLACE`. Missing signer/version metadata fails closed. There is no install, uninstall, or delete path. Reminder/watchlist (R7 MAY) remains deferred. | S08 |
| F08 | Companion store handoff | **Done** | Explicit package queries detect F-Droid, Droid-ify, and Neo Store without broad Play visibility. The selected enabled client opens `market://details?id=<package>` with an explicit package; one canonical `fdroidrepos://` descriptor drives add, QR, combined copy, URL copy, and fingerprint copy. Preferred client per app persists locally; missing/disabled clients get install and browser fallbacks. Other-store deep links (R6 MAY) remain deferred. Real intent/package-visibility checks are device-pending. | S08 |
| F09 | Standalone store client | **Deferred** | Excluded from both v1 profiles. Requires F05, F14, and `DIRECT_APK_INSTALL`. | S12 |
| F10 | Install-time suggestion | **Deferred** | Excluded from both v1 profiles. Requires matching, handoff, and the accessibility module. | S12 |
| F11 | Favourites and notes | **Done** | Add/remove, private notes, persistence, duplicate handling, note limit, tags, local search across names/notes/tags, optional preferred store, installed-state badge, error states, and versioned collection integration work. The badge is advisory and does not refresh live while the Saved screen stays foregrounded; real package-manager transitions still need device verification. | S06, S07 |
| F12 | Collections and sharing | **Done** | Versioned collections with create/rename/reorder/edit, local JSON/text/file sharing and import, notes excluded by default, merge/replace/skip conflict handling, inert imported store references, unsupported-version rejection, and a non-exported FileProvider. QR/deep links (R8) and subset sharing (R9) are deferred. | S07 |
| F13 | Backup and migration | **Done** | Versioned full-profile JSON backup with visible included/excluded manifest, SHA-256 checksum, merge/replace/skip restore planner, per-item favourite conflict choices, custom-store fingerprint/trust preservation, optional PBKDF2/AES-GCM passphrase encryption, share-sheet export, document-picker import, and Android auto-backup rules including DataStore. Device share/document-picker and conflict-selection checks remain. | S09 |
| F14 | Security verification | **Done** | Repository fingerprint pinning/change blocking, index JAR signature verification, signed index/diff hash and size checks, HTTPS policy, and local trust records exist. S10 adds the security-details panel, distinct verified/unverified/failed/rotation states, a bounded local verification audit, a fingerprint-rotation approval/removal flow, and per-store JSON audit export. Match evidence shows index trust without claiming APK integrity. APK hash/signer continuity (R3/R4) is deferred with F09; transparency metadata (R9) remains post-v1. | S03, S10 |
| F15 | Update tracking | **Deferred** | Not enabled in either v1 profile. | S12 |
| F16 | Contribution hooks | **Done** | Pure-JVM schema-v1 report builder and redaction boundary, configurable prefilled issue URL, preview-gated ViewModel, Compose contribution screen, and Settings/Stores/Match entry points. Default reports exclude inventory, notes, account data, device identifiers, raw errors, query tokens, and local paths; coverage keeps statuses/reasons only. Copy/share work offline; debug details are opt-in and exported as redacted JSON. The GitHub issue URL is configurable in the builder. Device checks for preview, clipboard, share sheet, browser opening, and debug JSON remain. | S11 |
| F17 | Feature configuration | **Done** | Descriptor settings model (boolean/text/integer with defaults and validation), versioned envelope with legacy migration, registry-authoritative availability, basic/advanced sections, per-feature/global reset, and read-only snapshot used by F13. `INDEX_CACHE` declares the real `storage_budget_mb` setting; S09 adds the backup import/export UI. | S01, S09 |
| F18 | Unified store search | **Done** | Search runs offline from every enabled indexed store through the shared cached-catalog loader; duplicate packages are grouped with every store/version and per-store metadata; store/trust/availability filters (including signer-change and stale-cache badges), anti-feature labels, cache-age timestamps, unavailable-cache notices, and link-only homepage handoffs are implemented. Results can be favourited locally; no install action is added. Search history is local-only, capped at five queries, opt-out, clearable, excluded from Android backup, and not part of profile backups. Device/UI verification pending. | S16 (post-v1) |
| F19 | Permission and tracker diff | **Done** (R8 + manifest) | Permission comparison is implemented from primary, other-match, or alternative match cards: installed `PackageManager` requested permissions, cached index permissions for the store version, added/removed/shared summary counts, grouped details, readable dangerous/special/normal/signature labels, and explicit unknown state when store metadata is absent. Tracker matching uses the bundled Exodus ETIP `2026-11-10` snapshot (674 trackers / 987 signatures, ODbL 1.0/DbCL 1.0) and scans only the selected installed app's local base/split APK `classes*.dex` files, capped at 64 MiB. The UI shows dataset name/version/license/source, matched signature, dataset-entry confidence, and explicit unavailable/incomplete states; it never scans or downloads the store alternative. The optional local APK manifest import reads a user-selected APK through a temporary cache copy, rejects package mismatches, and recomputes the diff. F19-R8 exports the comparison as a local JSON audit report with sources, timestamp, manifest evidence, and limitations. Real-device/UI verification of the tracker section, APK picker, and audit export remains pending. | S17 |
| F20 | Matching correction | **Done** | Local corrections from the match screen: cached enabled-store target search, no-suitable-match, private note, corrected badge, target-unavailable warning, undo, automatic result retained, and one override per package key. Backup schema 2 adds overrides with v1 checksum migration and merge/replace/skip preview. Target availability is checked against the selected target store (R8), so a matching package in another store does not mask a missing target. Shareable corrections, low-confidence prompts, and profile-scoped duplicates remain deferred. Device/UI verification pending. | S18 (post-v1) |
| F21 | Trust badges | **Implemented** (device/UI verification pending) | Per-version F-Droid anti-features, index/source/license/signer/staleness badges, link-only badge, accessible explanations with source links and cache age, on-demand F-Droid Verification Server checks with session cache and retryable unavailable state, and signer comparison between the latest and previous cached version. Gated by `TRUST_BADGES` + `STORE_TRUST_BADGES`: off in Play, on in vanilla. No aggregate score, no background verification requests, no uploads. The trust filter includes signer-change and stale-cache badge filters; reproducibility remains on-demand and link-only uses the availability filter. | S19 (post-v1) |
| F22 | Support and donations | **Done** | About support section and URL validation are enabled with the verified Liberapay team URL `https://liberapay.com/FossScout/`; the README links to the same profile. No payment SDK, permission, account, tracking, or feature gating. Device verification of the browser handoff remains pending. | Post-v1 support |

## Verification snapshot

Commands run on `feat/s11-contribution-hooks` at `160db61` on 2026-10-26 after S01–S11:

| Check | Result |
| --- | --- |
| `./gradlew test assemblePlaystoreDebug assembleFdroidDebug lint :app:lintPlaystoreDebug` | **Passed** (3m 43s, 902 actionable tasks) |
| Unit tests | **729 test executions across 106 suites; 0 failures, 0 errors, 0 skipped** (debug and release variants counted separately) |
| `assemblePlaystoreDebug` | **Passed** |
| `assembleFdroidDebug` | **Passed** |
| Play restricted manifest scan | **Unchanged and passing**: only `INTERNET` and the framework dynamic-receiver permission are present; no `REQUEST_INSTALL_PACKAGES`, `QUERY_ALL_PACKAGES`, `AccessibilityService`, or `BIND_ACCESSIBILITY_SERVICE`. `ManifestPolicyTest` passed in both profiles. S11 adds no permission, provider, or manifest capability; contribution uses clipboard, share, and browser intents only. |
| F-Droid manifest scan | **Expected**: contains `QUERY_ALL_PACKAGES`, the explicit companion-store queries, and a launcher-intent `<queries>` block for the full inventory scan |
| Share and backup providers | **Unchanged**: non-exported `FileProvider` at `${applicationId}.fileprovider`; contribution adds no provider or permission. Both merged manifests declare `allowBackup`, `fullBackupContent`, and `dataExtractionRules`; the rules include `sharedpref` and `file/datastore/`. |
| `./gradlew lint` | **Passed**: 0 errors. Warnings: app Play 42, app F-Droid 40, `feature:favourites` 13, `feature:inventory` 4. `core:contribution`, `feature:contribution`, `feature:stores`, and `feature:matching` report no issues. Play has two extra `QueryPermissionsNeeded` warnings because broad package visibility is intentionally confined to F-Droid. |

### F20 matching correction (2026-10-28)

Commands run on `feat/f20-matching-correction` before merge; the branch was
merged as PR #2 into `main` (`9e55acf`):

| Check | Result |
| --- | --- |
| `./gradlew test assemblePlaystoreDebug assembleFdroidDebug lint :app:lintPlaystoreDebug` | **Passed** (2m 45s, 902 actionable tasks) |
| Unit tests | **772 test executions across 113 suites; 0 failures, 0 errors, 0 skipped** (debug and release variants counted separately) |
| `assemblePlaystoreDebug` | **Passed** |
| `assembleFdroidDebug` | **Passed** |
| `./gradlew lint :app:lintPlaystoreDebug` | **Passed**: 0 errors. Warnings: app Play 42, app F-Droid 40, `feature:favourites` 13, `feature:inventory` 4; all other modules, including `feature:backup` and `feature:matching`, report no issues. |
| New tests | `MatchOverrideTest`, `MatchOverridesCodecTest`, `MatchOverridesRepositoryTest`, `DataStoreMatchOverridesStoreTest`, matching correction/search cases, ViewModel correction actions, backup v2 round-trip and v1 migration, planner merge/replace/skip, and `DefaultBackupService` override export/restore. |
| Boundary check | No dependency, permission, provider, Gradle-file, or manifest change in the F20 commit. F20 uses local DataStore and existing backup/catalog code only. |
| Branch scope | **Merged as-is**: the PR also carried S11 because local `main` was ahead of `origin/main`. The F20 commit itself contains no F22 support-link code or tests. |

Device/UI verification is still outstanding for target search, the correction
dialog, note entry, target-unavailable warning, undo, and backup preview/restore
on a real device.

### F20-R8 target-store scope (2026-11-22)

Commands run on `fix/f20-r8-target-store-scope`:

| Check | Result |
| --- | --- |
| `./gradlew test --rerun-tasks` | Passed: 650 tests across 92 result files, 0 failures/errors/skipped; 315 tasks in 8m06s. |
| `./gradlew assemblePlaystoreDebug assembleVanillaDebug :app:lintPlaystoreDebug :app:lintVanillaDebug` | Passed: both debug APKs assembled and both lint variants succeeded; 528 tasks in 6m17s. |
| New coverage | A target that exists only in a different store is marked unavailable; existing same-store and missing-target cases still pass. |

### F04-R8 store health (2026-11-23)

Commands run on `feat/f04-r8-store-health`:

| Check | Result |
| --- | --- |
| `./gradlew test --rerun-tasks` | Passed: 654 tests across 92 result files, 0 failures/errors/skipped; 315 tasks in 7m43s. |
| `./gradlew assemblePlaystoreDebug assembleVanillaDebug :app:lintPlaystoreDebug :app:lintVanillaDebug` | Passed: both debug APKs assembled and both lint variants succeeded; 528 tasks in 5m03s. |
| New coverage | Success health records snapshot/count/latency and clears errors; failure preserves previous last sync/count and records the error/latency; negative latency clamps to zero; duration formatting covers milliseconds and seconds. |

### F22 support link (2026-11-02)

Commands run on `feat/support-donation-links` after rebasing onto `main`
(`dc9c27a`):

| Check | Result |
| --- | --- |
| `./gradlew test lint assemblePlaystoreDebug assembleFdroidDebug` | **Passed** (2m 54s, 645 actionable tasks) |
| Unit tests | **Passed**: 521 test cases across 74 suites; 0 failures, 0 errors, 0 skipped |
| `assemblePlaystoreDebug` | **Passed** |
| `assembleFdroidDebug` | **Passed** |
| `./gradlew :app:lintPlaystoreDebug` | **Passed**: 0 errors, 23 warnings |
| `./gradlew lint` | **Passed**: 0 errors; app F-Droid 21 warnings, `feature:favourites` 14, `feature:inventory` 5, other modules 0–1 |
| URL guard | `SupportLinksTest` covers blank, configured, non-HTTPS, non-Liberapay, root, query/fragment, credentials, and explicit-port cases |
| Live URL | `https://liberapay.com/FossScout/` returned 200; Liberapay reports `kind: group` with `kanzel` as member |

The support section is enabled by the configured URL. This is a
composition/link-guard check, not device verification. No permission, provider,
dependency, payment SDK, or manifest capability was added.

Debug builds may warn that native symbols for `libandroidx.graphics.path.so`
and `libdatastore_shared_counter.so` cannot be stripped. This is a debug-build
warning, not a failing check.

### F18 unified store search (2026-11-07)

Commands run on `feat/f18-unified-store-search` before merge:

| Check | Result |
| --- | --- |
| `./gradlew test assemblePlaystoreDebug assembleFdroidDebug lint` | **Passed** (6m 16s, 645 actionable tasks) |
| Unit tests | **789 test executions across 113 suites; 0 failures, 0 errors, 0 skipped** |
| `assemblePlaystoreDebug` | **Passed** |
| `assembleFdroidDebug` | **Passed** |
| `./gradlew lint` | **Passed**: 0 errors. Existing warnings only; no new warnings in `feature:matching` or `feature:stores`. |
| New tests | `StoreSearchRepositoryTest` covers cross-store grouping, store priority, every-store metadata, store/trust/anti-feature filters, link-only handoffs, unavailable caches, disabled stores, summary/package matching, and blank queries. `StoreSearchViewModelTest` covers option loading, query validation, grouped results, combined filters, availability handoff, and repository failures. `SnapshotCatalogSourceTest` covers anti-feature projection. |
| Boundary check | No dependency, Gradle-file, manifest, or permission change. Search reuses `MatchingRepository` and `SnapshotCatalogSource`; favourites reuse `FavouritesRepository`. |

Device/UI verification is still outstanding for the search screen, filter chips,
result details, link-only browser handoff, and favourite action.

### F19 permission comparison (2026-11-08)

Commands run on `feat/f19-permission-diff` after rebasing onto `main` at `8dce751`:

| Check | Result |
| --- | --- |
| `./gradlew test assemblePlaystoreDebug assembleFdroidDebug lint` | **Passed** (10m 10s, 645 actionable tasks) |
| Unit tests | **839 test executions across 122 result files; 0 failures, 0 errors, 0 skipped** (debug and release variants counted separately) |
| `assemblePlaystoreDebug` | **Passed** |
| `assembleFdroidDebug` | **Passed** |
| `./gradlew lint` | **Passed**: 0 errors. Existing warnings only; `feature:matching` reports one existing lifecycle custom-check warning and no new permission-comparison issue. |
| New tests | `PermissionDiffTest` covers installed-only/alternative-only/shared grouping, unknown store metadata, empty installed permissions, readable dangerous permission text, unknown permission fallback, and candidate conversion. Matching ViewModel tests cover package lookup and refreshed installed permissions; catalog and engine tests cover permission propagation. |
| Boundary check | No Gradle or dependency change. No manifest permission was added; `GET_PERMISSIONS` is a `PackageManager` query flag. Permission data stays local. |
| Deferred | Tracker signature matching (R4) needs a versioned dataset and compatible license; audit export (R8), APK manifest analysis, and real-device/UI verification remain outstanding. |

### F19 tracker signatures (2026-11-12)

Commands run on `feat/f19-tracker-signatures` after rebasing onto `main` at
`7449135`:

| Check | Result |
| --- | --- |
| `./gradlew test assembleVanillaDebug assemblePlaystoreDebug lint` | **Passed** (6m 33s, 646 actionable tasks) |
| Unit tests | **581 test executions across 82 result files; 0 failures, 0 errors, 0 skipped** (debug/JVM tasks; this project has no `testReleaseUnitTest` task) |
| `./gradlew testDebugUnitTest` | **Passed** (39s, all tasks up-to-date) |
| `assembleVanillaDebug` / `assemblePlaystoreDebug` | **Passed** |
| `./gradlew assembleVanillaRelease assemblePlaystoreRelease` | **Passed** (final run 3m 21s, 671 actionable tasks); one existing compiler warning remains at `PackageManagerInstalledAppSource.kt:154` |
| `./gradlew lint` | **Passed**: 0 errors. Existing warnings only; no new `feature:matching` issue. |
| Dataset check | Bundled `trackers/exodus-etip.json` is 212,848 bytes with 674 trackers / 987 signatures; present in both debug and release APKs for both flavors. |
| New tests | `TrackerDatasetLoaderTest` covers the bundled snapshot and a real DEX descriptor; `TrackerSignatureMatcherTest` covers DEX slash form, leading-dot signatures, multiple signatures, sorting, invalid signatures, and truncation; `ApkTrackerScannerTest` covers base/split DEX, byte cap, missing APK, and no-DEX APKs; `PermissionDiffTest` covers tracker report propagation; `MatchingViewModelTest` covers the user-initiated scan and scan failure. |
| Boundary check | No Gradle, dependency, manifest, or permission change. The scan is local-only, starts only when the comparison opens, never downloads the alternative APK, and does not persist or upload results. |
| Deferred | Alternative APK manifest analysis and real-device/UI verification of the tracker section. |

### F19 audit export (2026-11-12)

Commands run on `feat/f19-r8-comparison-export`:

| Check | Result |
| --- | --- |
| `./gradlew test lint` | **Passed** (5m 1s, 577 actionable tasks) |
| Unit tests | **585 test executions across 83 result files; 0 failures, 0 errors, 0 skipped** |
| `./gradlew :app:assembleDebug` | **Passed** for the playstore and vanilla debug variants. |
| `./gradlew assembleVanillaRelease assemblePlaystoreRelease` | **Passed** (2m 56s, 498 actionable tasks). |
| `./gradlew lint` | **Passed**: 0 errors; existing warnings only. |
| New tests | `PermissionComparisonAuditTest` covers sources, UTC timestamp, permission sets and diff, tracker dataset evidence, unknown alternative permissions, missing tracker data, in-progress scans, and negative timestamps. |
| Boundary check | No Gradle, dependency, manifest, or permission change. The export is user-initiated, local, and shared through the existing cache-backed `FileProvider`; it is not uploaded. |
| Deferred | Real-device/UI verification of the audit export. |

### F19 alternative APK manifest (2026-11-12)

Commands run on `feat/f19-alternative-apk-manifest`:

| Check | Result |
| --- | --- |
| `./gradlew test lint` | **Passed** (1m 14s, 577 actionable tasks) |
| Unit tests | **590 test executions across 83 result files; 0 failures, 0 errors, 0 skipped** |
| `./gradlew :app:assembleDebug assembleVanillaRelease assemblePlaystoreRelease` | **Passed** (2m 11s, 768 actionable tasks) |
| `./gradlew lint` | **Passed**: 0 errors; existing warnings only. |
| New tests | `PermissionDiffTest` covers manifest replacement of unknown store permissions, empty manifest permissions, version fallback avoidance, and package mismatch rejection. `PermissionComparisonAuditTest` covers the selected-APK manifest source in the audit report. |
| Boundary check | No Gradle, dependency, manifest, or permission change. The user-selected APK is copied to the cache under a 128 MiB cap, parsed with `PackageManager.getPackageArchiveInfo`, and deleted; it is not installed, executed, or uploaded. |
| Deferred | Real-device/UI verification of the APK picker and the interaction with the audit export. |

### F14 security audit export (2026-11-17)

Commands run on `feat/f14-security-audit-export`:

| Check | Result |
| --- | --- |
| `./gradlew test lint assembleDebug` | **Passed** (final run 2m 18s, 668 actionable tasks; both debug variants built). |
| Unit tests | **597 test executions across 84 result files; 0 failures, 0 errors, 0 skipped** |
| New tests | `SecurityAuditExportTest` covers UTC export time, record timestamps, source URLs, fingerprints, failure evidence, empty-audit rejection, cross-store rejection, and negative timestamps. `StoresViewModelTest` covers the per-store request and the no-history state. |
| Boundary check | No Gradle, dependency, manifest, or permission change. The export is user-initiated, local, and shared through the existing cache-backed `FileProvider`; it is not uploaded. Store names, notes, favourites, and installed-app inventory are excluded from the JSON. |
| Deferred | Real-device/UI verification of the security-details button and share sheet. |

### F13 per-item favourite conflicts (2026-11-18)

Commands run on `feat/f13-r6-per-item-conflict`:

| Check | Result |
| --- | --- |
| `./gradlew test lint assembleDebug` | **Passed** (3m 37s, 668 actionable tasks; both debug variants built). |
| Unit tests | **602 test executions across 84 result files; 0 failures, 0 errors, 0 skipped** |
| New tests | `BackupPlannerTest` covers keep-local overrides for merge/replace, use-backup overrides for skip, and exposure of both local/backup notes and stores. `BackupViewModelTest` covers per-item resolution replanning and clearing on mode change. `DefaultBackupServiceTest` covers the service-level planner plumbing. |
| Boundary check | No Gradle, dependency, manifest, permission, or backup-format change. Per-item choices are session-only and never persisted; notes are shown only in the local restore preview. |
| Deferred | Real-device/UI verification of the conflict chips and the restored result. |

### F18 search history (2026-11-18)

Commands run on `feat/f18-r8-search-history`:

| Check | Result |
| --- | --- |
| `./gradlew test lint assembleDebug` | **Passed** (final run 3m 44s, 668 actionable tasks; both debug variants built). |
| Unit tests | **620 test executions across 88 result files; 0 failures, 0 errors, 0 skipped** |
| New tests | `StoreSearchHistoryRepositoryTest` covers ordering, case-insensitive deduplication, the five-query limit, blank queries, disable/clear behavior, and normalization. `StoreSearchHistoryCodecTest` covers round-trip, malformed data, and future schemas. `StoreSearchViewModelTest` covers loading, successful recording, failed-search exclusion, clear, disable, and recent-query selection. `DataStoreStoreSearchHistoryStoreTest` covers persistence, key removal on clear, and malformed stored data. |
| Boundary check | No Gradle, dependency, permission, provider, or network change. History is local DataStore data; the new store file is excluded from Android backup and from F13 profile backups. No upload or runtime tracking inference is added. |
| Deferred | Real-device/UI verification of recent-query chips, the remember toggle, clear persistence, and the five-query cap. |

### F04-R9 store descriptor import (2026-11-18)

Commands run on `feat/f04-r9-store-import`:

| Check | Result |
| --- | --- |
| `./gradlew test lint assembleDebug` | **Passed** (4m 28s, 668 actionable tasks; both debug variants built). |
| Unit tests | **628 test executions across 88 result files; 0 failures, 0 errors, 0 skipped** |
| New tests | `StoreRegistryRepositoryTest` covers preview conflict reporting, sanitized custom-store insertion, preserved HTTP opt-in, duplicate-source rejection, and malformed/future descriptors. `StoresViewModelTest` covers preview/confirmation, malformed JSON, conflict blocking, and dismissal. |
| Boundary check | No Gradle, dependency, manifest, permission, provider, or network change. Imported JSON is pasted locally; no file or network import path is added. The source ID is checked against the current registry before any write. |
| Deferred | Real-device/UI verification of paste, preview, confirmation, link-only/HTTP warnings, and error states. |

## Known gaps and blockers

Device/UI verification for the completed features is tracked in
[`docs/DEVICE_SMOKE_TEST.md`](../../../DEVICE_SMOKE_TEST.md). The local workspace
has no attached device; the CI emulator baseline is current.

- The F-Droid source tag is `v0.1.1-vanilla` (version `0.1.1`/code `2`) at
  `42e8cc7`; the `fdroiddata` metadata and `CurrentVersion`/`versionCode` point
  to it, and a clean tag build passed locally on 2026-11-16. The public fork
  branch `com.fossscout.app.vanilla` is at `0939a9b` and its pipeline passed on
  2026-11-17; the merge request remains pending the real-device gate. The
  historical `v0.1.0-vanilla` tag predates the F19 slices and must not be
  submitted.
- The unsigned Play release bundle builds successfully from current `main`
  (version `0.1.1`/code `2`, no `QUERY_ALL_PACKAGES`). A signed Play AAB is
  built from current `main` but not committed; the upload secrets are
  configured. Play Console app entry, declarations, testers, and internal track
  remain pending; the public privacy policy and contact email are ready.

### Product scope

- The master design still marks the v1 feature scope **proposed** and the
  feature files are Draft/Proposed. The session plan records the planning
  assumptions used until the user confirms or changes them.
- The master design's candidate numbering (`F1`–`F24`) does **not** match the
  feature files (`F01`–`F22`). Sessions and code must use the `F01`–`F22` files.
- F07 is listed in v1 but depends on F09, which is deferred. S08 implements the
  planned v1 scope: guidance and handoff only, with no in-app install or
  uninstall.
- F14-R3/R4 (APK hash/size and signer-continuity enforcement) need F09 and
  remain post-v1. The v1 scope — repository/index verification, HTTPS,
  fingerprint pinning, trust details, bounded audit, and rotation review — is
  implemented in S10.
- Play package visibility is not finally decided. The implementation now follows
  the planning assumption: manual/selected inventory on Play with no
  `QUERY_ALL_PACKAGES`; the vanilla profile performs the full scan. A Play policy review and
  device verification are still required before release.
- Only `playstore` and `vanilla` profiles exist. `direct` and `custom` remain
  future profiles.
- F22's verified Liberapay team URL is `https://liberapay.com/FossScout/`.
  The About support section is enabled and the README links to the same URL.
  No in-app billing, donation prompt, or store-specific donation link is
  planned. Device verification of the About link remains pending.
- F20 stores one override per installed package key, so work-profile duplicates
  that share a package key share a correction. Store-scoped overrides (R8),
  shareable correction files, and low-confidence prompts remain deferred.
- F19 tracker matching uses the reviewed Exodus ETIP snapshot under ODbL
  1.0/DbCL 1.0 and scans only local installed APK DEX files. The optional local
  alternative-APK manifest import and local JSON audit export are implemented.
  The permission comparison intentionally treats an empty or absent store
  permission list as unknown, not as no permissions. Real-device verification
  of the local APK scan, tracker UI, APK picker, and audit export remains
  pending.
- F20 device/UI verification could not be run in this environment: `adb` reports
  no attached devices, no emulator binary is installed, and `/dev/kvm` is absent.
  Target search, the correction dialog, note limit/privacy copy,
  target-unavailable warning, undo, and backup preview/restore remain
  device-pending.
- F20 and S11 were merged together as PR #2 (`9e55acf`). The PR was opened
  against `origin/main` before S11 was on the remote, so its diff included both
  features and 60 files. PR #2 had no configured CI checks; verification was
  local. Future feature branches should be rebased onto the target branch before
  PR creation.

### Architecture and data

- F01/F02, F02/F06, F04/F05, and F05/F14 have circular dependencies in the
  specs. Shared contracts must be defined before the dependent features.
- Store registry, installed inventory, verified index sync/cache, matching,
  coverage, alternatives, replacement guidance, companion handoff, collections,
  local sharing, backup/migration, security details/trust audit, and
  contribution reports/redaction exist.
- F01's production classifier now calls the matching engine and selects `FOSS`
  only for an exact package with license and source evidence. By the v1 F01-R4
  decision, `PROPRIETARY` is reserved for explicit evidence; a small curated
  catalog supplies vendor terms for common proprietary apps. Absence from the
  catalog and from FOSS listings remains `UNKNOWN`, not proof of closed source.
- Matching uses a 24-hour freshness window. An L1 result from a stale snapshot is
  provisional; a stale or unsupported enabled store blocks a conclusive
  “not found.”
- Alternative hide/undo is session-only and is not persisted. Matching catalogs
  are projected from cached snapshots and cached in memory (bounded to four
  payloads); no network request is made during matching.
- F02-R8 pinned source and F03-R7 comparison are not implemented. F02-R7
  report-wrong-match and F06-R4 shared-report coverage are covered by the S11
  contribution flow; F06-R5 targeted refresh is implemented on the match
  coverage card.
- F07-R7 reminder/watchlist and F08-R6 other-store deep links are not
  implemented. F07's signature-lineage/key-rotation, split-APK, and ABI/SDK
  compatibility checks remain post-v1. F08's last-handoff history is not
  persisted; only the preferred client per app is stored.
- F04's cached-index adapter, health display, and import preview are real. Live
  sync against the upstream F-Droid/IzzyOnDroid indexes has not been exercised
  from a device or emulator.
- A valid signed index with no pinned fingerprint can activate as `UNVERIFIED`.
  The Stores UI marks it unverified and match evidence carries that state; v1
  has no one-tap install. A changed/removed pin or signer mismatch now requires
  explicit approval or store removal before sync resumes.
- Android `PackageManager` behaviour is covered by JVM fakes only. Real
  enumeration, package visibility, installer/signer/work-profile values,
  shared-link handling, stale rendering, and hide-list survival across process
  restart still need device/emulator verification.
- Companion handoff has not been exercised on a device: real store-client
  intent resolution, explicit package visibility, disabled-client behavior,
  `fdroidrepos://` handling, QR scanning, clipboard overlays, and browser
  fallback remain to be checked.
- Backup export/import has not been exercised on a device: system share-sheet
  handling, document-picker URI access, FileProvider reads by receiving apps,
  and large-profile behavior remain to be checked. The share/import path is
  covered by JVM fakes and static FileProvider checks.
- Security details and rotation approval have not been exercised on a device.
  The trust-state mapping, audit bounding, rotation approval/clearing, and
  ViewModel behavior are covered by JVM tests; the Compose dialog and long
  fingerprint/URL wrapping still need device/emulator checks.
- Contribution preview, clipboard, share-sheet, browser opening, and debug JSON
  have not been exercised on a device. Redaction, preview gating, issue-URL
  construction, and ViewModel behavior are covered by JVM tests. The issue
  tracker URL is configurable in `ContributionReportBuilder`, not exposed as an
  in-app setting.
- F14-R8 audit export is implemented from the security details panel for one
  store's bounded history. F14-R9 binary-transparency/reproducibility metadata
  is not displayed. F14-R3/R4 remain deferred with F09.
- F13-R6 per-item conflict resolution is implemented for favourite note and
  preferred-store conflicts. Custom-store, collection, settings, and handoff
  conflicts still use the global merge/replace/skip modes. F13-R7 is satisfied
  by matching in-app text and Android backup XML rules.
- Backup rollback is best-effort across independent DataStores. A failure after
  an earlier write attempts to restore the captured previous state, but there is
  no cross-DataStore transaction.
- F11's installed badge is advisory and does not refresh live while the Saved
  screen stays foregrounded through an external install/uninstall.
- The app now exposes six bottom-navigation destinations. Matching and
  contribution open as overlays/back flows rather than adding more tabs. This is
  functional but needs a UX review before release.
- `AppKey` has no documented canonicalization rule for source-only apps.
- `INDEX_CACHE` declares the real integer `storage_budget_mb` setting. Other
  features do not declare settings yet, so the Advanced section is sparse until
  future features add real settings.
- The settings envelope stores disabled IDs plus per-feature values. A future
  feature whose `defaultEnabled` is false and that users can opt into will need
  an explicit enabled-override field; no current descriptor uses that case.
- Settings import/export is provided by the S09 backup screen; S01 exposes the
  read-only snapshot used to build it.
- F17-R8 development availability overrides (MAY) are not implemented.
- The contribution toggle gates the real contribution UI. The security toggle
  does not disable mandatory index verification; verification and trust details
  remain enforced. The matching, alternatives, coverage, replacement-guidance,
  companion-handoff, and backup toggles gate their real UI behavior.

## Status update protocol

After a feature session is merged:

1. Update the baseline commit and date at the top of this file.
2. Update the affected feature row and the summary counts.
3. Record the exact test/build commands and any new environment caveats.
4. Add or remove blockers.
5. Link the session file if the work was split further.
