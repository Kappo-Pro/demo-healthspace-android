package com.vitalflow.app.ui.home.intake

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.model.beam.PlanTypeBeam
import com.vitalflow.app.data.model.response.PlanResponse
import com.vitalflow.app.data.repository.AuthRepository
import com.vitalflow.app.data.repository.IntakeProcessRepository
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ChoosePlansViewModel  @Inject constructor(
    private val application: Application,
    private val repository: IntakeProcessRepository,
    private val authRepository: AuthRepository
) : BaseViewModel() {

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin

    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    init {
        hideProgress()
    }

    fun hitLogout() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { authRepository.logout() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        userPreferencesManager.clearLoginAndUserDetails()
                        _navigateToLogin.postValue(true)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }
        }

    }

}
