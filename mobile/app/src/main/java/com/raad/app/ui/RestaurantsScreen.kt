package com.raad.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raad.app.R
import com.raad.app.data.Restaurant

// Home screen of a client: the list of restaurants, with a cuisine filter
@Composable
fun RestaurantsScreen(
    onOpenRestaurant: (String) -> Unit,
    onOpenOrders: () -> Unit,
    onLogout: () -> Unit,
    vm: RestaurantsViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    var cuisine by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.unauthorized) { if (state.unauthorized) onLogout() }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ra’ad", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onOpenOrders) { Text(stringResource(R.string.my_orders)) }
            TextButton(onClick = onLogout) { Text(stringResource(R.string.logout)) }
        }

        when {
            state.loading -> CenteredLoading()
            state.error -> Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.error_network))
                Spacer(Modifier.height(12.dp))
                Button(onClick = { vm.load() }) { Text(stringResource(R.string.retry)) }
            }
            else -> {
                val all = state.data.orEmpty()
                val cuisines = all.mapNotNull { it.cuisine }.distinct().sorted()
                val shown = if (cuisine == null) all else all.filter { it.cuisine == cuisine }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = cuisine == null,
                        onClick = { cuisine = null },
                        label = { Text(stringResource(R.string.filter_all)) }
                    )
                    cuisines.forEach { c ->
                        FilterChip(selected = cuisine == c, onClick = { cuisine = c }, label = { Text(c) })
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(shown, key = { it.id }) { restaurant ->
                        RestaurantCard(restaurant) { onOpenRestaurant(restaurant.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun RestaurantCard(restaurant: Restaurant, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    restaurant.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(restaurant.isOpen)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                listOfNotNull(restaurant.cuisine, restaurant.city).joinToString(" · "),
                color = Color(0xFF6B6A66)
            )
        }
    }
}
