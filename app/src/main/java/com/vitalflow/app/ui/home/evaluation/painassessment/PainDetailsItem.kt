package com.vitalflow.app.ui.home.evaluation.painassessment

data class PainDetailsItem(
    val title: String,
    var selectedOptions: List<Pair<Int, String>>? = emptyList()
)
