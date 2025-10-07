package com.example.ceylonessence.screens

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.ceylonessence.AppScreen
import com.example.ceylonessence.data.OfflineProducts
import com.example.ceylonessence.data.Product
import com.example.ceylonessence.data.CartStore
import com.example.ceylonessence.data.remote.ProductRepository
import com.example.ceylonessence.di.LocalApi
import com.example.ceylonessence.viewmodels.ProductVMFactory
import com.example.ceylonessence.viewmodels.ProductViewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/* ----------------------------- Connectivity Bar ----------------------------- */
@Composable
private fun ConnectivityStatusBar(context: Context) {
    var isOnline by remember { mutableStateOf(checkConnection(context)) }
    var message by remember { mutableStateOf(if (isOnline) "🌐 Online" else "⚠️ Connectivity lost") }
    var showBar by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (!isOnline) {
                    isOnline = true
                    message = "✅ Back online"
                    showBar = true
                }
            }

            override fun onLost(network: Network) {
                isOnline = false
                message = "⚠️ Connectivity lost"
                showBar = true
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        cm.registerNetworkCallback(request, callback)
        onDispose { cm.unregisterNetworkCallback(callback) }
    }

    LaunchedEffect(message) {
        if (message == "✅ Back online") {
            delay(2000)
            message = "🌐 Online"
        }
    }

    if (showBar) {
        val bgColor = when {
            message.contains("lost") -> Color(0x33FF1744)
            message.contains("Back") -> Color(0x334CAF50)
            else -> Color(0x332196F3)
        }
        val textColor = when {
            message.contains("lost") -> Color(0xFFFF1744)
            message.contains("Back") -> Color(0xFF4CAF50)
            else -> Color(0xFF2196F3)
        }

        Surface(
            color = bgColor,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 12.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = message,
                modifier = Modifier.padding(8.dp),
                color = textColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun checkConnection(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
}

/* ----------------------------- Main Screen ----------------------------- */
@Composable
fun ProductScreen(navController: NavHostController) {
    val api = LocalApi.current
    val context = LocalContext.current
    val offlineItems by remember { mutableStateOf(OfflineProducts.load(context)) }

    Column(Modifier.fillMaxSize()) {
        ConnectivityStatusBar(context)

        if (api == null) {
            if (offlineItems.isEmpty()) {
                EmptyOfflineState("No offline products found.\nPlace JSON in assets/productItems.json.")
            } else {
                ProductGrid(navController, items = offlineItems, offlineBanner = "Offline mode")
            }
            return@Column
        }

        val vm: ProductViewModel =
            viewModel(factory = ProductVMFactory(ProductRepository(api, context)))
        val state = vm.state.collectAsState().value
        LaunchedEffect(Unit) { vm.load() }

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.error != null || state.items.isEmpty() -> {
                if (offlineItems.isEmpty()) {
                    EmptyOfflineState("Offline: ${state.error ?: "no API data"}")
                } else {
                    ProductGrid(
                        navController,
                        items = offlineItems,
                        offlineBanner = "Offline data shown"
                    )
                }
            }
            else -> ProductGrid(navController, items = state.items)
        }
    }
}

/* ----------------------------- Empty State ----------------------------- */
@Composable
private fun EmptyOfflineState(msg: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = msg, color = MaterialTheme.colorScheme.error)
    }
}

