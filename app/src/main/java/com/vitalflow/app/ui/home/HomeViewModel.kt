package com.vitalflow.app.ui.home

import android.app.Application
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.data.repository.AuthRepository
import com.vitalflow.app.databinding.BottomsheetChooseCameraBinding
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.BottomSheetUtils
import com.vitalflow.app.utils.Constants.ADMIN
import com.vitalflow.app.utils.Constants.HOME
import com.vitalflow.app.utils.Constants.SUPER_ADMIN
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class HomeViewModel  @Inject constructor(
    private val application: Application,
    private val repository: AuthRepository
) : BaseViewModel() {

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin

    private val _userFullName = MutableLiveData<String>()
    val userFullName: LiveData<String> = _userFullName

   private  val _navigateToUserAdmin = MutableLiveData<Boolean>()
    val navigateToUserAdmin: LiveData<Boolean> = _navigateToUserAdmin

     val isAdminUser = MutableLiveData<Boolean>()


    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    val userResponse = MutableLiveData<SelectedUserDetails?>()

    val firstLetter: LiveData<String> = MutableLiveData<String>().apply {
        userResponse.observeForever { user ->
            value = user?.data?.fullName?.firstOrNull()?.toString()?.uppercase() ?: ""
        }
    }

    private  val _navigateToPostureAnalysis = MutableLiveData<Boolean>()
    val navigateToPostureAnalysis: LiveData<Boolean> = _navigateToPostureAnalysis

    init {
        viewModelScope.launch {
            combine(
                userPreferencesManager.userDetailsFlow.distinctUntilChanged(),
                userPreferencesManager.selectedUserDetailsFlow.distinctUntilChanged()
            ) { userDetailsString, selectedUserDetailsString ->
                Pair(userDetailsString, selectedUserDetailsString)
            }.collectLatest { (userDetailsString, selectedUserDetailsString) ->

                val userDetails = Gson().fromJson(userDetailsString, UserResponse::class.java)

                val selectedUserDetails = Gson().fromJson(selectedUserDetailsString, SelectedUserDetails::class.java)
                userResponse.postValue(selectedUserDetails)


                val role = userDetails?.data?.role
                Log.d("userdetails","userdetails ${selectedUserDetails} ${role}")
                val isSelectedUserNull = selectedUserDetailsString.isNullOrEmpty()
                if (role == ADMIN || role == SUPER_ADMIN) {
                    isAdminUser.postValue(true)
                }
                if ((role == ADMIN || role == SUPER_ADMIN) && isSelectedUserNull) {
                    _navigateToUserAdmin.postValue(true)
                }

                val fullName = when {
                    !selectedUserDetails?.data?.firstName.isNullOrBlank() || !selectedUserDetails?.data?.lastName.isNullOrBlank() -> {
                        selectedUserDetails?.data?.firstName + " " + selectedUserDetails?.data?.lastName
                    }
                    !selectedUserDetails?.data?.fullName.isNullOrBlank() -> selectedUserDetails?.data?.fullName
                    else -> "Unknown User"
                }
                _userFullName.postValue(fullName ?: "")
            }
        }


    }


    fun hitLogout() {
        showProgress()

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val response = makeApiCall { repository.logout() }
                if (response is ApiResponse.Success) {
                    userPreferencesManager.clearLoginAndUserDetails()
                }
                response
            }

            when (result) {
                is ApiResponse.Success -> {
                    hideProgress()
                    _navigateToLogin.value = true
                }
                is ApiResponse.Error -> hideProgressAndShowMsg(result.message)
            }
        }
    }



    fun showChooseCameraPostureAnalysisBottomSheet(context: Context) {
        val dialog = BottomSheetDialog(context)
        val popupBinding = BottomsheetChooseCameraBinding.inflate(LayoutInflater.from(context))

        fun saveDataandStartSession(isFrontCam : Boolean){
            viewModelScope.launch {
                userPreferencesManager.saveCameraType(isFrontCam)
                dialog.dismiss()
                _navigateToPostureAnalysis.postValue(true)
            }
        }
        popupBinding.tvFront.setOnClickListener {
            saveDataandStartSession(true)
        }

        popupBinding.tvBack.setOnClickListener {
            saveDataandStartSession(false)

        }

        dialog.setContentView(popupBinding.root)
        BottomSheetUtils.expand(dialog)
        dialog.show()
    }



    fun saveOmniROmNavDetails() {
        viewModelScope.launch {
            userPreferencesManager.saveOmniRomFirstNavigation(HOME)
        }

    }

    fun saveLetsmoveNavDetails() {
        viewModelScope.launch {
            userPreferencesManager.saveLetsMoveFirstNavigation(HOME)
        }

    }

    fun resetSelectUserNavigation() {
        _navigateToUserAdmin.postValue(false)
    }
    fun navigateToSelectUser(){
        _navigateToUserAdmin.postValue(true)
    }

    fun resetPostureAnalysis(){
        _navigateToPostureAnalysis.postValue(false)
    }

}
