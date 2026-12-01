package com.leguia.cotizadoria.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.leguia.cotizadoria.BuildConfig
import com.leguia.cotizadoria.components.EncabezadoPantalla
import com.leguia.cotizadoria.data.*
import com.leguia.cotizadoria.domain.*
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale

private enum class ThesisDashboardSection { QUALITY, PROCESS }
private enum class RecordDialog { FUNCTIONAL, TECHNICAL, TASK, PROCESS }

@Composable
fun PantallaEvaluacionTesis(
    functionalRuns: List<FunctionalTestRunEntity>, technicalRuns: List<TechnicalMeasurementEntity>,
    taskObservations: List<TaskObservationEntity>, processObservations: List<ThesisProcessObservationEntity>,
    onSaveFunctional: (FunctionalTestRunEntity) -> Unit, onSaveTechnical: (TechnicalMeasurementEntity) -> Unit,
    onSaveTask: (TaskObservationEntity) -> Unit, onSaveProcess: (ThesisProcessObservationEntity) -> Unit,
    onVolver: () -> Unit
) {
    var section by remember { mutableStateOf(ThesisDashboardSection.QUALITY) }
    var dialog by remember { mutableStateOf<RecordDialog?>(null) }
    var period by remember { mutableStateOf("Todo") }
    var sourceFilter by remember { mutableStateOf("Todas") }
    var versionFilter by remember { mutableStateOf("") }
    var phaseFilter by remember { mutableStateOf("Todas") }
    BackHandler(onBack = onVolver)
    val cutoff = when (period) {
        "7 días" -> System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        "30 días" -> System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        else -> null
    }
    fun include(timestamp: Long, source: String, version: String?): Boolean {
        val timeOk = cutoff == null || timestamp >= cutoff
        val sourceOk = sourceFilter == "Todas" || source.contains(sourceFilter, ignoreCase = true)
        val versionOk = versionFilter.isBlank() || (versionFilter.equals("Sin versión", true) && version.isNullOrBlank()) || version.orEmpty().contains(versionFilter.trim(), true)
        return timeOk && sourceOk && versionOk
    }
    val functional = functionalRuns.filter { include(it.recordedAtMillis, it.source, it.appVersion) }
    val technical = technicalRuns.filter { include(it.measuredAtMillis, it.sourceTool, it.appVersion) }
    val tasks = taskObservations.filter { include(it.recordedAtMillis, it.source, it.appVersion) }
    val process = processObservations.filter { include(it.startTimestampMillis ?: it.recordedAtMillis, it.source, it.appVersion) && (phaseFilter == "Todas" || it.phase == phaseFilter) }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { EncabezadoPantalla("Evaluación de tesis", onVolver, subtitulo = "Calidad del software y proceso") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(section == ThesisDashboardSection.QUALITY, { section = ThesisDashboardSection.QUALITY }, label = { Text("Calidad") })
                FilterChip(section == ThesisDashboardSection.PROCESS, { section = ThesisDashboardSection.PROCESS }, label = { Text("Proceso") })
            }
        }
        item {
            Text("Periodo", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("7 días", "30 días", "Todo").forEach { FilterChip(period == it, { period = it }, label = { Text(it) }) } }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SourceFilter(sourceFilter) { sourceFilter = it }
                OutlinedTextField(versionFilter, { versionFilter = it }, label = { Text("Versión / ‘Sin versión’") }, singleLine = true, modifier = Modifier.weight(1f))
            }
        }
        if (section == ThesisDashboardSection.QUALITY) {
            item { Text("Calidad del software", style = MaterialTheme.typography.titleLarge) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button({ dialog = RecordDialog.FUNCTIONAL }, Modifier.weight(1f)) { Text("Registrar prueba") }
                    OutlinedButton({ dialog = RecordDialog.TECHNICAL }, Modifier.weight(1f)) { Text("Registrar medición") }
                }
                OutlinedButton({ dialog = RecordDialog.TASK }, Modifier.fillMaxWidth()) { Text("Registrar tarea observada") }
            }
            item { FunctionalQualityPanel(functional) }
            item { TechnicalPanel(technical) }
            item { InteractionPanel(tasks) }
        } else {
            item { Text("Proceso de cotización", style = MaterialTheme.typography.titleLarge) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Todas", "PRETEST", "POSTTEST").forEach { FilterChip(phaseFilter == it, { phaseFilter = it }, label = { Text(it) }) } }
                OutlinedButton({ dialog = RecordDialog.PROCESS }, Modifier.fillMaxWidth()) { Text("Registrar observación de cotización") }
                Text("Inicio: cuando el cliente formula la solicitud. Fin: cuando se comunica el precio final.", style = MaterialTheme.typography.bodySmall)
            }
            item { ProcessComparisonPanel(process) }
        }
        item { Text("La actividad comercial sigue en el panel original. Fuente, periodo y versión filtran estos registros de evaluación.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    when (dialog) {
        RecordDialog.FUNCTIONAL -> FunctionalRunDialog({ dialog = null }) { onSaveFunctional(it); dialog = null }
        RecordDialog.TECHNICAL -> TechnicalRunDialog({ dialog = null }) { onSaveTechnical(it); dialog = null }
        RecordDialog.TASK -> TaskObservationDialog({ dialog = null }) { onSaveTask(it); dialog = null }
        RecordDialog.PROCESS -> ProcessObservationDialog({ dialog = null }) { onSaveProcess(it); dialog = null }
        null -> Unit
    }
}

