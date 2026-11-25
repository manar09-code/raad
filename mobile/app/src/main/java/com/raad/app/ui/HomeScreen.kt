// First home screen written for the project. It is no longer used for navigation:
// RaadApp.kt now shows RestaurantsScreen for clients and DriverScreen for drivers.
package com.raad.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.raad.app.R
import com.raad.app.data.Session

// Temporary home screen: the client and driver screens will replace it
@Composable
fun HomeScreen(onLogout: () -> Unit) {
    val user = Session.user
    val roleLabel = when (user?.role) {
        "client" -> stringResource(R.string.role_client)
        "driver" -> stringResource(R.string.role_driver)
        else -> user?.role ?: ""
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.home_welcome, user?.name ?: ""), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.home_role, roleLabel))
        Spacer(Modifier.height(24.dp))
        Button(onClick = onLogout) { Text(stringResource(R.string.logout)) }
    }
}
