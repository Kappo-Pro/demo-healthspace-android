package com.vitalflow.app.data.model.database.entity

import androidx.room.*


@Entity(tableName = "patient_results")
data class PatientResultsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String?,
    val romSessionId: String?,
    val title: String?,
    val screenshot: String?,
    val coordinatesJson: String?,
    val resultsJson: String?
)


