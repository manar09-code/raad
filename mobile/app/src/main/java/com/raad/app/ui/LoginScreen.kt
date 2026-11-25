// Login screen: email and password. The logic is in AuthViewModel (calls POST /api/auth/login).
// Jetpack Compose in short: a screen is a function marked @Composable that DESCRIBES the interface.
// When a value created with mutableStateOf or collected from a StateFlow changes, Compose runs the function again and redraws.
package com.raad.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raad.app.R
import com.raad.app.data.User

@Composable
// onLoggedIn and onGoRegister are provided by RaadApp.kt (navigation); the screen itself knows nothing about other screens
fun LoginScreen(
    onLoggedIn: (User) -> Unit,
    onGoRegister: () -> Unit,
    // viewModel() gives the ViewModel of this screen and keeps it alive across redraws
    vm: AuthViewModel = viewModel()
) {
    // Follows the ViewModel's state: the screen is redrawn whenever it changes
    val state by vm.state.collectAsState()
    // What the user typed. remember keeps it between redraws.
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Column puts its children one under the other, centered, and scrolls when the keyboard hides part of the screen
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo and name (Common.kt)
        Brand()
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.email)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        PasswordField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.password)
        )
        // Shown only if the ViewModel reported an error
        state.error?.let {
            Spacer(Modifier.height(12.dp))
            Text(errorText(it), color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            // The button is disabled while loading or while a field is empty
            onClick = { vm.login(email, password, onLoggedIn) },
            enabled = !state.loading && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            // A small spinner replaces the label while the API answers
            if (state.loading) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            else Text(stringResource(R.string.login_button))
        }
        // Link to the register screen
        TextButton(onClick = { vm.clearError(); onGoRegister() }) {
            Text(stringResource(R.string.go_register))
        }
    }
}
