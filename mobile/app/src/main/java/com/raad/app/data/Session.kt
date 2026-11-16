package com.raad.app.data

import android.content.Context
import com.google.gson.Gson

// Keeps the login token and the user on the phone, so the user stays logged in
object Session {
    private lateinit var appContext: Context
    private val prefs get() = appContext.getSharedPreferences("raad_session", Context.MODE_PRIVATE)

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    var token: String?
        get() = prefs.getString("token", null)
        set(value) { prefs.edit().putString("token", value).apply() }

    var user: User?
        get() = prefs.getString("user", null)?.let { Gson().fromJson(it, User::class.java) }
        set(value) { prefs.edit().putString("user", value?.let { Gson().toJson(it) }).apply() }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
