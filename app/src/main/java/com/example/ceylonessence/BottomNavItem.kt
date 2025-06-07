package com.example.ceylonessence

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ceylonessence.R

data class BottomNavItem(
    val screen: AppScreen,
    val icon: ImageVector,
    @StringRes val label: Int
)

val bottomNavItems = listOf(
    BottomNavItem(AppScreen.Home, Icons.Default.Home, R.string.bottom_home),
    BottomNavItem(AppScreen.product, Icons.Default.ShoppingCart, R.string.bottom_product) // Assuming you have a string resource for the product label
)

