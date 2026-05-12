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
import com.vitalflow.app.data.model.response.RomResultSum
import com.vitalflow.app.data.model.response.StrapiOmniRomExerciseSum
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class OmniRomResultsViewModel @Inject constructor(
    private val evaluationRepository: IOmniRomRepository,
    private val commonRepository: ICommonRepository
) : BaseViewModel() {
    private val _exercises = MutableLiveData<List<ExerciseSum>>()
    val exercises: LiveData<List<ExerciseSum>> = _exercises

    private val _romSessionData = MutableLiveData<DaumSum?>()
    val romSessionData: LiveData<DaumSum?> = _romSessionData

    fun fetchRomSessionData(romSessionId: String) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { commonRepository.getOmniRomSelectedSession(romSessionId) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        _romSessionData.postValue(response.data)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun processSessionData(daumSum: DaumSum) {
        showProgress()

        val allPatientResults = daumSum.romPatientResults?.flatMap { patientResult ->
            patientResult.results ?: emptyList()
        } ?: emptyList()

        daumSum.romPatientResults?.forEachIndexed { index, patientResult ->
            patientResult.results?.forEach { result ->
                Log.d("OmniRomResultsVM", "  - Result ID: ${result.id}, Exercise ID: ${result.romProgramExerciseId}")
                Log.d("OmniRomResultsVM", "  - Result romProgramExercise name: ${result.romProgramExercise?.strapiOmniRomExercise?.name}")
            }
        }

        val exercises = daumSum.romProgram?.exercises?.mapNotNull { exercise ->
            val exerciseId = exercise.id ?: return@mapNotNull null

            val matchingResults = allPatientResults.filter { result ->
                result.romProgramExerciseId == exerciseId
            }

            val exerciseName = exercise.strapiOmniRomExercise?.name
                ?: matchingResults.firstOrNull()?.romProgramExercise?.strapiOmniRomExercise?.name
                ?: "Unknown Exercise"

            if (matchingResults.isNotEmpty()) {
                val romResults = matchingResults.map { result ->
                    RomResultSum(
                        id = result.id,
                        outOfRange = result.outOfRange,
                        value = result.value,
                        normal = result.normal,
                        wfl = result.wfl,
                        min = result.min?.toInt() ?: 0,
                        max = result.max?.toInt() ?: 0,
                        createdAt = result.createdAt,
                        updatedAt = result.updatedAt,
                        romProgramExerciseId = result.romProgramExerciseId,
                        romPatientResultId = result.romPatientResultId,
                        score = result.score,
                        mobilityMapper = result.mobilityMapper
                    )
                }

                val updatedStrapiExercise = exercise.strapiOmniRomExercise?.copy(
                    name = exerciseName
                ) ?: matchingResults.firstOrNull()?.romProgramExercise?.strapiOmniRomExercise?.let {
                    StrapiOmniRomExerciseSum(
                        id = it.id,
                        name = it.name,
                        description = it.description,
                        order = it.order,
                        function = it.function,
                        bodySideTitle = it.bodySideTitle,
                        movementTitle = it.movementTitle
                    )
                }

                exercise.copy(
                    romResults = romResults,
                    strapiOmniRomExercise = updatedStrapiExercise
                )
            } else {

                val updatedStrapiExercise = exercise.strapiOmniRomExercise?.copy(
                    name = exerciseName
                ) ?: if (exerciseName != "Unknown Exercise") {
                    StrapiOmniRomExerciseSum(name = exerciseName)
                } else {
                    exercise.strapiOmniRomExercise
                }

                exercise.copy(
                    romResults = emptyList(),
                    strapiOmniRomExercise = updatedStrapiExercise
                )
            }
        } ?: emptyList()

        _exercises.value = exercises
        hideProgress()
    }
}
