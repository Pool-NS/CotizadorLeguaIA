package com.leguia.cotizadoria.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ThesisEvaluationDao {
    @Query("SELECT * FROM quality_functional_runs ORDER BY recordedAtMillis DESC")
    fun observeFunctionalRuns(): Flow<List<FunctionalTestRunEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFunctionalRun(run: FunctionalTestRunEntity): Long

    @Query("SELECT * FROM quality_technical_runs ORDER BY measuredAtMillis DESC")
    fun observeTechnicalRuns(): Flow<List<TechnicalMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTechnicalRun(run: TechnicalMeasurementEntity): Long

    @Query("SELECT * FROM quality_task_observations ORDER BY recordedAtMillis DESC")
    fun observeTaskObservations(): Flow<List<TaskObservationEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTaskObservation(observation: TaskObservationEntity): Long

    @Query("SELECT * FROM thesis_process_observations ORDER BY recordedAtMillis DESC")
    fun observeProcessObservations(): Flow<List<ThesisProcessObservationEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProcessObservation(observation: ThesisProcessObservationEntity): Long
}
