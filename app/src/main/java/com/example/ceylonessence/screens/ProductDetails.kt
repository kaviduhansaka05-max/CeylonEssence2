package com.example.ceylonessence.screens

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ceylonessence.viewmodels.AuthState
import kotlinx.coroutines.delay

@Composable
fun ProfileDetailsScreen(state: AuthState, onBack: () -> Unit) {
    val context = LocalContext.current
    var isOnline by remember { mutableStateOf(checkConnection(context)) }
    var statusMessage by remember { mutableStateOf(if (isOnline) "🌐 Online" else "⚠️ Connectivity lost") }

    // 🔁 Observe network changes
    DisposableEffect(Unit) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                isOnline = true
                statusMessage = "✅ Back online"
            }

            override fun onLost(network: Network) {
                isOnline = false
                statusMessage = "⚠️ Connectivity lost"
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        cm.registerNetworkCallback(request, callback)
        onDispose { cm.unregisterNetworkCallback(callback) }
    }

    // 🔄 Reset message after few seconds
    LaunchedEffect(statusMessage) {
        if (statusMessage == "✅ Back online") {
            delay(2000)
            statusMessage = "🌐 Online"
        }
    }

    val bgColor = when {
        statusMessage.contains("lost") -> Color(0x33FF1744)
        statusMessage.contains("Back") -> Color(0x334CAF50)
        else -> Color(0x332196F3)
    }
    val textColor = when {
        statusMessage.contains("lost") -> Color(0xFFFF1744)
        statusMessage.contains("Back") -> Color(0xFF4CAF50)
        else -> Color(0xFF2196F3)
    }

    // 🧾 User Info
    val name = state.user?.name ?: "Guest User"
    val email = state.user?.email ?: "guest@example.com"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Profile Details",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )

        Spacer(modifier = Modifier.height(30.dp))

        // 🧍 Name card
        ProfileInfoCard(title = "Full Name", value = name)
        Spacer(Modifier.height(14.dp))
        ProfileInfoCard(title = "Email", value = email)
        Spacer(Modifier.height(14.dp))

        // 🌐 Connectivity
        Surface(
            color = bgColor,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Network: $statusMessage",
                color = textColor,
                modifier = Modifier.padding(12.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53955))
        ) {
            Text("← Back", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

/* ---------------- Helper composables ---------------- */
@Composable
private fun ProfileInfoCard(title: String, value: String) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B1F))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = Color(0xFF9E9E9E),
                fontSize = 14.sp
            )
            Text(
                text = value,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            )
        }
    }
}

/* ---------------- Network helper ---------------- */
private fun checkConnection(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
}
