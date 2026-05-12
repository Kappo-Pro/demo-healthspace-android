package com.vitalflow.app.data.roomdb



import androidx.room.*
import com.vitalflow.app.data.model.database.entity.PatientResultsEntity
import com.vitalflow.app.data.model.database.entity.ProgramExerciseEntity
import com.vitalflow.app.data.model.database.type_converters.PatientResultsTypeConverters
import com.vitalflow.app.data.model.database.type_converters.ProgramExerciseTypeConverters


@Database(
    entities = [PatientResultsEntity::class, ProgramExerciseEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(
    PatientResultsTypeConverters::class,
    ProgramExerciseTypeConverters::class
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun patientResultsDao(): PatientResultsDao
    abstract fun programExerciseDao(): ProgramExerciseDao
}
