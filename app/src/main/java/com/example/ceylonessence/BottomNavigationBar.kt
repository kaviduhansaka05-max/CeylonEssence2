package com.example.ceylonessence

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val isDarkMode = isSystemInDarkTheme()

    val backgroundColor = if (isDarkMode) Color.Black else Color.White
    val selectedIconAndTextColor = if (isDarkMode) Color.White else MaterialTheme.colorScheme.primary
    val unselectedIconAndTextColor = if (isDarkMode) Color.LightGray else Color.Gray

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = backgroundColor,
        tonalElevation = 8.dp,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
    ) {
        bottomNavItems.forEach { item ->
            val isSelected = currentRoute == item.screen.name
            NavigationBarItem(
                icon = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = item.iconRes),
                            contentDescription = stringResource(id = item.label),
                            modifier = Modifier.size(24.dp),
                            // Tint the icon based on selected/unselected and dark mode
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                                if (isSelected) selectedIconAndTextColor else unselectedIconAndTextColor
                            )
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(selectedIconAndTextColor, shape = RoundedCornerShape(50))
                            )
                        }
                    }
                },
                label = {
                    Text(
                        text = stringResource(id = item.label),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSelected) selectedIconAndTextColor else unselectedIconAndTextColor
                        )
                    )
                },
                selected = isSelected,
                onClick = {
                    if (currentRoute != item.screen.name) {
                        navController.navigate(item.screen.name) {
                            popUpTo(AppScreen.Home.name) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = selectedIconAndTextColor,
                    unselectedIconColor = unselectedIconAndTextColor,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}