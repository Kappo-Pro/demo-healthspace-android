package com.vitalflow.app.data.roomdb
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vitalflow.app.data.model.database.entity.ProgramExerciseEntity

@Dao
interface ProgramExerciseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgramExercise(exercise: ProgramExerciseEntity)

    @Query("SELECT * FROM program_exercises WHERE id = :exerciseId")
    suspend fun getProgramExerciseById(exerciseId: String): ProgramExerciseEntity?
}
