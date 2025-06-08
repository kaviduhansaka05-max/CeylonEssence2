package com.example.ceylonessence

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ceylonessence.R

data class BottomNavItem(
    val screen: AppScreen,
    val iconRes: Int, // drawable image resource
    @StringRes val label: Int
)

val bottomNavItems = listOf(
    BottomNavItem(AppScreen.Home, R.drawable.homeicon, R.string.bottom_home),
    BottomNavItem(AppScreen.product, R.drawable.products, R.string.bottom_product),
    BottomNavItem(AppScreen.cart, R.drawable.cart, R.string.CartName),
    BottomNavItem(AppScreen.account, R.drawable.account, R.string.AccountName)
)
