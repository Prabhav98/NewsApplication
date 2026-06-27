package com.newsapplication.utils

import android.content.Context
import android.content.SharedPreferences

class SharedPrefsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    var country: String
        get() = prefs.getString(Constants.PREF_COUNTRY, Constants.DEFAULT_COUNTRY)
            ?: Constants.DEFAULT_COUNTRY
        set(value) = prefs.edit().putString(Constants.PREF_COUNTRY, value).apply()

    var language: String
        get() = prefs.getString(Constants.PREF_LANGUAGE, Constants.DEFAULT_LANGUAGE)
            ?: Constants.DEFAULT_LANGUAGE
        set(value) = prefs.edit().putString(Constants.PREF_LANGUAGE, value).apply()

    var isDarkMode: Boolean
        get() = prefs.getBoolean(Constants.PREF_DARK_MODE, false)
        set(value) = prefs.edit().putBoolean(Constants.PREF_DARK_MODE, value).apply()
}