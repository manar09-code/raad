// Profile screen: name, phone, address, language and light/dark theme.
// Name, phone and address are saved on the server (PATCH /api/auth/me); language and theme are kept on the phone (AppSettings)
// and apply immediately. The e-mail cannot be changed here.
package com.raad.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raad.app.R
import com.raad.app.data.Api
import com.raad.app.data.AppSettings
import com.raad.app.data.Session
import com.raad.app.data.UpdateProfileRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

// What the screen shows after pressing Save: a spinner, a "saved" message or an error
data class ProfileState(
    val loading: Boolean = false,
    val saved: Boolean = false,
    val error: Boolean = false,
    val unauthorized: Boolean = false
)

// Logic of the profile screen (a ViewModel keeps the state while the screen redraws)
class ProfileViewModel : ViewModel() {
    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state

    // Saves the profile on the server, with the language chosen on this phone
    fun save(name: String, phone: String, address: String) {
        viewModelScope.launch {
            _state.value = ProfileState(loading = true)
            _state.value = try {
                val response = Api.service.updateProfile(
                    UpdateProfileRequest(name.trim(), phone.trim(), address.trim(), AppSettings.language.ifEmpty { null })
                )
                // The saved user replaces the one stored on the phone, so the new name shows everywhere
                Session.user = response.user
                ProfileState(saved = true)
            } catch (e: HttpException) {
                ProfileState(error = true, unauthorized = e.code() == 401)
            } catch (e: Exception) {
                ProfileState(error = true)
            }
        }
    }
}

// Profile: name, phone, address and the language of the app (the language changes at once)
@Composable
fun ProfileScreen(onBack: () -> Unit, onLogout: () -> Unit, vm: ProfileViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val user = Session.user
    // The fields start with the current values of the logged-in user
    var name by remember { mutableStateOf(user?.name.orEmpty()) }
    var phone by remember { mutableStateOf(user?.phone.orEmpty()) }
    var address by remember { mutableStateOf(user?.address.orEmpty()) }

    LaunchedEffect(state.unauthorized) { if (state.unauthorized) onLogout() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(
            stringResource(R.string.profile_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(user?.email.orEmpty(), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text(stringResource(R.string.phone)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text(stringResource(R.string.delivery_address)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.language_title), fontWeight = FontWeight.Bold)
        LanguageOption("", stringResource(R.string.language_system))
        LanguageOption("fr", stringResource(R.string.language_fr))
        LanguageOption("en", stringResource(R.string.language_en))
        LanguageOption("ar", stringResource(R.string.language_ar))

        // Appearance: follow the phone, always light, or always dark (applies at once)
        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.theme_title), fontWeight = FontWeight.Bold)
        ThemeOption("", stringResource(R.string.theme_system))
        ThemeOption("light", stringResource(R.string.theme_light))
        ThemeOption("dark", stringResource(R.string.theme_dark))

        if (state.saved) {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.profile_saved), color = Color(0xFF1E8E5A))
        }
        if (state.error && !state.unauthorized) {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.error_other), color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))
        Button(
            // Sends the three fields to the API
            onClick = { vm.save(name, phone, address) },
            enabled = !state.loading && name.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(stringResource(R.string.profile_save))
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.logout))
        }
        Spacer(Modifier.height(24.dp))
    }
}

// One radio line of the appearance choice ("" = follow the phone, "light" or "dark")
@Composable
private fun ThemeOption(value: String, label: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { AppSettings.chooseTheme(value) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = AppSettings.theme == value, onClick = { AppSettings.chooseTheme(value) })
        Text(label)
    }
}

// One radio line of the language choice
@Composable
private fun LanguageOption(code: String, label: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { AppSettings.chooseLanguage(code) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = AppSettings.language == code, onClick = { AppSettings.chooseLanguage(code) })
        Text(label)
    }
}
