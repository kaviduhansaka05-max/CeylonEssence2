@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ceylonessence.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.ceylonessence.data.Product
import com.example.ceylonessence.data.WishlistStore

@Composable
fun WishlistScreen(navController: NavHostController) {
    val context = LocalContext.current
    var items by remember { mutableStateOf(WishlistStore.load(context)) }

    Scaffold(
        topBar = {

            Text(
                text = "Wishlist count: ${items.size}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(8.dp)
            )

            TopAppBar(
                title = { Text("My Wishlist") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No products in your wishlist yet.")
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(items) { p ->
                    // ✅ Use ProductCard but reconstruct Product for navigation
                    val product = Product(
                        id = p.id,
                        name = p.name,
                        price = p.price,
                        image_url = p.image_url
                    )
                    ProductCard(
                        product = product,
                        onView = {
                            navController.currentBackStackEntry
                                ?.savedStateHandle?.set("productId", p.id)
                            navController.navigate("productdescription")
                        },
                        onAddToCart = { /* future */ }
                    )
                }
            }
        }
    }
}
