package com.vitalflow.app.ui.home.omnirom.posture_summary

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PostureResultViewModel @Inject constructor() : ViewModel() {

    private val _postureData = MutableLiveData<PostureSummaryResponse.PostureDaum>()
    val postureData: LiveData<PostureSummaryResponse.PostureDaum> = _postureData

    fun loadPostureData(postureDaum: PostureSummaryResponse.PostureDaum) {
        _postureData.value = postureDaum
        Log.d("PostureResultViewModel", "Loaded posture data: ${postureDaum.id}")
    }
}
