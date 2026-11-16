package com.raad.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raad.app.data.Api
import com.raad.app.data.Restaurant
import com.raad.app.data.RestaurantDetail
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
        }
    }
}

class MenuViewModel : ViewModel() {
    private val _state = MutableStateFlow(LoadState<RestaurantDetail>())
    val state: StateFlow<LoadState<RestaurantDetail>> = _state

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
        }
    }
}
