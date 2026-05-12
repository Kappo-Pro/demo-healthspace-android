package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class SurveyListResponse(
    @SerializedName("data") val data: List<DaumList>,
    @SerializedName("pagination") val pagination: Pagination
) {
    data class DaumList(
        @SerializedName("id") val id: String,
        @SerializedName("title") val title: String,
        @SerializedName("description") val description: String,
        @SerializedName("userId") val userId: String,
        @SerializedName("surveyId") val surveyId: String,
        @SerializedName("reportsId") val reportsId: Any?,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("status") val status: String,
        @SerializedName("questionList") val questionList: List<QuestionList>
    )

    data class QuestionList(
        @SerializedName("id") val id: String,
        @SerializedName("surveyResultId") val surveyResultId: String,
        @SerializedName("questionType") val questionType: String,
        @SerializedName("ratingLevel") val ratingLevel: Long,
        @SerializedName("selectedAnswer") val selectedAnswer: String,
        @SerializedName("score") val score: Long?,
        @SerializedName("question") val question: String,
        @SerializedName("questionDescription") val questionDescription: String,
        @SerializedName("answerList") val answerList: List<Any?>
    )

    data class Pagination(
        @SerializedName("isFirstPage") val isFirstPage: Boolean,
        @SerializedName("isLastPage") val isLastPage: Boolean,
        @SerializedName("currentPage") val currentPage: Long,
        @SerializedName("previousPage") val previousPage: Any?,
        @SerializedName("nextPage") val nextPage: Any?,
        @SerializedName("pageCount") val pageCount: Long,
        @SerializedName("totalCount") val totalCount: Long
    )
}

