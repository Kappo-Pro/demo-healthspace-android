package com.vitalflow.app.ui.home.omnirom.posture_summary

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.ICommonRepository
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.formatIsoToReadableDateTime
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class PostureSummaryViewModel @Inject constructor(
    private val application: Application,
    private val repository: ICommonRepository
) : BaseViewModel() {

    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    private var userId: String? = null

    private val _postureItems = MutableLiveData<List<PostureSummaryResponse.PostureDaum>>()
    val postureSessionsList: LiveData<List<PostureSummaryResponse.PostureDaum>> = _postureItems

    private val _showEmptyState = MutableLiveData<Boolean>()
    val showEmptyState: LiveData<Boolean> = _showEmptyState

    private val _isLoadingMore = MutableLiveData<Boolean>()
    val isLoadingMore: LiveData<Boolean> = _isLoadingMore

    private val _isLoadingData = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoadingData

    private var currentPage = 1
    private var isLastPage = false
    private val pageSize = 10

    init {
        viewModelScope.launch {
            val userDetailsString = userPreferencesManager.selectedUserDetailsFlow.firstOrNull()
            if (!userDetailsString.isNullOrEmpty()) {
                val userDetails = Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                userId = userDetails.id

                loadPostureData()
            } else {
                _showEmptyState.postValue(true)
            }
        }
    }

    fun loadPostureData(reset: Boolean = false) {
        if (userId == null) {
            hideProgress()
            _showEmptyState.postValue(true)
            return
        }

        if (reset) {
            currentPage = 1
            isLastPage = false
            _postureItems.value = emptyList()
        }

        if (_isLoadingData.value == true || isLastPage) return
        _isLoadingData.value = true

        if (currentPage > 1) {
            _isLoadingMore.postValue(true)
        } else {
            showProgress()
        }

        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.getPostureSessions(userId, pageSize, currentPage) }
            withContext(Dispatchers.Main) {
                _isLoadingData.value = false
                _isLoadingMore.postValue(false)

                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        val newData = response.data.data.map { posture ->
                            posture.copy(
                                createdAt = formatIsoToReadableDateTime(posture.createdAt)
                            )
                        }

                        isLastPage = response.data.pagination.isLastPage

                        val currentList = _postureItems.value ?: emptyList()
                        val updatedList = if (reset || currentPage == 1) newData else currentList + newData

                        _postureItems.postValue(updatedList)
                        _showEmptyState.postValue(updatedList.isEmpty())

                        if (!isLastPage && newData.isNotEmpty()) currentPage++
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                        if (currentPage == 1) {
                            _showEmptyState.postValue(true)
                        }
                    }
                }
            }
        }
    }

    fun loadNextPage() {
        if (_isLoadingData.value != true && !isLastPage) {
            loadPostureData()
        }
    }

    fun refreshData() {
        loadPostureData(true)
    }
}
