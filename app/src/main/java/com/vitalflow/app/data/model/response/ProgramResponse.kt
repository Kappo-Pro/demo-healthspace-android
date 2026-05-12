package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class ProgramResponse(
    @SerializedName("id") val id: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("active") val active: Boolean,
    @SerializedName("finishAt") val finishAt: String?,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String,
    @SerializedName("deletedAt") val deletedAt: String?,
    @SerializedName("createdById") val createdById: String?,
    @SerializedName("exercises") val exercises: List<Exercise>
) {

    data class Exercise(
        @SerializedName("id") val id: String?=null,
        @SerializedName("name") val name: String?=null,
        @SerializedName("description") val description: String?=null,
        @SerializedName("order") val order: Int?=null,
        @SerializedName("function") val function: String?=null,
        @SerializedName("bodySideTitle") val bodySideTitle: String?=null,
        @SerializedName("movementTitle") val movementTitle: String?=null,
        @SerializedName("video") val video:  Any? = null,
        @SerializedName("image") val image: Media?=null,
        @SerializedName("portraitVideo") val portraitVideo: Media?=null,
        @SerializedName("portraitImage") val portraitImage: Media?=null,
        @SerializedName("pointsToCalculateAngle") val pointsToCalculateAngle: Points?=null,
        @SerializedName("pointsToValidatePosition") val pointsToValidatePosition: Points?=null,
        @SerializedName("reference") val reference: Reference?=null,
        @SerializedName("validatedValue")
        val validatedValue: com.google.gson.JsonElement? = null,
        @SerializedName("validatedAnomaly") val validatedAnomaly: Boolean? = false,
        @SerializedName("validatedValuePt")
        val validatedValuePt: com.google.gson.JsonElement? = null,
        @SerializedName("validatedScorePt")
        val validatedScorePt: com.google.gson.JsonElement? = null,
        @SerializedName("exercises") val exercises: List<SubExercise>?=null,
        @SerializedName("programId") val programId: String?=null,
        @Transient var tryAgain: Boolean  =false,
        @Transient var isExercisePerformed: Boolean  =false,
       // @Transient var selectedExerciseName:String?=null,
        var selectedExercise: Boolean  =false,
        var resultId: String  ?=null,
        @Transient
        var isClicked: Boolean?=false,
    )

    data class Media(
        @SerializedName("id") val id: Int,
        @SerializedName("url") val url: String
    )

    data class Points(
        @SerializedName("id") val id: Int,
        @SerializedName("a") val a: Point,
        @SerializedName("b") val b: Point,
        @SerializedName("c") val c: Point,
        @SerializedName("d") val d: Point
    )

    data class Point(
        @SerializedName("id") val id: Int,
        @SerializedName("value") val value: Int,
        @SerializedName("name") val name: String
    )

    data class Reference(
        @SerializedName("id") val id: Int,
        @SerializedName("name") val name: String,
        @SerializedName("min") val min: Int,
        @SerializedName("normal") val normal: Int,
        @SerializedName("wfl") val wfl: Int,
         var value: Int?=null,
        var score: Int?=null
    )

    data class SubExercise(
        @SerializedName("id") val id: String,
        @SerializedName("programId") val programId: String,
        @SerializedName("transitionTime") val transitionTime: Int,
        @SerializedName("strapiOmniRomExerciseId") val strapiOmniRomExerciseId: Int,
        @SerializedName("exerciseLibraryId") val exerciseLibraryId: String?,
        @SerializedName("normal") val normal: Int,
        @SerializedName("wfl") val wfl: Int,
        @SerializedName("min") val min: Int,
        @SerializedName("max") val max: Int?,
        @SerializedName("active") val active: Boolean,
        @SerializedName("order") val order: Int,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("deletedAt") val deletedAt: String?,
       // @SerializedName("exerciseLibrary") val exerciseLibrary: String?,
        @SerializedName("strapiOmniRomExercise") val strapiOmniRomExercise: StrapiOmniRomExercise
    )

    data class StrapiOmniRomExercise(
        @SerializedName("id") val id: Int,
        @SerializedName("name") val name: String,
        @SerializedName("description") val description: String,
        @SerializedName("order") val order: Int,
        @SerializedName("function") val function: String,
        @SerializedName("bodySideTitle") val bodySideTitle: String,
        @SerializedName("movementTitle") val movementTitle: String,
        @SerializedName("video") val video: Media,
        @SerializedName("portraitVideo") val portraitVideo: Media,
        @SerializedName("image") val image: Media,
        @SerializedName("portraitImage") val portraitImage: Media,
        @SerializedName("pointsToCalculateAngle") val pointsToCalculateAngle: Points,
        @SerializedName("pointsToValidatePosition") val pointsToValidatePosition: Points,
        @SerializedName("reference") val reference: Reference
    )
}

