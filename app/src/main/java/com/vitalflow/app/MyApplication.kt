package com.vitalflow.app

import android.app.Application
import com.vitalflow.app.data.datastore.UserPreferencesManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApplication : Application() {

    lateinit var userPreferencesManager: UserPreferencesManager
        private set

    override fun onCreate() {
        super.onCreate()
        userPreferencesManager = UserPreferencesManager(this)
    }
}

