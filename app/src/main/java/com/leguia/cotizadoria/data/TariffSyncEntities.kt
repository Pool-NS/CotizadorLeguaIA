package com.leguia.cotizadoria.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.security.MessageDigest

/** Local write queue. A pending or conflicted row never replaces the approved Room tariff. */
@Entity(
    tableName = "tariff_sync_outbox",
    indices = [Index(value = ["organizationId"]), Index(value = ["status"])]
)
data class TariffSyncOutboxEntity(
    @PrimaryKey val key: String,
    val operationId: String,
    val organizationId: String,
    val tariffId: String,
    val servicioId: Int,
    val concepto: String,
    val precioUnitario: Double,
    val unidadMedida: String,
    val editorUid: String?,
    val clientUpdatedAtMillis: Long,
    val baseRevision: String?,
    val status: String = PENDING,
    val errorCode: String? = null
) {
    companion object {
        const val PENDING = "PENDING"
        const val CONFLICT = "CONFLICT"
        const val SYNCED = "SYNCED"
    }
}

/** Last cloud version observed for a local tariff; retained to perform compare-and-set updates. */
@Entity(tableName = "cloud_tariff_state")
data class CloudTariffStateEntity(
    @PrimaryKey val key: String,
    val organizationId: String,
    val tariffId: String,
    val revision: String,
    val precioUnitario: Double,
    val unidadMedida: String,
    val updatedByUid: String,
    val updatedAtMillis: Long
)

object TariffDocumentId {
    fun forTariff(serviceId: Int, concept: String): String {
        require(serviceId > 0 && concept.startsWith("MEDIDA:"))
        val source = "$serviceId\n$concept".toByteArray(Charsets.UTF_8)
        return MessageDigest.getInstance("SHA-256").digest(source)
            .joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }

    fun localKey(organizationId: String, tariffId: String): String = "$organizationId:$tariffId"
}

/** Last agreed stock snapshot. Fingerprints let sync distinguish remote-only from local-only edits. */
@Entity(tableName = "inventory_cloud_state")
data class InventoryCloudStateEntity(
    @PrimaryKey val cloudId: String,
    val revision: String,
    val fingerprint: String,
    val updatedByUid: String,
    val updatedAtMillis: Long
)

data class InventorySyncRow(
    val materialId: Int,
    val cloudId: String?,
    val name: String,
    val category: String?,
    val presentation: String?,
    val quantity: Double?,
    val unit: String?,
    val active: Boolean
)

data class StockMovementSyncRow(
    val id: Int,
    val cloudEventId: String,
    val materialCloudId: String,
    val type: String,
    val quantityChange: Double,
    val unit: String,
    val occurredAtMillis: Long,
    val reason: String?,
    val cloudSynced: Boolean
)

object InventoryDocumentId {
    fun forMaterial(category: String?, name: String, presentation: String?, unit: String): String {
        val source = listOf(category.orEmpty(), name.trim(), presentation.orEmpty().trim(), unit.trim())
            .joinToString("\n") { it.lowercase(java.util.Locale.ROOT) }
        val bytes = java.security.MessageDigest.getInstance("SHA-256").digest(source.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }
}
