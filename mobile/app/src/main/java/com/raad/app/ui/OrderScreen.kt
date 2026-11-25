// Tracking screen of one order, for the client: status steps, payments, call buttons, cancel, and the ratings.
// Data: GET /api/orders/{id} (reloaded every 5 seconds), PATCH /api/orders/{id}/cancel, /api/reviews.
// The restaurant dashboard and the driver change the status; this screen simply shows it. Logic: OrderViewModel.kt.
// Jetpack Compose in short: a screen is a function marked @Composable that DESCRIBES the interface.
// When a value created with mutableStateOf or collected from a StateFlow changes, Compose runs the function again and redraws.
package com.raad.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import kotlinx.coroutines.delay

// The steps of a normal order, in order. rejected and cancelled are handled apart.
private val STEPS = listOf("pending", "accepted", "ready", "picked_up", "delivered")

@Composable
private fun statusLabel(status: String): String = stringResource(
    when (status) {
        "accepted" -> R.string.status_accepted
        "ready" -> R.string.status_ready
        "picked_up" -> R.string.status_picked_up
        "delivered" -> R.string.status_delivered
        "rejected" -> R.string.status_rejected
        "cancelled" -> R.string.status_cancelled
        else -> R.string.status_pending
    }
)

@Composable
private fun paymentTypeLabel(type: String): String =
    stringResource(if (type == "balance") R.string.pay_type_balance else R.string.pay_type_deposit)

@Composable
private fun paymentStatusLabel(status: String): String = stringResource(
    when (status) {
        "succeeded" -> R.string.pay_status_succeeded
        "refunded" -> R.string.pay_status_refunded
        "failed" -> R.string.pay_status_failed
        else -> R.string.pay_status_pending
    }
)

