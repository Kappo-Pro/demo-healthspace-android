package com.vitalflow.app.ui.home.omnirom.results

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.ICommonRepository
import com.vitalflow.app.data.domain_repository.IOmniRomRepository
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.data.model.response.ExerciseSum
import com.vitalflow.app.data.model.response.ResultSum
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class MobilityViewModel @Inject constructor(
    private val evaluationRepository: IOmniRomRepository,
    private val commonRepository: ICommonRepository
) : BaseViewModel() {

    private val _daumSum = MutableLiveData<DaumSum?>()
    val daumSum: LiveData<DaumSum?> = _daumSum

    private val _selectedDate = MutableLiveData<String>()
    val selectedDate: LiveData<String> = _selectedDate

    private val _resultsTitle = MutableLiveData<String>()
    val resultsTitle: LiveData<String> = _resultsTitle

    private var currentRomSessionId: String? = null
    private var isFetching = false


    init {
        _resultsTitle.value = "Results"
    }

    fun fetchRomSessionData(romSessionId: String) {
        if (currentRomSessionId == romSessionId && _daumSum.value != null) return
        if (isFetching) return

        currentRomSessionId = romSessionId
        isFetching = true
        showProgress()

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = makeApiCall {
                    commonRepository.getOmniRomSelectedSession(romSessionId)
                }
                withContext(Dispatchers.Main) {
                    when (response) {
                        is ApiResponse.Success -> {
                            response.data?.let { daumSum ->
                                _daumSum.value = daumSum
                                daumSum.createdAt?.let { createdAt ->
                                    _selectedDate.value = formatDate(createdAt)
                                }
                                hideProgress()
                            } ?: run {
                                hideProgressAndShowMsg("No data found for this session")
                            }
                        }
                        is ApiResponse.Error -> {
                            hideProgressAndShowMsg(response.message)
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    hideProgressAndShowMsg("Error fetching data: ${e.message}")
                }
            } finally {
                isFetching = false
                hideProgress()
            }
        }
    }

    fun setDaumSum(daumSum: DaumSum) {
        _daumSum.value = daumSum
        daumSum.createdAt?.let { createdAt ->
            val formattedDate = formatDate(createdAt)
            _selectedDate.value = formattedDate
            Log.d("MobilityViewModel", "Set date: $formattedDate")
        }
        Log.d("MobilityViewModel", "DaumSum set manually")
    }

    private fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")

            val outputFormat = SimpleDateFormat("MMMM d, yyyy, hh:mm a", Locale.getDefault())
            outputFormat.timeZone = TimeZone.getDefault()

            val date = inputFormat.parse(dateString)
            date?.let { outputFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            Log.e("MobilityViewModel", "Error formatting date: $dateString", e)
            try {
                val inputFormat2 = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                val outputFormat = SimpleDateFormat("MMMM d, yyyy, hh:mm a", Locale.getDefault())
                val date = inputFormat2.parse(dateString)
                date?.let { outputFormat.format(it) } ?: dateString
            } catch (e2: Exception) {
                Log.e("MobilityViewModel", "Error with alternative date format", e2)
                dateString
            }
        }
    }

}
