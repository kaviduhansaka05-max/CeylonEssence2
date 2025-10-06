package com.example.ceylonessence

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.fragment.app.FragmentActivity
import com.example.ceylonessence.screens.*
import com.example.ceylonessence.viewmodels.AuthViewModel

enum class AppScreen {
    Splash, login, Home, product, cart, account, productdescription, register, wishlist, PaymentMethods, checkout_page, order_details
}

@Composable
fun CeylonEssenceApp(
    vm: AuthViewModel,
    navController: NavHostController = rememberNavController(),
    mainActivity: FragmentActivity
) {
    val state = vm.state.collectAsStateWithLifecycle().value

    val startDestination = when {
        !state.ready -> AppScreen.Splash.name
        state.user != null -> AppScreen.Home.name
        else -> AppScreen.login.name
    }

    MaterialTheme(colorScheme =
        if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
        Scaffold(
            bottomBar = {
                val route = navController.currentBackStackEntryAsState().value?.destination?.route
                if (route !in listOf(
                        AppScreen.Splash.name,
                        AppScreen.login.name,
                        AppScreen.productdescription.name,
                        AppScreen.register.name,
                        AppScreen.PaymentMethods.name,
                        AppScreen.checkout_page.name
                    )
                ) BottomNavigationBar(navController)
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding)
            ) {
                // Splash Screen
                composable(AppScreen.Splash.name) {
                    SplashScreen(navController)
                    LaunchedEffect(state.ready, state.user) {
                        if (state.ready) {
                            if (state.user != null) {
                                navController.navigate(AppScreen.Home.name) {
                                    popUpTo(AppScreen.Splash.name) { inclusive = true }
                                }
                            } else {
                                navController.navigate(AppScreen.login.name) {
                                    popUpTo(AppScreen.Splash.name) { inclusive = true }
                                }
                            }
                        }
                    }
                }

                // Login
                composable(AppScreen.login.name) {
                    LoginScreen(
                        state = state,
                        onLogin = { email, password -> vm.login(email, password) },
                        onGoRegister = { navController.navigate(AppScreen.register.name) },
                        onSuccess = {
                            navController.navigate(AppScreen.Home.name) {
                                popUpTo(AppScreen.login.name) { inclusive = true }
                            }
                        }
                    )
                }

                // Register
                composable(AppScreen.register.name) {
                    Register(
                        state = state,
                        onRegister = { name, email, password -> vm.register(name, email, password) },
                        onBack = { navController.popBackStack() },
                        onSuccess = {
                            navController.navigate(AppScreen.Home.name) {
                                popUpTo(AppScreen.login.name) { inclusive = true }
                            }
                        }
                    )
                }

                // Home
                composable(AppScreen.Home.name) {
                    HomeScreen(navController, state)
                }

                // Product list
                composable(AppScreen.product.name) {
                    ProductScreen(navController)
                }

                // Product details
                composable(AppScreen.productdescription.name) {
                    ProductDescriptionPage(navController)
                }

                // Cart
                composable(AppScreen.cart.name) {
                    CartView(navController)
                }

                // Account
                composable(AppScreen.account.name) {
                    MyaccountView(
                        navController = navController,
                        onLogout = {
                            vm.logout()
                            navController.navigate(AppScreen.login.name) { popUpTo(0) }
                        },
                        state = state,
                        mainActivity = mainActivity
                    )
                }

                // Wishlist
                composable(AppScreen.wishlist.name) {
                    WishlistScreen(navController)
                }

                // Payment Methods
                composable(AppScreen.PaymentMethods.name) {
                    PaymentMethodsScreen(navController)
                }


                //  Checkout Page (with biometric support)
                composable("checkout_page/{total}") { backStackEntry ->
                    val total = backStackEntry.arguments?.getString("total")?.toDoubleOrNull() ?: 0.0
                    CheckoutPage(
                        navController = navController,
                        total = total,
                        mainActivity = mainActivity // pass the activity here
                    )
                }
                // Order Details
                composable(AppScreen.order_details.name) {
                    OrderDetailsScreen(navController)
                }


            }
        }
    }
}
