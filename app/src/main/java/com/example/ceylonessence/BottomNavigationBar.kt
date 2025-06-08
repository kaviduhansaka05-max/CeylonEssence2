package com.example.ceylonessence
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    NavigationBar {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                icon = {
                    Image(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = stringResource(id = item.label),
                        modifier = Modifier.size(24.dp) // Adjust icon size as needed
                    )
                },
                label = { Text(stringResource(id = item.label)) },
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
