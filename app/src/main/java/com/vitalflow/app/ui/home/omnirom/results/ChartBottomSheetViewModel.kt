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
import com.vitalflow.app.data.model.response.ResultSum
import com.vitalflow.app.data.model.response.RomPatientResultSum
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.extractValueForExercise
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class ChartBottomSheetViewModel @Inject constructor(
    private val evaluationRepository: IOmniRomRepository,
    private val commonRepository: ICommonRepository
) : BaseViewModel() {

    private val _selectedDate = MutableLiveData<String>()
    val selectedDate: LiveData<String> = _selectedDate

    private val _overallScore = MutableLiveData<String>()
    val overallScore: LiveData<String> = _overallScore

    private val _chartData = MutableLiveData<List<Float>>()
    val chartData: LiveData<List<Float>> = _chartData

    private var currentRomSessionId: String? = null
    private var isFetching = false

    fun fetchRomSessionData(romSessionId: String) {
        if (currentRomSessionId == romSessionId) return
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
                                processChartData(daumSum)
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

    fun processChartData(daumSum: DaumSum) {
        try {
            daumSum.createdAt?.let { createdAt ->
                val formattedDate = formatDate(createdAt)
                _selectedDate.value = formattedDate
            }

            val ds = daumSum

            // Build list of pairs (result, parent)
            val allResultPairs: List<Pair<ResultSum, RomPatientResultSum>> = ds.romPatientResults
                ?.flatMap { parent ->
                    (parent.results ?: emptyList<ResultSum>()).map { result ->
                        Pair(
                            result,
                            parent
                        )
                    }
                } ?: emptyList()

            Log.d("ChartBottomSheetVM", "Total patient result pairs: ${allResultPairs.size}")

            val programExercises = ds.romProgram?.exercises ?: emptyList()
            Log.d("ChartBottomSheetVM", "Program exercises: ${programExercises.size}")

            val calculatedScores = calculateAverageScoresByJointAndSide(daumSum)

            _overallScore.value = calculateAverageScore(daumSum).toString()

            if (calculatedScores.isNotEmpty()) {
                _chartData.value = calculatedScores
            } else {
                Log.w("ChartBottomSheetVM", "No valid data to display")
                // Fallback test data
                _chartData.value = listOf(75f, 60f, 85f, 70f, 90f)
                _overallScore.value = "76"
            }
        } catch (e: Exception) {
            Log.e("ChartBottomSheetVM", "processChartData error", e)
            _chartData.value = listOf(75f, 60f, 85f, 70f, 90f)
            _overallScore.value = "76"
        }
    }

    fun calculateAverageScore(sessionData: DaumSum?): Int {
        if (sessionData == null) return 0

        var totalScore = 0
        var totalResultsLength = 0

        sessionData.romPatientResults?.forEach { item ->
            val itemScore = item.results?.sumOf { result ->
                // Pass parent item to calculateScore
                kotlin.math.round(calculateScore(result, item)).toInt()
            }
            itemScore?.let { totalScore += it }
            item.results?.size?.let { totalResultsLength += it }
        }

        if (totalResultsLength == 0) return 0

        return kotlin.math.round(totalScore.toFloat() / totalResultsLength).roundToInt()
    }

    private fun calculateAverageScoresByJointAndSide(selectedRom: DaumSum): List<Float> {

        val joints = mutableMapOf<String, Pair<Float, Int>>()

        selectedRom.romPatientResults?.forEach { item ->
            item.results?.forEach { data ->

                val measure = data.romProgramExercise?.strapiOmniRomExercise?.name
                    ?: "No Title"

                // Pass parent item to calculateScore
                val score = calculateScore(data, item)

                val (total, count) = joints[measure] ?: (0f to 0)
                joints[measure] = (total + score) to (count + 1)
            }
        }

        return joints.map { (_, pair) ->
            val (total, count) = pair
            (total / count)
        }
    }


    private fun calculateScore(
        result: ResultSum?,
        parent: RomPatientResultSum?
    ): Float {
        if (result == null) return 0f

        val rawValue = extractValueForExercise(
            parent, result.mobilityMapper, result.value
        )

        val valueF = rawValue
            ?.takeIf { it.isFinite() }
            ?.toFloat()
            ?: 0f

        val normalF = result.normal
            ?.toFloat()
            ?.takeIf { it.isFinite() && it > 0f }
            ?: 0f

        val percentage = when {
            valueF == -1f -> 0f
            normalF == 0f -> (100f - valueF).coerceAtLeast(0f)
            valueF >= normalF -> 100f
            else -> (valueF / normalF) * 100f
        }

        return percentage
            .takeIf { it.isFinite() }
            ?.let { String.format(Locale.ENGLISH, "%.2f", it).toFloat() }
            ?: 0f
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
            try {
                val inputFormat2 = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                val outputFormat = SimpleDateFormat("MMMM d, yyyy, hh:mm a", Locale.getDefault())
                val date = inputFormat2.parse(dateString)
                date?.let { outputFormat.format(it) } ?: dateString
            } catch (e2: Exception) {
                dateString
            }
        }
    }
}

