package com.vitalflow.app.ui.home.evaluation.intro

import com.vitalflow.app.ui.base.BaseViewModel
import ImageViewAdapter
import com.vitalflow.app.R

class EvaluationViewModel : BaseViewModel() {

    val imageViewAdapter: ImageViewAdapter = ImageViewAdapter(
        listOf(
            R.drawable.man_1,
            R.drawable.man_2,
            R.drawable.girl
        )
    )
}

