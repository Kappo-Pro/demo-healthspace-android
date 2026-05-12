package com.vitalflow.app.ui.home.omnirom.screenshot

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.data.model.response.RomPatientResultSum
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ScreenshotViewModel @Inject constructor() : BaseViewModel() {
    private val _romPatientResults = MutableLiveData<List<RomPatientResultSum>>()
    val romPatientResults: LiveData<List<RomPatientResultSum>> = _romPatientResults

    private val _showEmptyState = MutableLiveData<Boolean>()
    val showEmptyState: LiveData<Boolean> = _showEmptyState

    private var currentDaumSum: DaumSum? = null

    fun loadResults(daumSum: DaumSum?) {
        showProgress()
        daumSum?.let {
            // Store for future reference
            currentDaumSum = it

            val results = enhanceResultData(it)
            _romPatientResults.value = results
            _showEmptyState.value = results.isEmpty()

        } ?: run {
            _romPatientResults.value = emptyList()
            _showEmptyState.value = true
        }
        hideProgress()
    }

    private fun enhanceResultData(daumSum: DaumSum): List<RomPatientResultSum> {
        val results = daumSum.romPatientResults ?: return emptyList()

        // Filter out results with null screenshots for debugging
        val withScreenshots = results.filter { !it.screenshot.isNullOrEmpty() }
        val withoutScreenshots = results.filter { it.screenshot.isNullOrEmpty() }

        Log.d("ScreenshotViewModel", "Total results: ${results.size}")
        Log.d("ScreenshotViewModel", "Results with screenshots: ${withScreenshots.size}")
        Log.d("ScreenshotViewModel", "Results without screenshots: ${withoutScreenshots.size}")

        // Map exercise IDs to exercise names for better titles
        val exerciseTitleMap = mutableMapOf<String, String>()

        daumSum.romProgram?.exercises?.forEach { exercise ->
            val exerciseName = exercise.strapiOmniRomExercise?.name
            if (!exerciseName.isNullOrEmpty()) {
                exercise.id?.let { id ->
                    exerciseTitleMap[id] = exerciseName
                }
            }
        }

        // Look for screenshots in related data structures if missing
        return results.map { result ->
            // Check if screenshot is missing
            if (result.screenshot.isNullOrEmpty()) {
                // Try to find related exercise
                val exerciseId = result.results?.firstOrNull()?.romProgramExerciseId
                val programExercise = daumSum.romProgram?.exercises?.find { it.id == exerciseId }

                // See if we can find an image URL in the related exercise
                val possibleScreenshot = programExercise?.strapiOmniRomExercise?.image?.url

                if (!possibleScreenshot.isNullOrEmpty()) {
                    Log.d("ScreenshotViewModel", "Found alternative image for ${result.id}")
                    result.copy(
                        screenshot = possibleScreenshot,
                        title = result.title ?: exerciseId?.let { exerciseTitleMap[it] } ?: "Untitled Exercise"
                    )
                } else {
                    // Still assign title even if no screenshot found
                    result.copy(
                        title = result.title ?: exerciseId?.let { exerciseTitleMap[it] } ?: "Untitled Exercise"
                    )
                }
            } else {
                // If screenshot exists, just ensure title is present
                if (!result.title.isNullOrEmpty()) {
                    result
                } else {
                    val exerciseId = result.results?.firstOrNull()?.romProgramExerciseId
                    val title = exerciseId?.let { exerciseTitleMap[it] } ?: "Untitled Exercise"
                    result.copy(title = title)
                }
            }
        }
    }
}
