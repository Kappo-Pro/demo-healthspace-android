package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class ProgramsResponse(
    @SerializedName("data")
    val data: List<ProgramDaum>? = null
)

data class ProgramDaum(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("duration") val duration: Int? = null,
    @SerializedName("durationType") val durationType: String? = null,
    @SerializedName("startAt") val startAt: String? = null,
    @SerializedName("finishAt") val finishAt: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("deletedAt") val deletedAt: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("originType") val originType: String? = null,
    @SerializedName("programTemplateId") val programTemplateId: String? = null,
    @SerializedName("strapiProgramTemplateId") val strapiProgramTemplateId: Int? = null,
    @SerializedName("exercises") val exercises: List<ProgramExercise>? = null
)

data class ProgramExercise(
    @SerializedName("id") val id: String? = null,
    @SerializedName("programId") val programId: String? = null,
    @SerializedName("strapiExerciseId") val strapiExerciseId: Int? = null,
    @SerializedName("exerciseLibraryId") val exerciseLibraryId: String? = null,
    @SerializedName("weeklyReps") val weeklyReps: Int? = null,
    @SerializedName("dailyReps") val dailyReps: Int? = null,
    @SerializedName("sets") val sets: Int? = null,
    @SerializedName("reps") val reps: Int? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("deletedAt") val deletedAt: String? = null,
    @SerializedName("order") val order: Int? = null,
    @SerializedName("exerciseLibrary") val exerciseLibrary: ExerciseLibraryData? = null,
    @Transient  var selectedExercise :Boolean ? = false,
    @Transient var isExercisePerformed: Boolean  =false,
    // Custom exercise fields
    @SerializedName("name") var name: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("is_bilateral") val is_bilateral: Boolean? = null,
    @SerializedName("recommended_duration") val recommended_duration: Int? = null,
    @SerializedName("publishedAt") val publishedAt: String? = null,
    @SerializedName("locale") val locale: String? = null,
    @SerializedName("instructions") val instructions: String? = null,
    @SerializedName("contraindications") val contraindications: String? = null,
    @SerializedName("therapist_notes") val therapist_notes: String? = null,
    @SerializedName("breathing") val breathing: String? = null,
    @SerializedName("supportive_surfaces") val supportive_surfaces: String? = null,
    @SerializedName("alignment_tips") val alignment_tips: String? = null,
    @SerializedName("frequency") val frequency: String? = null,
    @SerializedName("equipment_alternatives") val equipment_alternatives: String? = null,
    @SerializedName("precautions") val precautions: String? = null,
    @SerializedName("functional_applications") val functional_applications: String? = null,
    @SerializedName("function") val function: String? = null,
    @SerializedName("orientation") val orientation: String? = null,
    @SerializedName("VitalFlowId") val VitalFlowId: Int? = null,
    @SerializedName("documentId") val documentId: String? = null,
    @SerializedName("video") val video: String? = null,
    @SerializedName("image") val image: String? = null,
    @SerializedName("assets") val assets: List<AssetData>? = null
)

data class ExerciseLibraryData(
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

data class AssetData(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("gender") val gender: String? = null,
    @SerializedName("sideBody") val sideBody: String? = null,
    @SerializedName("video") val video: MediaData? = null,
    @SerializedName("image") val image: MediaData? = null
)

data class MediaData(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("documentId") val documentId: String? = null,
    @SerializedName("url") val url: String? = null
)