/* ----------------------------- Product Grid ----------------------------- */
@Composable
private fun ProductGrid(
    navController: NavHostController,
    items: List<Product>,
    offlineBanner: String? = null
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    val minPrice = remember(items) { items.minOfOrNull { it.price } ?: 0.0 }.toFloat()
    val maxPrice = remember(items) { items.maxOfOrNull { it.price } ?: 0.0 }.toFloat()
    val categories = remember(items) {
        buildList {
            add("All")
            addAll(
                items.mapNotNull { it.category?.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .sorted()
            )
        }
    }

    var selectedCategory by remember(categories) { mutableStateOf("All") }
    var priceRange by remember(minPrice, maxPrice) { mutableStateOf(minPrice..maxPrice) }

    val filtered = remember(items, selectedCategory, priceRange) {
        items.filter { p ->
            val catOk =
                selectedCategory == "All" || p.category?.equals(selectedCategory, true) == true
            val priceOk = p.price.toFloat() in priceRange
            catOk && priceOk
        }
    }

    if (isLandscape) {
        // 🌄 Landscape: filter bar left, products right
        Row(Modifier.fillMaxSize().padding(8.dp)) {
            Column(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp)
            ) {
                Text(
                    "Products",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                if (!offlineBanner.isNullOrBlank()) {
                    AssistChip(
                        onClick = {},
                        label = { Text("Offline: $offlineBanner") },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color(0x33FF1744),
                            labelColor = Color(0xFFFF1744)
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                }

                FilterBar(
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onCategoryChange = { selectedCategory = it },
                    minPrice = minPrice,
                    maxPrice = maxPrice,
                    priceRange = priceRange,
                    onPriceChange = { priceRange = it }
                )
            }

            // ✅ Products on the right
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                items(filtered) { p ->
                    ProductCard(
                        product = p,
                        onView = {
                            navController.currentBackStackEntry?.savedStateHandle?.set("productId", p.id)
                            navController.navigate(AppScreen.productdescription.name)
                        },
                        onAddToCart = {
                            CartStore.add(context, p, qty = 1)
                            Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    } else {
        // 📱 Portrait (default)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(2) }) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Products",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = {
                            try {
                                navController.navigate(AppScreen.wishlist.name)
                            } catch (_: Exception) {
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Wishlist",
                                tint = Color(0xFFE53955)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    if (!offlineBanner.isNullOrBlank()) {
                        AssistChip(
                            onClick = {},
                            label = { Text("Offline: $offlineBanner") },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = Color(0x33FF1744),
                                labelColor = Color(0xFFFF1744)
                            )
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    FilterBar(
                        categories = categories,
                        selectedCategory = selectedCategory,
                        onCategoryChange = { selectedCategory = it },
                        minPrice = minPrice,
                        maxPrice = maxPrice,
                        priceRange = priceRange,
                        onPriceChange = { priceRange = it }
                    )
                }
            }

            items(filtered) { p ->
                ProductCard(
                    product = p,
                    onView = {
                        navController.currentBackStackEntry?.savedStateHandle?.set("productId", p.id)
                        navController.navigate(AppScreen.productdescription.name)
                    },
                    onAddToCart = {
                        CartStore.add(context, p, qty = 1)
                        Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

/* ----------------------------- Filter Bar ----------------------------- */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterBar(
    categories: List<String>,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    minPrice: Float,
    maxPrice: Float,
    priceRange: ClosedFloatingPointRange<Float>,
    onPriceChange: (ClosedFloatingPointRange<Float>) -> Unit
) {
    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            var expanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    categories.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            onCategoryChange(option)
                            expanded = false
                        })
                    }
                }
            }

            Text(
                "Price: Rs. ${priceRange.start.roundToInt()} - Rs. ${priceRange.endInclusive.roundToInt()}",
                style = MaterialTheme.typography.labelLarge
            )

            Slider(
                value = priceRange.start,
                onValueChange = { onPriceChange(it..priceRange.endInclusive.coerceAtLeast(it)) },
                valueRange = minPrice..maxPrice,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFE53955),
                    activeTrackColor = Color(0xFFE53955),
                    inactiveTrackColor = Color(0x33E53955)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Slider(
                value = priceRange.endInclusive,
                onValueChange = { onPriceChange(priceRange.start.coerceAtMost(it)..it) },
                valueRange = minPrice..maxPrice,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFE53955),
                    activeTrackColor = Color(0xFFE53955),
                    inactiveTrackColor = Color(0x33E53955)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/* ----------------------------- Product Card ----------------------------- */
@Composable
fun ProductCard(
    product: Product,
    onView: () -> Unit,
    onAddToCart: () -> Unit
) {
    ElevatedCard(shape = RoundedCornerShape(16.dp), onClick = onView) {
        Column {
            ProductImage(
                raw = product.image_url,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(bottom = 8.dp),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )

            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Rs. %,.2f".format(product.price),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    StatusPill("In Stock")
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = onAddToCart,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE53955),
                        contentColor = Color.White
                    )
                ) { Text("Add to Cart") }
            }
        }
    }
}

/* ----------------------------- Status Pill ----------------------------- */
@Composable
private fun StatusPill(text: String) {
    Surface(shape = CircleShape, color = Color(0xFFDFF4E5), contentColor = Color(0xFF1E8E3E)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
