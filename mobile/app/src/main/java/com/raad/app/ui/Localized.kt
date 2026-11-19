package com.raad.app.ui

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

// Shows the whole app in the chosen language ("" = the phone's language).
// Arabic switches the screens to right-to-left.
@Composable
fun LocalizedContent(language: String, content: @Composable () -> Unit) {
    val base = LocalContext.current
    val parentDirection = LocalLayoutDirection.current

    val localized: Context = remember(language, base) {
        if (language.isEmpty()) {
            base
        } else {
            val config = Configuration(base.resources.configuration)
            config.setLocale(Locale(language))
            val translated = base.createConfigurationContext(config).resources
            // A wrapper keeps the real activity for things like opening the dialer
            object : ContextWrapper(base) {
                override fun getResources(): Resources = translated
            }
        }
    }
    val direction = when (language) {
        "" -> parentDirection
        "ar" -> LayoutDirection.Rtl
        else -> LayoutDirection.Ltr
    }

    CompositionLocalProvider(
        LocalContext provides localized,
        LocalConfiguration provides localized.resources.configuration,
        LocalLayoutDirection provides direction
    ) {
        content()
    }
}
