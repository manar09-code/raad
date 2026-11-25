// Preferences of this phone (language and light/dark theme), saved in SharedPreferences.
// Unlike Session, they are kept when the user logs out.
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

    // "" means follow the phone; otherwise "light" or "dark".
    // It is a Compose state, so the whole app redraws as soon as it changes.
    var theme: String by mutableStateOf("")
        private set

    fun init(context: Context) {
        appContext = context.applicationContext
        language = prefs.getString("language", "") ?: ""
        theme = prefs.getString("theme", "") ?: ""
    }

    // Changes the language at once (RaadApp reads it and redraws everything) and saves it
    fun chooseLanguage(code: String) {
        language = code
        prefs.edit().putString("language", code).apply()
    }

    // Changes the theme at once and saves it
    fun chooseTheme(value: String) {
        theme = value
        prefs.edit().putString("theme", value).apply()
    }
}
