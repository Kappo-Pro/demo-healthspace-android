package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class SurveyPostResponse(
    @SerializedName("id") val id: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("surveyId") val surveyId: String? = null,
    @SerializedName("reportsId") val reportsId: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("questionList") val questionList: List<Question>? = null
) {

    data class Question(
        @SerializedName("id") val id: String? = null,
        @SerializedName("surveyResultId") val surveyResultId: String? = null,
        @SerializedName("questionType") val questionType: String? = null,
        @SerializedName("ratingLevel") val ratingLevel: Int? = null,
        @SerializedName("selectedAnswer") val selectedAnswer: String? = null,
        @SerializedName("score") val score: Int? = null,
        @SerializedName("question") val question: String? = null,
        @SerializedName("questionDescription") val questionDescription: String? = null,
        @SerializedName("answerList") val answerList: List<String>? = null
    )
}
