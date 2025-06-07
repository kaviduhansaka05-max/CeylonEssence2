package com.example.ceylonessence

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    NavigationBar {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(stringResource(item.label)) },
                selected = currentRoute == item.screen.name,
                onClick = {
                    if (currentRoute != item.screen.name) {
                        navController.navigate(item.screen.name) {
                            popUpTo(AppScreen.Home.name) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
    }
}
