package com.raad.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raad.app.data.Api
import com.raad.app.data.Restaurant
import com.raad.app.data.RestaurantDetail
import com.raad.app.data.ReviewsResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

// State of a screen that loads data from the API
data class LoadState<T>(
    val loading: Boolean = true,
    val error: Boolean = false,
    val unauthorized: Boolean = false,
    val data: T? = null
)

class RestaurantsViewModel : ViewModel() {
    private val _state = MutableStateFlow(LoadState<List<Restaurant>>())
    val state: StateFlow<LoadState<List<Restaurant>>> = _state

    // Ids of the restaurants the client added to the favorites
    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = LoadState(loading = true)
            _state.value = try {
                LoadState(loading = false, data = Api.service.restaurants())
            } catch (e: HttpException) {
                LoadState(loading = false, error = true, unauthorized = e.code() == 401)
            } catch (e: Exception) {
                LoadState(loading = false, error = true)
            }
            try {
                _favorites.value = Api.service.favorites().toSet()
            } catch (e: Exception) {
                // the restaurants still show without the hearts
            }
        }
    }

    // The heart changes at once; the server answer confirms it, and a failure puts it back
    fun toggleFavorite(restaurantId: String) {
        val wasFavorite = restaurantId in _favorites.value
        _favorites.value = if (wasFavorite) _favorites.value - restaurantId else _favorites.value + restaurantId
        viewModelScope.launch {
            try {
                val saved = if (wasFavorite) {
                    Api.service.removeFavorite(restaurantId)
                } else {
                    Api.service.addFavorite(restaurantId)
                }
                _favorites.value = saved.toSet()
            } catch (e: Exception) {
                _favorites.value = if (wasFavorite) _favorites.value + restaurantId else _favorites.value - restaurantId
            }
        }
    }
}

class MenuViewModel : ViewModel() {
    private val _state = MutableStateFlow(LoadState<RestaurantDetail>())
    val state: StateFlow<LoadState<RestaurantDetail>> = _state

    // The ratings and comments of the restaurant (null until loaded, or if they cannot be loaded)
    private val _reviews = MutableStateFlow<ReviewsResponse?>(null)
    val reviews: StateFlow<ReviewsResponse?> = _reviews

    fun load(restaurantId: String) {
        viewModelScope.launch {
            _state.value = LoadState(loading = true)
            _state.value = try {
                LoadState(loading = false, data = Api.service.restaurant(restaurantId))
            } catch (e: HttpException) {
                LoadState(loading = false, error = true, unauthorized = e.code() == 401)
            } catch (e: Exception) {
                LoadState(loading = false, error = true)
            }
            // The menu shows even if the reviews fail to load
            try {
                _reviews.value = Api.service.restaurantReviews(restaurantId)
            } catch (e: Exception) {
                _reviews.value = null
            }
        }
    }
}
