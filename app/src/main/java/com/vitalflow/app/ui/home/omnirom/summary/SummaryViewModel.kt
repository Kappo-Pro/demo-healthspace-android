package com.vitalflow.app.ui.home.omnirom.summary

import android.app.Application
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IOmniRomRepository
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SummaryViewModel @Inject constructor(
    private val application: Application,
    private val repository: IOmniRomRepository
) : BaseViewModel() {

    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    private var userId: String? = null

    private val _exerciseList = MutableLiveData<OmniRomExerciseResponse>()
    val exerciseList: LiveData<OmniRomExerciseResponse> = _exerciseList

    private val _showEmptyState = MutableLiveData<Boolean>()
    val showEmptyState: LiveData<Boolean> = _showEmptyState

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // Add pagination variables
    var currentPage = 1
    private var isLastPage = false
    private var isLoadingMore = false
    private val pageSize = 10

    init {
        viewModelScope.launch {
            userPreferencesManager.selectedUserDetailsFlow.distinctUntilChanged().collectLatest { userDetailsString ->
                val userDetails = Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                userId = userDetails?.id
                // Reset pagination and fetch first page
                resetPagination()
                fetchExercises()
            }
        }
    }

    fun resetPagination() {
        currentPage = 1
        isLastPage = false
    }

    fun fetchExercises() {
        if (isLoadingMore) return

        viewModelScope.launch {
            _isLoading.value = true
            if (userId.isNullOrEmpty()) {
                _showEmptyState.value = true
                _isLoading.value = false
                return@launch
            }

            isLoadingMore = true
            CoroutineScope(Dispatchers.IO).launch {
                val response = makeApiCall {
                    repository.getOmniRomExercises(userId, pageSize, currentPage)
                }

                withContext(Dispatchers.Main) {
                    isLoadingMore = false
                    _isLoading.value = false

                    when (response) {
                        is ApiResponse.Success -> {
                            if (response.data?.data.isNullOrEmpty()) {
                                if (currentPage == 1) {
                                    _showEmptyState.value = true
                                }
                                isLastPage = true
                            } else {
                                _exerciseList.value = response.data
                                _showEmptyState.value = false

                                // Check if this is the last page
                                if (response.data?.data?.size ?: 0 < pageSize) {
                                    isLastPage = true
                                }

                                // Increment page for next load
                                currentPage++
                            }
                        }
                        is ApiResponse.Error -> {
                            if (currentPage == 1) {
                                _showEmptyState.value = true
                            }
                            Log.e("SummaryViewModel", "Error fetching exercises: ${response.message}")
                        }
                    }
                }
            }
        }
    }

    // Add method to load next page
    fun loadNextPage() {
        if (!isLastPage && !isLoadingMore) {
            fetchExercises()
        }
    }
}
