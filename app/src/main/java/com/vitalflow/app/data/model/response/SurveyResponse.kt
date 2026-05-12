package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class SurveyResponse(
    @SerializedName("data") val data: List<SurveyDaum>,
    @SerializedName("pagination") val pagination: Pagination
) {
    data class SurveyDaum(
        @SerializedName("id") val id: String?=null,
        @SerializedName("userId") val userId: String?=null,
        @SerializedName("image") val image: String?=null,
        @SerializedName("title") val title: String?=null,
        @SerializedName("description") val description: String?=null,
        @SerializedName("instructions") val instructions: String?=null,
        @SerializedName("resultFeedback") val resultFeedback: String?=null,
        @SerializedName("active") val active: Boolean?=null,
        @SerializedName("startAt") val startAt: Any?=null,
        @SerializedName("finishAt") val finishAt: Any?=null,
        @SerializedName("createdAt") val createdAt: String?=null,
        @SerializedName("updatedAt") val updatedAt: String?=null,
        @SerializedName("deletedAt") val deletedAt: Any?=null,
        @SerializedName("status") val status: String?=null,
        @SerializedName("originType") val originType: String?=null,
        @SerializedName("isFinished") val isFinished: Boolean?=null,
        @SerializedName("clinicallyValidated") val clinicallyValidated: Boolean?=null,
        @SerializedName("surveyTemplateId") val surveyTemplateId: Any?=null,
        @SerializedName("questionList") val questionList: List<QuestionList>?=null
    )

    data class QuestionList(
        @SerializedName("id") val id: String?=null,
        @SerializedName("title") val title: String?=null,
        @SerializedName("description") val description: String?=null,
        @SerializedName("questionType") val questionType: String?=null,
        @SerializedName("surveyId") val surveyId: String?=null,
        @SerializedName("scored") val scored: Boolean?=null,
        @SerializedName("order") val order: Long?=null,
        @SerializedName("optionList") val optionList: List<OptionList>?=null
    )

    data class OptionList(
        @SerializedName("id") val id: String?=null,
        @SerializedName("option") val option: String?=null,
        @SerializedName("score") val score: Long?=null,
        @SerializedName("questionId") val questionId: String?=null,
        @SerializedName("order") val order: Long?=null
    )

    data class Pagination(
        @SerializedName("isFirstPage") val isFirstPage: Boolean?=null,
        @SerializedName("isLastPage") val isLastPage: Boolean?=null,
        @SerializedName("currentPage") val currentPage: Long?=null,
        @SerializedName("previousPage") val previousPage: Any?=null,
        @SerializedName("nextPage") val nextPage: Any?=null,
        @SerializedName("pageCount") val pageCount: Long?=null,
        @SerializedName("totalCount") val totalCount: Long?=null
    )
}
