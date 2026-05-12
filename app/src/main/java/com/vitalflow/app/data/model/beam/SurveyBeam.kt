package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName


data class SurveyBeam(
    @SerializedName("title")
    var title: String? = null,

    @SerializedName("description")
    var description: String? = null,

    @SerializedName("questionList")
    var questionList: QuestionList? = null,

    @SerializedName("userId")
    var userId: String? = null
)
    data class QuestionList(
        @SerializedName("create")
        var create: List<Question>? = null
    )

data class Question(
    @SerializedName("question")
    var question: String? = null,

    @SerializedName("questionDescription")
    var questionDescription: String? = null,

    @SerializedName("questionType")
    var questionType: String? = null,

    @SerializedName("ratingLevel")
    var ratingLevel: Int? = null,

    @SerializedName("score")
    var score: Int? = null,

    @SerializedName("selectedAnswer")
    var selectedAnswer: String? = null,

    @SerializedName("answerList")
    var answerList: List<String>? = null
)
