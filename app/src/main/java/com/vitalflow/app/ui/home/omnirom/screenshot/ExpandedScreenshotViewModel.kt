package com.vitalflow.app.ui.home.omnirom.screenshot

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IOmniRomRepository
import com.vitalflow.app.data.model.response.AnnotationResponse
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ExpandedScreenshotViewModel @Inject constructor(private val application: Application,
                                                      private val repository: IOmniRomRepository
) : BaseViewModel()  {

    private val _apiAnnotations = MutableLiveData<AnnotationResponse?>()
    val apiAnnotations: LiveData<AnnotationResponse?> = _apiAnnotations

    private val _screenshotUrl = MutableLiveData<String>()
    val screenshotUrl: LiveData<String> = _screenshotUrl

    fun setScreenshotUrl(url: String) {
        _screenshotUrl.value = url
    }

    data class Coordinate(
        var x: Float? = null,
        var y: Float? = null,
        var z: Float? = null,
        var visible: Boolean? = null,
        var visibility: Float? = null
    )

    fun getAnnotations(resultId: String?) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.getRomAnnotations(resultId) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        _apiAnnotations.postValue(response.data)
                    }
                    is ApiResponse.Error -> {
                        hideProgress()
                        _apiAnnotations.postValue(null)
                    }
                }
            }
        }
    }
}
