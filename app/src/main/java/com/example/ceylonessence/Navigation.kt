package com.example.ceylonessence


import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ceylonessence.screens.CartView
import com.example.ceylonessence.screens.SplashScreen
import com.example.ceylonessence.screens.HomeScreen
import com.example.ceylonessence.screens.LoginScreen
import com.example.ceylonessence.screens.MyaccountView
import com.example.ceylonessence.screens.ProductDescriptionPage
import com.example.ceylonessence.screens.ProductScreen
import com.example.ceylonessence.screens.Register

enum class AppScreen {
    Splash,
    login,
    Home,
    product,
    cart,
    account,
    productdescription,
    register
}

@Composable
fun CeylonEssenceApp(navController: NavHostController = rememberNavController()) {
    Scaffold(
        bottomBar = {
            val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
            if (currentRoute != AppScreen.Splash.name && currentRoute != AppScreen.login.name && currentRoute != AppScreen.productdescription.name && currentRoute != AppScreen.register.name) {
                BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppScreen.Splash.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppScreen.Splash.name) {
                SplashScreen(navController)
            }
            composable(AppScreen.register.name) {
                Register(navController)
            }
            composable(AppScreen.productdescription.name) {
                ProductDescriptionPage(navController)
            }
            composable(AppScreen.account.name) {
                MyaccountView(navController)
            }
            composable(AppScreen.product.name) {
                ProductScreen(navController)
            }
            composable(AppScreen.cart.name) {
                CartView(navController)
            }
            composable(AppScreen.login.name) {
                LoginScreen(navController)
            }
            composable(AppScreen.Home.name) {
                HomeScreen(navController)
            }
        }
    }
}

