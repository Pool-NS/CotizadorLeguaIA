package com.leguia.cotizadoria.domain

data class TariffValue(
    val serviceId: Int,
    val concept: String,
    val unitPrice: Double,
    val unit: String
)

enum class TariffMergeDecision { IMPORT_REMOTE, ALIGNED, KEEP_LOCAL_PENDING, CONFLICT }

object TariffSyncPolicy {
    fun compare(local: TariffValue?, remote: TariffValue, hasPendingLocalWrite: Boolean): TariffMergeDecision = when {
        hasPendingLocalWrite -> TariffMergeDecision.KEEP_LOCAL_PENDING
        local == null -> TariffMergeDecision.IMPORT_REMOTE
        local == remote -> TariffMergeDecision.ALIGNED
        else -> TariffMergeDecision.CONFLICT
    }

    /** Create-only for a new tariff; compare-and-set for an existing cloud revision. */
    fun mayApplyWrite(documentExists: Boolean, baseRevision: String?, remoteRevision: String?): Boolean = when {
        !documentExists -> baseRevision == null
        baseRevision == null -> false
        else -> baseRevision == remoteRevision
    }
}
