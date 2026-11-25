// Loading of the dish and restaurant photos. The photos are files of the web folder served by the API,
// so the phone downloads them from the API (library Coil) and shows an emoji tile if there is none.
package com.raad.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.raad.app.data.Api

// The API sends paths like /images/dishes/tajine.jpg. They are completed with the address of the API.
fun fullImageUrl(path: String?): String? {
    if (path.isNullOrBlank()) return null
    if (path.startsWith("http")) return path
    return Api.BASE_URL.trimEnd('/') + path
}

// A colored tile with an emoji, shown while an image loads or when there is no image
@Composable
fun ImagePlaceholder(emoji: String, modifier: Modifier = Modifier.fillMaxSize()) {
    Box(modifier.background(Color(0xFFFFE9A8)), contentAlignment = Alignment.Center) {
        Text(emoji, fontSize = 32.sp)
    }
}

// An image loaded from the API, cropped to fill its box, with the emoji tile as a fallback
@Composable
fun RemoteImage(path: String?, emoji: String, modifier: Modifier = Modifier) {
    val url = fullImageUrl(path)
    if (url == null) {
        ImagePlaceholder(emoji, modifier)
        return
    }
    // Coil downloads the image in the background and caches it
    SubcomposeAsyncImage(
        model = url,
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Crop,
        loading = { ImagePlaceholder(emoji) },
        error = { ImagePlaceholder(emoji) }
    )
}

// Chooses an emoji for a dish from its name, then from its category
fun dishEmoji(name: String, category: String?): String {
    val n = name.lowercase()
    return when {
        "pizza" in n -> "🍕"
        "burger" in n -> "🍔"
        "frites" in n -> "🍟"
        "brik" in n -> "🥟"
        "salade" in n -> "🥗"
        "jus" in n || "limonade" in n || "milkshake" in n -> "🥤"
        "thé" in n || "capucin" in n || "cappuccino" in n -> "☕"
        "tiramisu" in n || "baklawa" in n || "makroudh" in n || "bambalouni" in n || "assida" in n -> "🍰"
        "couscous" in n -> "🍲"
        "grill" in n || "brochette" in n || "kefta" in n -> "🍢"
        else -> when (category?.lowercase()) {
            "dessert" -> "🍰"
            "boisson" -> "🥤"
            "entrée", "entree" -> "🥗"
            else -> "🍽"
        }
    }
}
