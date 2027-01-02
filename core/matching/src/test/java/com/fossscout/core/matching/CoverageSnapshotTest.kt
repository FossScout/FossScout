package com.fossscout.core.matching

import org.junit.Assert.assertEquals
import org.junit.Test

class CoverageSnapshotTest {
    @Test
    fun `refreshable gaps keep only stores a sync can fix in snapshot order`() {
        val snapshot = CoverageSnapshot(
            checkedAtEpochMillis = 1L,
            stores = listOf(
                coverage("checked", CoverageStatus.CHECKED, CoverageReason.NONE),
                coverage("stale", CoverageStatus.STALE, CoverageReason.STALE_DATA),
                coverage("failed", CoverageStatus.FAILED, CoverageReason.READ_ERROR),
                coverage("never", CoverageStatus.SKIPPED, CoverageReason.NEVER_SYNCED),
                coverage("payload", CoverageStatus.SKIPPED, CoverageReason.MISSING_PAYLOAD),
                coverage("disabled", CoverageStatus.SKIPPED, CoverageReason.DISABLED),
                coverage("unsupported", CoverageStatus.SKIPPED, CoverageReason.UNSUPPORTED),
            ),
        )

        assertEquals(
            listOf("stale", "failed", "never", "payload"),
            snapshot.refreshableGaps.map { it.storeId },
        )
    }

    @Test
    fun `refreshable gaps are empty when only disabled and unsupported stores are gaps`() {
        val snapshot = CoverageSnapshot(
            checkedAtEpochMillis = 1L,
            stores = listOf(
                coverage("disabled", CoverageStatus.SKIPPED, CoverageReason.DISABLED),
                coverage("unsupported", CoverageStatus.SKIPPED, CoverageReason.UNSUPPORTED),
            ),
        )

        assertEquals(emptyList<String>(), snapshot.refreshableGaps.map { it.storeId })
    }

    private fun coverage(
        storeId: String,
        status: CoverageStatus,
        reason: CoverageReason,
    ) = StoreCoverage(
        storeId = storeId,
        storeName = storeId,
        status = status,
        reason = reason,
    )
}
