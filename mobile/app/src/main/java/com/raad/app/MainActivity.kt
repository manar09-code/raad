// Entry point of the Android app. Android starts this activity when the user opens Ra'ad.
package com.raad.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.raad.app.data.AppSettings
import com.raad.app.data.Session
import com.raad.app.ui.RaadApp

// The only activity of the app: it loads the saved session and settings, then shows the Compose UI
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw behind the status bar and the navigation bar, so the background color covers the whole screen
        enableEdgeToEdge()
        Session.init(this)
        AppSettings.init(this)
        setContent { RaadApp() }
    }
}
