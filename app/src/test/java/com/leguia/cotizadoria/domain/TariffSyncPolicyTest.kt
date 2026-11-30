package com.leguia.cotizadoria.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TariffSyncPolicyTest {
    private val local = TariffValue(2, "MEDIDA:BASE:Tarflex:3x4", 120.0, "cotización")

    @Test fun importsOnlyWhenLocalRateIsAbsent() {
        assertEquals(TariffMergeDecision.IMPORT_REMOTE, TariffSyncPolicy.compare(null, local, false))
    }

    @Test fun keepsLocalAndRemoteValuesWhenTheyDiffer() {
        val changedRemote = local.copy(unitPrice = 125.0)
        assertEquals(TariffMergeDecision.CONFLICT, TariffSyncPolicy.compare(local, changedRemote, false))
    }

    @Test fun pendingOfflineEditIsNotReplacedByCloudRead() {
        assertEquals(TariffMergeDecision.KEEP_LOCAL_PENDING, TariffSyncPolicy.compare(null, local, true))
    }

    @Test fun equalValuesAreIdempotentlyAligned() {
        assertEquals(TariffMergeDecision.ALIGNED, TariffSyncPolicy.compare(local, local, false))
    }

    @Test fun createsOnlyWhenCloudDocumentDoesNotExist() {
        assertTrue(TariffSyncPolicy.mayApplyWrite(false, null, null))
        assertFalse(TariffSyncPolicy.mayApplyWrite(false, "known", null))
        assertFalse(TariffSyncPolicy.mayApplyWrite(true, null, "remote"))
    }

    @Test fun updatesOnlyTheRevisionTheUserPreviouslyRead() {
        assertTrue(TariffSyncPolicy.mayApplyWrite(true, "rev-a", "rev-a"))
        assertFalse(TariffSyncPolicy.mayApplyWrite(true, "rev-a", "rev-b"))
        assertFalse(TariffSyncPolicy.mayApplyWrite(true, "rev-a", null))
    }
}
