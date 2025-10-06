package com.example.ceylonessence.screens

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ceylonessence.R
import com.example.ceylonessence.data.CartStore
import com.example.ceylonessence.data.CartStore.CartItem

@Composable
fun CartView(navController: NavHostController) {
    val ctx = LocalContext.current
    var items by remember { mutableStateOf(CartStore.load(ctx)) }

    fun refresh() { items = CartStore.load(ctx) }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (items.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Your cart is empty", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { navController.popBackStack() }) { Text("Back to shop") }
        }
        return
    }

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            // Items
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Text(
                    text = stringResource(id = R.string.shopping_cart_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(16.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(items, key = { it.product.id }) { line ->
                        CartItemRow(
                            line = line,
                            onInc = { CartStore.inc(ctx, line.product.id); refresh() },
                            onDec = { CartStore.dec(ctx, line.product.id); refresh() },
                            onRemove = { CartStore.remove(ctx, line.product.id); refresh() }
                        )
                    }
                }
            }

            Spacer(Modifier.width(24.dp))

            Box(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                CartSummaryPanel(
                    itemCount = items.sumOf { it.qty },
                    subtotal = items.sumOf { it.product.price * it.qty },
                    onCheckout = {
                        val total = items.sumOf { it.product.price * it.qty }
                        navController.navigate("checkout_page/$total")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    } else {
        // Portrait
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(id = R.string.shopping_cart_title),
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                items(items, key = { it.product.id }) { line ->
                    CartItemRow(
                        line = line,
                        onInc = { CartStore.inc(ctx, line.product.id); refresh() },
                        onDec = { CartStore.dec(ctx, line.product.id); refresh() },
                        onRemove = { CartStore.remove(ctx, line.product.id); refresh() }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            CartSummaryPanel(
                itemCount = items.sumOf { it.qty },
                subtotal = items.sumOf { it.product.price * it.qty },
                onCheckout = {
                    val total = items.sumOf { it.product.price * it.qty }
                    navController.navigate("checkout_page/$total")
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun CartItemRow(
    line: CartItem,
    onInc: () -> Unit,
    onDec: () -> Unit,
    onRemove: () -> Unit
) {
    ElevatedCard(shape = RoundedCornerShape(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(
                raw = line.product.image_url,
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(line.product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Rs. %,.2f".format(line.product.price), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onDec, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) { Text("-") }
                Text("${line.qty}", modifier = Modifier.width(32.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                OutlinedButton(onClick = onInc, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(36.dp)) { Text("+") }
            }

            IconButton(onClick = onRemove) { Icon(Icons.Default.Delete, contentDescription = "Remove") }
        }
    }
}

@Composable
private fun CartSummaryPanel(
    itemCount: Int,
    subtotal: Double,
    onCheckout: () -> Unit,
    onBack: () -> Unit
) {
    val shippingLabel = stringResource(id = R.string.summary_shipping_free)
    val total = subtotal // free shipping

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(text = stringResource(id = R.string.summary_title), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            SummaryRow(stringResource(id = R.string.summary_items), "$itemCount")
            SummaryRow(stringResource(id = R.string.summary_subtotal), "Rs. %,.2f".format(subtotal))
            SummaryRow(stringResource(id = R.string.summary_shipping), shippingLabel)
            SummaryRow(stringResource(id = R.string.summary_total), "Rs. %,.2f".format(total), bold = true)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Text(stringResource(id = R.string.checkout_button))
            }
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
                Text(stringResource(id = R.string.back_to_shop))
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false, color: Color = MaterialTheme.colorScheme.onSurface) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = color, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(text = value, color = color, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
    }
}