@Composable
private fun FunctionalQualityPanel(records: List<FunctionalTestRunEntity>) {
    val summary = summarizeFunctionalQuality(records)
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text("Idoneidad funcional", style = MaterialTheme.typography.titleMedium)
        if (summary.percentPassing == null) Text("Pendiente de medición para estos filtros", color = MaterialTheme.colorScheme.onSurfaceVariant)
        else {
            Text("${formatRounded(summary.percentPassing)}% de requisitos evaluados con resultado favorable", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Text("${summary.passingRequirements}/${summary.evaluatedRequirements} requisitos con evidencia. No representa todavía el total de la ERS.", style = MaterialTheme.typography.bodySmall)
            ComparisonBar("Favorables · n=${summary.evaluatedRequirements}", summary.passingRequirements.toDouble(), summary.evaluatedRequirements.toDouble(), "${summary.passingRequirements}/${summary.evaluatedRequirements}")
        }
        Text("Solo cuenta ejecuciones PASS/FAIL con evidencia asociada; bloqueados o sin referencia quedan fuera.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } }
}

@Composable
private fun TechnicalPanel(records: List<TechnicalMeasurementEntity>) {
    val summaries = summarizeTechnicalMeasurements(records)
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Eficiencia de desempeño", style = MaterialTheme.typography.titleMedium)
        Text("CPU, memoria, red y tiempos solo se muestran si se registró un valor y su evidencia. TX y RX permanecen separados.", style = MaterialTheme.typography.bodySmall)
        if (summaries.isEmpty()) Text("Pendiente de medición para estos filtros", color = MaterialTheme.colorScheme.onSurfaceVariant)
        summaries.forEach { metric ->
            val samples = records.filter { it.metricName == metric.metricName && it.metricUnit == metric.unit }
                .sortedBy { it.measuredAtMillis }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${metric.metricName.replace('_', ' ')} · n=${metric.sampleCount}", style = MaterialTheme.typography.bodyMedium)
                Text("${formatRounded(metric.average)} ${metric.unit}", style = MaterialTheme.typography.titleSmall)
            }
            ComparisonBar("Promedio", metric.average, metric.maximum, "${formatRounded(metric.average)} ${metric.unit}")
            samples.takeLast(8).forEachIndexed { index, sample ->
                ComparisonBar("${index + 1} · ${sample.operation}", sample.metricValue, metric.maximum, "${formatRounded(sample.metricValue)} ${sample.metricUnit}")
            }
        }
    } }
}

