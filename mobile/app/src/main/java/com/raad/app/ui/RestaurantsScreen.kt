// Home screen of a client: the restaurants from GET /api/restaurants, with search, filters and favorites.
// Jetpack Compose in short: a screen is a function marked @Composable that DESCRIBES the interface.
// When a value created with mutableStateOf or collected from a StateFlow changes, Compose runs the function again and redraws.
package com.raad.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.raad.app.data.Session

// Home screen of a client: greeting, search, filters and the restaurants
@Composable
fun RestaurantsScreen(
    onOpenRestaurant: (String) -> Unit,
    onOpenOrders: () -> Unit,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit,
    vm: RestaurantsViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val favorites by vm.favorites.collectAsState()
    // The three filters: cuisine chip, favorites only, and the search text. They only filter the list already loaded on the phone.
    var cuisine by remember { mutableStateOf<String?>(null) }
    var onlyFavorites by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(state.unauthorized) { if (state.unauthorized) onLogout() }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ra’ad", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            AppMenu(onOpenOrders = onOpenOrders, onOpenProfile = onOpenProfile, onLogout = onLogout)
        }

        when {
            // Three possible states: loading, error (with a Retry button), or the list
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
                // The chips (Grillades, Desserts, Burgers...) are built from the cuisines present in the data
                val cuisines = all.mapNotNull { it.cuisine }.distinct().sorted()
                val text = query.trim()
                // The restaurants that match the filters and the search text
                val shown = all.filter { r ->
                    (cuisine == null || r.cuisine == cuisine) &&
                        (!onlyFavorites || r.id in favorites) &&
                        (text.isEmpty() || listOfNotNull(r.name, r.cuisine, r.city).any { it.contains(text, ignoreCase = true) })
                }

                // Greeting with the first name of the logged-in user
                val firstName = Session.user?.name.orEmpty().substringBefore(' ')
                Text(
                    stringResource(R.string.hello_user, firstName),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = cuisine == null && !onlyFavorites,
                        onClick = { cuisine = null; onlyFavorites = false },
                        label = { Text(stringResource(R.string.filter_all)) }
                    )
                    FilterChip(
                        selected = onlyFavorites,
                        onClick = { onlyFavorites = !onlyFavorites; cuisine = null },
                        label = { Text(stringResource(R.string.favorites_chip)) }
                    )
                    cuisines.forEach { c ->
                        FilterChip(
                            selected = cuisine == c,
                            onClick = { cuisine = c; onlyFavorites = false },
                            label = { Text(c) }
                        )
                    }
                }

                if (shown.isEmpty()) {
                    Text(
                        stringResource(if (onlyFavorites) R.string.favorites_empty else R.string.no_results),
                        modifier = Modifier.padding(16.dp)
                    )
                }

                // The scrolling list of cards
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(shown, key = { it.id }) { restaurant ->
                        RestaurantCard(
                            restaurant = restaurant,
                            favorite = restaurant.id in favorites,
                            onToggleFavorite = { vm.toggleFavorite(restaurant.id) },
                            onClick = { onOpenRestaurant(restaurant.id) }
                        )
                    }
                }
            }
        }
    }
}

// One restaurant: a cover image on top, then the name, the open/closed label and the heart
@Composable
private fun RestaurantCard(
    restaurant: Restaurant,
    favorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        Column {
            RemoteImage(
                path = restaurant.imageUrl,
                emoji = "🍽",
                modifier = Modifier.fillMaxWidth().aspectRatio(2f)
            )
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        restaurant.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(restaurant.isOpen)
                    Text(
                        if (favorite) "♥" else "♡",
                        fontSize = 26.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onToggleFavorite).padding(start = 12.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        listOfNotNull(restaurant.cuisine, restaurant.city).joinToString(" · "),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    RatingBadge(restaurant.rating, restaurant.ratingCount)
                }
            }
        }
    }
}
