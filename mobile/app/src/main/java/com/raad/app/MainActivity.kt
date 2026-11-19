package com.raad.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.raad.app.data.AppSettings
import com.raad.app.data.Session
import com.raad.app.ui.RaadApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Session.init(this)
        AppSettings.init(this)
        setContent { RaadApp() }
    }
}
