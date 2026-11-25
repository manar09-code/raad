// Menu of one restaurant (GET /api/restaurants/{id}): cover, dishes by category, + / - buttons and the reviews.
// Jetpack Compose in short: a screen is a function marked @Composable that DESCRIBES the interface.
// When a value created with mutableStateOf or collected from a StateFlow changes, Compose runs the function again and redraws.
package com.raad.app.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raad.app.R
import com.raad.app.data.Cart
import com.raad.app.data.MenuItem

// Menu of one restaurant: a cover image, then the dishes grouped by category, with + and - buttons
@Composable
fun MenuScreen(
    restaurantId: String,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    onLogout: () -> Unit,
    vm: MenuViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val reviews by vm.reviews.collectAsState()
    var pending by remember { mutableStateOf<MenuItem?>(null) } // dish waiting for the "new cart?" answer

    // Loads the menu once when the screen opens
    LaunchedEffect(restaurantId) { vm.load(restaurantId) }
    LaunchedEffect(state.unauthorized) { if (state.unauthorized) onLogout() }

    val detail = state.data

    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onBack, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(stringResource(R.string.back))
        }

        when {
            state.loading -> CenteredLoading()
            state.error || detail == null -> Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.error_network))
                Spacer(Modifier.height(12.dp))
                Button(onClick = { vm.load(restaurantId) }) { Text(stringResource(R.string.retry)) }
            }
            else -> {
                val menuData = detail ?: return@Column
                val restaurant = menuData.restaurant
                // Dishes grouped by category (Entrées, Plats, Desserts...)
                val grouped = menuData.menu.groupBy { it.category.orEmpty() }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    item {
                        RemoteImage(
                            path = restaurant.imageUrl,
                            emoji = "🍽",
                            modifier = Modifier.fillMaxWidth().aspectRatio(2f).clip(RoundedCornerShape(18.dp))
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                restaurant.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            StatusBadge(restaurant.isOpen)
                        }
                        Text(
                            listOfNotNull(restaurant.cuisine, restaurant.city).joinToString(" · "),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        RatingBadge(restaurant.rating, restaurant.ratingCount)
                        if (!restaurant.isOpen) {
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(R.string.closed_notice), color = Color(0xFFC0392B))
                        }
                        if (menuData.menu.isEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Text(stringResource(R.string.empty_menu))
                        }
                    }
                    grouped.forEach { (category, dishes) ->
                        item(key = "category-$category") {
                            Spacer(Modifier.height(16.dp))
                            Text(category, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        items(dishes, key = { it.id }) { dish ->
                            DishRow(
                                dish = dish,
                                quantity = Cart.quantityOf(dish.id),
                                enabled = restaurant.isOpen,
                                onAdd = {
                                    // A cart holds the dishes of only one restaurant: adding from another one asks to replace it
                                    val other = Cart.restaurantId
                                    if (other != null && other != restaurant.id) pending = dish
                                    else Cart.add(restaurant, dish)
                                },
                                onRemove = { Cart.remove(dish.id) }
                            )
                        }
                    }
                    // Comments left by other clients (only the reviews that have a comment)
                    item {
                        Spacer(Modifier.height(24.dp))
                        Text(
                            stringResource(R.string.reviews_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        val withComment = reviews?.reviews.orEmpty().filter { !it.comment.isNullOrBlank() }
                        if (withComment.isEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(R.string.reviews_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        withComment.forEach { review ->
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StarsText(review.rating)
                                Text(
                                    "  " + review.author.orEmpty(),
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(review.comment.orEmpty())
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }

                // The "View cart" button appears as soon as the cart has a dish
                if (Cart.count > 0) {
                    Button(
                        onClick = onOpenCart,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        Text(stringResource(R.string.cart_view, Cart.count, money(Cart.total)))
                    }
                }

                // The dialog "Start a new cart?"
                pending?.let { dish ->
                    AlertDialog(
                        onDismissRequest = { pending = null },
                        title = { Text(stringResource(R.string.replace_cart_title)) },
                        text = { Text(stringResource(R.string.replace_cart_msg, Cart.restaurantName)) },
                        confirmButton = {
                            TextButton(onClick = {
                                Cart.add(restaurant, dish)
                                pending = null
                            }) { Text(stringResource(R.string.replace_cart)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { pending = null }) { Text(stringResource(R.string.cancel)) }
                        }
                    )
                }
            }
        }
    }
}

// One dish: its photo, name, description and price, and the + / - buttons
@Composable
private fun DishRow(dish: MenuItem, quantity: Int, enabled: Boolean, onAdd: () -> Unit, onRemove: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RemoteImage(
            path = dish.imageUrl,
            emoji = dishEmoji(dish.name, dish.category),
            modifier = Modifier.size(76.dp).clip(RoundedCornerShape(14.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(dish.name, fontWeight = FontWeight.Medium)
            dish.description?.takeIf { it.isNotBlank() }?.let {
                Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            Text(money(dish.price), fontWeight = FontWeight.Bold)
        }
        if (quantity == 0) {
            QtyButton("+", filled = true, enabled = enabled, onClick = onAdd)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                QtyButton("−", filled = false, onClick = onRemove)
                Text("$quantity", modifier = Modifier.padding(horizontal = 10.dp), fontWeight = FontWeight.Bold)
                QtyButton("+", filled = true, enabled = enabled, onClick = onAdd)
            }
        }
    }
}
