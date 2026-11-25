// The checkout screen: delivery address, note, how to pay the balance, and the card for the 50 % deposit.
// On Pay, the CheckoutViewModel sends everything to POST /api/orders; the API forwards the card to the payment service.
// The card number is never saved on the phone.
// Jetpack Compose in short: a screen is a function marked @Composable that DESCRIBES the interface.
// When a value created with mutableStateOf or collected from a StateFlow changes, Compose runs the function again and redraws.
package com.raad.app.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raad.app.R
import com.raad.app.data.Card as PaymentCard
import com.raad.app.data.Cart
import com.raad.app.data.Session

// Card number shown in groups of 4 digits: 4242 4242 4242 4242
private fun formatCardNumber(input: String): String =
    input.filter { it.isDigit() }.take(19).chunked(4).joinToString(" ")

// Expiry date shown as MM/YY: the slash is added by itself
private fun formatExpiry(input: String): String {
    val digits = input.filter { it.isDigit() }.take(4)
    return if (digits.length > 2) digits.take(2) + "/" + digits.drop(2) else digits
}

@Composable
// Turns an error of the ViewModel into a message in the user's language
private fun checkoutErrorText(error: CheckoutError): String = stringResource(
    when (error) {
        CheckoutError.INVALID_CARD -> R.string.err_card_invalid
        CheckoutError.INVALID_CVC -> R.string.err_cvc_invalid
        CheckoutError.EXPIRED_CARD -> R.string.err_card_expired
        CheckoutError.DECLINED -> R.string.err_card_declined
        CheckoutError.SERVICE_DOWN -> R.string.err_service_down
        CheckoutError.CLOSED -> R.string.err_restaurant_closed
        CheckoutError.NETWORK -> R.string.error_network
        else -> R.string.error_other
    }
)

// Checkout: address, note, how to pay the balance, and the card for the 50 % deposit
@Composable
fun CheckoutScreen(
    onBack: () -> Unit,
    onOrderPlaced: (String) -> Unit,
    onLogout: () -> Unit,
    vm: CheckoutViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    // The address starts as the one saved in the profile
    var address by remember { mutableStateOf(Session.user?.address.orEmpty()) }
    var note by remember { mutableStateOf("") }
    var balanceMethod by remember { mutableStateOf("cash") }
    var number by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvc by remember { mutableStateOf("") }
    // Message of a mistake found on the phone before sending (a string resource id)
    var formError by remember { mutableStateOf<Int?>(null) }

    // LaunchedEffect runs code when a value changes: here, an expired login sends the user back to the login screen
    LaunchedEffect(state.error) { if (state.error == CheckoutError.UNAUTHORIZED) onLogout() }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(
            stringResource(R.string.checkout_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(Cart.restaurantName, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        SummaryRow(stringResource(R.string.total), money(Cart.total))
        SummaryRow(stringResource(R.string.deposit_now), money(Cart.deposit), bold = true)
        SummaryRow(stringResource(R.string.balance_later), money(Cart.balance))

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text(stringResource(R.string.delivery_address)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(200) },
            label = { Text(stringResource(R.string.note_label)) },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))
        // How the second half will be paid: cash to the driver, or by card online at delivery
        Text(stringResource(R.string.balance_method), fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = balanceMethod == "cash", onClick = { balanceMethod = "cash" })
            Text(stringResource(R.string.balance_cash))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = balanceMethod == "online", onClick = { balanceMethod = "online" })
            Text(stringResource(R.string.balance_online))
        }
        if (balanceMethod == "online") {
            Text(stringResource(R.string.balance_online_note), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.card_title), fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = number,
            // The text is reformatted on every key press (groups of 4 digits)
            onValueChange = { number = formatCardNumber(it) },
            label = { Text(stringResource(R.string.card_number)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = expiry,
                onValueChange = { expiry = formatExpiry(it) },
                label = { Text(stringResource(R.string.card_expiry)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = cvc,
                onValueChange = { cvc = it.filter { c -> c.isDigit() }.take(4) },
                label = { Text(stringResource(R.string.card_cvc)) },
                singleLine = true,
                // The security code is shown as dots
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.card_test_hint), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        formError?.let {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(it), color = MaterialTheme.colorScheme.error)
        }
        state.error?.takeIf { it != CheckoutError.UNAUTHORIZED }?.let {
            Spacer(Modifier.height(12.dp))
            Text(checkoutErrorText(it), color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                val digits = number.filter { it.isDigit() }
                val expiryDigits = expiry.filter { it.isDigit() }
                val month = expiryDigits.take(2).toIntOrNull() ?: 0
                val year = expiryDigits.drop(2).toIntOrNull() ?: 0
                val expiryLooksRight = expiryDigits.length == 4 && month in 1..12

                // First the phone checks the simple mistakes. The API and the payment service check everything again (never trust the phone).
                // Each field has its own message, then the order is sent
                when {
                    address.isBlank() -> formError = R.string.err_form_address
                    digits.length !in 12..19 -> formError = R.string.err_card_invalid
                    !expiryLooksRight -> formError = R.string.err_expiry_format
                    cvc.length !in 3..4 -> formError = R.string.err_cvc_invalid
                    else -> {
                        formError = null
                        // A 2-digit year like 30 becomes 2030
                        val card = PaymentCard(digits, month, 2000 + year, cvc)
                        vm.submit(address.trim(), balanceMethod, note.trim(), card, onOrderPlaced)
                    }
                }
            },
            enabled = !state.loading && Cart.lines.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(stringResource(R.string.pay_deposit_button, money(Cart.deposit)))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SummaryRow(label: String, amount: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, modifier = Modifier.weight(1f), fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(amount, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium)
    }
}
