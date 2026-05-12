package com.vitalflow.app.data.model.response
import com.google.gson.annotations.SerializedName

data class LetsMoveSummaryListResponse(
    @SerializedName("data") val data: List<ResponseDataItem>,
    @SerializedName("pagination") val pagination: ResponsePagination
)
{
    data class ResponseDataItem(
        @SerializedName("id") val id: String,
        @SerializedName("programId") val programId: String,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("overallCondition") val overallCondition: String,
        @SerializedName("painLevel") val painLevel: Long,
        @SerializedName("status") val status: String,
        @SerializedName("completed") val completed: Boolean,
        @SerializedName("reportsId") val reportsId: Any?,
        @SerializedName("program") val program: ResponseDataItemProgram,
        @SerializedName("programSessionResult") val programSessionResult: List<ResponseDataItemProgramSessionResultItem>
    )

    data class ResponseDataItemProgram(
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
        @SerializedName("strapiProgramTemplateId") val strapiProgramTemplateId: Long
    )

    data class ResponseDataItemProgramSessionResultItem(
        @SerializedName("id") val id: String,
        @SerializedName("programSessionId") val programSessionId: String,
        @SerializedName("programExerciseId") val programExerciseId: String,
        @SerializedName("video") val video: String,
        @SerializedName("thumbnail") val thumbnail: String,
        @SerializedName("processing") val processing: Boolean,
        @SerializedName("jobId") val jobId: String,
        @SerializedName("exerciseDifficultyLevel") val exerciseDifficultyLevel: String,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("reportsId") val reportsId: Any?,
        @SerializedName("programExercise") val programExercise: ResponseDataItemProgramSessionResultItemProgramExercise
    )

    data class ResponseDataItemProgramSessionResultItemProgramExercise(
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
        @SerializedName("exerciseLibrary") val exerciseLibrary: ExerciseLibrary?=null,
        @SerializedName("strapiExercise") val strapiExercise: ResponseDataItemProgramSessionResultItemProgramExerciseStrapiExercise?=null
    )

    data class ExerciseLibrary(
        @SerializedName("id") val id: String? = null,
        @SerializedName("physioterapistId") val physioterapistId: String? = null,
        @SerializedName("videoUrl") val videoUrl: String? = null,
        @SerializedName("thumbnail") val thumbnail: String? = null,
        @SerializedName("title") val title: String? = null,
        @SerializedName("description") val description: String? = null,
        @SerializedName("reps") val reps: Int? = null,
        @SerializedName("sets") val sets: Int? = null,
        @SerializedName("dailyReps") val dailyReps: Int? = null,
        @SerializedName("weeklyReps") val weeklyReps: Int? = null,
        @SerializedName("visibility") val visibility: Boolean? = null,
        @SerializedName("processing") val processing: Boolean? = null,
        @SerializedName("jobId") val jobId: String? = null,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null,
        @SerializedName("active") val active: Boolean? = null,
        @SerializedName("bodyRegionIds") val bodyRegionIds: List<String>? = null,
        @SerializedName("exerciseCategoriesIds") val exerciseCategoriesIds: List<String>? = null,
        @SerializedName("jointsIds") val jointsIds: List<String>? = null,
        @SerializedName("functionalGoalsIds") val functionalGoalsIds: List<String>? = null
    )

    data class ResponseDataItemProgramSessionResultItemProgramExerciseStrapiExercise(
        @SerializedName("id") val id: Long,
        @SerializedName("name") val name: String,
        @SerializedName("description") val description: String,
        @SerializedName("is_bilateral") val isBilateral: Boolean,
        @SerializedName("recommended_duration") val recommendedDuration: Any?,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("publishedAt") val publishedAt: String,
        @SerializedName("locale") val locale: String,
        @SerializedName("instructions") val instructions: String,
        @SerializedName("contraindications") val contraindications: String,
        @SerializedName("therapist_notes") val therapistNotes: String,
        @SerializedName("breathing") val breathing: String,
        @SerializedName("supportive_surfaces") val supportiveSurfaces: String,
        @SerializedName("alignment_tips") val alignmentTips: String,
        @SerializedName("frequency") val frequency: String,
        @SerializedName("equipment_alternatives") val equipmentAlternatives: String,
        @SerializedName("precautions") val precautions: String,
        @SerializedName("functional_applications") val functionalApplications: String,
        @SerializedName("function") val function: Any?,
        @SerializedName("orientation") val orientation: Any?,
        @SerializedName("VitalFlowId") val VitalFlowId: Long,
        @SerializedName("documentId") val documentId: String,
        @SerializedName("assets") val assets: List<ResponseDataItemProgramSessionResultItemProgramExerciseStrapiExerciseAssetsItem>,
        @SerializedName("video") val video: String,
        @SerializedName("image") val image: String
    )

    data class ResponseDataItemProgramSessionResultItemProgramExerciseStrapiExerciseAssetsItem(
        @SerializedName("id") val id: Long,
        @SerializedName("gender") val gender: String,
        @SerializedName("sideBody") val sideBody: String,
        @SerializedName("video") val video: ResponseDataItemProgramSessionResultItemProgramExerciseStrapiExerciseAssetsItemVideo,
        @SerializedName("image") val image: ResponseDataItemProgramSessionResultItemProgramExerciseStrapiExerciseAssetsItemImage
    )

    data class ResponseDataItemProgramSessionResultItemProgramExerciseStrapiExerciseAssetsItemVideo(
        @SerializedName("id") val id: Long,
        @SerializedName("documentId") val documentId: String,
        @SerializedName("url") val url: String
    )

    data class ResponseDataItemProgramSessionResultItemProgramExerciseStrapiExerciseAssetsItemImage(
        @SerializedName("id") val id: Long,
        @SerializedName("documentId") val documentId: String,
        @SerializedName("url") val url: String
    )

    data class ResponsePagination(
        @SerializedName("isFirstPage") val isFirstPage: Boolean,
        @SerializedName("isLastPage") val isLastPage: Boolean,
        @SerializedName("currentPage") val currentPage: Long,
        @SerializedName("previousPage") val previousPage: Any?,
        @SerializedName("nextPage") val nextPage: Long,
        @SerializedName("pageCount") val pageCount: Long,
        @SerializedName("totalCount") val totalCount: Long
    )
}