// Follows one order: the status steps refresh by themselves every 5 seconds
@Composable
fun OrderScreen(
    orderId: String,
    onBackToRestaurants: () -> Unit,
    onLogout: () -> Unit,
    vm: OrderViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val cancelFailed by vm.cancelFailed.collectAsState()
    val reviews by vm.reviews.collectAsState()
    val savedComment by vm.savedComment.collectAsState()
    val rateFailed by vm.rateFailed.collectAsState()
    // Is the "Cancel this order?" dialog open?
    var confirmCancel by remember { mutableStateOf(false) }
    var comment by remember { mutableStateOf("") } // optional comment sent with the restaurant rating
    val context = LocalContext.current

    // The order and its payments, restaurant and driver (null until the first answer)
    val detail = state.data

    // Polling: ask the API again every 5 seconds, so the status moves by itself while the restaurant and the driver work. The loop stops when the screen closes.
    LaunchedEffect(orderId) {
        while (true) {
            vm.load(orderId)
            delay(5000)
        }
    }
    LaunchedEffect(state.unauthorized) { if (state.unauthorized) onLogout() }
    // Load the ratings already given once the order is delivered
    LaunchedEffect(detail?.order?.status) {
        if (detail?.order?.status == "delivered") vm.loadReviews(orderId)
    }

    // Pre-fill the comment box with the comment already saved (when the ratings are loaded or changed)
    LaunchedEffect(savedComment) { comment = savedComment }

    // Opens the phone dialer with the number filled in
    fun dial(phone: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
        } catch (e: Exception) {
            // no dialer app: nothing to do
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        TextButton(onClick = onBackToRestaurants) { Text(stringResource(R.string.back_to_restaurants)) }

        if (detail == null) {
            if (state.error) {
                Text(stringResource(R.string.error_network))
                Spacer(Modifier.height(12.dp))
                Button(onClick = { vm.load(orderId) }) { Text(stringResource(R.string.retry)) }
            } else {
                CenteredLoading()
            }
            return@Column
        }

        val order = detail.order
        Text(
            stringResource(R.string.order_title, order.id.takeLast(6)),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        if (order.status == "rejected" || order.status == "cancelled") {
            Text(
                statusLabel(order.status),
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(stringResource(R.string.refund_note))
        } else {
            // Steps up to the current one are filled in red, the others stay gray
            val current = STEPS.indexOf(order.status)
            STEPS.forEachIndexed { index, step ->
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(
                        Modifier
                            .size(16.dp)
                            .background(
                                if (index <= current) MaterialTheme.colorScheme.primary else Color(0xFFD9D4C7),
                                CircleShape
                            )
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        statusLabel(step),
                        fontWeight = if (index == current) FontWeight.Bold else FontWeight.Normal,
                        color = if (index <= current) MaterialTheme.colorScheme.onBackground else Color(0xFF8A887F)
                    )
                }
            }
        }

        // Call buttons while the order is active
        val restaurantPhone = detail.restaurant?.phone
        val driverPhone = detail.driver?.phone
        // The call buttons are only useful while the order is on its way
        val active = order.status in STEPS && order.status != "delivered"
        if (active && (restaurantPhone != null || driverPhone != null)) {
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                restaurantPhone?.let { phone ->
                    OutlinedButton(onClick = { dial(phone) }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.call_restaurant), fontSize = 13.sp)
                    }
                }
                driverPhone?.let { phone ->
                    OutlinedButton(onClick = { dial(phone) }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.call_driver), fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.order_items), fontWeight = FontWeight.Bold)
        order.items.orEmpty().forEach { line ->
            InfoRow("${line.quantity} × ${line.name}", money(line.price * line.quantity))
        }

        Spacer(Modifier.height(12.dp))
        InfoRow(stringResource(R.string.total), money(order.total), bold = true)
        InfoRow(stringResource(R.string.pay_type_deposit), money(order.depositAmount))
        InfoRow(
            stringResource(R.string.pay_type_balance) + " · " +
                stringResource(if (order.balanceMethod == "online") R.string.balance_online else R.string.balance_cash),
            money(order.balanceAmount)
        )

        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.order_address), fontWeight = FontWeight.Bold)
        Text(order.deliveryAddress)
        order.note?.takeIf { it.isNotBlank() }?.let {
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.order_note), fontWeight = FontWeight.Bold)
            Text(it)
        }

        // Failed attempts stay in the admin list; the client only sees real payments
        val payments = detail.payments.orEmpty().filter { it.status != "failed" }
        if (payments.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.order_payments), fontWeight = FontWeight.Bold)
            payments.forEach { payment ->
                InfoRow(
                    paymentTypeLabel(payment.type) + " · " + paymentStatusLabel(payment.status),
                    money(payment.amount)
                )
            }
        }

        // Ratings, only once the order is delivered
        if (order.status == "delivered") {
            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.rate_title), fontWeight = FontWeight.Bold)
            // The comment box is always visible: the client can write or change the comment at any time
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it.take(300) },
                placeholder = { Text(stringResource(R.string.rate_comment_hint)) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
            // Saves the comment with the stars already given (only possible once the restaurant has stars)
            val restaurantStars = reviews["restaurant"]
            OutlinedButton(
                onClick = { if (restaurantStars != null) vm.rate(orderId, "restaurant", restaurantStars, comment) },
                enabled = restaurantStars != null && comment.trim() != savedComment,
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.rate_save_comment)) }
            // Tapping a star sends the rating together with the comment typed above, and can be done again to change it
            StarRow(stringResource(R.string.rate_restaurant), reviews["restaurant"]) { vm.rate(orderId, "restaurant", it, comment) }
            if (detail.driver != null) {
                StarRow(stringResource(R.string.rate_driver), reviews["driver"]) { vm.rate(orderId, "driver", it) }
            }
            StarRow(stringResource(R.string.rate_app), reviews["app"]) { vm.rate(orderId, "app", it) }
            if (rateFailed) {
                Text(stringResource(R.string.rate_failed), color = MaterialTheme.colorScheme.error)
            }
        }

        if (order.status == "pending") {
            Spacer(Modifier.height(20.dp))
            OutlinedButton(onClick = { confirmCancel = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.cancel_order), color = MaterialTheme.colorScheme.error)
            }
        }
        if (cancelFailed) {
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.cancel_failed), color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text(stringResource(R.string.cancel_order_title)) },
            text = { Text(stringResource(R.string.cancel_order_msg)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmCancel = false
                    vm.cancel(orderId)
                }) { Text(stringResource(R.string.cancel_order)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmCancel = false }) { Text(stringResource(R.string.cancel_keep)) }
            }
        )
    }
}

// Five stars: a tap sends the rating, and tapping another star changes it (nothing is locked)
@Composable
private fun StarRow(label: String, rating: Int?, onRate: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        (1..5).forEach { star ->
            Text(
                "★",
                fontSize = 28.sp,
                color = if (rating != null && star <= rating) Color(0xFFF5B921) else Color(0xFFD9D4C7),
                modifier = Modifier
                    .clickable { onRate(star) }
                    .padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f), fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium)
    }
}
