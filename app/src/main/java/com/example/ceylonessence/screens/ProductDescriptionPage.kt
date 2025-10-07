package com.example.ceylonessence.screens

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.ceylonessence.data.Product
import com.example.ceylonessence.data.WishlistStore
import com.example.ceylonessence.data.CartStore
import com.example.ceylonessence.data.ExternalDescriptions
import com.example.ceylonessence.data.ExternalInfo
import com.example.ceylonessence.data.remote.ProductRepository
import com.example.ceylonessence.di.LocalApi

@Composable
fun ProductDescriptionPage(navController: NavHostController) {
    val api = LocalApi.current ?: run { Text("API not available"); return }
    val ctx = LocalContext.current
    val repo = remember { ProductRepository(api, ctx) }

    val id = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<String>("productId")

    var product by remember { mutableStateOf<Product?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var extraInfo by remember { mutableStateOf<ExternalInfo?>(null) }

    // 🚀 Load product + extra info from GitHub
    LaunchedEffect(id) {
        if (id == null) {
            error = "No product ID"
            loading = false
            return@LaunchedEffect
        }
        loading = true
        runCatching { repo.one(id) }
            .onSuccess { product = it; error = null }
            .onFailure { error = it.message ?: "Failed to load product" }
        loading = false

        // Fetch external info (shared JSON)
        extraInfo = ExternalDescriptions.fetch()
    }

    when {
        loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Error: $error", color = MaterialTheme.colorScheme.error)
        }

        product != null -> {
            val p = product!!
            val config = LocalConfiguration.current
            val isLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE

            if (isLandscape) {
                // 💻 LANDSCAPE MODE: image left, scrollable content right
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Image Panel
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        tonalElevation = 6.dp,
                        modifier = Modifier
                            .weight(0.6f)
                            .fillMaxHeight()
                    ) {
                        ProductImage(
                            raw = p.image_url,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Right Scrollable Info Panel
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { navController.navigateUp() }) {
                                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    p.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            ProductInfoSection(p, navController, extraInfo)
                        }
                    }
                }
            } else {
                // 📱 PORTRAIT MODE: image top, scroll content below
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            p.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        tonalElevation = 6.dp
                    ) {
                        ProductImage(
                            raw = p.image_url,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp),
                            contentScale = ContentScale.Crop
                        )
                    }

                    ProductInfoSection(p, navController, extraInfo)
                }
            }
        }
    }
}

@Composable
private fun ProductInfoSection(
    p: Product,
    navController: NavHostController,
    extra: ExternalInfo? = null
) {
    var seeMore by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    var inWishlist by remember { mutableStateOf(WishlistStore.isInWishlist(ctx, p.id)) }
    var debugMsg by remember { mutableStateOf("") }

    ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(p.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                StatusPill("In Stock")
            }

            // Wishlist toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = inWishlist,
                    onCheckedChange = {
                        try {
                            inWishlist = WishlistStore.toggle(ctx, p)
                            debugMsg = if (inWishlist) "Added to wishlist" else "Removed from wishlist"
                        } catch (e: Exception) {
                            debugMsg = "Toggle error: ${e.message}"
                        }
                    }
                )
                Text(
                    if (inWishlist) "In Wishlist" else "Add to Wishlist",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (debugMsg.isNotEmpty()) {
                Text(
                    text = debugMsg,
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            // Price
            Text(
                text = "Rs. %,.2f".format(p.price),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )

            // API Description
            if (!p.description.isNullOrBlank()) {
                val maxChars = 100
                val desc = if (seeMore || p.description!!.length <= maxChars)
                    p.description!!
                else
                    p.description!!.take(maxChars) + "..."
                Text(desc, style = MaterialTheme.typography.bodyMedium)
                if (p.description!!.length > maxChars) {
                    TextButton(onClick = { seeMore = !seeMore }) {
                        Text(if (seeMore) "See less" else "See more")
                    }
                }
            }

            // External JSON info (cleaned)
            if (extra != null) {
                Spacer(Modifier.height(8.dp))
                Divider(thickness = 1.dp, color = Color(0x33FFFFFF))
                if (extra.ingredients.isNotEmpty()) {
                    Text("Ingredients:", fontWeight = FontWeight.SemiBold)
                    extra.ingredients.forEach {
                        Text("• $it", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                extra.usage?.let {
                    Spacer(Modifier.height(6.dp))
                    Text("Usage: $it", style = MaterialTheme.typography.bodyMedium)
                }
                extra.benefits?.let {
                    Spacer(Modifier.height(6.dp))
                    Text("Benefits: $it", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Add to cart button (no Buy Now)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    CartStore.add(ctx, p, qty = 1)
                    Toast.makeText(ctx, "Added to cart", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE53955),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text("Add to Cart")
            }

            // Back button
            TextButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.Start)
            ) {
                Text("Back to Products")
            }
        }
    }
}

@Composable
private fun StatusPill(text: String) {
    Surface(shape = CircleShape, color = Color(0xFFDFF4E5), contentColor = Color(0xFF1E8E3E)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}
