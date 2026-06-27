package com.newsapplication.ui

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.newsapplication.utils.SharedPrefsManager

class NewsApplication : Application() {

    lateinit var prefsManager: SharedPrefsManager

    override fun onCreate() {
        super.onCreate()
        prefsManager = SharedPrefsManager(this)
        applyTheme()
    }

    fun applyTheme() {
        if (prefsManager.isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}