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
import androidx.compose.ui.text.style.TextAlign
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
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Your cart is empty", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { navController.popBackStack() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53955))
            ) { Text("Back to shop", color = Color.White) }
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(
                raw = line.product.image_url,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(line.product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    "Rs. %,.2f".format(line.product.price),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onDec,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(36.dp)
                ) { Text("-") }

                Text(
                    "${line.qty}",
                    modifier = Modifier.width(32.dp),
                    textAlign = TextAlign.Center
                )

                OutlinedButton(
                    onClick = onInc,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(36.dp)
                ) { Text("+") }
            }

            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "Remove")
            }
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
    val total = subtotal

    // 💗 Soft pink translucent background
    val cardColor = Color(0xFFFFCDD2).copy(alpha = 0.3f)
    val textColor = Color.White

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = cardColor)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = stringResource(id = R.string.summary_title),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = textColor
            )

            Spacer(Modifier.height(8.dp))

            SummaryRow("Items", "$itemCount", textColor)
            SummaryRow("Subtotal", "Rs. %,.2f".format(subtotal), textColor)
            SummaryRow("Shipping", shippingLabel, textColor)
            SummaryRow("TOTAL", "Rs. %,.2f".format(total), textColor, bold = true)

            Spacer(Modifier.height(14.dp))

            // 🔴 Red checkout button
            Button(
                onClick = onCheckout,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53955))
            ) {
                Text(
                    text = stringResource(id = R.string.checkout_button),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
                Text("<Back to shop", color = textColor.copy(alpha = 0.9f))
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    color: Color,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = color,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            color = color,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
    }
}
