package com.vitalflow.app.data.model.response

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName
import java.lang.reflect.Type

data class OmniRomExerciseResponse(
    @SerializedName("data") val data: List<Daum>,
    @SerializedName("pagination") val pagination: Pagination
) {

    data class Daum(
        val id: String,
        val userId: String,
        val title: String,
        val description: String,
        val active: Boolean,
        val finishAt: String?,
        val createdAt: String,
        val updatedAt: String,
        val deletedAt: String?,
        val createdById: String?,
        val exercises: List<Exercise>
    )

    data class Exercise(
        val id: String,
        val documentId: String,
        val name: String,
        val description: String,
        val order: Long,
        val function: String,
        val bodySideTitle: String,
        val movementTitle: String,
        val VitalFlowId: Long,
        val video: Any, // Corrected from Any?
        val image: Image, // Corrected from Image?
        val portraitVideo: Any?, // Corrected from Any?
        val portraitImage: Image, // Corrected from Image?
        val pointsToCalculateAngle: PointsToCalculateAngle,
        val pointsToValidatePosition: PointsToValidatePosition,
        val reference: Reference,
        val exercises: List<ExerciseDetails>,
        @Transient // This is not in the JSON, so we use Transient
        var isClicked: Boolean = false
    )

    data class Video(
        val id: Long,
        val documentId: String,
        val url: String
    )

    data class Image(
        val id: Long,
        val documentId: String, // Added missing field
        val url: String
    )

    data class PointsToCalculateAngle(
        val id: Long,
        val a: Point,
        val b: Point,
        val c: Point?
    )

    data class PointsToValidatePosition(
        val id: Long,
        val a: Point,
        val b: Point,
        val c: Point
    )

    data class Point(
        val id: Long,
        val value: Long,
        val name: String
    )

    data class Reference(
        val id: Long,
        val name: String,
        val min: Long,
        val normal: Long,
        val wfl: Long
    )

    data class ExerciseDetails(
        val id: String,
        val programId: String,
        val transitionTime: Long,
        val strapiOmniRomExerciseId: Long,
        val exerciseLibraryId: Any?,
        val normal: Long,
        val wfl: Long,
        val min: Long,
        val max: Any?,
        val active: Boolean,
        val order: Long,
        val createdAt: String,
        val updatedAt: String,
        val deletedAt: Any?,
        val exerciseLibrary: Any?,
        val strapiOmniRomExercise: StrapiOmniRomExercise
    )

    data class RomResult(
        val id: String,
        val outOfRange: Boolean,
        val value: Double,
        val normal: Long,
        val wfl: Long,
        val min: Long,
        val max: Long,
        val createdAt: String,
        val updatedAt: String,
        val romProgramExerciseId: String,
        val romPatientResultId: String,
        val score: Double?,
        val mobilityMapper: String
    )

    data class RomPatientResult(
        @SerializedName("coordinates")
        @JsonAdapter(CoordinatesDeserializer::class)
        val coordinates: List<Coordinate>?,
        val id: String,
        val userId: String,
        val romProgramExerciseId: Any?,
        val title: String,
        val screenshot: String,
        val value: Any?,
        val outOfRange: Boolean,
        val createdAt: String,
        val updatedAt: String,
        val romSessionId: String,
        val reportsId: Any?,
        val strapiOmniRomExerciseId: Any?
    )

    data class Coordinate(
        val x: Double,
        val y: Double,
        val z: Double,
        val visibility: Double
    )

    data class StrapiOmniRomExercise(
        val id: Long,
        val documentId: String,
        val name: String,
        val description: String,
        val order: Long,
        val function: String,
        val bodySideTitle: String,
        val movementTitle: String,
        val VitalFlowId: Long,
        val video: VideoDetails,
        val image: ImageDetails,
        val portraitVideo: VideoDetails?,
        val portraitImage: ImageDetails?,
        val pointsToCalculateAngle: PointsToCalculateAngle2,
        val pointsToValidatePosition: PointsToValidatePosition2,
        val reference: Reference2
    )

    data class VideoDetails(
        val id: Long,
        val documentId: String?,
        val url: String
    )

    data class ImageDetails(
        val id: Long,
        val documentId: String?,
        val url: String
    )

    data class PointsToCalculateAngle2(
        val id: Long,
        val a: Point2,
        val b: Point2,
        val c: Point2?
    )

    data class PointsToValidatePosition2(
        val id: Long,
        val a: Point3,
        val b: Point3,
        val c: Point3
    )

    data class Point2(
        val id: Long,
        val value: Long,
        val name: String
    )

    data class Point3(
        val id: Long,
        val value: Long,
        val name: String
    )

    data class Reference2(
        val id: Long,
        val name: String,
        val min: Long,
        val normal: Long,
        val wfl: Long
    )

    data class Pagination(
        val isFirstPage: Boolean,
        val isLastPage: Boolean,
        val currentPage: Long,
        val previousPage: Long?,
        val nextPage: Long?,
        val pageCount: Long,
        val totalCount: Long
    )
}

class CoordinatesDeserializer : JsonDeserializer<List<Coordinate>> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): List<Coordinate>? {
        if (json == null || json.isJsonNull) {
            return null
        }

        if (json.isJsonArray) {
            val jsonArray = json.asJsonArray
            if (jsonArray.size() > 0 && jsonArray.get(0).isJsonArray) {
                // This is the case with nested lists: [ [ { ... } ] ]
                // We'll take the first (and presumably only) inner array
                val innerArray = jsonArray.get(0).asJsonArray
                return innerArray.map {
                    context!!.deserialize<Coordinate>(
                        it,
                        Coordinate::class.java
                    )
                }
            } else {
                // This is the flat list case: [ { ... }, { ... } ]
                return jsonArray.map {
                    context!!.deserialize<Coordinate>(
                        it,
                        Coordinate::class.java
                    )
                }
            }
        }

        return null
    }
}


