package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class SurveySummaryResponse(
    @SerializedName("data") val data: List<DaumSurvey>,
    @SerializedName("pagination") val pagination: Pagination
) {
    data class DaumSurvey(
        @SerializedName("id") val id: String,
        @SerializedName("userId") val userId: String,
        @SerializedName("image") val image: String,
        @SerializedName("title") val title: String,
        @SerializedName("description") val description: String,
        @SerializedName("instructions") val instructions: String,
        @SerializedName("resultFeedback") val resultFeedback: String,
        @SerializedName("active") val active: Boolean,
        @SerializedName("startAt") val startAt: Any?,
        @SerializedName("finishAt") val finishAt: Any?,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("deletedAt") val deletedAt: Any?,
        @SerializedName("status") val status: String,
        @SerializedName("originType") val originType: String,
        @SerializedName("isFinished") val isFinished: Boolean,
        @SerializedName("clinicallyValidated") val clinicallyValidated: Boolean,
        @SerializedName("surveyTemplateId") val surveyTemplateId: Any?,
        @SerializedName("questionList") val questionList: List<QuestionList>,
    )

    data class QuestionList(
        @SerializedName("id") val id: String,
        @SerializedName("title") val title: String,
        @SerializedName("description") val description: String,
        @SerializedName("questionType") val questionType: String,
        @SerializedName("surveyId") val surveyId: String,
        @SerializedName("scored") val scored: Boolean,
        @SerializedName("order") val order: Long,
        @SerializedName("optionList") val optionList: List<OptionList>,
    )

    data class OptionList(
        @SerializedName("id") val id: String,
        @SerializedName("option") val option: String,
        @SerializedName("score") val score: Any?,
        @SerializedName("questionId") val questionId: String,
        @SerializedName("order") val order: Long,
    )

    data class Pagination(
        @SerializedName("isFirstPage") val isFirstPage: Boolean,
        @SerializedName("isLastPage") val isLastPage: Boolean,
        @SerializedName("currentPage") val currentPage: Long,
        @SerializedName("previousPage") val previousPage: Any?,
        @SerializedName("nextPage") val nextPage: Any?,
        @SerializedName("pageCount") val pageCount: Long,
        @SerializedName("totalCount") val totalCount: Long,
    )

}