@Composable
private fun InteractionPanel(records: List<TaskObservationEntity>) {
    val summaries = summarizeTaskObservations(records)
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Usabilidad / capacidad de interacción", style = MaterialTheme.typography.titleMedium)
        Text("Ficha observacional pendiente de aprobación. Los conteos son preliminares; no se declara validación.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        if (summaries.isEmpty()) Text("Pendiente de medición para estos filtros", color = MaterialTheme.colorScheme.onSurfaceVariant)
        summaries.forEach { item ->
            Text("${item.taskId} · ${item.observations} observación(es)", style = MaterialTheme.typography.titleSmall)
            StackedOutcomeBar(item.successes, item.partial, item.failures)
            Text("Exitosas ${item.successes} · parciales ${item.partial} · no exitosas ${item.failures}", style = MaterialTheme.typography.bodySmall)
            Text(item.successPercent?.let { "${formatRounded(it)}% éxito (instrumento con referencia de aprobación)" } ?: "Instrumento pendiente; no se calcula porcentaje.", style = MaterialTheme.typography.bodySmall)
        }
    } }
}

@Composable
private fun ProcessComparisonPanel(records: List<ThesisProcessObservationEntity>) {
    val pre = summarizeProcessPhase(records, "PRETEST")
    val post = summarizeProcessPhase(records, "POSTTEST")
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Indicadores del proceso", style = MaterialTheme.typography.titleMedium)
        Text("Observaciones PRETEST ${pre.observationCount} · POSTTEST ${post.observationCount}", style = MaterialTheme.typography.bodySmall)
        PhaseComparison("Tiempo · mediana (min)", pre.medianMinutes, post.medianMinutes, "n=${pre.timedCount}", "n=${post.timedCount}", "min")
        PhaseComparison("Exactitud", pre.accuracyPercent, post.accuracyPercent, "${pre.correctQuotes}/${pre.accuracyEvaluated}", "${post.correctQuotes}/${post.accuracyEvaluated}", "%")
        PhaseComparison("Precio comunicado en la misma atención", pre.opportunityPercent, post.opportunityPercent, "${pre.pricesDeliveredSameAttention}/${pre.opportunityEvaluated}", "${post.pricesDeliveredSameAttention}/${post.opportunityEvaluated}", "%")
        Text("Exactitud: registros elegibles con E1–E6 observados. Oportunidad: registros elegibles con comunicación observada. Duración: marcas de tiempo compatibles con la definición del instrumento. Los faltantes no son cero.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } }
}

@Composable
private fun PhaseComparison(title: String, pre: Double?, post: Double?, preN: String, postN: String, unit: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        if (pre == null && post == null) Text("Pendiente de medición en ambas fases", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        else {
            val max = maxOf(pre ?: 0.0, post ?: 0.0).coerceAtLeast(0.0001)
            ComparisonBar("PRETEST · $preN", pre ?: 0.0, max, pre?.let { "${formatRounded(it)} $unit" } ?: "Pendiente de medición")
            ComparisonBar("POSTTEST · $postN", post ?: 0.0, max, post?.let { "${formatRounded(it)} $unit" } ?: "Pendiente de medición")
        }
    }
}

@Composable
private fun ComparisonBar(label: String, value: Double, maximum: Double, valueLabel: String) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val fill = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(valueLabel, style = MaterialTheme.typography.labelMedium)
        }
        Canvas(Modifier.fillMaxWidth().height(10.dp)) {
            drawRoundRect(track, cornerRadius = CornerRadius(size.height / 2))
            val fraction = if (maximum > 0.0) (value / maximum).toFloat().coerceIn(0f, 1f) else 0f
            if (fraction > 0f) drawRoundRect(fill, size = Size(size.width * fraction, size.height), cornerRadius = CornerRadius(size.height / 2))
        }
    }
}

@Composable
private fun StackedOutcomeBar(success: Int, partial: Int, failure: Int) {
    val total = (success + partial + failure).coerceAtLeast(1)
    val colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.error)
    val track = MaterialTheme.colorScheme.surfaceVariant
    Canvas(Modifier.fillMaxWidth().height(14.dp)) {
        drawRoundRect(track, cornerRadius = CornerRadius(size.height / 2))
        var x = 0f
        listOf(success, partial, failure).forEachIndexed { index, count ->
            val width = size.width * count / total
            if (width > 0f) drawRoundRect(colors[index], topLeft = androidx.compose.ui.geometry.Offset(x, 0f), size = Size(width, size.height), cornerRadius = CornerRadius(size.height / 2))
            x += width
        }
    }
}

