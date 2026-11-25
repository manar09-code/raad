// Home screen of a driver: the orders ready to take, and the driver's own deliveries.
// Data: GET /api/orders/available and /api/orders/deliveries, refreshed every 5 seconds. Logic: DriverViewModel.kt.
// Money rule shown to the driver: cash balance = collect it; online balance = charged by the app at delivery.
// Jetpack Compose in short: a screen is a function marked @Composable that DESCRIBES the interface.
// When a value created with mutableStateOf or collected from a StateFlow changes, Compose runs the function again and redraws.
package com.raad.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raad.app.R
import com.raad.app.data.AvailableOrder
import com.raad.app.data.Contact
import com.raad.app.data.Delivery
import com.raad.app.data.OrderLine
import kotlinx.coroutines.delay


// Message to show for each DriverMessage (taken by another driver, failed, no network)
private fun messageRes(message: DriverMessage): Int = when (message) {
    DriverMessage.TAKEN -> R.string.order_taken
    DriverMessage.FAILED -> R.string.action_failed
    DriverMessage.NETWORK -> R.string.error_network
}

// Label of each order status in the user's language
private fun statusRes(status: String): Int = when (status) {
    "picked_up" -> R.string.status_picked_up
    "delivered" -> R.string.status_delivered
    "ready" -> R.string.status_ready
    else -> R.string.status_pending
}

private fun itemsSummary(items: List<OrderLine>?): String =
    items.orEmpty().joinToString(", ") { "${it.quantity} × ${it.name}" }

private fun contactLine(contact: Contact?): String =
    listOfNotNull(contact?.name, contact?.city).joinToString(" · ")

// Home screen of a driver: available orders and own deliveries, refreshed every 5 seconds
@Composable
fun DriverScreen(onOpenProfile: () -> Unit, onLogout: () -> Unit, vm: DriverViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    // 0 = Available orders, 1 = My deliveries
    var tab by remember { mutableStateOf(0) }
    val context = LocalContext.current

    // Polling every 5 seconds: a new ready order appears without any push notification
    LaunchedEffect(Unit) {
        while (true) {
            vm.refresh()
            delay(5000)
        }
    }
    LaunchedEffect(state.unauthorized) { if (state.unauthorized) onLogout() }

    // Opens the phone dialer with the number filled in
    fun dial(phone: String?) {
        if (phone.isNullOrBlank()) return
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
        } catch (e: Exception) {
            // no dialer app: nothing to do
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ra’ad", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            // null: a driver has no "My orders" entry
            AppMenu(onOpenOrders = null, onOpenProfile = onOpenProfile, onLogout = onLogout)
        }

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = tab == 0,
                onClick = { tab = 0; vm.clearMessage() },
                label = { Text(stringResource(R.string.driver_available) + " (${state.available.size})") }
            )
            FilterChip(
                selected = tab == 1,
                onClick = { tab = 1; vm.clearMessage() },
                label = { Text(stringResource(R.string.driver_mine)) }
            )
        }

        state.message?.let {
            Text(
                stringResource(messageRes(it)),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        if (!state.loaded) {
            CenteredLoading()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (tab == 0) {
                    if (state.available.isEmpty()) {
                        item { Text(stringResource(R.string.driver_none_available)) }
                    }
                    items(state.available, key = { it.id }) { order ->
                        AvailableCard(order, busy = state.busyId == order.id, onAccept = { vm.take(order.id) })
                    }
                } else {
                    if (state.deliveries.isEmpty()) {
                        item { Text(stringResource(R.string.driver_none_mine)) }
                    }
                    items(state.deliveries, key = { it.id }) { delivery ->
                        DeliveryCard(
                            delivery = delivery,
                            busy = state.busyId == delivery.id,
                            onPickup = { vm.pickup(delivery.id) },
                            onDeliver = { vm.deliver(delivery) },
                            onCallRestaurant = { dial(delivery.restaurantId?.phone) },
                            onCallClient = { dial(delivery.clientId?.phone) }
                        )
                    }
                }
            }
        }
    }

    // The client's card was refused for the balance: offer to collect cash instead
    state.onlineFailedFor?.let { delivery ->
        AlertDialog(
            onDismissRequest = { vm.dismissOnlineFailed() },
            title = { Text(stringResource(R.string.online_failed_title)) },
            text = { Text(stringResource(R.string.online_failed_msg, money(delivery.balanceAmount))) },
            confirmButton = {
                TextButton(onClick = { vm.deliver(delivery, collectCash = true) }) {
                    Text(stringResource(R.string.collect_cash_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { vm.dismissOnlineFailed() }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}

@Composable
// Tells the driver what to do with the balance: collect it in cash, or that it will be charged online
private fun BalanceHint(method: String, amount: Double) {
    val text = if (method == "online") {
        stringResource(R.string.online_charge_hint, money(amount))
    } else {
        stringResource(R.string.collect_cash_hint, money(amount))
    }
    Text(text, fontWeight = FontWeight.Medium)
}

@Composable
// Card of an order waiting for a driver, with the Accept button (first driver wins, the others get "already taken")
private fun AvailableCard(order: AvailableOrder, busy: Boolean, onAccept: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.pickup_from), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Text(contactLine(order.restaurantId), fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.deliver_to), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Text(order.deliveryAddress)
            order.note?.takeIf { it.isNotBlank() }?.let { Text(stringResource(R.string.order_note) + ": " + it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Text(itemsSummary(order.items), color = MaterialTheme.colorScheme.onSurfaceVariant)
            BalanceHint(order.balanceMethod, order.balanceAmount)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onAccept, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.accept_delivery))
            }
        }
    }
}

@Composable
// Card of one of my deliveries: shows the next button (Picked up, then Delivered) and the call buttons
private fun DeliveryCard(
    delivery: Delivery,
    busy: Boolean,
    onPickup: () -> Unit,
    onDeliver: () -> Unit,
    onCallRestaurant: () -> Unit,
    onCallClient: () -> Unit
) {
    // A delivered order stays in the list but has no more buttons
    val finished = delivery.status == "delivered"
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(statusRes(delivery.status)),
                color = if (finished) Color(0xFF1E8E5A) else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(stringResource(R.string.pickup_from), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Text(contactLine(delivery.restaurantId), fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.client_label), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Text(delivery.clientId?.name.orEmpty(), fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.deliver_to), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Text(delivery.deliveryAddress)
            delivery.note?.takeIf { it.isNotBlank() }?.let { Text(stringResource(R.string.order_note) + ": " + it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Text(itemsSummary(delivery.items), color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (!finished) BalanceHint(delivery.balanceMethod, delivery.balanceAmount)

            if (delivery.status == "ready") {
                Spacer(Modifier.height(8.dp))
                Button(onClick = onPickup, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.picked_up_button))
                }
            }
            if (delivery.status == "picked_up") {
                Spacer(Modifier.height(8.dp))
                Button(onClick = onDeliver, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.delivered_button))
                }
            }
            if (!finished) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onCallRestaurant, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.call_restaurant), fontSize = 13.sp)
                    }
                    OutlinedButton(onClick = onCallClient, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.call_client), fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
