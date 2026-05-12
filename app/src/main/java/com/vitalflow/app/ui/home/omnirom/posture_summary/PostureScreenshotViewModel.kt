package com.vitalflow.app.ui.home.omnirom.posture_summary

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PostureScreenshotViewModel @Inject constructor() : ViewModel() {

    private val _postureAnalytics = MutableLiveData<List<PostureSummaryResponse.PostureAnalytic>>()
    val postureAnalytics: LiveData<List<PostureSummaryResponse.PostureAnalytic>> = _postureAnalytics

    private val _showEmptyState = MutableLiveData<Boolean>()
    val showEmptyState: LiveData<Boolean> = _showEmptyState

    fun loadPostureAnalytics(postureDaum: PostureSummaryResponse.PostureDaum) {
        val analytics = postureDaum.postureAnalytics
        _postureAnalytics.value = analytics
        _showEmptyState.value = analytics.isEmpty()
    }

}
