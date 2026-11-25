// The login session of this phone: the token and the user are saved in SharedPreferences
// (a small private storage of the app), so the user stays logged in after closing the app.
package com.raad.app.data

import android.content.Context
import com.google.gson.Gson

// Keeps the login token and the user on the phone, so the user stays logged in
// "object" means there is exactly one Session in the whole app, reachable from anywhere as Session.token
object Session {
    // The application context is needed to open SharedPreferences. It is set once by init().
    private lateinit var appContext: Context
    // The storage file of the session. MODE_PRIVATE: no other app can read it.
    private val prefs get() = appContext.getSharedPreferences("raad_session", Context.MODE_PRIVATE)

    // Called once when the app starts (MainActivity)
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    // The JWT token. Api.kt adds it to every request as "Authorization: Bearer <token>".
    var token: String?
        get() = prefs.getString("token", null)
        set(value) { prefs.edit().putString("token", value).apply() }

    // The user is saved as JSON text and read back into a User object
    var user: User?
        get() = prefs.getString("user", null)?.let { Gson().fromJson(it, User::class.java) }
        set(value) { prefs.edit().putString("user", value?.let { Gson().toJson(it) }).apply() }

    // Logout: forget the token and the user
    fun clear() {
        prefs.edit().clear().apply()
    }
}
