package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class LetsMoveSummaryResponse(
    @SerializedName("data") val data: List<LetsMoveDaum>,
    @SerializedName("pagination") val pagination: LetsMovePagination,
) {

    data class LetsMoveDaum(
        @SerializedName("id") val id: String,
        @SerializedName("userId") val userId: String,
        @SerializedName("name") val name: String,
        @SerializedName("description") val description: String,
        @SerializedName("thumbnail") val thumbnail: String,
        @SerializedName("active") val active: Boolean,
        @SerializedName("duration") val duration: Long,
        @SerializedName("durationType") val durationType: String,
        @SerializedName("startAt") val startAt: Any?,
        @SerializedName("finishAt") val finishAt: Any?,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("deletedAt") val deletedAt: Any?,
        @SerializedName("status") val status: String,
        @SerializedName("originType") val originType: String,
        @SerializedName("programTemplateId") val programTemplateId: Any?,
        @SerializedName("strapiProgramTemplateId") val strapiProgramTemplateId: Long,
        @SerializedName("rehabPatientListExercisesId") val rehabPatientListExercisesId: Any?,
        @SerializedName("exercises") val exercises: List<LetsMoveExercise>,
    )

    data class LetsMoveExercise(
        @SerializedName("id") val id: String,
        @SerializedName("programId") val programId: String,
        @SerializedName("strapiExerciseId") val strapiExerciseId: Long,
        @SerializedName("exerciseLibraryId") val exerciseLibraryId: Any?,
        @SerializedName("weeklyReps") val weeklyReps: Long,
        @SerializedName("dailyReps") val dailyReps: Long,
        @SerializedName("sets") val sets: Long,
        @SerializedName("reps") val reps: Long,
        @SerializedName("active") val active: Boolean,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("deletedAt") val deletedAt: Any?,
        @SerializedName("order") val order: Long,
        @SerializedName("rehabExerciseToPatientId") val rehabExerciseToPatientId: Any?,
        @SerializedName("exerciseLibrary") val exerciseLibrary: Any?,
        @SerializedName("name") val name: String,
        @SerializedName("description") val description: String,
        @SerializedName("is_bilateral") val isBilateral: Boolean?,
        @SerializedName("recommended_duration") val recommendedDuration: Any?,
        @SerializedName("publishedAt") val publishedAt: String,
        @SerializedName("locale") val locale: String,
        @SerializedName("instructions") val instructions: String?,
        @SerializedName("contraindications") val contraindications: String?,
        @SerializedName("therapist_notes") val therapistNotes: String?,
        @SerializedName("breathing") val breathing: String?,
        @SerializedName("supportive_surfaces") val supportiveSurfaces: String?,
        @SerializedName("alignment_tips") val alignmentTips: String?,
        @SerializedName("frequency") val frequency: String?,
        @SerializedName("equipment_alternatives") val equipmentAlternatives: String?,
        @SerializedName("precautions") val precautions: String?,
        @SerializedName("functional_applications") val functionalApplications: String?,
        @SerializedName("function") val function: Any?,
        @SerializedName("orientation") val orientation: Any?,
        @SerializedName("assets") val assets: List<LetsMoveAsset>,
        @SerializedName("video") val video: String,
        @SerializedName("image") val image: String,
    )

    data class LetsMoveAsset(
        @SerializedName("id") val id: Long,
        @SerializedName("gender") val gender: String,
        @SerializedName("sideBody") val sideBody: String,
        @SerializedName("video") val video: LetsMoveVideo,
        @SerializedName("image") val image: LetsMoveImage,
    )

    data class LetsMoveVideo(
        @SerializedName("data") val data: LetsMoveData,
    )

    data class LetsMoveData(
        @SerializedName("id") val id: Long,
        @SerializedName("attributes") val attributes: LetsMoveAttributes,
    )

    data class LetsMoveAttributes(
        @SerializedName("url") val url: String,
    )

    data class LetsMoveImage(
        @SerializedName("data") val data: LetsMoveData2,
    )

    data class LetsMoveData2(
        @SerializedName("id") val id: Long,
        @SerializedName("attributes") val attributes: LetsMoveAttributes2,
    )

    data class LetsMoveAttributes2(
        @SerializedName("url") val url: String,
    )

    data class LetsMovePagination(
        @SerializedName("isFirstPage") val isFirstPage: Boolean,
        @SerializedName("isLastPage") val isLastPage: Boolean,
        @SerializedName("currentPage") val currentPage: Long,
        @SerializedName("previousPage") val previousPage: Any?,
        @SerializedName("nextPage") val nextPage: Any?,
        @SerializedName("pageCount") val pageCount: Long,
        @SerializedName("totalCount") val totalCount: Long,
    )
}
