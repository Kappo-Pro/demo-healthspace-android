package com.vitalflow.app.data.model.database.type_converters

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vitalflow.app.data.model.beam.PatientResultsBeam

class PatientResultsTypeConverters {
    @TypeConverter
    fun fromCoordinates(coordinates: MutableList<PatientResultsBeam.Coordinate>?): String? {
        return Gson().toJson(coordinates)
    }

    @TypeConverter
    fun toCoordinates(coordinatesJson: String?): MutableList<PatientResultsBeam.Coordinate>? {
        if (coordinatesJson == null) return null
        val type = object : TypeToken<MutableList<PatientResultsBeam.Coordinate>>() {}.type
        return Gson().fromJson(coordinatesJson, type)
    }

    @TypeConverter
    fun fromResults(results: PatientResultsBeam.Results?): String? {
        return Gson().toJson(results)
    }

    @TypeConverter
    fun toResults(resultsJson: String?): PatientResultsBeam.Results? {
        if (resultsJson == null) return null
        val type = object : TypeToken<PatientResultsBeam.Results>() {}.type
        return Gson().fromJson(resultsJson, type)
    }
}
