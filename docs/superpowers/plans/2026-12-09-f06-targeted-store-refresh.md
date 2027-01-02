# F06-R5 Targeted Store Refresh Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Let the user refresh only the stores that left a fixable gap in a match coverage snapshot, then re-run the same match.

**Architecture:** A pure `refreshableGaps` selector on `CoverageSnapshot` decides which stores a sync can fix. `MatchingViewModel` gains an optional `refreshStores` callback and a `refreshAffectedStores()` action that syncs those IDs and re-matches. The match coverage card shows a button when gaps exist; the app layer supplies the callback using the store registry and `IndexSyncRepository`.

**Tech Stack:** Kotlin, Jetpack Compose, coroutines/StateFlow, JUnit 4.

**Spec:** `docs/superpowers/specs/2026-12-09-f06-targeted-store-refresh-design.md`

## Global Constraints

- No new dependencies and no Gradle build-file changes.
- Feature modules must not depend on other feature modules; app wiring lives in `app`.
- No comments for trivial things.
- Do not commit to `main`; work on `feat/f06-r5-targeted-refresh`.
- F06-R5 must sync only affected store IDs and never every enabled store.

## Review Focus

- Snapshot with no gaps, only disabled gaps, or only unsupported gaps: button hidden, no sync calls.
- A store whose snapshot is missing or whose read failed: included and refreshable.
- Refresh callback throws or one store fails: remaining stores still attempted, match re-run, refreshing state cleared.
- Match result changes while refresh runs: refresh must not overwrite the newer result with a stale one.
- No callback available (tests, previews): no button and `refreshAffectedStores()` is a no-op.

---

### Task 1: Refreshable gap selector

**Files:**
- Modify: `core/matching/src/main/java/com/fossscout/core/matching/MatchModels.kt`
- Test: `core/matching/src/test/java/com/fossscout/core/matching/CoverageSnapshotTest.kt`

**Interfaces:**
- Produces: `CoverageSnapshot.refreshableGaps: List<StoreCoverage>`

- [ ] **Step 1: Write the failing test**

Assert that a snapshot with stores `checked` (CHECKED/NONE), `stale`
(STALE/STALE_DATA), `failed` (FAILED/READ_ERROR), `never` (SKIPPED/NEVER_SYNCED),
`payload` (SKIPPED/MISSING_PAYLOAD), `disabled` (SKIPPED/DISABLED),
`unsupported` (SKIPPED/UNSUPPORTED) yields `refreshableGaps.map { it.storeId } ==
listOf("stale", "failed", "never", "payload")` in snapshot order. Add a
second test for a snapshot with only disabled/unsupported stores returning
empty.

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew --no-daemon :core:matching:test --tests '*CoverageSnapshotTest*'`
Expected: compile failure, unresolved `refreshableGaps`.

- [ ] **Step 3: Add `refreshableGaps` to `CoverageSnapshot`**

`get() = stores.filter { it.requiredForConclusiveResult && it.status != CoverageStatus.CHECKED && it.reason in setOf(CoverageReason.NEVER_SYNCED, CoverageReason.STALE_DATA, CoverageReason.MISSING_PAYLOAD, CoverageReason.READ_ERROR) }`.
Use a private set constant `REFRESHABLE_REASONS`.

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew --no-daemon :core:matching:test --tests '*CoverageSnapshotTest*'`
Expected: PASS.

- [ ] **Step 5: Commit**

`git add core/matching/src/main/java/com/fossscout/core/matching/MatchModels.kt core/matching/src/test/java/com/fossscout/core/matching/CoverageSnapshotTest.kt`
`git commit -m "feat(matching): select stores a refresh can fix"`

### Task 2: ViewModel refresh action

**Files:**
- Modify: `feature/matching/src/main/java/com/fossscout/feature/matching/MatchUiState.kt`
- Modify: `feature/matching/src/main/java/com/fossscout/feature/matching/MatchingViewModel.kt`
- Test: `feature/matching/src/test/java/com/fossscout/feature/matching/MatchingViewModelTest.kt`

**Interfaces:**
- Consumes: `CoverageSnapshot.refreshableGaps`
- Produces: constructor parameter `refreshStores: (suspend (List<StoreId>) -> Unit)? = null`; `MatchUiState.isRefreshingCoverage: Boolean = false`; `MatchingViewModel.refreshAffectedStores(): Unit`

- [ ] **Step 1: Write the failing tests**

