package com.leguia.cotizadoria.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import com.leguia.cotizadoria.domain.StockMovementRules

@Dao
interface ProformaDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertar(entity: ProformaEntity): Long
    @Query("SELECT * FROM proforma WHERE cotizacionId = :cotizacionId") suspend fun porCotizacion(cotizacionId: Int): ProformaEntity?
    @Query("SELECT * FROM proforma ORDER BY fechaCreacion DESC") fun todas(): Flow<List<ProformaEntity>>
}

@Dao
interface TrabajoProduccionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertar(entity: TrabajoProduccionEntity): Long
    @Update suspend fun actualizar(entity: TrabajoProduccionEntity)
    @Query("SELECT * FROM trabajo_produccion ORDER BY fechaPrevista ASC") fun todos(): Flow<List<TrabajoProduccionEntity>>
    @Query("SELECT * FROM trabajo_produccion WHERE estado = :estado ORDER BY fechaPrevista ASC") fun porEstado(estado: String): Flow<List<TrabajoProduccionEntity>>
}

@Dao
interface InventarioDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertarMaterial(entity: MaterialEntity): Long
    @Query("SELECT * FROM material WHERE nombre = :nombre COLLATE NOCASE AND activo = 1 LIMIT 1") suspend fun materialPorNombre(nombre: String): MaterialEntity?
    @Query("SELECT * FROM material WHERE id = :materialId LIMIT 1") suspend fun materialPorId(materialId: Int): MaterialEntity?
    @Query("SELECT * FROM material WHERE cloudId = :cloudId LIMIT 1") suspend fun materialPorCloudId(cloudId: String): MaterialEntity?
    @Query("SELECT * FROM material WHERE activo = 1 AND nombre = :nombre COLLATE NOCASE AND id != :exceptId LIMIT 1") suspend fun otroMaterialConNombre(nombre: String, exceptId: Int): MaterialEntity?
    @Update suspend fun actualizarMaterial(entity: MaterialEntity)
    @Query("SELECT * FROM stock WHERE materialId = :materialId LIMIT 1") suspend fun stockPorMaterial(materialId: Int): StockEntity?
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun guardarStock(entity: StockEntity): Long
    @Update suspend fun actualizarStock(entity: StockEntity)
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun registrarMovimiento(entity: MovimientoStockEntity): Long
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun registrarRequerimiento(entity: RequerimientoMaterialEntity): Long
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun registrarNecesidad(entity: NecesidadAbastecimientoEntity): Long
    @Query("SELECT * FROM stock ORDER BY materialId") fun stock(): Flow<List<StockEntity>>
    @Query("SELECT material.id AS materialId, material.cloudId AS cloudId, material.nombre AS nombreMaterial, material.tipo AS categoria, stock.cantidadDisponible AS cantidadDisponible, stock.unidad AS unidad, stock.medidaPresentacion AS medidaPresentacion, material.activo AS activo FROM stock INNER JOIN material ON material.id = stock.materialId WHERE material.activo = 1 ORDER BY material.nombre COLLATE NOCASE")
    fun stockConMaterial(): Flow<List<StockMaterialRow>>
    @Query("SELECT material.id AS materialId, material.cloudId AS cloudId, material.nombre AS nombreMaterial, material.tipo AS categoria, stock.cantidadDisponible AS cantidadDisponible, stock.unidad AS unidad, stock.medidaPresentacion AS medidaPresentacion, material.activo AS activo FROM stock INNER JOIN material ON material.id = stock.materialId WHERE material.activo = 0 ORDER BY material.nombre COLLATE NOCASE")
    fun stockArchivado(): Flow<List<StockMaterialRow>>
    @Query("SELECT material.nombre AS nombreMaterial, stock.unidad AS unidad, movimiento_stock.cantidadCambio AS cantidadCambio, movimiento_stock.tipo AS tipo, movimiento_stock.fecha AS fecha, movimiento_stock.responsable AS responsable, movimiento_stock.observacion AS observacion FROM movimiento_stock INNER JOIN material ON material.id = movimiento_stock.materialId INNER JOIN stock ON stock.materialId = material.id ORDER BY movimiento_stock.fecha DESC LIMIT 50")
    fun movimientosRecientes(): Flow<List<StockMovementRow>>
    @Query("SELECT * FROM requerimiento_material WHERE trabajoId = :trabajoId") fun requerimientos(trabajoId: Int): Flow<List<RequerimientoMaterialEntity>>
    @Query("SELECT * FROM necesidad_abastecimiento WHERE estado != 'CERRADA' ORDER BY creadoEn DESC") fun necesidadesAbiertas(): Flow<List<NecesidadAbastecimientoEntity>>
    @Query("SELECT material.id AS materialId, material.cloudId AS cloudId, material.nombre AS name, material.tipo AS category, stock.medidaPresentacion AS presentation, stock.cantidadDisponible AS quantity, stock.unidad AS unit, material.activo AS active FROM material LEFT JOIN stock ON stock.materialId = material.id ORDER BY material.id") suspend fun itemsForCloudSync(): List<InventorySyncRow>
    @Query("SELECT * FROM inventory_cloud_state") suspend fun inventoryCloudStates(): List<InventoryCloudStateEntity>
    @Query("SELECT * FROM inventory_cloud_state WHERE cloudId = :cloudId LIMIT 1") suspend fun inventoryCloudState(cloudId: String): InventoryCloudStateEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveInventoryCloudState(state: InventoryCloudStateEntity)
    @Query("UPDATE material SET cloudId = :cloudId WHERE id = :materialId AND cloudId IS NULL") suspend fun setMaterialCloudId(materialId: Int, cloudId: String): Int
    @Query("SELECT movimiento_stock.id AS id, movimiento_stock.cloudEventId AS cloudEventId, material.cloudId AS materialCloudId, movimiento_stock.tipo AS type, movimiento_stock.cantidadCambio AS quantityChange, stock.unidad AS unit, movimiento_stock.fecha AS occurredAtMillis, movimiento_stock.observacion AS reason, movimiento_stock.cloudSynced AS cloudSynced FROM movimiento_stock INNER JOIN material ON material.id = movimiento_stock.materialId INNER JOIN stock ON stock.materialId = material.id WHERE movimiento_stock.cloudSynced = 0 AND material.cloudId IS NOT NULL ORDER BY movimiento_stock.fecha") suspend fun stockMovementsForCloudSync(): List<StockMovementSyncRow>
    @Query("UPDATE movimiento_stock SET cloudEventId = :eventId WHERE id = :movementId AND cloudEventId = ''") suspend fun assignLegacyMovementEventId(movementId: Int, eventId: String): Int
    @Query("UPDATE movimiento_stock SET cloudSynced = 1 WHERE id = :movementId AND cloudEventId = :eventId") suspend fun markStockMovementSynced(movementId: Int, eventId: String): Int

    @Transaction
    suspend fun editMaterial(materialId: Int, name: String, category: String, presentation: String?) {
        val current = materialPorId(materialId) ?: error("No se encontró el material.")
        require(current.activo) { "El material está archivado." }
        val cleanName = name.trim()
        val cleanCategory = category.trim()
        require(cleanName.isNotBlank() && cleanCategory.isNotBlank()) { "El nombre y la categoría son obligatorios." }
        require(otroMaterialConNombre(cleanName, materialId) == null) { "Ya existe un material activo con ese nombre." }
        val stock = stockPorMaterial(materialId) ?: error("El artículo no tiene saldo de stock.")
        actualizarMaterial(current.copy(nombre = cleanName, tipo = cleanCategory))
        actualizarStock(stock.copy(medidaPresentacion = presentation?.trim()?.takeIf(String::isNotBlank), actualizadoEn = System.currentTimeMillis()))
    }

    @Transaction
    suspend fun archiveMaterial(materialId: Int) {
        val current = materialPorId(materialId) ?: error("No se encontró el material.")
        require(current.activo) { "El material ya está archivado." }
        actualizarMaterial(current.copy(activo = false))
    }

    @Transaction
    suspend fun restoreMaterial(materialId: Int) {
        val current = materialPorId(materialId) ?: error("No se encontró el material.")
        require(!current.activo) { "El material ya está activo." }
        require(stockPorMaterial(materialId) != null) { "El material no tiene un saldo de stock para restaurar." }
        require(otroMaterialConNombre(current.nombre, materialId) == null) { "Ya existe otro material activo con ese nombre." }
        actualizarMaterial(current.copy(activo = true))
    }

    @Transaction
    suspend fun applyCloudInventoryItem(item: InventorySyncRow): Boolean {
        require(!item.cloudId.isNullOrBlank() && !item.unit.isNullOrBlank() && item.quantity != null)
        val existing = materialPorCloudId(item.cloudId)
        if (existing == null) {
            val duplicate = materialPorNombre(item.name)
            require(duplicate == null) { "Conflicto: hay otro material local con el mismo nombre." }
            val newId = insertarMaterial(MaterialEntity(
                nombre = item.name, tipo = item.category, cloudId = item.cloudId, activo = item.active
            )).toInt()
            guardarStock(StockEntity(
                materialId = newId, cantidadDisponible = item.quantity, unidad = item.unit,
                medidaPresentacion = item.presentation, origen = "FIRESTORE", actualizadoEn = System.currentTimeMillis()
            ))
        } else {
            val stock = stockPorMaterial(existing.id) ?: error("El material local no tiene saldo de stock.")
            actualizarMaterial(existing.copy(nombre = item.name, tipo = item.category, activo = item.active))
            actualizarStock(stock.copy(
                cantidadDisponible = item.quantity, unidad = item.unit, medidaPresentacion = item.presentation,
                origen = "FIRESTORE", actualizadoEn = System.currentTimeMillis()
            ))
        }
        return true
    }

    @Transaction
    suspend fun registrarIngreso(nombre: String, tipo: String, cantidad: Double, unidad: String, medidaPresentacion: String?, motivo: String, responsable: String) {
        require(nombre.isNotBlank() && cantidad.isFinite() && cantidad > 0.0 && unidad.isNotBlank() && motivo.isNotBlank())
        val normalizedName = nombre.trim()
        val materialExistente = materialPorNombre(normalizedName)
        val material = materialExistente
            ?: MaterialEntity(
                nombre = normalizedName,
                tipo = tipo.trim().ifBlank { null },
                cloudId = InventoryDocumentId.forMaterial(tipo, normalizedName, medidaPresentacion, unidad)
            ).let { nuevo ->
                val id = insertarMaterial(nuevo)
                nuevo.copy(id = id.toInt())
            }
        if (materialExistente != null && material.tipo.isNullOrBlank() && tipo.isNotBlank()) {
            actualizarMaterial(material.copy(
                tipo = tipo.trim(),
                cloudId = material.cloudId ?: InventoryDocumentId.forMaterial(tipo, normalizedName, medidaPresentacion, unidad)
            ))
        } else if (materialExistente != null && material.cloudId.isNullOrBlank()) {
            actualizarMaterial(material.copy(cloudId = InventoryDocumentId.forMaterial(material.tipo, normalizedName, medidaPresentacion, unidad)))
        }
        val timestamp = System.currentTimeMillis()
        val actual = stockPorMaterial(material.id)
        if (actual == null) {
            guardarStock(StockEntity(materialId = material.id, cantidadDisponible = cantidad, unidad = unidad.trim(), medidaPresentacion = medidaPresentacion?.trim()?.takeIf(String::isNotBlank), origen = "REGISTRO_MANUAL", actualizadoEn = timestamp))
        } else {
            StockMovementRules.requireSameUnit(actual.unidad, unidad)
            val incomingMeasure = medidaPresentacion?.trim()?.takeIf(String::isNotBlank)
            require(actual.medidaPresentacion.isNullOrBlank() || incomingMeasure.isNullOrBlank() || actual.medidaPresentacion.equals(incomingMeasure, ignoreCase = true)) {
                "La medida debe coincidir con la registrada para este material. Usa otro nombre si es una presentación distinta."
            }
            actualizarStock(actual.copy(cantidadDisponible = actual.cantidadDisponible + cantidad, medidaPresentacion = actual.medidaPresentacion ?: incomingMeasure, origen = "REGISTRO_MANUAL", actualizadoEn = timestamp))
        }
        registrarMovimiento(
            MovimientoStockEntity(materialId = material.id, cantidadCambio = cantidad, tipo = "INGRESO", fecha = timestamp, responsable = responsable, observacion = motivo.trim().take(160), origen = "REGISTRO_MANUAL")
        )
    }

    @Transaction
    suspend fun registrarAjuste(nombre: String, cambio: Double, unidad: String, tipoMovimiento: String, motivo: String, responsable: String) {
        require(nombre.isNotBlank() && cambio.isFinite() && cambio != 0.0 && unidad.isNotBlank() && motivo.isNotBlank())
        require(tipoMovimiento == "SALIDA" || tipoMovimiento == "AJUSTE")
        val material = materialPorNombre(nombre.trim()) ?: error("El material no existe en el inventario.")
        val current = stockPorMaterial(material.id) ?: error("El material no tiene saldo registrado.")
        StockMovementRules.requireSameUnit(current.unidad, unidad)
        val delta = StockMovementRules.signedDelta(tipoMovimiento, cambio)
        val balance = StockMovementRules.resultingBalance(current.cantidadDisponible, delta)
        val now = System.currentTimeMillis()
        actualizarStock(current.copy(cantidadDisponible = balance, origen = "AJUSTE_MANUAL", actualizadoEn = now))
        registrarMovimiento(
            MovimientoStockEntity(
                materialId = material.id,
                cantidadCambio = delta,
                tipo = tipoMovimiento,
                fecha = now,
                responsable = responsable,
                observacion = motivo.trim().take(160),
                origen = "AJUSTE_MANUAL"
            )
        )
    }
}

data class StockMaterialRow(
    val materialId: Int = 0,
    val cloudId: String? = null,
    val nombreMaterial: String,
    val cantidadDisponible: Double,
    val unidad: String,
    val medidaPresentacion: String? = null,
    val categoria: String? = null,
    val activo: Boolean = true
)
data class StockMovementRow(val nombreMaterial: String, val unidad: String, val cantidadCambio: Double, val tipo: String, val fecha: Long, val responsable: String, val observacion: String?)

@Dao
interface PrediccionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun guardar(entity: PrediccionEntity): Long
    @Query("SELECT * FROM prediccion WHERE cotizacionId = :cotizacionId ORDER BY fechaPrediccion DESC") fun porCotizacion(cotizacionId: Int): Flow<List<PrediccionEntity>>
}
