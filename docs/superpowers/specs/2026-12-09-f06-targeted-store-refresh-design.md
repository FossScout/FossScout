# F06-R5 Targeted Store Refresh — Design

## Intent

F06 tells users which stores affected a match result and why a store is a gap.
When a gap is caused by missing or old cached data, the user should be able to
fix that gap from the result without hunting for each store in the Stores
screen. F06-R5: "The user can refresh only the stores that affected a result."

## Goals

- Offer one refresh action on the match coverage card when the snapshot has
  stores that a sync can fix.
- Sync only those store IDs, never every enabled store.
- Re-run the same match so the coverage snapshot reflects the new state.
- Keep the action out of the way when coverage is complete or all gaps are
  user choices or unsupported stores.

## Non-goals

- Refreshing stores from the store list or search results (not this slice).
- Scheduled or background sync.
- Per-store success or failure messages in the coverage card; the re-run match
  shows the resulting store status.
- Changing the coverage gap rules or freshness window.

## Affected stores

A store is affected when it is a required coverage entry (`required`, so not
`DISABLED`) and its gap reason can be fixed by syncing:

- `NEVER_SYNCED`
- `STALE_DATA`
- `MISSING_PAYLOAD`
- `READ_ERROR`

`DISABLED` and `UNSUPPORTED` are excluded. The rule lives on `CoverageSnapshot`
as `refreshableGaps` so it can be unit tested without UI.

## Behaviour

- The coverage card shows a `Refresh affected stores (N)` button only when
  `refreshableGaps` is non-empty.
- While the refresh runs the button is disabled and shows progress.
- Pressing it calls the injected refresher with those store IDs, then re-runs
  the same match. A sync failure does not stop the remaining stores; the match
  re-run still happens and the coverage card shows the new store status.
- If no refresher is available (for example a preview or test without one) the
  button is hidden.

## Wiring

`MatchingViewModel` takes an optional
`refreshStores: (suspend (List<StoreId>) -> Unit)?` callback. The app layer
builds it from the store registry descriptors and `IndexSyncRepository.sync`,
mirroring `StoresViewModel.sync`, so the matching feature still does not depend
on the stores feature.

## Verification

- Unit test for `CoverageSnapshot.refreshableGaps`: mixed snapshot returns only
  never-synced, stale, missing-payload, and read-error stores.
- `MatchingViewModel` test: refresh sends only affected store IDs in snapshot
  order and re-runs the match; refresh failure still re-runs the match.
- Compose test or existing screen test pattern for button visibility and
  disabled state while refreshing.
- `./gradlew test lint assemblePlaystoreDebug assembleVanillaDebug`.
