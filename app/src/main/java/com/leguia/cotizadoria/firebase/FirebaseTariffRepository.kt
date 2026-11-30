package com.leguia.cotizadoria.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Timestamp
import com.leguia.cotizadoria.data.CloudTariffStateEntity
import com.leguia.cotizadoria.data.ParametroPrecioDao
import com.leguia.cotizadoria.data.ParametroPrecioEntity
import com.leguia.cotizadoria.data.TariffDocumentId
import com.leguia.cotizadoria.data.TariffSyncOutboxEntity
import com.leguia.cotizadoria.domain.TariffMergeDecision
import com.leguia.cotizadoria.domain.TariffSyncPolicy
import com.leguia.cotizadoria.domain.TariffValue
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class TariffSyncSummary(
    val downloaded: Int,
    val uploaded: Int,
    val conflicts: Int,
    val pending: Int,
    val writeAuthorized: Boolean
)

/** Firestore is a shared catalog; Room remains the calculator's source while offline. */
class FirebaseTariffRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val tariffDao: ParametroPrecioDao,
    private val organizationId: String
) {
    init {
        require(organizationId.isNotBlank())
    }

    suspend fun synchronize(): TariffSyncSummary {
        val uid = auth.currentUser?.uid ?: error("Inicia sesión en Firebase para sincronizar tarifas.")
        val organization = firestore.collection("organizations").document(organizationId)
        val membership = organization.collection("members").document(uid).get().await()
        check(membership.getBoolean("active") == true) { "La cuenta no tiene acceso activo a esta organización." }
        val role = membership.getString("role")
        val canWrite = role == ROLE_OWNER || role == ROLE_ADMIN
        val tariffs = organization.collection(TARIFF_COLLECTION)
        val remote = tariffs.get().await().documents.map(::decode)
        val local = tariffDao.obtenerSnapshotTarifasActivas()
        val pendingBeforePull = tariffDao.obtenerOutbox(organizationId).associateBy { it.tariffId }
        var downloaded = 0
        var conflicts = 0
        val remoteById = remote.associateBy { it.tariffId }

        remote.forEach { cloud ->
            val key = TariffDocumentId.localKey(organizationId, cloud.tariffId)
            val matches = local.filter { it.servicioId == cloud.serviceId && it.concepto == cloud.concept }
            val queued = pendingBeforePull[cloud.tariffId]
            val hasPendingWrite = queued?.status == TariffSyncOutboxEntity.PENDING ||
                queued?.status == TariffSyncOutboxEntity.CONFLICT
            val decision = if (matches.size > 1) TariffMergeDecision.CONFLICT else
                TariffSyncPolicy.compare(matches.singleOrNull()?.toValue(), cloud.toValue(), hasPendingWrite)
            when (decision) {
                TariffMergeDecision.IMPORT_REMOTE -> {
                    val inserted = tariffDao.importarTarifaRemotaSiFalta(cloud.toLocalRate())
                    if (inserted) downloaded++
                    tariffDao.guardarEstadoNube(cloud.toState(key, organizationId))
                }
                TariffMergeDecision.ALIGNED -> tariffDao.guardarEstadoNube(cloud.toState(key, organizationId))
                TariffMergeDecision.KEEP_LOCAL_PENDING -> Unit
                TariffMergeDecision.CONFLICT -> {
                    tariffDao.guardarEstadoNube(cloud.toState(key, organizationId))
                    if (queued?.status != TariffSyncOutboxEntity.CONFLICT) {
                        val conflictRecorded = tariffDao.registrarConflictoSinReemplazarCambioNuevo(matches.first().toOutbox(
                            organizationId = organizationId,
                            editorUid = uid,
                            baseRevision = cloud.revision,
                            status = TariffSyncOutboxEntity.CONFLICT,
                            errorCode = if (matches.size > 1) "DUPLICATE_LOCAL_RATE" else "LOCAL_CLOUD_DIFFERENCE"
                        ))
                        if (conflictRecorded) conflicts++
                    }
                }
            }
        }

        local.forEach { rate ->
            val tariffId = TariffDocumentId.forTariff(rate.servicioId, rate.concepto)
            if (tariffId !in remoteById && pendingBeforePull[tariffId] == null) {
                tariffDao.insertarOutbox(rate.toOutbox(
                    organizationId = organizationId,
                    editorUid = uid,
                    baseRevision = null,
                    status = TariffSyncOutboxEntity.PENDING,
                    errorCode = null
                ))
            }
        }

        if (!canWrite) {
            val queued = tariffDao.obtenerOutbox(organizationId)
            return TariffSyncSummary(downloaded, 0, conflicts + queued.count { it.status == TariffSyncOutboxEntity.CONFLICT }, queued.count { it.status == TariffSyncOutboxEntity.PENDING }, false)
        }

        var uploaded = 0
        val outbox = tariffDao.obtenerOutbox(organizationId)
            .filter { it.status == TariffSyncOutboxEntity.PENDING }
        outbox.forEach { item ->
            when (val result = writeWithoutClobbering(tariffs.document(item.tariffId), item, uid)) {
                is WriteResult.Stored -> {
                    tariffDao.guardarEstadoNube(result.state.copy(key = item.key, organizationId = organizationId, tariffId = item.tariffId))
                    uploaded += tariffDao.marcarOutboxSincronizado(item.key, item.operationId)
                }
                is WriteResult.Conflict -> {
                    result.remote?.let { tariffDao.guardarEstadoNube(it.toState(item.key, organizationId)) }
                    conflicts += tariffDao.marcarOutboxEnConflicto(
                        item.key,
                        item.operationId,
                        result.remote?.revision ?: item.baseRevision,
                        if (result.remote == null) "REMOTE_REMOVED" else "REMOTE_CHANGED"
                    )
                }
            }
        }
        val finalQueue = tariffDao.obtenerOutbox(organizationId)
        return TariffSyncSummary(
            downloaded = downloaded,
            uploaded = uploaded,
            conflicts = finalQueue.count { it.status == TariffSyncOutboxEntity.CONFLICT },
            pending = finalQueue.count { it.status == TariffSyncOutboxEntity.PENDING },
            writeAuthorized = true
        )
    }

    private suspend fun writeWithoutClobbering(
        reference: com.google.firebase.firestore.DocumentReference,
        item: TariffSyncOutboxEntity,
        uid: String
    ): WriteResult {
        val newRevision = UUID.randomUUID().toString()
        return firestore.runTransaction { transaction ->
            val current = transaction.get(reference)
            if (!current.exists()) {
                if (item.baseRevision != null) {
                    return@runTransaction WriteResult.Conflict(null)
                }
                transaction.set(reference, item.toCloudMap(uid, newRevision, null))
                WriteResult.Stored(item.toState(uid, newRevision, System.currentTimeMillis()))
            } else {
                val remote = decode(current)
                when {
                    item.matches(remote) -> WriteResult.Stored(remote.toState(item.key, organizationId))
                    TariffSyncPolicy.mayApplyWrite(true, item.baseRevision, remote.revision) -> {
                        transaction.set(reference, item.toCloudMap(uid, newRevision, remote.revision))
                        WriteResult.Stored(item.toState(uid, newRevision, System.currentTimeMillis()))
                    }
                    else -> WriteResult.Conflict(remote)
                }
            }
        }.await()
    }

    private fun decode(document: DocumentSnapshot): RemoteTariff {
        check(document.exists()) { "No se puede resolver la tarifa porque el documento remoto ya no existe." }
        val data = requireNotNull(document.data)
        val serviceId = (data["serviceId"] as? Number)?.toInt() ?: error("Tarifa remota inválida.")
        val concept = data["concept"] as? String ?: error("Tarifa remota inválida.")
        val price = (data["unitPrice"] as? Number)?.toDouble() ?: error("Tarifa remota inválida.")
        val unit = data["unit"] as? String ?: error("Tarifa remota inválida.")
        val revision = data["revision"] as? String ?: error("Tarifa remota inválida.")
        val updatedBy = data["updatedByUid"] as? String ?: error("Tarifa remota inválida.")
        val updatedAt = (data["updatedAt"] as? Timestamp)?.toDate()?.time ?: 0L
        check(
            data["tariffId"] == document.id && serviceId in 1..3 && concept.startsWith("MEDIDA:") &&
                price.isFinite() && price > 0 && unit == "cotización" && data["active"] == true &&
                revision.isNotBlank() && data["schemaVersion"] == SCHEMA_VERSION
        ) {
            "Tarifa remota inválida. Se conserva el contenido local."
        }
        return RemoteTariff(document.id, serviceId, concept, price, unit, revision, updatedBy, updatedAt)
    }

    private fun TariffSyncOutboxEntity.toCloudMap(uid: String, revision: String, base: String?): Map<String, Any?> = mapOf(
        "tariffId" to tariffId,
        "serviceId" to servicioId,
        "concept" to concepto,
        "unitPrice" to precioUnitario,
        "unit" to unidadMedida,
        "active" to true,
        "revision" to revision,
        "baseRevision" to base,
        "editedByUid" to editorUid,
        "updatedByUid" to uid,
        "clientUpdatedAtMillis" to clientUpdatedAtMillis,
        "updatedAt" to FieldValue.serverTimestamp(),
        "schemaVersion" to SCHEMA_VERSION
    )

    private fun ParametroPrecioEntity.toOutbox(
        organizationId: String,
        editorUid: String?,
        baseRevision: String?,
        status: String,
        errorCode: String?
    ): TariffSyncOutboxEntity {
        val tariffId = TariffDocumentId.forTariff(servicioId, concepto)
        return TariffSyncOutboxEntity(
            key = TariffDocumentId.localKey(organizationId, tariffId),
            operationId = UUID.randomUUID().toString(),
            organizationId = organizationId,
            tariffId = tariffId,
            servicioId = servicioId,
            concepto = concepto,
            precioUnitario = precioUnitario,
            unidadMedida = unidadMedida,
            editorUid = editorUid,
            clientUpdatedAtMillis = System.currentTimeMillis(),
            baseRevision = baseRevision,
            status = status,
            errorCode = errorCode
        )
    }

    private fun RemoteTariff.toLocalRate() = ParametroPrecioEntity(
        servicioId = serviceId,
        concepto = concept,
        precioUnitario = unitPrice,
        unidadMedida = unit,
        activo = true
    )

    private fun RemoteTariff.toState(key: String, organizationId: String) = CloudTariffStateEntity(
        key = key,
        organizationId = organizationId,
        tariffId = tariffId,
        revision = revision,
        precioUnitario = unitPrice,
        unidadMedida = unit,
        updatedByUid = updatedByUid,
        updatedAtMillis = updatedAtMillis
    )

    private fun TariffSyncOutboxEntity.toState(uid: String, revision: String, at: Long) = CloudTariffStateEntity(
        key = key,
        organizationId = organizationId,
        tariffId = tariffId,
        revision = revision,
        precioUnitario = precioUnitario,
        unidadMedida = unidadMedida,
        updatedByUid = uid,
        updatedAtMillis = at
    )

    private fun ParametroPrecioEntity.matches(remote: RemoteTariff) =
        servicioId == remote.serviceId && concepto == remote.concept && precioUnitario == remote.unitPrice && unidadMedida == remote.unit

    private fun ParametroPrecioEntity.toValue() = TariffValue(servicioId, concepto, precioUnitario, unidadMedida)
    private fun RemoteTariff.toValue() = TariffValue(serviceId, concept, unitPrice, unit)

    private fun TariffSyncOutboxEntity.matches(remote: RemoteTariff) =
        servicioId == remote.serviceId && concepto == remote.concept && precioUnitario == remote.unitPrice && unidadMedida == remote.unit

    private data class RemoteTariff(
        val tariffId: String,
        val serviceId: Int,
        val concept: String,
        val unitPrice: Double,
        val unit: String,
        val revision: String,
        val updatedByUid: String,
        val updatedAtMillis: Long
    )

    private sealed interface WriteResult {
        data class Stored(val state: CloudTariffStateEntity) : WriteResult
        data class Conflict(val remote: RemoteTariff?) : WriteResult
    }

    companion object {
        private const val TARIFF_COLLECTION = "tariffs"
        private const val SCHEMA_VERSION = 1
        private const val ROLE_OWNER = "owner"
        private const val ROLE_ADMIN = "admin"
    }
}
