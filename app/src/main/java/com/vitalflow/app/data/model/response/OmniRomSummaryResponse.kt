package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName
import com.vitalflow.app.utils.safe


data class OmniRomSummaryResponse(
    @SerializedName("data") val data: List<DaumSum>? = null,
    @SerializedName("pagination") val pagination: PaginationSum? = null
)

data class DaumSum(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("completed") val completed: Boolean? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("reportsId") val reportsId: String? = null,
    @SerializedName("romProgramId") val romProgramId: String? = null,
    @SerializedName("strapiOmniRomExerciseGroupId") val strapiOmniRomExerciseGroupId: String? = null,
    @SerializedName("strapiOmniRomProgramId") val strapiOmniRomProgramId: Long? = null,
    @SerializedName("romProgram") val romProgram: RomProgramSum? = null,
    @SerializedName("romPatientResults") val romPatientResults: List<RomPatientResultSum>? = null,
    @SerializedName("activityStream") val activityStream: List<ActivityStreamSum>? = null,
    @SerializedName("activityStreamEvaluation") val activityStreamEvaluation: List<Any?>? = null,
    @SerializedName("activityStreamFeedback") val activityStreamFeedback: List<Any?>? = null
)

data class RomProgramSum(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("finishAt") val finishAt: Any? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("deletedAt") val deletedAt: Any? = null,
    @SerializedName("createdById") val createdById: Any? = null,
    @SerializedName("exercises") val exercises: List<ExerciseSum>? = null
)

data class ExerciseSum(
    @SerializedName("id") val id: String? = null,
    @SerializedName("programId") val programId: String? = null,
    @SerializedName("transitionTime") val transitionTime: Long? = null,
    @SerializedName("strapiOmniRomExerciseId") val strapiOmniRomExerciseId: Long? = null,
    @SerializedName("exerciseLibraryId") val exerciseLibraryId: Any? = null,
    @SerializedName("normal") val normal: Long? = null,
    @SerializedName("wfl") val wfl: Long? = null,
    @SerializedName("min") val min: Long? = null,
    @SerializedName("max") val max: Any? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("order") val order: Long? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("deletedAt") val deletedAt: Any? = null,
    @SerializedName("romResults") val romResults: List<RomResultSum>? = null,
    @SerializedName("exerciseLibrary") val exerciseLibrary: Any? = null,
    @SerializedName("strapiOmniRomExercise") val strapiOmniRomExercise: StrapiOmniRomExerciseSum? = null
)


data class RomResultSum(
    @SerializedName("id") val id: String? = null,
    @SerializedName("outOfRange") val outOfRange: Boolean? = null,
    @SerializedName("value") val value: com.google.gson.JsonElement? = null,
    @SerializedName("normal") val normal: Int? = null,
    @SerializedName("wfl") val wfl: Int? = null,
    @SerializedName("min") val min: Int? = null,
    @SerializedName("max") val max: Int? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("romProgramExerciseId") val romProgramExerciseId: String? = null,
    @SerializedName("romPatientResultId") val romPatientResultId: String? = null,
    @SerializedName("score") val score: com.google.gson.JsonElement? = null,
    @SerializedName("mobilityMapper") val mobilityMapper: String? = null,
)

data class StrapiOmniRomExerciseSum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("order") val order: Long? = null,
    @SerializedName("function") val function: String? = null,
    @SerializedName("bodySideTitle") val bodySideTitle: String? = null,
    @SerializedName("movementTitle") val movementTitle: String? = null,
    @SerializedName("video") val video: VideoSum? = null,
    @SerializedName("image") val image: ImageSum? = null,
    @SerializedName("pointsToCalculateAngle") val pointsToCalculateAngle: PointsToCalculateAngleSum? = null,
    @SerializedName("pointsToValidatePosition") val pointsToValidatePosition: PointsToValidatePositionSum? = null,
    @SerializedName("reference") val reference: ReferenceSum? = null
)

data class VideoSum(
    @SerializedName("id") val id: Long? = null, @SerializedName("url") val url: String? = null
)

data class ImageSum(
    @SerializedName("id") val id: Long? = null, @SerializedName("url") val url: String? = null
)

data class PointsToCalculateAngleSum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("a") val a: ASum? = null,
    @SerializedName("b") val b: BSum? = null,
    @SerializedName("c") val c: CSum? = null
)

data class ASum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class BSum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class CSum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class PointsToValidatePositionSum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("a") val a: A2Sum? = null,
    @SerializedName("b") val b: B2Sum? = null,
    @SerializedName("c") val c: C2Sum? = null
)

data class A2Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class B2Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class C2Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class ReferenceSum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("min") val min: Long? = null,
    @SerializedName("normal") val normal: Long? = null,
    @SerializedName("wfl") val wfl: Long? = null
)

data class RomPatientResultSum(
    @SerializedName("coordinates") val coordinates: List<CoordinateSum>? = null,
    @SerializedName("validatedCoordinates") val validatedCoordinates: List<CoordinateSum>? = null,
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("romProgramExerciseId") val romProgramExerciseId: Any? = null,
    @SerializedName("title") val title: String? = null,//thistitle
    @SerializedName("screenshot") val screenshot: String? = null,
    @SerializedName("value") val value: Double? = null,
    @SerializedName("outOfRange") val outOfRange: Boolean? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("romSessionId") val romSessionId: String? = null,
    @SerializedName("reportsId") val reportsId: Any? = null,
    @SerializedName("strapiOmniRomExerciseId") val strapiOmniRomExerciseId: Any? = null,
    @SerializedName("results") val results: List<ResultSum>? = null,
    @SerializedName("validatedValue") val validatedValue: com.google.gson.JsonElement? = null,
    @SerializedName("validatedAnomaly") val validatedAnomaly: Boolean? = false,
    @SerializedName("validatedValuePt") val validatedValuePt: com.google.gson.JsonElement? = null,
    @SerializedName("validatedScorePt") val validatedScorePt: com.google.gson.JsonElement? = null,
)

