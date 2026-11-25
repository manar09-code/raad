// The cart screen. Everything shown comes from the Cart object (data/Cart.kt); nothing is sent to the API here.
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raad.app.R
import com.raad.app.data.Cart

// The cart: quantities, total, and the 50 % deposit rule
@Composable
fun CartScreen(onBack: () -> Unit, onCheckout: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(
            stringResource(R.string.cart_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (Cart.lines.isEmpty()) {
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.cart_empty))
            // An empty cart shows only the message
            return@Column
        }

        Text(Cart.restaurantName, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))

        // LazyColumn is a scrolling list that only draws the lines visible on screen
        LazyColumn(Modifier.weight(1f)) {
            items(Cart.lines.toList(), key = { it.itemId }) { line ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(line.name, fontWeight = FontWeight.Medium)
                        Text(money(line.price), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    QtyButton("−", filled = false, onClick = { Cart.remove(line.itemId) })
                    Text("${line.quantity}", modifier = Modifier.padding(horizontal = 10.dp), fontWeight = FontWeight.Bold)
                    QtyButton("+", filled = true, onClick = { Cart.increase(line.itemId) })
                }
            }
        }

        // The money rule: the deposit (half) is paid now by card, the balance (other half) at delivery
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AmountRow(stringResource(R.string.total), money(Cart.total), bold = true)
            AmountRow(stringResource(R.string.deposit_now), money(Cart.deposit))
            AmountRow(stringResource(R.string.balance_later), money(Cart.balance))
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.checkout))
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun AmountRow(label: String, amount: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(amount, fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium)
    }
}
