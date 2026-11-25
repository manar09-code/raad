// Small pieces shared by the login and register screens.
package com.raad.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raad.app.R

// Logo, app name and tagline shown at the top of the login screen
@Composable
fun Brand() {
    Image(
        painter = painterResource(R.drawable.logo_cloche),
        contentDescription = null,
        modifier = Modifier.size(96.dp)
    )
    Spacer(Modifier.height(12.dp))
    Text("Ra’ad", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
    Text(stringResource(R.string.tagline), color = MaterialTheme.colorScheme.onBackground)
}

// Turns an error code into a message in the phone's language
@Composable
fun errorText(error: AuthError): String = stringResource(
    when (error) {
        AuthError.WRONG_CREDENTIALS -> R.string.error_wrong_credentials
        AuthError.EMAIL_USED -> R.string.error_email_used
        AuthError.INVALID -> R.string.error_invalid
        AuthError.NETWORK -> R.string.error_network
        AuthError.WRONG_APP -> R.string.error_wrong_app
        AuthError.OTHER -> R.string.error_other
    }
)
