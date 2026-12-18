package com.leguia.cotizadoria

import android.os.Bundle
import android.os.SystemClock
import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.ActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

import com.leguia.cotizadoria.data.AppDatabase
import com.leguia.cotizadoria.ai.BackendGenerativeAiClient
import kotlinx.coroutines.Dispatchers
import com.leguia.cotizadoria.data.CotizacionEntity
import com.leguia.cotizadoria.data.ParametroPrecioEntity
import com.leguia.cotizadoria.data.ServicioEntity
import com.leguia.cotizadoria.data.CotizadorRepository
import com.leguia.cotizadoria.data.FunctionalTestRunEntity
import com.leguia.cotizadoria.data.TechnicalMeasurementEntity
import com.leguia.cotizadoria.data.TaskObservationEntity
import com.leguia.cotizadoria.data.ThesisProcessObservationEntity
import com.leguia.cotizadoria.domain.SpokenRequirementParser
import com.leguia.cotizadoria.domain.ConfiguredPrice
import com.leguia.cotizadoria.domain.PriceLine
import com.leguia.cotizadoria.domain.PricingOutcome
import com.leguia.cotizadoria.domain.QuotePricingCalculator
import com.leguia.cotizadoria.domain.DimensionPriceKey
import com.leguia.cotizadoria.domain.QuoteCsvExport
import com.leguia.cotizadoria.screens.PantallaFormularioServicio
import com.leguia.cotizadoria.screens.PantallaInicio
import com.leguia.cotizadoria.screens.PantallaLoginAdmin
import com.leguia.cotizadoria.screens.PantallaAccesoNube
import com.leguia.cotizadoria.screens.PantallaPanelAdmin
import com.leguia.cotizadoria.screens.PantallaEvaluacionTesis
import com.leguia.cotizadoria.screens.PantallaResumenPrecio
import com.leguia.cotizadoria.screens.PantallaSeleccionServicio
import com.leguia.cotizadoria.viewmodel.CotizadorViewModel
import com.leguia.cotizadoria.firebase.CloudQuoteSummary
import com.leguia.cotizadoria.firebase.FirebaseCloudRepository
import com.leguia.cotizadoria.firebase.FirebaseTariffRepository
import com.leguia.cotizadoria.firebase.FirebaseInventoryRepository
import com.leguia.cotizadoria.firebase.FirebaseTraceRecorder
import com.leguia.cotizadoria.firebase.NoOpTraceRecorder
import com.leguia.cotizadoria.firebase.FirebaseSyncScheduler
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class DestinoPantalla {
    INICIO,
    LOGIN_ADMIN,
    PANEL_ADMIN,
    EVALUACION_TESIS,
    ACCESO_NUBE,
    SELECCION_SERVICIO,
    FORMULARIO_SERVICIO,
    RESUMEN_PRECIO
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getDatabase(applicationContext)
        val thesisEvaluationDao = db.thesisEvaluationDao()
        val firebaseCloud = if (BuildConfig.FIREBASE_ENABLED) {
            FirebaseCloudRepository(
                context = applicationContext,
                auth = FirebaseAuth.getInstance(),
                firestore = FirebaseFirestore.getInstance(),
                quoteDao = db.cotizacionDao(),
                organizationId = BuildConfig.FIREBASE_ORGANIZATION_ID,
                appVersion = BuildConfig.VERSION_NAME
            )
        } else null
        val firebaseTariffs = if (BuildConfig.FIREBASE_ENABLED) {
            FirebaseTariffRepository(
                auth = FirebaseAuth.getInstance(),
                firestore = FirebaseFirestore.getInstance(),
                tariffDao = db.parametroPrecioDao(),
                organizationId = BuildConfig.FIREBASE_ORGANIZATION_ID
            )
        } else null
        val firebaseInventory = if (BuildConfig.FIREBASE_ENABLED) {
            FirebaseInventoryRepository(
                auth = FirebaseAuth.getInstance(),
                firestore = FirebaseFirestore.getInstance(),
                inventoryDao = db.inventarioDao(),
                organizationId = BuildConfig.FIREBASE_ORGANIZATION_ID
            )
        } else null
        val repository = CotizadorRepository(
            servicioDao = db.servicioDao(),
            cotizacionDao = db.cotizacionDao(),
            parametroPrecioDao = db.parametroPrecioDao(),
            trazabilidadDao = db.trazabilidadDao(),
            registroErrorDao = db.registroErrorDao(),
            proformaDao = db.proformaDao(),
            trabajoProduccionDao = db.trabajoProduccionDao(),
            inventarioDao = db.inventarioDao(),
            prediccionDao = db.prediccionDao()
        )
        val traceRecorder = if (BuildConfig.FIREBASE_ENABLED) FirebaseTraceRecorder() else NoOpTraceRecorder
        val viewModel = CotizadorViewModel(
            repository,
            BackendGenerativeAiClient(
                BuildConfig.AI_BACKEND_URL,
                Dispatchers.IO,
                traceRecorder
            ),
            traceRecorder
        )

        setContent {
            var pantallaActual by remember { mutableStateOf(DestinoPantalla.INICIO) }

            var operadorActual by remember { mutableStateOf("Operador 1") }
            var esModoOffline by remember { mutableStateOf(false) }
            var servicioIdSeleccionado by remember { mutableIntStateOf(1) }
            var inicioCotizacionMillis by rememberSaveable { mutableLongStateOf(0L) }
            var inicioCotizacionElapsedRealtime by rememberSaveable { mutableLongStateOf(0L) }
            var transcripcionVozInicial by remember { mutableStateOf<String?>(null) }
            var mensajeVoz by remember { mutableStateOf<String?>(null) }
            var cloudSignedIn by remember { mutableStateOf(firebaseCloud?.currentUserId != null) }
            var cloudBusy by remember { mutableStateOf(false) }
            var cloudStatus by remember { mutableStateOf<String?>(null) }
            var remoteQuotes by remember { mutableStateOf<List<CloudQuoteSummary>?>(null) }
            var tariffCloudStatus by remember { mutableStateOf<String?>(null) }
            var tariffCloudBusy by remember { mutableStateOf(false) }
            var inventoryCloudStatus by remember { mutableStateOf<String?>(null) }
            var inventoryCloudBusy by remember { mutableStateOf(false) }
            var returnToTariffsAfterCloudLogin by remember { mutableStateOf(false) }

            LaunchedEffect(firebaseCloud) {
                if (firebaseCloud?.currentUserId != null) {
                    cloudSignedIn = true
                    FirebaseSyncScheduler.enqueue(applicationContext)
                    val sync = runCatching { firebaseCloud.synchronizePendingQuotes() }.getOrNull()
                    remoteQuotes = runCatching { firebaseCloud.fetchCloudQuotes() }.getOrNull()
                    if (sync != null) cloudStatus = "Sincronizadas: ${sync.uploaded}; pendientes con error: ${sync.failed}. ${remoteQuotes?.size ?: "No se pudieron consultar"} cotizaciones recuperadas de Firestore."
                }
            }

            // Definición correcta del estado mutable opcional con Kotlin Compose
            var cotizacionGenerada: CotizacionEntity? by remember { mutableStateOf(null) }

            val listaServicios by viewModel.listaServiciosBaseDatos.collectAsState()
            val functionalRuns by thesisEvaluationDao.observeFunctionalRuns().collectAsState(initial = emptyList())
            val technicalRuns by thesisEvaluationDao.observeTechnicalRuns().collectAsState(initial = emptyList())
            val taskObservations by thesisEvaluationDao.observeTaskObservations().collectAsState(initial = emptyList())
            val processObservations by thesisEvaluationDao.observeProcessObservations().collectAsState(initial = emptyList())
            val listaCotizaciones by viewModel.listaCotizaciones.collectAsState()
            val listaStock by viewModel.listaStock.collectAsState()
            val listaStockArchivado by viewModel.listaStockArchivado.collectAsState()
            val movimientosStock by viewModel.movimientosStock.collectAsState()
            val tarifasActivas by viewModel.tarifasActivas.collectAsState()
            val historialTarifas by viewModel.historialTarifas.collectAsState()
            val aiInterpretationState by viewModel.aiInterpretationState.collectAsState()
            val screenStateHolder = rememberSaveableStateHolder()
            var csvPendingExport by remember { mutableStateOf("") }
            val exportQuotesLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.CreateDocument("text/csv")
            ) { uri ->
                if (uri == null) {
                    Toast.makeText(this@MainActivity, "Exportación cancelada.", Toast.LENGTH_SHORT).show()
                } else {
                    runCatching {
                        contentResolver.openOutputStream(uri)?.use { output ->
                            output.write(csvPendingExport.toByteArray(Charsets.UTF_8))
                        } ?: error("No se pudo crear el archivo.")
                    }.onSuccess {
                        Toast.makeText(this@MainActivity, "CSV exportado sin nombres ni texto del cliente.", Toast.LENGTH_LONG).show()
                    }.onFailure {
                        Toast.makeText(this@MainActivity, "No se pudo guardar el CSV. Inténtalo nuevamente.", Toast.LENGTH_LONG).show()
                    }
                }
            }

            BackHandler(enabled = pantallaActual != DestinoPantalla.INICIO) {
                pantallaActual = when (pantallaActual) {
                    DestinoPantalla.INICIO, DestinoPantalla.LOGIN_ADMIN, DestinoPantalla.SELECCION_SERVICIO, DestinoPantalla.ACCESO_NUBE -> DestinoPantalla.INICIO
                    DestinoPantalla.PANEL_ADMIN -> DestinoPantalla.INICIO
                    DestinoPantalla.EVALUACION_TESIS -> DestinoPantalla.PANEL_ADMIN
                    DestinoPantalla.FORMULARIO_SERVICIO -> DestinoPantalla.SELECCION_SERVICIO
                    DestinoPantalla.RESUMEN_PRECIO -> DestinoPantalla.FORMULARIO_SERVICIO
                }
            }
            val reconocedorLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { resultado ->
                processVoiceResult(
                    result = resultado,
                    services = listaServicios,
                    onError = { mensajeVoz = it },
                    onServiceSelected = { serviceId, transcript ->
                        mensajeVoz = null
                        servicioIdSeleccionado = serviceId
                        transcripcionVozInicial = transcript
                        pantallaActual = DestinoPantalla.FORMULARIO_SERVICIO
                    }
                )
            }

            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val stateKey = if (pantallaActual == DestinoPantalla.FORMULARIO_SERVICIO) {
                        "${pantallaActual.name}-$servicioIdSeleccionado"
                    } else pantallaActual.name
                    screenStateHolder.SaveableStateProvider(stateKey) {
                    when (pantallaActual) {
                        DestinoPantalla.INICIO -> {
                            PantallaInicio(
                                versionNombre = BuildConfig.VERSION_NAME,
                                operadorSeleccionado = operadorActual,
                                esModoOffline = esModoOffline,
                                onAlternarModoRed = { esModoOffline = !esModoOffline },
                                onIniciarNuevaCotizacion = {
                                    inicioCotizacionMillis = System.currentTimeMillis()
                                    inicioCotizacionElapsedRealtime = SystemClock.elapsedRealtime()
                                    pantallaActual = DestinoPantalla.SELECCION_SERVICIO
                                },
                                onIrAPanelAdmin = { pantallaActual = DestinoPantalla.LOGIN_ADMIN },
                                cloudConfigured = BuildConfig.FIREBASE_ENABLED,
                                cloudSignedIn = cloudSignedIn,
                                onIrASincronizacion = { pantallaActual = DestinoPantalla.ACCESO_NUBE },
                                cloudStatus = cloudStatus
                            )
                        }

                        DestinoPantalla.LOGIN_ADMIN -> {
                            PantallaLoginAdmin(
                                onAccesoConcedido = { pantallaActual = DestinoPantalla.PANEL_ADMIN },
                                onVolver = { pantallaActual = DestinoPantalla.INICIO }
                            )
                        }

                        DestinoPantalla.EVALUACION_TESIS -> {
                            PantallaEvaluacionTesis(
                                functionalRuns = functionalRuns,
                                technicalRuns = technicalRuns,
                                taskObservations = taskObservations,
                                processObservations = processObservations,
                                onSaveFunctional = { record -> lifecycleScope.launch { runCatching { thesisEvaluationDao.insertFunctionalRun(record) }.onFailure { Toast.makeText(this@MainActivity, "No se pudo guardar la evidencia funcional.", Toast.LENGTH_LONG).show() } } },
                                onSaveTechnical = { record -> lifecycleScope.launch { runCatching { thesisEvaluationDao.insertTechnicalRun(record) }.onFailure { Toast.makeText(this@MainActivity, "No se pudo guardar la medición técnica.", Toast.LENGTH_LONG).show() } } },
                                onSaveTask = { record -> lifecycleScope.launch { runCatching { thesisEvaluationDao.insertTaskObservation(record) }.onFailure { Toast.makeText(this@MainActivity, "No se pudo guardar la observación de tarea.", Toast.LENGTH_LONG).show() } } },
                                onSaveProcess = { record -> lifecycleScope.launch { runCatching { thesisEvaluationDao.insertProcessObservation(record) }.onFailure { Toast.makeText(this@MainActivity, "No se pudo guardar la observación del proceso.", Toast.LENGTH_LONG).show() } } },
                                onVolver = { pantallaActual = DestinoPantalla.PANEL_ADMIN }
                            )
                        }

                        DestinoPantalla.ACCESO_NUBE -> {
                            PantallaAccesoNube(
                                signedIn = cloudSignedIn,
                                busy = cloudBusy,
                                statusMessage = cloudStatus,
                                remoteQuotes = remoteQuotes,
                                onSignIn = { email, password ->
                                    val cloud = firebaseCloud
                                    if (cloud == null) {
                                        cloudStatus = "Firebase no está configurado para esta compilación."
                                    } else {
                                        cloudBusy = true
                                        cloudStatus = null
                                        lifecycleScope.launch {
                                            runCatching { cloud.signIn(email, password) }
                                                .onSuccess {
                                                    cloudSignedIn = true
                                                    FirebaseSyncScheduler.enqueue(applicationContext)
                                                    val summary = runCatching { cloud.synchronizePendingQuotes() }.getOrNull()
                                                    val quotes = runCatching { cloud.fetchCloudQuotes() }
                                                    remoteQuotes = quotes.getOrNull()
                                                    cloudStatus = if (summary == null) {
                                                        "Cuenta verificada. La sincronización quedó pendiente y se reintentará con conexión. ${remoteQuotes?.size ?: "No se pudieron consultar"} cotizaciones leídas de Firestore."
                                                    } else {
                                                        "Cuenta verificada. Sincronizadas: ${summary.uploaded}; pendientes: ${summary.failed}. ${remoteQuotes?.size ?: "No se pudieron consultar"} cotizaciones leídas de Firestore."
                                                    }
                                                    pantallaActual = if (returnToTariffsAfterCloudLogin) DestinoPantalla.PANEL_ADMIN else DestinoPantalla.INICIO
                                                    returnToTariffsAfterCloudLogin = false
                                                }
                                                .onFailure {
                                                    cloudStatus = "No se pudo iniciar sesión. Verifica la cuenta, conexión y permiso del responsable."
                                                }
                                            cloudBusy = false
                                        }
                                    }
                                },
                                onSyncNow = {
                                    val cloud = firebaseCloud
                                    if (cloud != null) {
                                        cloudBusy = true
                                        lifecycleScope.launch {
                                            FirebaseSyncScheduler.enqueue(applicationContext)
                                            val summary = runCatching { cloud.synchronizePendingQuotes() }.getOrNull()
                                            val quotes = runCatching { cloud.fetchCloudQuotes() }
                                            remoteQuotes = quotes.getOrNull()
                                            cloudStatus = if (summary == null) {
                                                "La sincronización quedó pendiente; se reintentará al recuperar conexión. ${remoteQuotes?.size ?: "No se pudieron consultar"} cotizaciones leídas de Firestore."
                                            } else {
                                                "Sincronizadas: ${summary.uploaded}; pendientes: ${summary.failed}. ${remoteQuotes?.size ?: "No se pudieron consultar"} cotizaciones leídas de Firestore."
                                            }
                                            cloudBusy = false
                                        }
                                    }
                                },
                                onLoadCloudQuotes = {
                                    val cloud = firebaseCloud
                                    if (cloud != null) {
                                        cloudBusy = true
                                        lifecycleScope.launch {
                                            val result = runCatching { cloud.fetchCloudQuotes() }
                                            remoteQuotes = result.getOrNull()
                                            cloudStatus = if (result.isSuccess) {
                                                "Consulta completada: ${remoteQuotes?.size ?: 0} cotizaciones disponibles en Firestore."
                                            } else {
                                                "No se pudieron consultar las cotizaciones. Revisa la conexión y los permisos de la cuenta."
                                            }
                                            cloudBusy = false
                                        }
                                    }
                                },
                                onSignOut = {
                                    lifecycleScope.launch {
                                        firebaseCloud?.signOut()
                                        cloudSignedIn = false
                                        cloudStatus = "Sesión cerrada. Las cotizaciones nuevas quedarán solo en este teléfono."
                                    }
                                },
                                onBack = {
                                    pantallaActual = if (returnToTariffsAfterCloudLogin) DestinoPantalla.PANEL_ADMIN else DestinoPantalla.INICIO
                                    returnToTariffsAfterCloudLogin = false
                                }
                            )
                        }

                        DestinoPantalla.PANEL_ADMIN -> {
                            PantallaPanelAdmin(
                                listaCotizaciones = listaCotizaciones,
                                listaStock = listaStock,
                                listaStockArchivado = listaStockArchivado,
                                servicios = listaServicios,
                                tarifas = historialTarifas,
                                movimientosStock = movimientosStock,
                                onGuardarTarifa = { servicioId, largo, ancho, variante, material, precio ->
                                    viewModel.guardarTarifaAprobada(
                                        servicioId, largo, ancho, variante, material, precio,
                                        BuildConfig.FIREBASE_ORGANIZATION_ID.takeIf { BuildConfig.FIREBASE_ENABLED },
                                        firebaseCloud?.currentUserId
                                    ) { error ->
                                        Toast.makeText(this@MainActivity, error, Toast.LENGTH_LONG).show()
                                    }
                                },
                                tariffCloudStatus = tariffCloudStatus,
                                tariffCloudBusy = tariffCloudBusy,
                                tariffCloudSignedIn = firebaseCloud?.currentUserId != null,
                                onSincronizarTarifas = {
                                    val cloud = firebaseTariffs
                                    if (cloud == null) {
                                        tariffCloudStatus = "Firebase no está configurado en esta compilación. Las tarifas locales siguen disponibles."
                                    } else if (firebaseCloud?.currentUserId == null) {
                                        returnToTariffsAfterCloudLogin = true
                                        pantallaActual = DestinoPantalla.ACCESO_NUBE
                                    } else {
                                        tariffCloudBusy = true
                                        tariffCloudStatus = null
                                        lifecycleScope.launch {
                                            val result = runCatching { cloud.synchronize() }
                                            tariffCloudStatus = result.fold(
                                                onSuccess = { summary ->
                                                    val permission = if (summary.writeAuthorized) "" else " Tu cuenta puede consultar, pero necesita rol admin/owner para publicar cambios."
                                                    "Firestore: ${summary.downloaded} nuevas, ${summary.uploaded} enviadas, ${summary.conflicts} conflictos y ${summary.pending} pendientes.$permission"
                                                },
                                                onFailure = { "No se completó la sincronización. Se conservaron las tarifas locales; verifica conexión y permisos." }
                                            )
                                            tariffCloudBusy = false
                                        }
                                    }
                                },
                                inventoryCloudStatus = inventoryCloudStatus,
                                inventoryCloudBusy = inventoryCloudBusy,
                                inventoryCloudSignedIn = firebaseCloud?.currentUserId != null,
                                onSincronizarInventario = {
                                    val cloud = firebaseInventory
                                    if (cloud == null) {
                                        inventoryCloudStatus = "Firebase no está configurado en esta compilación. El inventario se conserva localmente."
                                    } else if (firebaseCloud?.currentUserId == null) {
                                        returnToTariffsAfterCloudLogin = true
                                        pantallaActual = DestinoPantalla.ACCESO_NUBE
                                    } else {
                                        inventoryCloudBusy = true
                                        inventoryCloudStatus = null
                                        lifecycleScope.launch {
                                            val result = runCatching { cloud.synchronize() }
                                            inventoryCloudStatus = result.fold(
                                                onSuccess = { summary ->
                                                    val permission = if (summary.writeAuthorized) "" else " Tu cuenta solo puede consultar; owner/admin debe iniciar la sincronización de cambios."
                                                    "Firestore: ${summary.downloaded} descargados, ${summary.uploaded} actualizados, ${summary.movementsUploaded} movimientos, ${summary.conflicts} conflictos y ${summary.pending} pendientes.$permission"
                                                },
                                                onFailure = { "No se completó la sincronización. Room conserva el stock local; verifica sesión, conexión y permisos." }
                                            )
                                            inventoryCloudBusy = false
                                        }
                                    }
                                },
                                onRegistrarIngreso = { nombre, tipo, cantidad, unidad, medida, motivo, resultado ->
                                    viewModel.registrarIngresoMaterial(nombre, tipo, cantidad, unidad, medida, motivo, operadorActual, resultado)
                                },
                                onRegistrarAjusteStock = { nombre, cambio, unidad, tipo, motivo, resultado ->
                                    viewModel.registrarAjusteStock(nombre, cambio, unidad, tipo, motivo, operadorActual, resultado)
                                },
                                onEditarMaterialStock = { materialId, nombre, categoria, presentation, resultado ->
                                    viewModel.editarMaterialStock(materialId, nombre, categoria, presentation, resultado)
                                },
                                onArchivarMaterialStock = { materialId, resultado ->
                                    viewModel.archivarMaterialStock(materialId, resultado)
                                },
                                onRestaurarMaterialStock = { materialId, resultado ->
                                    viewModel.restaurarMaterialStock(materialId, resultado)
                                },
                                onRegistrarResultado = { cotizacion, resultado ->
                                    viewModel.registrarResultadoComercial(cotizacion, operadorActual, resultado)
                                },
                                onExportarCsv = { quotes ->
                                    csvPendingExport = QuoteCsvExport.build(
                                        quotes,
                                        listaServicios.associate { it.id to it.nombre },
                                        BuildConfig.VERSION_NAME
                                    )
                                    exportQuotesLauncher.launch("cotizaciones_leguia.csv")
                                },
                                onIrAEvaluacion = { pantallaActual = DestinoPantalla.EVALUACION_TESIS },
                                onVolver = { pantallaActual = DestinoPantalla.INICIO }
                            )
                        }

                        DestinoPantalla.SELECCION_SERVICIO -> {
                            PantallaSeleccionServicio(
                                listaServicios = listaServicios,
                                onServicioSeleccionado = { servicio ->
                                    viewModel.limpiarInterpretacionIa()
                                    servicioIdSeleccionado = servicio.id
                                    transcripcionVozInicial = null
                                    pantallaActual = DestinoPantalla.FORMULARIO_SERVICIO
                                },
                                onCapturarPorVoz = {
                                    mensajeVoz = null
                                    viewModel.limpiarInterpretacionIa()
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-CO")
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Di el servicio, el largo y el ancho; por ejemplo: carpa de 3 por 2")
                                    }
                                    try {
                                        reconocedorLauncher.launch(intent)
                                    } catch (_: android.content.ActivityNotFoundException) {
                                        mensajeVoz = "Este dispositivo no tiene un servicio de reconocimiento de voz disponible."
                                    }
                                },
                                mensajeVoz = mensajeVoz,
                                onVolver = { pantallaActual = DestinoPantalla.INICIO }
                            )
                        }

                        DestinoPantalla.FORMULARIO_SERVICIO -> {
                            PantallaFormularioServicio(
                                servicioId = servicioIdSeleccionado,
                                servicioNombre = listaServicios.firstOrNull { it.id == servicioIdSeleccionado }?.nombre.orEmpty(),
                                operador = operadorActual,
                                inicioCotizacionMillis = inicioCotizacionMillis,
                                esModoOffline = esModoOffline,
                                transcripcionInicial = transcripcionVozInicial,
                                interpretacionIA = aiInterpretationState.result,
                                interpretacionIALoading = aiInterpretationState.loading,
                                errorIA = aiInterpretationState.error,
                                onInterpretarRequerimiento = viewModel::interpretarRequerimiento,
                                onGuardarFormulario = { cotizacionIngresada ->
                                    val ownerUid = firebaseCloud?.currentUserId
                                    val cloudOwnedQuote = cotizacionIngresada.copy(
                                        firebaseOwnerUid = ownerUid,
                                        firebaseSyncState = if (ownerUid == null) "LOCAL_ONLY" else "PENDING"
                                    )
                                    val calculationTrace = traceRecorder.start("quote_calculation")
                                    val calculationStartedAt = SystemClock.elapsedRealtime()
                                    cotizacionGenerada = try {
                                        applyApprovedPrice(cloudOwnedQuote, tarifasActivas).also {
                                            calculationTrace.putMetric("calculation_succeeded", 1L)
                                        }
                                    } catch (failure: Exception) {
                                        calculationTrace.putMetric("calculation_succeeded", 0L)
                                        throw failure
                                    } finally {
                                        calculationTrace.putMetric("duration_ms", SystemClock.elapsedRealtime() - calculationStartedAt)
                                        calculationTrace.stop()
                                    }
                                    pantallaActual = DestinoPantalla.RESUMEN_PRECIO
                                },
                                onVolver = {
                                    viewModel.limpiarInterpretacionIa()
                                    pantallaActual = DestinoPantalla.SELECCION_SERVICIO
                                }
                            )
                        }

                        DestinoPantalla.RESUMEN_PRECIO -> {
                            PantallaResumenPrecio(
                                cotizacion = cotizacionGenerada,
                                inicioCotizacionElapsedRealtime = inicioCotizacionElapsedRealtime,
                                servicioNombre = listaServicios.firstOrNull { it.id == cotizacionGenerada?.servicioId }?.nombre.orEmpty(),
                                stock = listaStock,
                                onFinalizarCotizacion = { quote ->
                                    viewModel.registrarCotizacion(quote) {
                                        if (firebaseCloud != null && quote.firebaseOwnerUid != null) {
                                            FirebaseSyncScheduler.enqueue(applicationContext)
                                            lifecycleScope.launch {
                                                val sync = runCatching { firebaseCloud.synchronizePendingQuotes() }.getOrNull()
                                                cloudStatus = if (sync == null) {
                                                    "Cotización guardada en el teléfono; se reintentará la sincronización."
                                                } else {
                                                    "Nube: ${sync.uploaded} sincronizada(s), ${sync.failed} pendiente(s)."
                                                }
                                            }
                                        }
                                        cotizacionGenerada = null
                                        inicioCotizacionMillis = 0L
                                        inicioCotizacionElapsedRealtime = 0L
                                        pantallaActual = DestinoPantalla.INICIO
                                    }
                                },
                                onVolver = { pantallaActual = DestinoPantalla.FORMULARIO_SERVICIO }
                            )
                        }
                    }
                    }
                }
            }
        }
    }
}

