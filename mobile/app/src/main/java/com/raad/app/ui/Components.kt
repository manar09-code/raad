package com.raad.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raad.app.R
import java.util.Locale

// Formats an amount with 3 decimals and the currency of the current language
@Composable
fun money(value: Double): String =
    String.format(Locale.US, "%.3f", value) + " " + stringResource(R.string.currency)

// Open / closed label of a restaurant
@Composable
fun StatusBadge(isOpen: Boolean) {
    val background = if (isOpen) Color(0xFFD5F0E2) else Color(0xFFF6D9D5)
    val textColor = if (isOpen) Color(0xFF1E8E5A) else Color(0xFFC0392B)
    Text(
        text = stringResource(if (isOpen) R.string.open else R.string.closed),
        color = textColor,
        fontSize = 12.sp,
        modifier = Modifier
            .background(background, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

// Small round-ish "+" and "-" buttons used for quantities
@Composable
fun QtyButton(text: String, filled: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    val modifier = Modifier.width(44.dp)
    if (filled) {
        Button(onClick = onClick, enabled = enabled, modifier = modifier, contentPadding = PaddingValues(0.dp)) {
            Text(text, fontSize = 18.sp)
        }
    } else {
        OutlinedButton(onClick = onClick, enabled = enabled, modifier = modifier, contentPadding = PaddingValues(0.dp)) {
            Text(text, fontSize = 18.sp)
        }
    }
}

@Composable
fun CenteredLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}
