package com.leguia.cotizadoria.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ParametroPrecioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarParametros(parametros: List< ParametroPrecioEntity >)

    @Query("SELECT * FROM parametro_precio WHERE servicioId = :servicioId AND activo = 1")
    fun obtenerPorServicio(servicioId: Int): Flow< List< ParametroPrecioEntity > >

    @Query("SELECT * FROM parametro_precio WHERE activo = 1")
    fun obtenerTodosActivos(): Flow< List< ParametroPrecioEntity > >

    @Query("SELECT * FROM parametro_precio ORDER BY servicioId, concepto, id DESC")
    fun obtenerHistorialCompleto(): Flow<List<ParametroPrecioEntity>>

    @Query("UPDATE parametro_precio SET activo = 0 WHERE servicioId = :servicioId AND concepto = :concepto")
    suspend fun desactivarTarifaExacta(servicioId: Int, concepto: String)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(parametro: ParametroPrecioEntity)

    @Query("SELECT * FROM parametro_precio WHERE servicioId = :servicioId AND concepto = :concepto AND activo = 1 LIMIT 1")
    suspend fun obtenerTarifaActiva(servicioId: Int, concepto: String): ParametroPrecioEntity?

    @Query("SELECT * FROM parametro_precio WHERE activo = 1 AND concepto LIKE 'MEDIDA:%'")
    suspend fun obtenerSnapshotTarifasActivas(): List<ParametroPrecioEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarOutbox(item: TariffSyncOutboxEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun reemplazarOutbox(item: TariffSyncOutboxEntity)

    @Query("SELECT * FROM tariff_sync_outbox WHERE organizationId = :organizationId")
    suspend fun obtenerOutbox(organizationId: String): List<TariffSyncOutboxEntity>

    @Query("SELECT * FROM tariff_sync_outbox WHERE key = :key LIMIT 1")
    suspend fun obtenerOutboxPorClave(key: String): TariffSyncOutboxEntity?

    @Transaction
    suspend fun registrarConflictoSinReemplazarCambioNuevo(conflict: TariffSyncOutboxEntity): Boolean {
        val current = obtenerOutboxPorClave(conflict.key)
        if (current == null) {
            insertarOutbox(conflict)
            return obtenerOutboxPorClave(conflict.key)?.operationId == conflict.operationId
        }
        if (current.status != TariffSyncOutboxEntity.SYNCED) return false
        reemplazarOutbox(conflict)
        return true
    }

    @Query("UPDATE tariff_sync_outbox SET status = 'SYNCED', errorCode = NULL WHERE key = :key AND operationId = :operationId AND status = 'PENDING'")
    suspend fun marcarOutboxSincronizado(key: String, operationId: String): Int

    @Query("UPDATE tariff_sync_outbox SET baseRevision = :remoteRevision, status = 'CONFLICT', errorCode = :errorCode WHERE key = :key AND operationId = :operationId AND status = 'PENDING'")
    suspend fun marcarOutboxEnConflicto(key: String, operationId: String, remoteRevision: String?, errorCode: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarEstadoNube(state: CloudTariffStateEntity)

    @Query("SELECT * FROM cloud_tariff_state WHERE key = :key LIMIT 1")
    suspend fun obtenerEstadoNube(key: String): CloudTariffStateEntity?

    @androidx.room.Transaction
    suspend fun importarTarifaRemotaSiFalta(rate: ParametroPrecioEntity): Boolean {
        if (obtenerTarifaActiva(rate.servicioId, rate.concepto) != null) return false
        insertar(rate.copy(id = 0, activo = true))
        return true
    }

    @Transaction
    suspend fun guardarTarifaAprobada(
        servicioId: Int,
        medida: String,
        precio: Double,
        organizationId: String?,
        editorUid: String?
    ) {
        require(precio.isFinite() && precio > 0.0 && medida.startsWith("MEDIDA:"))
        desactivarTarifaExacta(servicioId, medida)
        val rate = ParametroPrecioEntity(servicioId = servicioId, concepto = medida, precioUnitario = precio, unidadMedida = "cotización", activo = true)
        insertar(rate)
        if (!organizationId.isNullOrBlank()) {
            val tariffId = TariffDocumentId.forTariff(servicioId, medida)
            val key = TariffDocumentId.localKey(organizationId, tariffId)
            val state = obtenerEstadoNube(key)
            reemplazarOutbox(
                TariffSyncOutboxEntity(
                    key = key,
                    operationId = java.util.UUID.randomUUID().toString(),
                    organizationId = organizationId,
                    tariffId = tariffId,
                    servicioId = rate.servicioId,
                    concepto = rate.concepto,
                    precioUnitario = rate.precioUnitario,
                    unidadMedida = rate.unidadMedida,
                    editorUid = editorUid,
                    clientUpdatedAtMillis = System.currentTimeMillis(),
                    baseRevision = state?.revision,
                    status = TariffSyncOutboxEntity.PENDING
                )
            )
        }
    }
}
