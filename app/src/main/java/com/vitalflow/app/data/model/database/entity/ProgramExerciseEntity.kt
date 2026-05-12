package com.vitalflow.app.data.model.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "program_exercises")
data class ProgramExerciseEntity(
    @PrimaryKey val id: String,
    val name: String?,
    val description: String?,
    val order: Int?,
    val function: String?,
    val bodySideTitle: String?,
    val movementTitle: String?,
    val videoUrl: String?,
    val portraitVideoUrl: String?,
    val pointsToCalculateAngleJson: String?,
    val pointsToValidatePositionJson: String?,
    val referenceJson: String?
)
