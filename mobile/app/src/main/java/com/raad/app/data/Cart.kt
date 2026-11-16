package com.raad.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class CartLine(val itemId: String, val name: String, val price: Double, val quantity: Int)

// Amounts are in dinars with 3 decimals (millimes)
fun round3(value: Double): Double = Math.round(value * 1000) / 1000.0

// The shopping cart, shared by all screens. It only holds dishes of one restaurant.
object Cart {
    var restaurantId: String? by mutableStateOf(null)
        private set
    var restaurantName: String by mutableStateOf("")
        private set
    val lines = mutableStateListOf<CartLine>()

    val count: Int get() = lines.sumOf { it.quantity }
    val total: Double get() = round3(lines.sumOf { it.price * it.quantity })
    val deposit: Double get() = round3(total / 2)
    val balance: Double get() = round3(total - deposit)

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

    fun increase(itemId: String) {
        val index = lines.indexOfFirst { it.itemId == itemId }
        if (index >= 0) lines[index] = lines[index].copy(quantity = lines[index].quantity + 1)
    }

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

    fun clear() {
        lines.clear()
        restaurantId = null
        restaurantName = ""
    }
}
