package com.leguia.cotizadoria.domain

import com.leguia.cotizadoria.data.FunctionalTestRunEntity
import com.leguia.cotizadoria.data.TechnicalMeasurementEntity
import com.leguia.cotizadoria.data.TaskObservationEntity
import com.leguia.cotizadoria.data.ThesisProcessObservationEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ThesisDashboardMetricsTest {
    @Test
    fun functionalPercentageRequiresEvidencedPassOrFailRows() {
        val empty = summarizeFunctionalQuality(emptyList())
        assertNull(empty.percentPassing)
        val result = summarizeFunctionalQuality(listOf(
            FunctionalTestRunEntity(requirementId = "IF-01", testCaseId = "T1", outcome = "PASS", evidenceRef = "report#1", appVersion = "1.5.1", gitCommit = null, source = "AUTOMATED_TEST"),
            FunctionalTestRunEntity(requirementId = "IF-02", testCaseId = "T2", outcome = "FAIL", evidenceRef = "report#2", appVersion = "1.5.1", gitCommit = null, source = "AUTOMATED_TEST"),
            FunctionalTestRunEntity(requirementId = "IF-03", testCaseId = "T3", outcome = "PASS", evidenceRef = "", appVersion = "1.5.1", gitCommit = null, source = "AUTOMATED_TEST")
        ))
        assertEquals(2, result.evaluatedRequirements)
        assertEquals(1, result.passingRequirements)
        assertEquals(50.0, result.percentPassing!!, 0.001)
    }

    @Test
    fun processMetricsKeepMissingIndicatorsOutOfDenominators() {
        val observed = ThesisProcessObservationEntity(
            requestCode = "PRE-001", phase = "PRETEST", serviceType = "Carpas", eligible = true,
            startTimestampMillis = 0L, endTimestampMillis = 120_000L,
            e1RecordError = false, e2SelectionInterpretationError = false, e3CalculationError = false,
            e4ParameterError = false, e5InformationOmitted = false, e6RequestsMixed = false,
            priceDeliveredSameAttention = null, observerCode = "OBS-1", appVersion = null,
            gitCommit = null, evidenceRef = "sheet#1", recordedAtMillis = 1L
        )
        val summary = summarizeProcessPhase(listOf(observed), "PRETEST")
        assertEquals(1, summary.timedCount)
        assertEquals(2.0, summary.medianMinutes!!, 0.001)
        assertEquals(1, summary.accuracyEvaluated)
        assertEquals(100.0, summary.accuracyPercent!!, 0.001)
        assertEquals(0, summary.opportunityEvaluated)
        assertNull(summary.opportunityPercent)
    }

    @Test
    fun technicalResultsRequireToolAndEvidence() {
        val valid = TechnicalMeasurementEntity(metricName = "cpu_percent", metricValue = 10.0, metricUnit = "%", operation = "startup", sourceTool = "Perfetto", scenario = "cold", appVersion = "1.5.1", gitCommit = null, deviceModel = "test", androidApi = 35, networkCondition = null, evidenceRef = "trace")
        val invalid = valid.copy(id = 2, evidenceRef = "")
        val summaries = summarizeTechnicalMeasurements(listOf(valid, invalid))
        assertEquals(1, summaries.size)
        assertEquals(1, summaries.single().sampleCount)
    }

    @Test
    fun usabilityPercentRemainsUnavailableWhileInstrumentPending() {
        val row = TaskObservationEntity(
            sessionCode = "S1", participantCode = "P1", taskId = "UX-01", outcome = "EXITOSA",
            elapsedSeconds = 20.0, observedErrorCount = 0, helpRequestCount = 0, completionCriterionMet = true,
            appVersion = "1.5.1", gitCommit = null, deviceModel = "test", androidApi = 35, evidenceRef = "field#1"
        )
        val summary = summarizeTaskObservations(listOf(row)).single()
        assertEquals(1, summary.successes)
        assertNull(summary.successPercent)
    }
}
