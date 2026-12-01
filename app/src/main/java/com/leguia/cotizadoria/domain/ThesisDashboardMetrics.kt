package com.leguia.cotizadoria.domain

import com.leguia.cotizadoria.data.FunctionalTestRunEntity
import com.leguia.cotizadoria.data.TechnicalMeasurementEntity
import com.leguia.cotizadoria.data.TaskObservationEntity
import com.leguia.cotizadoria.data.ThesisProcessObservationEntity
import kotlin.math.roundToLong

data class FunctionalQualitySummary(
    val evaluatedRequirements: Int,
    val passingRequirements: Int,
    val percentPassing: Double?
)

data class TechnicalMetricSummary(
    val metricName: String,
    val unit: String,
    val sampleCount: Int,
    val average: Double,
    val maximum: Double
)

data class TaskOutcomeSummary(
    val taskId: String,
    val observations: Int,
    val successes: Int,
    val partial: Int,
    val failures: Int,
    val approvedInstrument: Boolean,
    val successPercent: Double?
)

data class ProcessPhaseMetrics(
    val observationCount: Int,
    val timedCount: Int,
    val averageMinutes: Double?,
    val medianMinutes: Double?,
    val accuracyEvaluated: Int,
    val correctQuotes: Int,
    val accuracyPercent: Double?,
    val opportunityEvaluated: Int,
    val pricesDeliveredSameAttention: Int,
    val opportunityPercent: Double?
)

fun summarizeFunctionalQuality(records: List<FunctionalTestRunEntity>): FunctionalQualitySummary {
    val evidenced = records.filter { it.requirementId.isNotBlank() && it.testCaseId.isNotBlank() && it.evidenceRef.isNotBlank() }
    val groups = evidenced.groupBy { it.requirementId }
    val evaluable = groups.values.filter { cases ->
        cases.isNotEmpty() && cases.all { it.outcome == "PASS" || it.outcome == "FAIL" }
    }
    val passing = evaluable.count { cases -> cases.all { it.outcome == "PASS" } }
    return FunctionalQualitySummary(
        evaluatedRequirements = evaluable.size,
        passingRequirements = passing,
        percentPassing = evaluable.takeIf { it.isNotEmpty() }?.let { passing * 100.0 / it.size }
    )
}

fun summarizeTechnicalMeasurements(records: List<TechnicalMeasurementEntity>): List<TechnicalMetricSummary> =
    records.asSequence()
        .filter { it.metricValue.isFinite() && it.metricUnit.isNotBlank() && it.sourceTool.isNotBlank() && it.evidenceRef.isNotBlank() }
        .groupBy { it.metricName to it.metricUnit }
        .map { (key, values) ->
            TechnicalMetricSummary(
                metricName = key.first,
                unit = key.second,
                sampleCount = values.size,
                average = values.map { it.metricValue }.average(),
                maximum = values.maxOf { it.metricValue }
            )
        }.sortedBy { it.metricName }

fun summarizeTaskObservations(records: List<TaskObservationEntity>): List<TaskOutcomeSummary> =
    records.filter { it.taskId.isNotBlank() && it.evidenceRef.isNotBlank() }
        .groupBy { it.taskId }
        .map { (taskId, rows) ->
            val approved = rows.isNotEmpty() && rows.all {
                it.instrumentStatus == "APPROVED" && !it.approvalReference.isNullOrBlank()
            }
            val successes = rows.count { it.outcome == "EXITOSA" }
            TaskOutcomeSummary(
                taskId = taskId,
                observations = rows.size,
                successes = successes,
                partial = rows.count { it.outcome == "PARCIAL" },
                failures = rows.count { it.outcome == "NO_EXITOSA" },
                approvedInstrument = approved,
                successPercent = if (approved && rows.isNotEmpty()) successes * 100.0 / rows.size else null
            )
        }.sortedBy { it.taskId }

fun summarizeProcessPhase(records: List<ThesisProcessObservationEntity>, phase: String): ProcessPhaseMetrics {
    val phaseRows = records.filter { it.phase == phase }
    val eligible = phaseRows.filter { it.eligible == true }
    val durations = eligible.mapNotNull { row ->
        val start = row.startTimestampMillis ?: return@mapNotNull null
        val end = row.endTimestampMillis ?: return@mapNotNull null
        (end - start).takeIf { it >= 0L }?.div(60_000.0)
    }.sorted()
    val accuracyRows = eligible.filter { row ->
        listOf(
            row.e1RecordError, row.e2SelectionInterpretationError, row.e3CalculationError,
            row.e4ParameterError, row.e5InformationOmitted, row.e6RequestsMixed
        ).all { it != null }
    }
    val correct = accuracyRows.count { row ->
        listOf(
            row.e1RecordError, row.e2SelectionInterpretationError, row.e3CalculationError,
            row.e4ParameterError, row.e5InformationOmitted, row.e6RequestsMixed
        ).none { it == true }
    }
    val opportunityRows = eligible.filter { it.priceDeliveredSameAttention != null }
    val delivered = opportunityRows.count { it.priceDeliveredSameAttention == true }
    val middle = durations.size / 2
    val median = when {
        durations.isEmpty() -> null
        durations.size % 2 == 1 -> durations[middle]
        else -> (durations[middle - 1] + durations[middle]) / 2.0
    }
    return ProcessPhaseMetrics(
        observationCount = phaseRows.size,
        timedCount = durations.size,
        averageMinutes = durations.takeIf { it.isNotEmpty() }?.average(),
        medianMinutes = median,
        accuracyEvaluated = accuracyRows.size,
        correctQuotes = correct,
        accuracyPercent = accuracyRows.takeIf { it.isNotEmpty() }?.let { correct * 100.0 / it.size },
        opportunityEvaluated = opportunityRows.size,
        pricesDeliveredSameAttention = delivered,
        opportunityPercent = opportunityRows.takeIf { it.isNotEmpty() }?.let { delivered * 100.0 / it.size }
    )
}

fun parseMeasurementValue(raw: String): Double? = raw.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

fun formatRounded(value: Double, decimals: Int = 1): String {
    val scale = if (decimals <= 0) 1.0 else Math.pow(10.0, decimals.toDouble())
    return ((value * scale).roundToLong() / scale).toString()
}
