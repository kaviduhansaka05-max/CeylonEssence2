package com.example.ceylonessence.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ceylonessence.data.orderstore.Order
import com.example.ceylonessence.data.orderstore.OrderStore
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun OrderDetailsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val orderStore = remember { OrderStore(context) }
    val scope = rememberCoroutineScope()

    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }

    LaunchedEffect(Unit) {
        scope.launch {
            orderStore.getOrders().collectLatest {
                orders = it.reversed() // newest first
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B071E))
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(Modifier.width(8.dp))
            Text("My Orders", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        if (orders.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No orders placed yet", color = Color.Gray, fontSize = 16.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(orders) { order ->
                    OrderCard(order)
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: Order) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1631))
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Order ID: ${order.orderId.take(10)}", color = Color(0xFFE53955), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Date: ${order.date}", color = Color.White, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            Text("Items:", color = Color.White, fontWeight = FontWeight.SemiBold)
            order.items.forEach {
                Text("- $it", color = Color.LightGray, fontSize = 14.sp)
            }
            Spacer(Modifier.height(10.dp))
            Text("Total: Rs. %,.2f".format(order.total), color = Color(0xFFE53955), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Address: ${order.address}", color = Color.White, fontSize = 14.sp)
        }
    }
}
