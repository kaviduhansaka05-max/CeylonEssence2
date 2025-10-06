package com.example.ceylonessence.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavHostController
import com.example.ceylonessence.data.CartStore
import com.example.ceylonessence.data.local.PaymentDataStore
import com.example.ceylonessence.data.orderstore.Order
import com.example.ceylonessence.data.orderstore.OrderStore
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutPage(
    navController: NavHostController,
    total: Double,
    mainActivity: FragmentActivity
) {
    val context = LocalContext.current
    val dataStore = remember { PaymentDataStore(context) }
    val orderStore = remember { OrderStore(context) }
    val scope = rememberCoroutineScope()

    var cardName by remember { mutableStateOf("") }
    var accountNumber by remember { mutableStateOf("") }
    var cvc by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var showOrderDialog by remember { mutableStateOf(false) }

    // 🎨 TextField Colors
    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = Color(0xFF1C1631),
        unfocusedContainerColor = Color(0xFF1C1631),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        cursorColor = Color(0xFFE53955),
        focusedLabelColor = Color(0xFFE53955),
        unfocusedLabelColor = Color.Gray
    )

    // 📍 Location Permission
    var showPermissionDeniedMessage by remember { mutableStateOf(false) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            fetchUserAddress(context, mainActivity) { fetchedAddress ->
                location = fetchedAddress
            }
        } else {
            showPermissionDeniedMessage = true
        }
    }

    if (showPermissionDeniedMessage) {
        Toast.makeText(context, "Location permission denied. Please enable it in Settings.", Toast.LENGTH_LONG).show()
        showPermissionDeniedMessage = false
    }

    // 🧾 Checkout UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B071E))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🔙 Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(Modifier.width(8.dp))
            Text("Checkout Summary", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(28.dp))

        // 🧾 Order Summary
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF1C1631))
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Order Summary", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                SummaryRow("Items Total", "Rs. %,.2f".format(total))
                SummaryRow("Shipping", "Free")
                Divider(Modifier.padding(vertical = 8.dp), color = Color.Gray)
                SummaryRow("Total Payable", "Rs. %,.2f".format(total), bold = true, color = Color(0xFFE53955))
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Payment Details", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))

        // 💳 Card Info
        OutlinedTextField(value = cardName, onValueChange = { cardName = it },
            label = { Text("Cardholder Name") }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, colors = fieldColors)

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(value = accountNumber, onValueChange = { accountNumber = it },
            label = { Text("Account / Card Number") }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = fieldColors)

        Spacer(Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value = expiryDate, onValueChange = { expiryDate = it },
                label = { Text("Expiry Date") }, modifier = Modifier.weight(1f),
                singleLine = true, colors = fieldColors)

            OutlinedTextField(value = cvc, onValueChange = { cvc = it },
                label = { Text("CVC") }, modifier = Modifier.weight(1f),
                singleLine = true, visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                colors = fieldColors)
        }

        Spacer(Modifier.height(14.dp))

        // 📍 Fetch Location
        Button(
            onClick = {
                val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                    fetchUserAddress(context, mainActivity) { fetchedAddress -> location = fetchedAddress }
                } else {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E2DE2))
        ) {
            Text("📍 Fetch Current Location", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(14.dp))

        // Address Field
        OutlinedTextField(
            value = location, onValueChange = { location = it },
            label = { Text("Delivery Address") },
            modifier = Modifier.fillMaxWidth(), colors = fieldColors
        )

        Spacer(Modifier.height(24.dp))

        // 💾 Saved Payment
        Button(
            onClick = {
                scope.launch {
                    dataStore.getPaymentInfo().collect { saved ->
                        accountNumber = saved["cardNumber"] ?: ""
                        cardName = saved["nameOnCard"] ?: ""
                        expiryDate = saved["expiryDate"] ?: ""
                        cvc = saved["securityCode"] ?: ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(55.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E2DE2))
        ) {
            Text("Use Saved Payment Info", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(28.dp))

        // 🔴 Confirm Payment
        Button(
            onClick = {
                showFingerprintPrompt(mainActivity, context) {
                    scope.launch {
                        val items = CartStore.load(context)
                        val order = Order(
                            orderId = UUID.randomUUID().toString(),
                            items = items.map { "${it.product.name} x${it.qty}" },
                            total = total,
                            address = location.ifEmpty { "No address provided" },
                            date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                        )
                        orderStore.saveOrder(order)
                        CartStore.clear(context)
                        showOrderDialog = true // ✅ Show success dialog
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(55.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53955))
        ) {
            Text("Confirm Payment", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }

    // 🎉 Success Pop-up Dialog
    if (showOrderDialog) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                TextButton(onClick = {
                    showOrderDialog = false
                    navController.navigate("Home") { popUpTo(0) }
                }) {
                    Text("OK", color = Color.White)
                }
            },
            title = {
                Text(
                    text = "Thank You for Your Order!",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE53955)
                )
            },
            text = {
                Text(
                    "Your order from *Ceylon Essence* has been successfully placed.\n\n" +
                            "It will be delivered within 3–5 business days.\n\n" +
                            "We appreciate your trust in us ❤️",
                    color = Color.White.copy(alpha = 0.9f)
                )
            },
            containerColor = Color(0xFF1C1631),
            shape = RoundedCornerShape(16.dp)
        )
    }
}

/* 🔐 Fingerprint verification */
fun showFingerprintPrompt(activity: FragmentActivity, context: Context, onSuccess: () -> Unit) {
    val biometricManager = BiometricManager.from(context)
    val canAuth = biometricManager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
    )
    if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
        Toast.makeText(context, "Fingerprint not available", Toast.LENGTH_SHORT).show()
        return
    }

    val executor: Executor = ContextCompat.getMainExecutor(context)
    val prompt = BiometricPrompt(
        activity, executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }
            override fun onAuthenticationError(code: Int, errString: CharSequence) {
                Toast.makeText(context, "Error: $errString", Toast.LENGTH_SHORT).show()
            }
        })
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Confirm Payment")
        .setSubtitle("Use fingerprint to complete the order")
        .setNegativeButtonText("Cancel")
        .build()
    prompt.authenticate(info)
}

/* 📍 Fetch user's current location */
@SuppressLint("MissingPermission")
fun fetchUserAddress(context: Context, activity: FragmentActivity, onAddressFound: (String) -> Unit) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
        if (location != null) {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                val fullAddress = "${address.getAddressLine(0)}\n${address.locality ?: ""}, ${address.countryName ?: ""}"
                onAddressFound(fullAddress)
            } else onAddressFound("Unable to get address")
        } else onAddressFound("Location not available")
    }.addOnFailureListener {
        onAddressFound("Failed to fetch location: ${it.localizedMessage}")
    }
}

/* 🧾 Summary Row */
@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false, color: Color = Color.White) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = color, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(text = value, color = color, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
    }
}
