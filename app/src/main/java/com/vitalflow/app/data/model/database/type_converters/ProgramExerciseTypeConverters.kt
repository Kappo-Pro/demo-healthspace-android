package com.vitalflow.app.data.model.database.type_converters

import androidx.room.TypeConverter
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import com.vitalflow.app.data.model.response.ProgramResponse

class ProgramExerciseTypeConverters {
    @TypeConverter
    fun fromPoints(points: ProgramResponse.Points?): String? {
        return Gson().toJson(points)
    }

    @TypeConverter
    fun toPoints(pointsJson: String?): ProgramResponse.Points? {
        if (pointsJson == null) return null
        val type = object : TypeToken<ProgramResponse.Points>() {}.type
        return Gson().fromJson(pointsJson, type)
    }

    @TypeConverter
    fun fromReference(reference: ProgramResponse.Reference?): String? {
        return Gson().toJson(reference)
    }

    @TypeConverter
    fun toReference(referenceJson: String?): ProgramResponse.Reference? {
        if (referenceJson == null) return null
        val type = object : TypeToken<ProgramResponse.Reference>() {}.type
        return Gson().fromJson(referenceJson, type)
    }
}
