package com.vitalflow.app.ui.base

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

open class BaseViewModel : ViewModel() {

    private val _toastMessage = MutableLiveData<String?>()
    val toastMessage: LiveData<String?> = _toastMessage

    private val _progress = MutableLiveData(false)
    val progress: LiveData<Boolean> = _progress

    private var loadingCount = 0

    @Synchronized
    fun showProgress() {
        loadingCount++
        _progress.postValue(true)
        Log.d("BaseViewModel", "showProgress() -> loadingCount = $loadingCount")
    }

    @Synchronized
    fun hideProgress() {
        loadingCount = (loadingCount - 1).coerceAtLeast(0)
        val isLoading = loadingCount > 0
        _progress.postValue(isLoading)
        Log.d("BaseViewModel", "hideProgress() -> loadingCount = $loadingCount, isLoading = $isLoading")
    }

    @Synchronized
    fun hideProgressAndShowMsg(message: String) {
        // use the same counter logic
        loadingCount = (loadingCount - 1).coerceAtLeast(0)
        val isLoading = loadingCount > 0
        _progress.postValue(isLoading)
        _toastMessage.postValue(message)
        Log.d(
            "BaseViewModel",
            "hideProgressAndShowMsg() -> loadingCount = $loadingCount, isLoading = $isLoading, msg = $message"
        )
    }

    @Synchronized
    fun showMessage(message: String?) {
        _toastMessage.value = message
        Log.d("BaseViewModel", "showMessage(): $message")
    }

    override fun onCleared() {
        super.onCleared()
        // make sure we never leave it "true" when VM dies
        loadingCount = 0
        _progress.postValue(false)
        Log.d("BaseViewModel", "onCleared() -> loadingCount reset to 0, progress=false")
    }
}

