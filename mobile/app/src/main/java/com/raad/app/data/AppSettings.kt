package com.raad.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Settings of this phone. They are kept when the user logs out.
object AppSettings {
    private lateinit var appContext: Context
    private val prefs get() = appContext.getSharedPreferences("raad_settings", Context.MODE_PRIVATE)

    // "" means the language of the phone; otherwise "fr", "en" or "ar"
    var language: String by mutableStateOf("")
        private set

    fun init(context: Context) {
        appContext = context.applicationContext
        language = prefs.getString("language", "") ?: ""
    }

    fun chooseLanguage(code: String) {
        language = code
        prefs.edit().putString("language", code).apply()
    }
}