In `MatchingViewModelTest`, using `storeEntries` with an enabled store that has no
snapshot and a disabled store, plus a `MutableStateFlow` snapshots map:
- `refresh syncs only affected stores and re-matches`: create the view model
  with a `refreshStores` fake that records IDs and publishes a fresh snapshot
  for the missing store; call `refreshAffectedStores()`; `advanceUntilIdle()`;
  assert recorded IDs == `listOf(StoreId("store-1"))` and the decision coverage
  is complete.
- `refresh failure still re-runs match`: refresher throws; assert decision is
  present after refresh and `isRefreshingCoverage` is false.
- `refresh does nothing when coverage has no refreshable gaps`: complete
  snapshot, fake never called.
- `refresh does nothing without a refresher`: no crash, no decision change.

Add a `refreshStores` parameter to the existing private `viewModel(...)` helper
and pass it through.

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew --no-daemon :feature:matching:testDebugUnitTest --tests '*MatchingViewModelTest*'`
Expected: compile failure, no `refreshAffectedStores` / `isRefreshingCoverage`.

- [ ] **Step 3: Implement the action**

Add `isRefreshingCoverage` to `MatchUiState` and `refreshStores` to the
constructor. In `refreshAffectedStores()`: return early if refresher, decision,
or gaps are missing, or already refreshing; set `isRefreshingCoverage = true`;
launch a coroutine that calls `refresher(ids)` catching `CancellationException`
(rethrow), then any `Throwable` (log via `Log.e`, continue), then re-runs the
match with the existing `refreshAfterCorrection()` path and clears
`isRefreshingCoverage` in `finally`. Guard the re-run against a superseded
match generation: record the current `matchGeneration` before syncing and skip
the re-run if it changed.

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew --no-daemon :feature:matching:testDebugUnitTest --tests '*MatchingViewModelTest*'`
Expected: PASS.

- [ ] **Step 5: Commit**

`git commit -am "feat(matching): refresh affected stores from a match"`

### Task 3: Coverage card button and app wiring

**Files:**
- Modify: `feature/matching/src/main/res/values/strings.xml`
- Modify: `feature/matching/src/main/java/com/fossscout/feature/matching/MatchScreen.kt`
- Modify: `feature/stores/src/main/java/com/fossscout/feature/stores/StoreHealthMapper.kt`
- Modify: `app/src/main/java/com/fossscout/app/ui/FossScoutApp.kt`
- Modify: `docs/superpowers/specs/features/STATUS.md`
- Modify: `docs/superpowers/specs/features/F06-coverage-confidence.md`

**Interfaces:**
- Consumes: `MatchingViewModel.refreshAffectedStores()`, `MatchUiState.isRefreshingCoverage`, `syncHealth(...)`
- Produces: `MatchScreen(onRefreshStores: (() -> Unit)? = null, isRefreshingCoverage: Boolean = false)`; `syncHealth` public

- [ ] **Step 1: Add strings**

`match_coverage_refresh` = `Refresh affected stores (%1$d)`;
`match_coverage_refreshing` = `Refreshing stores…`.

- [ ] **Step 2: Render the button**

Thread `onRefreshStores` and `isRefreshingCoverage` from `MatchScreen` to
`CoverageCard`. In the card, below the store rows, show a `Button` only when
`onRefreshStores != null && coverage.refreshableGaps.isNotEmpty()`. Label uses
the count; while refreshing, disable it and show `match_coverage_refreshing`
(plus a small `CircularProgressIndicator`).

- [ ] **Step 3: Wire the app**

Make `syncHealth` public. In `FossScoutApp`, pass to `MatchingViewModel` a
`refreshStores` lambda that, for each `StoreId`, finds the descriptor in
`container.storeRegistryRepository.entries.first()`, calls
`container.indexSyncRepository.sync(descriptor)`, builds health with
`syncHealth(...)` exactly as `StoresViewModel.sync` does, and calls
`runCatching { container.storeRegistryRepository.updateHealth(id, health) }`.
Pass `onRefreshStores = matchingViewModel::refreshAffectedStores` and
`isRefreshingCoverage = matchingState.isRefreshingCoverage` to `MatchScreen`.

- [ ] **Step 4: Update docs**

Mark F06-R5 as implemented in the F06 spec and note the match-screen refresh in
`STATUS.md`.

- [ ] **Step 5: Verify and commit**

Run: `LD_PRELOAD=/lib/libgcompat.so.0 ./gradlew --no-daemon test lint assemblePlaystoreDebug assembleVanillaDebug`
Expected: BUILD SUCCESSFUL.
`git commit -am "feat(matching): show targeted refresh on coverage card"`
