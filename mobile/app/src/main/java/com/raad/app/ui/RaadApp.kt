package com.raad.app.ui

import android.app.Activity
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.raad.app.R
import com.raad.app.data.AppSettings
import com.raad.app.data.Cart
import com.raad.app.data.Session
import com.raad.app.ui.theme.RaadTheme

// One button of the bottom navigation bar: the screen it opens, its label and its icon
private data class Tab(val route: String, val label: Int, val icon: String)

// A client has three tabs: restaurants, orders and profile
private val clientTabs = listOf(
    Tab("home", R.string.tab_home, "🍽"),
    Tab("orders", R.string.my_orders, "🧾"),
    Tab("profile", R.string.profile_title, "👤")
)

// A driver has two tabs: deliveries and profile
private val driverTabs = listOf(
    Tab("home", R.string.tab_deliveries, "🛵"),
    Tab("profile", R.string.profile_title, "👤")
)

// Root of the app: theme (light or dark), bottom navigation bar and all the screens
@Composable
fun RaadApp() {
    // The theme chosen in the profile: "dark", "light", or empty to follow the phone
    val darkTheme = when (AppSettings.theme) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    // Makes the icons of the status bar and navigation bar readable on our background
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    // The language chosen in the profile applies to every screen at once
    LocalizedContent(AppSettings.language) {
        RaadTheme(darkTheme = darkTheme) {
            // The surface fills the whole screen (even behind the system bars) so no light strip shows in dark mode
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                val nav = rememberNavController()
                val start = if (Session.user != null) "home" else "login"

                // The screen currently displayed, used to show the bottom bar and mark the active tab
                val currentEntry by nav.currentBackStackEntryAsState()
                val route = currentEntry?.destination?.route
                val tabs = if (Session.user?.role == "client") clientTabs else driverTabs
                // The bar is only shown on the main screens, not on login, menu, cart, checkout...
                val showBar = Session.user != null && tabs.any { it.route == route }

                // Clears the session and the cart, then goes back to the login screen
                val logout: () -> Unit = {
                    Session.clear()
                    Cart.clear()
                    nav.navigate("login") { popUpTo("home") { inclusive = true } }
                }

                Scaffold(
                    // safeDrawingPadding keeps the content away from the status bar, the gesture bar and the keyboard
                    modifier = Modifier.safeDrawingPadding(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
                    bottomBar = {
                        if (showBar) {
                            Column {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.background,
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
                                ) {
                                    tabs.forEach { tab ->
                                        NavigationBarItem(
                                            selected = route == tab.route,
                                            onClick = {
                                                if (tab.route == "home") {
                                                    // Back to the first screen of the app
                                                    nav.popBackStack("home", false)
                                                } else if (route != tab.route) {
                                                    // Open the tab on top of home, so "back" returns to home
                                                    nav.navigate(tab.route) {
                                                        popUpTo("home")
                                                        launchSingleTop = true
                                                    }
                                                }
                                            },
                                            icon = { Text(tab.icon, fontSize = 22.sp) },
                                            label = { Text(stringResource(tab.label)) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = nav,
                        startDestination = start,
                        modifier = Modifier.padding(innerPadding),
                        // Screens fade in and out instead of switching abruptly
                        enterTransition = { fadeIn(tween(220)) },
                        exitTransition = { fadeOut(tween(220)) },
                        popEnterTransition = { fadeIn(tween(220)) },
                        popExitTransition = { fadeOut(tween(220)) }
                    ) {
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
}
