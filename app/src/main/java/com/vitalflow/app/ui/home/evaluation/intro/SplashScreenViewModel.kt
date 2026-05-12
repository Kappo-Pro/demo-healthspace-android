package com.vitalflow.app.ui.home.evaluation.intro

import android.app.Application
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.domain_repository.IAuthRepository
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashScreenViewModel @Inject constructor (
    private val application: Application,
    private val repository: IAuthRepository
) : BaseViewModel() {
    val userPreferencesManager = (application as MyApplication).userPreferencesManager
  val isSplashScreenShown = MutableLiveData<Boolean>()
    init {

        viewModelScope.launch {
          //  isWelcomeShown = userPreferencesManager.getIsWelcomeShown()
            Log.d("welcome Screen","data ${userPreferencesManager.getIsWelcomeShown()}")
            isSplashScreenShown.postValue(userPreferencesManager.getIsWelcomeShown())
            }
    }

    val splashImages = listOf(
        R.drawable.third,
        R.drawable.splash_image_2,
        R.drawable.first_splash,
        R.drawable.splash_image_4
    )

    val splashTexts = listOf(
        R.string.image_scroller_text1,
        R.string.image_scroller_text2,
        R.string.image_scroller_text3,
        R.string.image_scroller_text4
    )

    val splashLogos = listOf(
        R.drawable.letsmove_logo,
        R.drawable.logo_posture,
        R.drawable.omni_logo,
        R.drawable.omni_logo
    )
    val splashHeadlines = listOf(
        R.string.head_1,
        R.string.head_2,
        R.string.head_3,
        R.string.head_4
    )

    fun markSplashScreenShown() {
        viewModelScope.launch {
            userPreferencesManager.isWelcomeShown(true)
        }
    }


}

