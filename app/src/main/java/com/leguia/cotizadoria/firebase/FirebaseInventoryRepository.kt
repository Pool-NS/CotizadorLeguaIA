package com.leguia.cotizadoria.firebase

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.leguia.cotizadoria.data.InventoryCloudStateEntity
import com.leguia.cotizadoria.data.InventoryDocumentId
import com.leguia.cotizadoria.data.InventorySyncRow
import com.leguia.cotizadoria.data.InventarioDao
import com.leguia.cotizadoria.data.StockMovementSyncRow
import com.leguia.cotizadoria.domain.MaterialCatalog
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.UUID

data class InventorySyncSummary(
    val downloaded: Int,
    val uploaded: Int,
    val conflicts: Int,
    val pending: Int,
    val movementsUploaded: Int,
    val writeAuthorized: Boolean
)

private data class RemoteInventoryItem(
    val cloudId: String,
    val name: String,
    val category: String?,
    val presentation: String?,
    val quantity: Double,
    val unit: String,
    val active: Boolean,
    val revision: String,
    val updatedByUid: String,
    val fingerprint: String
) {
    fun asLocal() = InventorySyncRow(
        materialId = 0, cloudId = cloudId, name = name, category = category,
        presentation = presentation, quantity = quantity, unit = unit, active = active
    )
}

