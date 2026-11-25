// Three-dots menu used in the top bar of the screens (the bottom bar now covers the main navigation).
package com.raad.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.raad.app.R

// The three-dots menu: My orders (clients only), Profile and Log out
@Composable
fun AppMenu(onOpenOrders: (() -> Unit)?, onOpenProfile: () -> Unit, onLogout: () -> Unit) {
    // Is the dropdown open? remember keeps it across redraws
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }) {
            Text("⋮", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            if (onOpenOrders != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.my_orders)) },
                    onClick = { open = false; onOpenOrders() }
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.profile_title)) },
                onClick = { open = false; onOpenProfile() }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.logout)) },
                onClick = { open = false; onLogout() }
            )
        }
    }
}