data class CoordinateSum(
    @SerializedName("x") val x: Double? = null,
    @SerializedName("y") val y: Double? = null,
    @SerializedName("z") val z: Double? = null,
    @SerializedName("visibility") val visibility: Double? = null
)

data class ResultSum(
    @SerializedName("id") val id: String? = null,
    @SerializedName("outOfRange") val outOfRange: Boolean? = null,
    @SerializedName("value") val value: com.google.gson.JsonElement? = null,
    @SerializedName("normal") val normal: Int? = null,
    @SerializedName("wfl") val wfl: Int? = null,
    @SerializedName("min") val min: Long? = null,
    @SerializedName("max") val max: Long? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("romProgramExerciseId") val romProgramExerciseId: String? = null,
    @SerializedName("romPatientResultId") val romPatientResultId: String? = null,
    @SerializedName("score") val score: com.google.gson.JsonElement? = null,
    @SerializedName("mobilityMapper") val mobilityMapper: String? = null,
    @SerializedName("romProgramExercise") val romProgramExercise: RomProgramExerciseSum? = null
)

data class RomProgramExerciseSum(
    @SerializedName("id") val id: String? = null,
    @SerializedName("programId") val programId: String? = null,
    @SerializedName("transitionTime") val transitionTime: Long? = null,
    @SerializedName("strapiOmniRomExerciseId") val strapiOmniRomExerciseId: Long? = null,
    @SerializedName("exerciseLibraryId") val exerciseLibraryId: Any? = null,
    @SerializedName("normal") val normal: Long? = null,
    @SerializedName("wfl") val wfl: Long? = null,
    @SerializedName("min") val min: Long? = null,
    @SerializedName("max") val max: Any? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("order") val order: Long? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("deletedAt") val deletedAt: Any? = null,
    @SerializedName("exerciseLibrary") val exerciseLibrary: Any? = null,
    @SerializedName("strapiOmniRomExercise") val strapiOmniRomExercise: StrapiOmniRomExercise2Sum? = null
)

data class StrapiOmniRomExercise2Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String? = null,//take this
    @SerializedName("description") val description: String? = null,
    @SerializedName("order") val order: Long? = null,
    @SerializedName("function") val function: String? = null,
    @SerializedName("bodySideTitle") val bodySideTitle: String? = null,
    @SerializedName("movementTitle") val movementTitle: String? = null,
    @SerializedName("video") val video: Video2Sum? = null,
    @SerializedName("image") val image: Image2Sum? = null,
    @SerializedName("pointsToCalculateAngle") val pointsToCalculateAngle: PointsToCalculateAngle2Sum? = null,
    @SerializedName("pointsToValidatePosition") val pointsToValidatePosition: PointsToValidatePosition2Sum? = null,
    @SerializedName("reference") val reference: Reference2Sum? = null
)

data class Video2Sum(
    @SerializedName("id") val id: Long? = null, @SerializedName("url") val url: String? = null
)

data class Image2Sum(
    @SerializedName("id") val id: Long? = null, @SerializedName("url") val url: String? = null
)

data class PointsToCalculateAngle2Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("a") val a: A3Sum? = null,
    @SerializedName("b") val b: B3Sum? = null,
    @SerializedName("c") val c: C3Sum? = null
)

data class A3Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class B3Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class C3Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class PointsToValidatePosition2Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("a") val a: A4Sum? = null,
    @SerializedName("b") val b: B4Sum? = null,
    @SerializedName("c") val c: C4Sum? = null
)

data class A4Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class B4Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class C4Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("value") val value: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class Reference2Sum(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("min") val min: Long? = null,
    @SerializedName("normal") val normal: Long? = null,
    @SerializedName("wfl") val wfl: Long? = null
)

data class ActivityStreamSum(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("physioterapistId") val physioterapistId: Any? = null,
    @SerializedName("romSessionId") val romSessionId: String? = null,
    @SerializedName("evaluationSessionId") val evaluationSessionId: Any? = null,
    @SerializedName("programId") val programId: Any? = null,
    @SerializedName("programSessionId") val programSessionId: Any? = null,
    @SerializedName("surveyId") val surveyId: Any? = null,
    @SerializedName("surveyResultId") val surveyResultId: Any? = null,
    @SerializedName("romProgramId") val romProgramId: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

data class PaginationSum(
    @SerializedName("isFirstPage") val isFirstPage: Boolean? = null,
    @SerializedName("isLastPage") val isLastPage: Boolean? = null,
    @SerializedName("currentPage") val currentPage: Long? = null,
    @SerializedName("previousPage") val previousPage: Any? = null,
    @SerializedName("nextPage") val nextPage: Any? = null,
    @SerializedName("pageCount") val pageCount: Long? = null,
    @SerializedName("totalCount") val totalCount: Long? = null
)

fun RomPatientResultSum.safeForJson(): RomPatientResultSum {
    return this.copy(value = value.safe(), coordinates = coordinates?.map { coord ->
        coord.copy(
            x = coord.x.safe(),
            y = coord.y.safe(),
            z = coord.z.safe(),
            visibility = coord.visibility.safe()
        )
    }, validatedCoordinates = validatedCoordinates?.map { coord ->
        coord.copy(
            x = coord.x.safe(),
            y = coord.y.safe(),
            z = coord.z.safe(),
            visibility = coord.visibility.safe()
        )
    }, results = results?.map { result ->
        result.copy(
            value = result.value, score = result.score
        )
    })
}