@Composable
private fun SourceFilter(value: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        OutlinedButton(onClick = { expanded = true }) { Text("Fuente: $value") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf("Todas", "HUMAN_OBSERVATION", "MANUAL_TEST", "AUTOMATED_TEST", "Android Studio Profiler", "Perfetto", "Network Profiler", "Firebase Performance").forEach {
                DropdownMenuItem(text = { Text(it) }, onClick = { onSelect(it); expanded = false })
            }
        }
    }
}

@Composable
private fun SelectionField(label: String, value: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text("$label: $value") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { onSelect(it); expanded = false }) }
        }
    }
}

@Composable
private fun EntryDialog(title: String, error: String?, onDismiss: () -> Unit, onSave: () -> Unit, content: @Composable () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
            if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        } },
        confirmButton = { Button(onClick = onSave) { Text("Guardar registro") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

private fun parseLocalTimestamp(raw: String): Long? {
    if (raw.isBlank()) return null
    val normalized = raw.trim()
    val parser = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).apply { isLenient = false }
    val position = ParsePosition(0)
    val date = parser.parse(normalized, position) ?: return null
    return date.time.takeIf { position.index == normalized.length }
}

@Composable
private fun FunctionalRunDialog(onDismiss: () -> Unit, onSave: (FunctionalTestRunEntity) -> Unit) {
    var requirement by remember { mutableStateOf("") }
    var caseId by remember { mutableStateOf("") }
    var evidence by remember { mutableStateOf("") }
    var outcome by remember { mutableStateOf("PASS") }
    var source by remember { mutableStateOf("MANUAL_TEST") }
    var error by remember { mutableStateOf<String?>(null) }
    EntryDialog("Resultado de idoneidad funcional", error, onDismiss, {
        if (requirement.isBlank() || caseId.isBlank() || evidence.isBlank()) error = "Completa requisito, caso y referencia de evidencia."
        else onSave(FunctionalTestRunEntity(requirementId = requirement.trim(), testCaseId = caseId.trim(), outcome = outcome, evidenceRef = evidence.trim(), appVersion = BuildConfig.VERSION_NAME, gitCommit = null, source = source))
    }) {
        Text("El resultado cuenta como verificable solo con referencia de evidencia.", style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(requirement, { requirement = it }, label = { Text("ID de requisito") }, singleLine = true)
        OutlinedTextField(caseId, { caseId = it }, label = { Text("ID del caso ejecutado") }, singleLine = true)
        SelectionField("Resultado", outcome, listOf("PASS", "FAIL", "BLOCKED")) { outcome = it }
        SelectionField("Fuente", source, listOf("MANUAL_TEST", "AUTOMATED_TEST")) { source = it }
        OutlinedTextField(evidence, { evidence = it }, label = { Text("Captura, log o reporte") })
    }
}

@Composable
private fun TechnicalRunDialog(onDismiss: () -> Unit, onSave: (TechnicalMeasurementEntity) -> Unit) {
    val metrics = listOf(
        "Tiempo de respuesta|response_time_ms|ms", "CPU|cpu_percent|%", "Memoria RSS|memory_rss_mib|MiB",
        "Tráfico recibido RX|network_rx_bytes|bytes", "Tráfico enviado TX|network_tx_bytes|bytes"
    )
    var metric by remember { mutableStateOf(metrics.first()) }
    var value by remember { mutableStateOf("") }
    var operation by remember { mutableStateOf("") }
    var scenario by remember { mutableStateOf("") }
    var tool by remember { mutableStateOf("Android Studio Profiler") }
    var network by remember { mutableStateOf("") }
    var evidence by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val parts = metric.split('|')
    EntryDialog("Medición técnica", error, onDismiss, {
        val parsed = parseMeasurementValue(value)
        if (parsed == null || parsed < 0.0 || operation.isBlank() || scenario.isBlank() || evidence.isBlank()) error = "Ingresa valor no negativo, operación, escenario y referencia del archivo de evidencia."
        else onSave(TechnicalMeasurementEntity(
            metricName = parts[1], metricValue = parsed, metricUnit = parts[2], operation = operation.trim(),
            sourceTool = tool, scenario = scenario.trim(), appVersion = BuildConfig.VERSION_NAME, gitCommit = null,
            deviceModel = Build.MODEL, androidApi = Build.VERSION.SDK_INT, networkCondition = network.trim().ifBlank { null }, evidenceRef = evidence.trim()
        ))
    }) {
        SelectionField("Métrica", parts[0], metrics) { metric = it }
        OutlinedTextField(value, { value = it }, label = { Text("Valor medido (${parts[2]})") }, singleLine = true)
        SelectionField("Herramienta", tool, listOf("Android Studio Profiler", "Perfetto", "Network Profiler", "Firebase Performance")) { tool = it }
        OutlinedTextField(operation, { operation = it }, label = { Text("Operación medida") }, singleLine = true)
        OutlinedTextField(scenario, { scenario = it }, label = { Text("Escenario de prueba") })
        OutlinedTextField(network, { network = it }, label = { Text("Condición de red (si aplica)") }, singleLine = true)
        OutlinedTextField(evidence, { evidence = it }, label = { Text("Archivo o referencia de evidencia") })
        Text("CPU, memoria y tráfico deben provenir de la herramienta indicada; la app no los estima.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TaskObservationDialog(onDismiss: () -> Unit, onSave: (TaskObservationEntity) -> Unit) {
    var session by remember { mutableStateOf("") }
    var participant by remember { mutableStateOf("") }
    var task by remember { mutableStateOf("") }
    var outcome by remember { mutableStateOf("EXITOSA") }
    var seconds by remember { mutableStateOf("") }
    var errors by remember { mutableStateOf("") }
    var help by remember { mutableStateOf("") }
    var criterion by remember { mutableStateOf("No observado") }
    var evidence by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    EntryDialog("Observación de tarea", error, onDismiss, {
        val sec = seconds.trim().replace(',', '.').toDoubleOrNull()
        val errorCount = errors.toIntOrNull()
        val helpCount = help.toIntOrNull()
        if (session.isBlank() || participant.isBlank() || task.isBlank() || evidence.isBlank() ||
            (seconds.isNotBlank() && (sec == null || sec < 0)) || (errors.isNotBlank() && (errorCount == null || errorCount < 0)) ||
            (help.isNotBlank() && (helpCount == null || helpCount < 0))) {
            error = "Completa los códigos anónimos, tarea y evidencia; revisa los valores numéricos."
        } else onSave(TaskObservationEntity(
            sessionCode = session.trim(), participantCode = participant.trim(), taskId = task.trim(), outcome = outcome,
            elapsedSeconds = sec, observedErrorCount = errorCount, helpRequestCount = helpCount,
            completionCriterionMet = when (criterion) { "Sí" -> true; "No" -> false; else -> null },
            instrumentStatus = "PENDING_APPROVAL", appVersion = BuildConfig.VERSION_NAME, gitCommit = null,
            deviceModel = Build.MODEL, androidApi = Build.VERSION.SDK_INT, evidenceRef = evidence.trim()
        ))
    }) {
        Text("Se guarda como observación preliminar; el instrumento permanece pendiente de aprobación.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(session, { session = it }, label = { Text("Código anónimo de sesión") }, singleLine = true)
        OutlinedTextField(participant, { participant = it }, label = { Text("Código anónimo de participante") }, singleLine = true)
        OutlinedTextField(task, { task = it }, label = { Text("ID de tarea") }, singleLine = true)
        SelectionField("Resultado", outcome, listOf("EXITOSA", "PARCIAL", "NO_EXITOSA", "NO_EJECUTABLE")) { outcome = it }
        OutlinedTextField(seconds, { seconds = it }, label = { Text("Tiempo en segundos (vacío si no medido)") }, singleLine = true)
        OutlinedTextField(errors, { errors = it }, label = { Text("Errores (vacío si no medido)") }, singleLine = true)
        OutlinedTextField(help, { help = it }, label = { Text("Ayudas solicitadas (vacío si no medido)") }, singleLine = true)
        SelectionField("Criterio cumplido", criterion, listOf("Sí", "No", "No observado")) { criterion = it }
        OutlinedTextField(evidence, { evidence = it }, label = { Text("Referencia de ficha/evidencia") })
    }
}

@Composable
private fun TriStateField(label: String, value: String, onSelect: (String) -> Unit) =
    SelectionField(label, value, listOf("No", "Sí", "No observado"), onSelect)

@Composable
private fun ProcessObservationDialog(onDismiss: () -> Unit, onSave: (ThesisProcessObservationEntity) -> Unit) {
    var request by remember { mutableStateOf("") }
    var phase by remember { mutableStateOf("PRETEST") }
    var service by remember { mutableStateOf("Carpas") }
    var eligible by remember { mutableStateOf("Sí") }
    var start by remember { mutableStateOf("") }
    var end by remember { mutableStateOf("") }
    val errors = remember { mutableStateOf(List(6) { "No observado" }) }
    var communicated by remember { mutableStateOf("No observado") }
    var observer by remember { mutableStateOf("") }
    var evidence by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val errorLabels = listOf("E1 Registro", "E2 Selección/interpretación", "E3 Cálculo", "E4 Parámetro", "E5 Omisión", "E6 Solicitudes mezcladas")
    EntryDialog("Observación del proceso", error, onDismiss, {
        val startMillis = parseLocalTimestamp(start)
        val endMillis = parseLocalTimestamp(end)
        val oneTimestampMissing = (start.isNotBlank() && end.isBlank()) || (start.isBlank() && end.isNotBlank())
        val invalidRange = start.isNotBlank() && end.isNotBlank() && (startMillis == null || endMillis == null || endMillis < startMillis)
        val errorValues = errors.value.map { when (it) { "Sí" -> true; "No" -> false; else -> null } }
        val anyObserved = (startMillis != null && endMillis != null) || errorValues.any { it != null } || communicated != "No observado"
        if (request.isBlank() || observer.isBlank() || evidence.isBlank() || oneTimestampMissing || invalidRange || !anyObserved) {
            error = "Completa códigos/evidencia, revisa fechas (aaaa-MM-dd HH:mm) y registra al menos un indicador observable."
        } else onSave(ThesisProcessObservationEntity(
            requestCode = request.trim(), phase = phase, serviceType = service,
            eligible = when (eligible) { "Sí" -> true; "No" -> false; else -> null },
            startTimestampMillis = startMillis, endTimestampMillis = endMillis,
            e1RecordError = errorValues[0], e2SelectionInterpretationError = errorValues[1],
            e3CalculationError = errorValues[2], e4ParameterError = errorValues[3],
            e5InformationOmitted = errorValues[4], e6RequestsMixed = errorValues[5],
            priceDeliveredSameAttention = when (communicated) { "Sí" -> true; "No" -> false; else -> null },
            observerCode = observer.trim(), appVersion = if (phase == "POSTTEST") BuildConfig.VERSION_NAME else null,
            gitCommit = null, evidenceRef = evidence.trim()
        ))
    }) {
        Text("Inicio: cliente formula la solicitud. Fin: se comunica el precio. Hora local en formato aaaa-MM-dd HH:mm.", style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(request, { request = it }, label = { Text("Código anónimo de solicitud") }, singleLine = true)
        SelectionField("Fase", phase, listOf("PRETEST", "POSTTEST")) { phase = it }
        SelectionField("Servicio", service, listOf("Carpas", "Toldos", "Tapizado de moto", "Otro")) { service = it }
        SelectionField("Solicitud elegible", eligible, listOf("Sí", "No", "No observado")) { eligible = it }
        OutlinedTextField(start, { start = it }, label = { Text("Inicio observado (aaaa-MM-dd HH:mm)") }, singleLine = true)
        OutlinedTextField(end, { end = it }, label = { Text("Precio comunicado (aaaa-MM-dd HH:mm)") }, singleLine = true)
        errorLabels.forEachIndexed { index, label ->
            TriStateField(label, errors.value[index]) { selected -> errors.value = errors.value.toMutableList().also { it[index] = selected } }
        }
        TriStateField("Precio durante la misma atención", communicated) { communicated = it }
        OutlinedTextField(observer, { observer = it }, label = { Text("Código anónimo del observador") }, singleLine = true)
        OutlinedTextField(evidence, { evidence = it }, label = { Text("Referencia a ficha/evidencia") })
        Text("Campos sin observación quedan nulos y no entran en el denominador.", style = MaterialTheme.typography.bodySmall)
    }
}
