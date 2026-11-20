package com.raad.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.raad.app.data.AppSettings
import com.raad.app.data.Cart
import com.raad.app.data.Session

// Colors of the Ra’ad brand, taken from the app icon: red, yellow, white and navy text
private val RaadColors = lightColorScheme(
    primary = Color(0xFFE70013),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFF5B921),
    onSecondary = Color(0xFF14182B),
    secondaryContainer = Color(0xFFFFE9A8),
    onSecondaryContainer = Color(0xFF14182B),
    background = Color(0xFFFFF8F1),
    onBackground = Color(0xFF14182B),
    surface = Color(0xFFFFF8F1),
    onSurface = Color(0xFF14182B),
    error = Color(0xFFB3261E)
)

// Rounder corners for cards, text fields and dialogs
private val RaadShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RaadApp() {
    // The language chosen in the profile applies to every screen at once
    LocalizedContent(AppSettings.language) {
        MaterialTheme(colorScheme = RaadColors, shapes = RaadShapes) {
            Surface(
                modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                color = MaterialTheme.colorScheme.background
            ) {
                val nav = rememberNavController()
                val start = if (Session.user != null) "home" else "login"

                // Clears the session and the cart, then goes back to the login screen
                val logout: () -> Unit = {
                    Session.clear()
                    Cart.clear()
                    nav.navigate("login") { popUpTo("home") { inclusive = true } }
                }

                NavHost(navController = nav, startDestination = start) {
                    composable("login") {
                        LoginScreen(
                            onLoggedIn = { nav.navigate("home") { popUpTo("login") { inclusive = true } } },
                            onGoRegister = { nav.navigate("register") }
                        )
                    }
                    composable("register") {
                        RegisterScreen(
                            onRegistered = { nav.navigate("home") { popUpTo("login") { inclusive = true } } },
                            onGoLogin = { nav.popBackStack() }
                        )
                    }
                    composable("home") {
                        // Clients see the restaurants, drivers see their deliveries
                        if (Session.user?.role == "client") {
                            RestaurantsScreen(
                                onOpenRestaurant = { id -> nav.navigate("menu/$id") },
                                onOpenOrders = { nav.navigate("orders") },
                                onOpenProfile = { nav.navigate("profile") },
                                onLogout = logout
                            )
                        } else {
                            DriverScreen(
                                onOpenProfile = { nav.navigate("profile") },
                                onLogout = logout
                            )
                        }
                    }
                    composable("profile") {
                        ProfileScreen(onBack = { nav.popBackStack() }, onLogout = logout)
                    }
                    composable(
                        route = "menu/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { entry ->
                        MenuScreen(
                            restaurantId = entry.arguments?.getString("id").orEmpty(),
                            onBack = { nav.popBackStack() },
                            onOpenCart = { nav.navigate("cart") },
                            onLogout = logout
                        )
                    }
                    composable("cart") {
                        CartScreen(
                            onBack = { nav.popBackStack() },
                            onCheckout = { nav.navigate("checkout") }
                        )
                    }
                    composable("checkout") {
                        CheckoutScreen(
                            onBack = { nav.popBackStack() },
                            onOrderPlaced = { id -> nav.navigate("order/$id") { popUpTo("home") } },
                            onLogout = logout
                        )
                    }
                    composable("orders") {
                        HistoryScreen(
                            onBack = { nav.popBackStack() },
                            onOpenOrder = { id -> nav.navigate("order/$id") },
                            onLogout = logout
                        )
                    }
                    composable(
                        route = "order/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { entry ->
                        OrderScreen(
                            orderId = entry.arguments?.getString("id").orEmpty(),
                            onBackToRestaurants = { nav.popBackStack("home", false) },
                            onLogout = logout
                        )
                    }
                }
            }
        }
    }
}
