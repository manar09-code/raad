// The shopping cart. It lives only in the phone's memory: nothing is sent to the API until checkout.
// All the screens share the same cart because it is an "object" (a single instance).
package com.raad.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// One line of the cart: a dish and how many of it
data class CartLine(val itemId: String, val name: String, val price: Double, val quantity: Int)

// Amounts are in dinars with 3 decimals (millimes)
fun round3(value: Double): Double = Math.round(value * 1000) / 1000.0

// The shopping cart, shared by all screens. It only holds dishes of one restaurant.
object Cart {
    // mutableStateOf makes these values "observable": when they change, every screen that shows them redraws by itself
    var restaurantId: String? by mutableStateOf(null)
        private set
    var restaurantName: String by mutableStateOf("")
        private set
    // The lines of the cart (an observable list)
    val lines = mutableStateListOf<CartLine>()

    // Computed values: they are recalculated each time they are read, so they are always up to date.
    // The total, the deposit (half) and the balance are shown on the cart; the API recomputes them itself at checkout.
    val count: Int get() = lines.sumOf { it.quantity }
    val total: Double get() = round3(lines.sumOf { it.price * it.quantity })
    val deposit: Double get() = round3(total / 2)
    val balance: Double get() = round3(total - deposit)

    // How many of this dish are in the cart (0 if none)
    fun quantityOf(itemId: String): Int = lines.firstOrNull { it.itemId == itemId }?.quantity ?: 0

    // Adds one dish. If the cart belongs to another restaurant, it is emptied first.
    fun add(restaurant: Restaurant, item: MenuItem) {
        if (restaurantId != restaurant.id) {
            lines.clear()
            restaurantId = restaurant.id
            restaurantName = restaurant.name
        }
        val index = lines.indexOfFirst { it.itemId == item.id }
        if (index >= 0) {
            lines[index] = lines[index].copy(quantity = lines[index].quantity + 1)
        } else {
            lines.add(CartLine(item.id, item.name, item.price, 1))
        }
    }

    // The + button of the cart
    fun increase(itemId: String) {
        val index = lines.indexOfFirst { it.itemId == itemId }
        if (index >= 0) lines[index] = lines[index].copy(quantity = lines[index].quantity + 1)
    }

    // The - button: one less, and the line disappears at zero. An empty cart forgets its restaurant.
    fun remove(itemId: String) {
        val index = lines.indexOfFirst { it.itemId == itemId }
        if (index < 0) return
        val line = lines[index]
        if (line.quantity > 1) lines[index] = line.copy(quantity = line.quantity - 1) else lines.removeAt(index)
        if (lines.isEmpty()) {
            restaurantId = null
            restaurantName = ""
        }
    }

    // Empties the cart (after an order, or when logging out)
    fun clear() {
        lines.clear()
        restaurantId = null
        restaurantName = ""
    }
}