/** Room remains the offline source; Firestore sync compares the last shared snapshot before applying edits. */
class FirebaseInventoryRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val inventoryDao: InventarioDao,
    private val organizationId: String
) {
    init { require(organizationId.isNotBlank()) }

    suspend fun synchronize(): InventorySyncSummary {
        val uid = auth.currentUser?.uid ?: error("Inicia sesión en Firebase para sincronizar el inventario.")
        val organization = firestore.collection("organizations").document(organizationId)
        val membership = organization.collection("members").document(uid).get().await()
        check(membership.getBoolean("active") == true) { "La cuenta no tiene acceso activo a esta organización." }
        val role = membership.getString("role")
        val canWrite = role == "owner" || role == "admin"
        val materialCollection = organization.collection(MATERIALS)
        val stockCollection = organization.collection(STOCK)
        val remoteMaterials = materialCollection.get().await().documents.associateBy { it.id }
        val remoteStock = stockCollection.get().await().documents.associateBy { it.id }
        val remote = remoteMaterials.mapNotNull { (id, material) ->
            val stock = remoteStock[id] ?: return@mapNotNull null
            decode(material, stock)
        }.associateBy { it.cloudId }

        inventoryDao.itemsForCloudSync().filter(::isSyncable).forEach { row ->
            if (row.cloudId.isNullOrBlank()) {
                inventoryDao.setMaterialCloudId(
                    row.materialId,
                    InventoryDocumentId.forMaterial(row.category, row.name, row.presentation, row.unit.orEmpty())
                )
            }
        }
        val syncableRows = inventoryDao.itemsForCloudSync().filter(::isSyncable)
        val duplicateCloudIds = syncableRows.mapNotNull { it.cloudId?.takeIf(String::isNotBlank) }
            .groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        val local = syncableRows
            .filter { !it.cloudId.isNullOrBlank() && it.cloudId !in duplicateCloudIds }
            .associateBy { it.cloudId!! }
        val states = inventoryDao.inventoryCloudStates().associateBy { it.cloudId }
        var downloaded = 0
        var uploaded = 0
        var conflicts = 0
        var pending = 0

        (local.keys + remote.keys).distinct().forEach { id ->
            val here = local[id]
            val there = remote[id]
            val baseline = states[id]
            when {
                here == null && there != null -> {
                    val identityCollision = local.values.any { it.name.equals(there.name, true) }
                    if (identityCollision) conflicts++ else {
                        inventoryDao.applyCloudInventoryItem(there.asLocal())
                        inventoryDao.saveInventoryCloudState(there.toState())
                        downloaded++
                    }
                }
                here != null && there == null -> {
                    if (baseline != null) conflicts++
                    else if (canWrite) {
                        val revision = writeSnapshot(stockCollection.document(id), materialCollection.document(id), here, uid, null)
                        if (revision != null) {
                            val fingerprint = fingerprint(here)
                            inventoryDao.saveInventoryCloudState(InventoryCloudStateEntity(id, revision, fingerprint, uid, System.currentTimeMillis()))
                            uploaded++
                        } else conflicts++
                    } else pending++
                }
                here != null && there != null -> {
                    val localHash = fingerprint(here)
                    when {
                        localHash == there.fingerprint -> {
                            inventoryDao.saveInventoryCloudState(there.toState())
                        }
                        baseline == null -> conflicts++
                        localHash == baseline.fingerprint && there.fingerprint != baseline.fingerprint -> {
                            inventoryDao.applyCloudInventoryItem(there.asLocal())
                            inventoryDao.saveInventoryCloudState(there.toState())
                            downloaded++
                        }
                        localHash != baseline.fingerprint && there.fingerprint == baseline.fingerprint -> {
                            val revision = if (canWrite) writeSnapshot(stockCollection.document(id), materialCollection.document(id), here, uid, there.revision) else null
                            if (revision != null) {
                                inventoryDao.saveInventoryCloudState(InventoryCloudStateEntity(id, revision, localHash, uid, System.currentTimeMillis()))
                                uploaded++
                            } else if (canWrite) conflicts++ else pending++
                        }
                        else -> conflicts++
                    }
                }
            }
        }

        val finalLocal = inventoryDao.itemsForCloudSync().associateBy { it.materialId }
        var movementsUploaded = 0
        if (canWrite) {
            inventoryDao.stockMovementsForCloudSync().filter { it.cloudEventId.isBlank() }.forEach {
                inventoryDao.assignLegacyMovementEventId(it.id, UUID.randomUUID().toString())
            }
            inventoryDao.stockMovementsForCloudSync().filter { it.materialCloudId in local.keys }.forEach { movement ->
                val result = writeMovement(organization, movement, uid)
                if (result) {
                    inventoryDao.markStockMovementSynced(movement.id, movement.cloudEventId)
                    movementsUploaded++
                } else conflicts++
            }
        } else {
            pending += inventoryDao.stockMovementsForCloudSync().count { it.materialCloudId in local.keys }
        }
        // Legacy stock rows without a material id are deliberately not published as incomplete records.
        pending += finalLocal.values.count { !isSyncable(it) || it.cloudId in duplicateCloudIds }
        return InventorySyncSummary(downloaded, uploaded, conflicts, pending, movementsUploaded, canWrite)
    }

    private suspend fun writeSnapshot(
        stockRef: com.google.firebase.firestore.DocumentReference,
        materialRef: com.google.firebase.firestore.DocumentReference,
        row: InventorySyncRow,
        uid: String,
        baseRevision: String?
    ): String? {
        val revision = UUID.randomUUID().toString()
        return firestore.runTransaction { transaction ->
            val currentMaterial = transaction.get(materialRef)
            val currentStock = transaction.get(stockRef)
            val remoteRevision = currentMaterial.getString("revision")
            if (currentMaterial.exists() || currentStock.exists()) {
                if (!currentMaterial.exists() || !currentStock.exists() || remoteRevision != baseRevision || currentStock.getString("revision") != remoteRevision) {
                    return@runTransaction null
                }
            } else if (baseRevision != null) return@runTransaction null

            transaction.set(materialRef, mapOf(
                "materialId" to row.cloudId,
                "name" to row.name.trim(),
                "category" to canonicalCategory(row.category),
                "presentation" to row.presentation,
                "unit" to row.unit,
                "active" to row.active,
                "revision" to revision,
                "baseRevision" to baseRevision,
                "updatedByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
                "schemaVersion" to SCHEMA_VERSION
            ))
            transaction.set(stockRef, mapOf(
                "materialId" to row.cloudId,
                "quantity" to row.quantity,
                "unit" to row.unit,
                "revision" to revision,
                "baseRevision" to baseRevision,
                "updatedByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
                "schemaVersion" to SCHEMA_VERSION
            ))
            revision
        }.await()
    }

    private suspend fun writeMovement(
        organization: com.google.firebase.firestore.DocumentReference,
        row: StockMovementSyncRow,
        uid: String
    ): Boolean {
        val ref = organization.collection(MOVEMENTS).document(row.cloudEventId)
        val payload = mapOf(
            "movementId" to ref.id,
            "materialId" to row.materialCloudId,
            "type" to row.type,
            "quantityChange" to row.quantityChange,
            "unit" to row.unit,
            "occurredAtMillis" to row.occurredAtMillis,
            "reason" to row.reason.orEmpty(),
            "actorUid" to uid,
            "schemaVersion" to SCHEMA_VERSION
        )
        return firestore.runTransaction { transaction ->
            val existing = transaction.get(ref)
            if (existing.exists()) {
                existing.getString("materialId") == row.materialCloudId &&
                    existing.getString("type") == row.type &&
                    (existing.getDouble("quantityChange") ?: Double.NaN) == row.quantityChange
            } else {
                transaction.set(ref, payload + ("uploadedAt" to FieldValue.serverTimestamp()))
                true
            }
        }.await()
    }

    private fun decode(material: DocumentSnapshot, stock: DocumentSnapshot): RemoteInventoryItem {
        val id = material.id
        val revision = material.getString("revision") ?: error("El catálogo remoto contiene una versión inválida.")
        val stockRevision = stock.getString("revision") ?: error("El saldo remoto contiene una versión inválida.")
        val quantity = stock.getDouble("quantity") ?: error("El saldo remoto no tiene cantidad válida.")
        val unit = stock.getString("unit") ?: error("El saldo remoto no tiene unidad válida.")
        val name = material.getString("name") ?: error("El material remoto no tiene nombre válido.")
        val category = material.getString("category")
        val active = material.getBoolean("active") ?: error("El material remoto no tiene estado válido.")
        val uid = material.getString("updatedByUid") ?: error("El material remoto no identifica al editor.")
        check(material.getString("materialId") == id && stock.getString("materialId") == id &&
            revision == stockRevision && quantity.isFinite() && quantity >= 0.0 && name.isNotBlank() && unit.isNotBlank() &&
            material.getLong("schemaVersion") == SCHEMA_VERSION && stock.getLong("schemaVersion") == SCHEMA_VERSION) {
            "Los datos del inventario en Firestore no coinciden; se conserva la copia local."
        }
        check(category != null && MaterialCatalog.accepts(category, name)) {
            "El material remoto no corresponde al catálogo configurado; se conserva la copia local."
        }
        return RemoteInventoryItem(
            id, name, material.getString("category"), material.getString("presentation"), quantity,
            unit, active, revision, uid, fingerprint(name, material.getString("category"), material.getString("presentation"), quantity, unit, active)
        )
    }

    private fun RemoteInventoryItem.toState() = InventoryCloudStateEntity(
        cloudId = cloudId, revision = revision, fingerprint = fingerprint,
        updatedByUid = updatedByUid, updatedAtMillis = System.currentTimeMillis()
    )

    private fun fingerprint(row: InventorySyncRow): String = fingerprint(
        row.name, canonicalCategory(row.category), row.presentation, row.quantity ?: 0.0, row.unit.orEmpty(), row.active
    )

    private fun isSyncable(row: InventorySyncRow): Boolean {
        val category = row.category ?: return false
        val unit = row.unit ?: return false
        val quantity = row.quantity ?: return false
        return row.name.isNotBlank() && row.name.length <= 60 &&
            canonicalCategory(category) != null &&
            MaterialCatalog.accepts(category, row.name) &&
            (row.presentation == null || row.presentation.length <= 60) &&
            unit.isNotBlank() && unit.length <= 20 && quantity.isFinite() && quantity >= 0.0
    }

    private fun canonicalCategory(category: String?): String? = when {
        category.equals("Carpas", ignoreCase = true) -> "Carpas"
        category.equals("Toldos", ignoreCase = true) -> "Toldos"
        category.equals("Tapizado de moto", ignoreCase = true) -> "Tapizado de moto"
        category.equals("Otro", ignoreCase = true) -> "Otro"
        else -> null
    }

    private fun fingerprint(name: String, category: String?, presentation: String?, quantity: Double, unit: String, active: Boolean): String {
        val value = listOf(name.trim(), category.orEmpty().trim(), presentation.orEmpty().trim(), quantity.toBits().toString(), unit.trim(), active.toString())
            .joinToString("\n")
        return MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }

    companion object {
        private const val MATERIALS = "materials"
        private const val STOCK = "stock"
        private const val MOVEMENTS = "stockMovements"
        private const val SCHEMA_VERSION = 1L
    }
}
