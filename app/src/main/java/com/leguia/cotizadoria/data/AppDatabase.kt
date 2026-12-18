package com.leguia.cotizadoria.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ServicioEntity::class,
        MaterialEntity::class,
        ParametroPrecioEntity::class,
        CotizacionEntity::class,
        EventoTrazabilidadEntity::class,
        RegistroErrorEntity::class,
        ProformaEntity::class,
        TrabajoProduccionEntity::class,
        RequerimientoMaterialEntity::class,
        StockEntity::class,
        MovimientoStockEntity::class,
        NecesidadAbastecimientoEntity::class,
        PrediccionEntity::class,
        TariffSyncOutboxEntity::class,
        CloudTariffStateEntity::class,
        InventoryCloudStateEntity::class,
        FunctionalTestRunEntity::class,
        TechnicalMeasurementEntity::class,
        TaskObservationEntity::class,
        ThesisProcessObservationEntity::class
    ],
    version = 14,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun servicioDao(): ServicioDao
    abstract fun cotizacionDao(): CotizacionDao
    abstract fun trazabilidadDao(): TrazabilidadDao
    abstract fun parametroPrecioDao(): ParametroPrecioDao
    abstract fun registroErrorDao(): RegistroErrorDao
    abstract fun proformaDao(): ProformaDao
    abstract fun trabajoProduccionDao(): TrabajoProduccionDao
    abstract fun inventarioDao(): InventarioDao
    abstract fun prediccionDao(): PrediccionDao
    abstract fun thesisEvaluationDao(): ThesisEvaluationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Tabla parametro_precio
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `parametro_precio` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `servicioId` INTEGER NOT NULL,
                        `concepto` TEXT NOT NULL,
                        `precioUnitario` REAL NOT NULL,
                        `unidadMedida` TEXT NOT NULL,
                        `activo` INTEGER NOT NULL,
                        FOREIGN KEY(`servicioId`) REFERENCES `servicio`(`id`) ON DELETE CASCADE
                    )
                """)
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_parametro_precio_servicioId` ON `parametro_precio` (`servicioId`)")

                // 2. Tabla cotizacion
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `cotizacion` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `codigoCotizacion` TEXT NOT NULL,
                        `servicioId` INTEGER NOT NULL,
                        `materialId` INTEGER,
                        `operador` TEXT NOT NULL,
                        `requerimientoCliente` TEXT NOT NULL,
                        `interpretacionIaJson` TEXT,
                        `corregidoPorHumano` INTEGER NOT NULL,
                        `medidaLargo` REAL,
                        `medidaAncho` REAL,
                        `medidaAlto` REAL,
                        `precioReferencial` REAL NOT NULL,
                        `descuentoMonto` REAL NOT NULL,
                        `descuentoPorcentaje` REAL NOT NULL,
                        `precioFinal` REAL NOT NULL,
                        `estado` TEXT NOT NULL,
                        `fechaHoraInicio` INTEGER NOT NULL,
                        `fechaHoraFin` INTEGER,
                        `esModoOffline` INTEGER NOT NULL,
                        FOREIGN KEY(`servicioId`) REFERENCES `servicio`(`id`) ON DELETE RESTRICT,
                        FOREIGN KEY(`materialId`) REFERENCES `material`(`id`) ON DELETE SET NULL
                    )
                """)
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_cotizacion_codigoCotizacion` ON `cotizacion` (`codigoCotizacion`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cotizacion_servicioId` ON `cotizacion` (`servicioId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cotizacion_materialId` ON `cotizacion` (`materialId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cotizacion_estado` ON `cotizacion` (`estado`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cotizacion_fechaHoraInicio` ON `cotizacion` (`fechaHoraInicio`)")

                // 3. Tabla evento_trazabilidad
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `evento_trazabilidad` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `cotizacionId` INTEGER,
                        `tipoEvento` TEXT NOT NULL,
                        `descripcion` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `operador` TEXT NOT NULL,
                        FOREIGN KEY(`cotizacionId`) REFERENCES `cotizacion`(`id`) ON DELETE CASCADE
                    )
                """)
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_evento_trazabilidad_cotizacionId` ON `evento_trazabilidad` (`cotizacionId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_evento_trazabilidad_timestamp` ON `evento_trazabilidad` (`timestamp`)")

                // 4. Tabla registro_error
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `registro_error` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `cotizacionId` INTEGER NOT NULL,
                        `codigoError` TEXT NOT NULL,
                        `descripcion` TEXT NOT NULL,
                        `atribuibleASistema` INTEGER NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        FOREIGN KEY(`cotizacionId`) REFERENCES `cotizacion`(`id`) ON DELETE CASCADE
                    )
                """)
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_registro_error_cotizacionId` ON `registro_error` (`cotizacionId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_registro_error_codigoError` ON `registro_error` (`codigoError`)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE IF NOT EXISTS `proforma` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `cotizacionId` INTEGER NOT NULL, `codigo` TEXT NOT NULL, `fechaCreacion` INTEGER NOT NULL, `responsable` TEXT NOT NULL, `observacion` TEXT, FOREIGN KEY(`cotizacionId`) REFERENCES `cotizacion`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_proforma_cotizacionId` ON `proforma` (`cotizacionId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_proforma_fechaCreacion` ON `proforma` (`fechaCreacion`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `trabajo_produccion` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `cotizacionId` INTEGER NOT NULL, `servicioId` INTEGER NOT NULL, `fechaPrevista` INTEGER NOT NULL, `prioridad` TEXT NOT NULL, `estado` TEXT NOT NULL, `responsable` TEXT NOT NULL, `observaciones` TEXT, FOREIGN KEY(`cotizacionId`) REFERENCES `cotizacion`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`servicioId`) REFERENCES `servicio`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_trabajo_produccion_cotizacionId` ON `trabajo_produccion` (`cotizacionId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_trabajo_produccion_servicioId` ON `trabajo_produccion` (`servicioId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_trabajo_produccion_fechaPrevista` ON `trabajo_produccion` (`fechaPrevista`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_trabajo_produccion_estado` ON `trabajo_produccion` (`estado`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `requerimiento_material` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `trabajoId` INTEGER NOT NULL, `materialId` INTEGER NOT NULL, `cantidad` REAL NOT NULL, `unidad` TEXT NOT NULL, `origen` TEXT NOT NULL, FOREIGN KEY(`trabajoId`) REFERENCES `trabajo_produccion`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`materialId`) REFERENCES `material`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_requerimiento_material_trabajoId` ON `requerimiento_material` (`trabajoId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_requerimiento_material_materialId` ON `requerimiento_material` (`materialId`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `stock` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `materialId` INTEGER NOT NULL, `cantidadDisponible` REAL NOT NULL, `unidad` TEXT NOT NULL, `origen` TEXT NOT NULL, `actualizadoEn` INTEGER NOT NULL, FOREIGN KEY(`materialId`) REFERENCES `material`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_stock_materialId` ON `stock` (`materialId`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `movimiento_stock` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `materialId` INTEGER NOT NULL, `cantidadCambio` REAL NOT NULL, `tipo` TEXT NOT NULL, `fecha` INTEGER NOT NULL, `responsable` TEXT NOT NULL, `observacion` TEXT, `origen` TEXT NOT NULL, FOREIGN KEY(`materialId`) REFERENCES `material`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_movimiento_stock_materialId` ON `movimiento_stock` (`materialId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_movimiento_stock_fecha` ON `movimiento_stock` (`fecha`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_movimiento_stock_origen` ON `movimiento_stock` (`origen`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `necesidad_abastecimiento` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `materialId` INTEGER NOT NULL, `trabajoId` INTEGER, `cantidadNecesaria` REAL NOT NULL, `unidad` TEXT NOT NULL, `estado` TEXT NOT NULL, `creadoEn` INTEGER NOT NULL, `responsable` TEXT NOT NULL, FOREIGN KEY(`materialId`) REFERENCES `material`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`trabajoId`) REFERENCES `trabajo_produccion`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_necesidad_abastecimiento_materialId` ON `necesidad_abastecimiento` (`materialId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_necesidad_abastecimiento_trabajoId` ON `necesidad_abastecimiento` (`trabajoId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_necesidad_abastecimiento_estado` ON `necesidad_abastecimiento` (`estado`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `prediccion` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `cotizacionId` INTEGER NOT NULL, `probabilidadConversion` REAL NOT NULL, `claseEstimada` TEXT NOT NULL, `fechaPrediccion` INTEGER NOT NULL, `versionModelo` TEXT NOT NULL, `esSintetica` INTEGER NOT NULL, FOREIGN KEY(`cotizacionId`) REFERENCES `cotizacion`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_prediccion_cotizacionId` ON `prediccion` (`cotizacionId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_prediccion_fechaPrediccion` ON `prediccion` (`fechaPrediccion`)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `cotizacion` ADD COLUMN `tipoMoto` TEXT")
                db.execSQL("ALTER TABLE `cotizacion` ADD COLUMN `tipoCarpa` TEXT")
                db.execSQL("ALTER TABLE `cotizacion` ADD COLUMN `cantidadVentanas` INTEGER")
                db.execSQL("ALTER TABLE `cotizacion` ADD COLUMN `cantidadPuertas` INTEGER")
                db.execSQL("UPDATE `servicio` SET `nombre` = 'Tapizado de moto' WHERE lower(`nombre`) = 'tapizado'")
                db.execSQL("UPDATE `parametro_precio` SET `concepto` = 'MEDIDA:BASE:' || substr(`concepto`, 8) WHERE `concepto` LIKE 'MEDIDA:%' AND instr(substr(`concepto`, 8), ':') = 0")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `cotizacion` ADD COLUMN `materialDescripcion` TEXT")
            }
        }

        private const val TARFLEX_200_GRAMS = "Tarflex 200 gramos"
        private const val TARFLEX_300_GRAMS = "Tarflex 300 gramos"

        private data class TariffSeed(val material: String, val length: Double, val width: Double, val price: Double)

        private val APPROVED_TOLDO_TARIFFS = listOf(
            TariffSeed(TARFLEX_200_GRAMS, 3.0, 4.0, 120.0),
            TariffSeed(TARFLEX_200_GRAMS, 4.0, 4.0, 130.0),
            TariffSeed(TARFLEX_200_GRAMS, 5.0, 4.0, 240.0),
            TariffSeed(TARFLEX_200_GRAMS, 6.0, 4.0, 150.0),
            TariffSeed(TARFLEX_200_GRAMS, 6.0, 5.0, 200.0),
            TariffSeed(TARFLEX_200_GRAMS, 2.0, 6.0, 290.0),
            TariffSeed(TARFLEX_300_GRAMS, 3.0, 4.0, 200.0),
            TariffSeed(TARFLEX_300_GRAMS, 4.0, 4.0, 210.0),
            TariffSeed(TARFLEX_300_GRAMS, 5.0, 4.0, 240.0),
            TariffSeed(TARFLEX_300_GRAMS, 6.0, 4.0, 270.0),
            TariffSeed(TARFLEX_300_GRAMS, 6.0, 5.0, 320.0),
            TariffSeed(TARFLEX_300_GRAMS, 6.0, 6.0, 390.0),
            TariffSeed("Lona orillo rojo", 6.0, 4.0, 600.0),
            TariffSeed("Lona orillo rojo", 7.0, 4.0, 700.0)
        )

        private fun seedToldoTariffs(db: SupportSQLiteDatabase) {
            val cursor = db.query("SELECT id FROM servicio WHERE nombre = 'Toldos' LIMIT 1")
            val toldoServiceId = cursor.use { if (it.moveToFirst()) it.getInt(0) else return }
            APPROVED_TOLDO_TARIFFS.forEach { tariff ->
                val concept = com.leguia.cotizadoria.domain.DimensionPriceKey.forSize(
                    tariff.length,
                    tariff.width,
                    "BASE",
                    tariff.material
                )
                db.execSQL(
                    "INSERT INTO parametro_precio (servicioId, concepto, precioUnitario, unidadMedida, activo) VALUES (?, ?, ?, ?, 1)",
                    arrayOf<Any?>(toldoServiceId, concept, tariff.price, "cotización")
                )
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                seedToldoTariffs(db)
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `stock` ADD COLUMN `medidaPresentacion` TEXT")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `cotizacion` ADD COLUMN `fechaHoraPrecioComunicado` INTEGER")
                db.execSQL("ALTER TABLE `cotizacion` ADD COLUMN `capturaComunicacionCompleta` INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `cotizacion` ADD COLUMN `firebaseDocumentId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE `cotizacion` SET `firebaseDocumentId` = lower(hex(randomblob(16)))")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_cotizacion_firebaseDocumentId` ON `cotizacion` (`firebaseDocumentId`)")
                db.execSQL("ALTER TABLE `cotizacion` ADD COLUMN `firebaseOwnerUid` TEXT")
                db.execSQL("ALTER TABLE `cotizacion` ADD COLUMN `firebaseSyncState` TEXT NOT NULL DEFAULT 'LOCAL_ONLY'")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `cotizacion` ADD COLUMN `durationMillis` INTEGER")
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE IF NOT EXISTS `tariff_sync_outbox` (`key` TEXT NOT NULL, `operationId` TEXT NOT NULL, `organizationId` TEXT NOT NULL, `tariffId` TEXT NOT NULL, `servicioId` INTEGER NOT NULL, `concepto` TEXT NOT NULL, `precioUnitario` REAL NOT NULL, `unidadMedida` TEXT NOT NULL, `editorUid` TEXT, `clientUpdatedAtMillis` INTEGER NOT NULL, `baseRevision` TEXT, `status` TEXT NOT NULL, `errorCode` TEXT, PRIMARY KEY(`key`))""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tariff_sync_outbox_organizationId` ON `tariff_sync_outbox` (`organizationId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tariff_sync_outbox_status` ON `tariff_sync_outbox` (`status`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `cloud_tariff_state` (`key` TEXT NOT NULL, `organizationId` TEXT NOT NULL, `tariffId` TEXT NOT NULL, `revision` TEXT NOT NULL, `precioUnitario` REAL NOT NULL, `unidadMedida` TEXT NOT NULL, `updatedByUid` TEXT NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`key`))""")
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `quality_functional_runs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `requirementId` TEXT NOT NULL, `testCaseId` TEXT NOT NULL, `outcome` TEXT NOT NULL, `evidenceRef` TEXT NOT NULL, `recordedAtMillis` INTEGER NOT NULL, `appVersion` TEXT, `gitCommit` TEXT, `source` TEXT NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quality_functional_runs_requirementId` ON `quality_functional_runs` (`requirementId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quality_functional_runs_recordedAtMillis` ON `quality_functional_runs` (`recordedAtMillis`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `quality_technical_runs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `metricName` TEXT NOT NULL, `metricValue` REAL NOT NULL, `metricUnit` TEXT NOT NULL, `operation` TEXT NOT NULL, `sourceTool` TEXT NOT NULL, `scenario` TEXT NOT NULL, `measuredAtMillis` INTEGER NOT NULL, `appVersion` TEXT, `gitCommit` TEXT, `deviceModel` TEXT, `androidApi` INTEGER, `networkCondition` TEXT, `evidenceRef` TEXT NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quality_technical_runs_metricName` ON `quality_technical_runs` (`metricName`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quality_technical_runs_measuredAtMillis` ON `quality_technical_runs` (`measuredAtMillis`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `quality_task_observations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionCode` TEXT NOT NULL, `participantCode` TEXT NOT NULL, `taskId` TEXT NOT NULL, `outcome` TEXT NOT NULL, `elapsedSeconds` REAL, `observedErrorCount` INTEGER, `helpRequestCount` INTEGER, `completionCriterionMet` INTEGER, `instrumentStatus` TEXT NOT NULL, `approvalReference` TEXT, `recordedAtMillis` INTEGER NOT NULL, `appVersion` TEXT, `gitCommit` TEXT, `deviceModel` TEXT, `androidApi` INTEGER, `evidenceRef` TEXT NOT NULL, `source` TEXT NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quality_task_observations_taskId` ON `quality_task_observations` (`taskId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quality_task_observations_recordedAtMillis` ON `quality_task_observations` (`recordedAtMillis`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `thesis_process_observations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `requestCode` TEXT NOT NULL, `phase` TEXT NOT NULL, `serviceType` TEXT NOT NULL, `eligible` INTEGER, `startTimestampMillis` INTEGER, `endTimestampMillis` INTEGER, `e1RecordError` INTEGER, `e2SelectionInterpretationError` INTEGER, `e3CalculationError` INTEGER, `e4ParameterError` INTEGER, `e5InformationOmitted` INTEGER, `e6RequestsMixed` INTEGER, `priceDeliveredSameAttention` INTEGER, `observerCode` TEXT NOT NULL, `source` TEXT NOT NULL, `appVersion` TEXT, `gitCommit` TEXT, `evidenceRef` TEXT NOT NULL, `recordedAtMillis` INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_thesis_process_observations_phase` ON `thesis_process_observations` (`phase`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_thesis_process_observations_recordedAtMillis` ON `thesis_process_observations` (`recordedAtMillis`)")
            }
        }

        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `material` ADD COLUMN `cloudId` TEXT")
                db.execSQL("ALTER TABLE `material` ADD COLUMN `activo` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `movimiento_stock` ADD COLUMN `cloudEventId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `movimiento_stock` ADD COLUMN `cloudSynced` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE TABLE IF NOT EXISTS `inventory_cloud_state` (`cloudId` TEXT NOT NULL, `revision` TEXT NOT NULL, `fingerprint` TEXT NOT NULL, `updatedByUid` TEXT NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`cloudId`))")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cotizador_leguia_db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14)
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Inserción directa en la tabla de Room al crear la Base de Datos
                            db.execSQL("INSERT INTO servicio (id, nombre, descripcion) VALUES (1, 'Carpas', 'Servicio configurable; validar características con Leguía')")
                            db.execSQL("INSERT INTO servicio (id, nombre, descripcion) VALUES (2, 'Toldos', 'Servicio configurable; validar características con Leguía')")
                            db.execSQL("INSERT INTO servicio (id, nombre, descripcion) VALUES (3, 'Tapizado de moto', 'Cotización de tapizado para motocicletas')")
                            seedToldoTariffs(db)
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
