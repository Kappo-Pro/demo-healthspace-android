package com.vitalflow.app.ui.home.omnirom.rom_menu

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TutorialViewModel  @Inject constructor(
    private val application : Application,
) : BaseViewModel() {

    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    private var _sortedExercises = mutableListOf<ProgramResponse.Exercise>()
    val sortedExercises: List<ProgramResponse.Exercise> get() = _sortedExercises

    private val _videoUrl = MutableLiveData<String>()
    val videoUrl: LiveData<String> get() = _videoUrl

    init {




    }
    fun initData(){
        viewModelScope.launch {
            val program =  userPreferencesManager.selectedRomProgramInExecFlow
                .map { json -> Gson().fromJson(json, ProgramResponse.Exercise::class.java) }
                .distinctUntilChanged { old, new ->
                    (old.id ?: -1) == (new.id ?: -1)
                }
                .first()
            _videoUrl.postValue(program?.portraitVideo?.url)
        }
    }


}
