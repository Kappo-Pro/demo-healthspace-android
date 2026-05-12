package com.vitalflow.app.ui.home.omnirom.rom_menu

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExerciseListViewModel  @Inject constructor(
    private val application : Application,
) : BaseViewModel() {

    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    private var _sortedExercises = mutableListOf<ProgramResponse.Exercise>()
    val sortedExercises: List<ProgramResponse.Exercise> get() = _sortedExercises

    private val _exercisesLiveData = MutableLiveData<List<ProgramResponse.Exercise>>()
    val exercisesLiveData: LiveData<List<ProgramResponse.Exercise>> get() = _exercisesLiveData

    private val _moveToProgram = MutableLiveData<Boolean?>(null)
    val moveToProgram: LiveData<Boolean?> = _moveToProgram

    val _previoudData = MutableLiveData<String?>()
    val previoudData: LiveData<String?> = _previoudData



    fun initData() {
        hideProgress()
        viewModelScope.launch {
            // A flow to get the currently selected exercise.
            val selectedExerciseFlow = userPreferencesManager.selectedRomProgramInExecFlow
                .map { json ->
                    if (json.isNullOrEmpty()) null
                    else Gson().fromJson(json, ProgramResponse.Exercise::class.java)
                }
                .distinctUntilChanged { old, new -> (old?.id ?: "") == (new?.id ?: "") }

            // A flow to get the list of completed exercise IDs.
            val completedExercisesFlow = userPreferencesManager.completedRomExerciseFlow
                .map { json ->
                    if (json.isNullOrEmpty()) emptyList()
                    else {
                        val type = object : TypeToken<List<String>>() {}.type
                        Gson().fromJson<List<String>>(json, type) ?: emptyList()
                    }
                }
                .distinctUntilChanged()

            // A flow to get the list of all exercises.
            val allExercisesFlow = userPreferencesManager.selectedProgramDetailsFlow
                .map { json ->
                    if (json.isNullOrEmpty()) emptyList()
                    else {
                        val type = object : TypeToken<List<ProgramResponse.Exercise>>() {}.type
                        Gson().fromJson<List<ProgramResponse.Exercise>>(json, type) ?: emptyList()
                    }
                }
                .distinctUntilChanged()

            // Combine all three flows. A new value will be emitted whenever any of them changes.
            combine(
                selectedExerciseFlow,
                completedExercisesFlow,
                allExercisesFlow
            ) { selectedExercise, completedList, allExercises ->
                // Create a new list to avoid modifying the original list.
                val updatedList = allExercises.map { exercise ->

                    exercise.copy(
                        selectedExercise = (exercise.id ?: "") == (selectedExercise?.id ?: ""),
                        isExercisePerformed = completedList.contains(exercise.id)
                    )
                }
                updatedList
            }.collectLatest { finalSortedList ->

                _sortedExercises.clear()
                _sortedExercises.addAll(finalSortedList)
                _exercisesLiveData.postValue(_sortedExercises)
            }
        }
    }

    fun saveSelectedExercise(item: ProgramResponse.Exercise) {
        viewModelScope.launch {
            item.selectedExercise = true
            userPreferencesManager.saveSelectedProgramROM(item)
            _moveToProgram.postValue(true)
        }
    }
    fun resetMoveToProgram() {
        _moveToProgram.postValue(null)
    }

    fun  getCameraNavPrgoramData() {

        viewModelScope.launch {

            val data =  userPreferencesManager.getOmniROmCameraNavigation()
            _previoudData.postValue(data)
        }

    }
}
