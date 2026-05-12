package com.vitalflow.app.ui.home.omnirom.posture_summary

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ExpandedPostureScreenshotViewModel @Inject constructor() : ViewModel() {

    private val _postureAnalytic = MutableLiveData<PostureSummaryResponse.PostureAnalytic>()
    val postureAnalytic: LiveData<PostureSummaryResponse.PostureAnalytic> = _postureAnalytic

    fun setPostureAnalytic(analytic: PostureSummaryResponse.PostureAnalytic) {
        _postureAnalytic.value = analytic
    }
}
