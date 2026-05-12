package com.vitalflow.app.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vitalflow.app.data.model.database.entity.PatientResultsEntity

@Dao
interface PatientResultsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatientResult(patientResult: PatientResultsEntity): Long // Return the generated ID

    @Query("SELECT * FROM patient_results WHERE id = :resultId")
    suspend fun getPatientResultById(resultId: Int): PatientResultsEntity?
}
