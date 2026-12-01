package com.leguia.cotizadoria.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "quality_functional_runs", indices = [Index("requirementId"), Index("recordedAtMillis")])
data class FunctionalTestRunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requirementId: String,
    val testCaseId: String,
    val outcome: String,
    val evidenceRef: String,
    val recordedAtMillis: Long = System.currentTimeMillis(),
    val appVersion: String?,
    val gitCommit: String?,
    val source: String
)

@Entity(tableName = "quality_technical_runs", indices = [Index("metricName"), Index("measuredAtMillis")])
data class TechnicalMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val metricName: String,
    val metricValue: Double,
    val metricUnit: String,
    val operation: String,
    val sourceTool: String,
    val scenario: String,
    val measuredAtMillis: Long = System.currentTimeMillis(),
    val appVersion: String?,
    val gitCommit: String?,
    val deviceModel: String?,
    val androidApi: Int?,
    val networkCondition: String?,
    val evidenceRef: String
)

@Entity(tableName = "quality_task_observations", indices = [Index("taskId"), Index("recordedAtMillis")])
data class TaskObservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionCode: String,
    val participantCode: String,
    val taskId: String,
    val outcome: String,
    val elapsedSeconds: Double?,
    val observedErrorCount: Int?,
    val helpRequestCount: Int?,
    val completionCriterionMet: Boolean?,
    val instrumentStatus: String = "PENDING_APPROVAL",
    val approvalReference: String? = null,
    val recordedAtMillis: Long = System.currentTimeMillis(),
    val appVersion: String?,
    val gitCommit: String?,
    val deviceModel: String?,
    val androidApi: Int?,
    val evidenceRef: String,
    val source: String = "HUMAN_OBSERVATION"
)

@Entity(tableName = "thesis_process_observations", indices = [Index("phase"), Index("recordedAtMillis")])
data class ThesisProcessObservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestCode: String,
    val phase: String,
    val serviceType: String,
    val eligible: Boolean?,
    val startTimestampMillis: Long?,
    val endTimestampMillis: Long?,
    val e1RecordError: Boolean?,
    val e2SelectionInterpretationError: Boolean?,
    val e3CalculationError: Boolean?,
    val e4ParameterError: Boolean?,
    val e5InformationOmitted: Boolean?,
    val e6RequestsMixed: Boolean?,
    val priceDeliveredSameAttention: Boolean?,
    val observerCode: String,
    val source: String = "HUMAN_OBSERVATION",
    val appVersion: String?,
    val gitCommit: String?,
    val evidenceRef: String,
    val recordedAtMillis: Long = System.currentTimeMillis()
)
