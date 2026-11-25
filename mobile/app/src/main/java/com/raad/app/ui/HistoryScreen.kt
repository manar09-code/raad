// "My orders": the client's past and current orders (GET /api/orders/mine). A tap opens the tracking screen.
package com.raad.app.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raad.app.R
import com.raad.app.data.Api
import com.raad.app.data.HistoryOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// Logic of the history screen: loads the list once when the screen opens
class HistoryViewModel : ViewModel() {
    private val _state = MutableStateFlow(LoadState<List<HistoryOrder>>())
    val state: StateFlow<LoadState<List<HistoryOrder>>> = _state

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = LoadState(loading = true)
            _state.value = try {
                LoadState(loading = false, data = Api.service.myOrders())
            } catch (e: HttpException) {
                LoadState(loading = false, error = true, unauthorized = e.code() == 401)
            } catch (e: Exception) {
                LoadState(loading = false, error = true)
            }
        }
    }
}

// 2026-11-17T09:54:14.000Z becomes 17/11/2026 10:54 (in the phone's time zone)
private fun formatDate(value: String?): String {
    if (value == null) return ""
    return try {
        OffsetDateTime.parse(value)
            .atZoneSameInstant(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
    } catch (e: Exception) {
        value.take(10)
    }
}

private fun statusRes(status: String): Int = when (status) {
    "accepted" -> R.string.status_accepted
    "ready" -> R.string.status_ready
    "picked_up" -> R.string.status_picked_up
    "delivered" -> R.string.status_delivered
    "rejected" -> R.string.status_rejected
    "cancelled" -> R.string.status_cancelled
    else -> R.string.status_pending
}

// The client's past and current orders. A tap opens the order to follow it or to rate it.
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpenOrder: (String) -> Unit,
    onLogout: () -> Unit,
    vm: HistoryViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    LaunchedEffect(state.unauthorized) { if (state.unauthorized) onLogout() }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(
            stringResource(R.string.history_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        when {
            state.loading -> CenteredLoading()
            state.error -> Column {
                Text(stringResource(R.string.error_network))
                Spacer(Modifier.height(12.dp))
                Button(onClick = { vm.load() }) { Text(stringResource(R.string.retry)) }
            }
            else -> {
                // Orders whose deposit was never paid are not shown
                val orders = state.data.orEmpty().filter { it.status != "awaiting_payment" }
                if (orders.isEmpty()) {
                    Text(stringResource(R.string.history_empty))
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(orders, key = { it.id }) { order ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenOrder(order.id) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                            ) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            order.restaurantId?.name.orEmpty(),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(money(order.total), fontWeight = FontWeight.Bold)
                                    }
                                    Text(formatDate(order.createdAt), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        stringResource(statusRes(order.status)),
                                        color = if (order.status == "rejected" || order.status == "cancelled") {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        },
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
