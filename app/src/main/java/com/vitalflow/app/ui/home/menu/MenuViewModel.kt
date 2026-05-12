package com.vitalflow.app.ui.home.menu

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.BuildConfig
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.data.repository.AuthRepository
import com.vitalflow.app.data.repository.CommonRepository
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.Constants.ADMIN
import com.vitalflow.app.utils.Constants.MENU
import com.vitalflow.app.utils.Constants.SUPER_ADMIN
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MenuViewModel  @Inject constructor(
    private val application: Application,
    private val repository: AuthRepository,
    private val commonRepository: CommonRepository
) : BaseViewModel() {

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin
    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var userResponse = UserResponse()

    private val _buildName = MutableLiveData<String>()
    val buildName : LiveData<String> = _buildName

    private val _menuItems = MutableLiveData<List<MenuItem>>()
    val menuItems: LiveData<List<MenuItem>> get() = _menuItems

    init {
        viewModelScope.launch {
            val userDetailsString = userPreferencesManager.userDetailsFlow.firstOrNull()
            if (!userDetailsString.isNullOrEmpty()) {
                val userDetails = Gson().fromJson(userDetailsString, UserResponse::class.java)
                userResponse = userDetails
                _menuItems.postValue(generateMenuList()) // call only after loading userResponse
            }
        }
    }

    fun generateMenuList(): List<MenuItem> {
        val items = mutableListOf<MenuItem>(
            MenuItem.Header("Home"),
            MenuItem.Child("Home", R.drawable.ic_home_line),
            MenuItem.Header("Activity"),
            MenuItem.Child("Activity Stream", R.drawable.icon__1_),
            MenuItem.Header("Evaluation"),
            MenuItem.Child("Start Virtual Evaluation", R.drawable.ic_clipboard_check),
            MenuItem.Child("Evaluation Results", R.drawable.ic_list),
            MenuItem.Header("OmniROM"),
            MenuItem.Child("Start Scan", R.drawable.ic_compass),
            MenuItem.Child("OmniROM Summary", R.drawable.ic_bar_line_chart),
          //  MenuItem.Child("OmniROM Captures", R.drawable.ic_gallery),
            MenuItem.Child("Posture Summary", R.drawable.ic_list),
            //MenuItem.Child("Posture Captures", R.drawable.ic_gallery),
            MenuItem.Header("Let's Move"),
            MenuItem.Child("Program List", R.drawable.ic_plus_square),
            MenuItem.Child("Program Summary ", R.drawable.ic_list),
            MenuItem.Header("Surveys"),
            MenuItem.Child("List Surveys", R.drawable.ic_list),
            MenuItem.Child("Survey Summary", R.drawable.ic_file_plus),
            MenuItem.Header("Setting")
        )

        val role = userResponse.data?.role
        if (role == ADMIN || role == SUPER_ADMIN) {

            items.add(MenuItem.Child("Select User", R.drawable.img_delete_account2))
        }
        else{
            items.add(MenuItem.Child("Account Delete", R.drawable.img_delete_account2))
        }


        items.add(MenuItem.Child("Logout", R.drawable.logout_svgrepo_com))
        items.add(MenuItem.Child("Themes", R.drawable.theme_icon))

        val versionName = "App Version: ${BuildConfig.VERSION_NAME}"

        _buildName.postValue(versionName)

        return items
    }


    fun hitLogout() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { repository.logout() }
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

    fun hitDeleteLogout() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { commonRepository.deleteAccount(userResponse.id) }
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

    fun saveOmniROmNavDetails() {
        viewModelScope.launch {
            userPreferencesManager.saveOmniRomFirstNavigation(MENU)
        }

    }

    fun saveLetsmoveNavDetails() {
        viewModelScope.launch {
            userPreferencesManager.saveLetsMoveFirstNavigation(MENU)
        }

    }

}
sealed class MenuItem {
    data class Header(val title: String) : MenuItem()
    data class Child(val name: String, val image : Int) : MenuItem()
}