private fun processVoiceResult(
    result: ActivityResult,
    services: List<ServicioEntity>,
    onError: (String) -> Unit,
    onServiceSelected: (Int, String) -> Unit
) {
    val transcript = result.data
        ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        ?.firstOrNull()
        ?.trim()
        .orEmpty()
    if (result.resultCode != Activity.RESULT_OK || transcript.isBlank()) {
        onError("No se recibió una transcripción. Puedes intentarlo otra vez o elegir el servicio manualmente.")
        return
    }

    val parsed = SpokenRequirementParser.interpret(transcript)
    val service = parsed.service?.let { name -> services.firstOrNull { it.nombre.equals(name, ignoreCase = true) } }
    if (service == null) {
        val error = if (parsed.ambiguousServices.isNotEmpty()) {
            "Mencionaste más de un servicio (${parsed.ambiguousServices.joinToString()}). Elige uno manualmente."
        } else {
            "No identifiqué Carpas, Toldos o Tapizado. Elige el servicio manualmente."
        }
        onError(error)
        return
    }
    onServiceSelected(service.id, transcript)
}

private fun applyApprovedPrice(
    quote: CotizacionEntity,
    activeRates: List<ParametroPrecioEntity>
): CotizacionEntity {
    val priceKey = quote.medidaLargo?.let { length ->
        quote.medidaAncho?.let { width ->
            runCatching {
                DimensionPriceKey.forSize(length, width, quote.tipoCarpa ?: "BASE", quote.materialDescripcion.orEmpty())
            }.getOrNull()
        }
    }
    val activeRate = activeRates.firstOrNull { it.servicioId == quote.servicioId && it.concepto == priceKey }
        ?: return quote.copy(precioReferencial = 0.0, precioFinal = 0.0, estado = "PENDIENTE_PRECIO")
    val calculation = QuotePricingCalculator.calculate(
        listOf(PriceLine(ConfiguredPrice(activeRate.precioUnitario, activeRate.unidadMedida), 1.0)),
        humanDiscount = 0.0
    )
    return when (calculation) {
        is PricingOutcome.Calculated -> quote.copy(
            precioReferencial = calculation.result.reference,
            precioFinal = calculation.result.final,
            estado = "PENDIENTE"
        )
        else -> quote.copy(precioReferencial = 0.0, precioFinal = 0.0, estado = "PENDIENTE_PRECIO")
    }
}
