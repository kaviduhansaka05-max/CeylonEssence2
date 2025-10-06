package com.example.ceylonessence.screens

import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ceylonessence.R
import com.example.ceylonessence.data.local.PaymentDataStore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val dataStore = remember { PaymentDataStore(context) }
    val scope = rememberCoroutineScope()

    var cardNumber by remember { mutableStateOf("") }
    var nameOnCard by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var securityCode by remember { mutableStateOf("") }
    var showSavedMessage by remember { mutableStateOf(false) }

    // Load saved data when screen opens
    LaunchedEffect(Unit) {
        dataStore.getPaymentInfo().collect { saved ->
            cardNumber = saved["cardNumber"] ?: ""
            nameOnCard = saved["nameOnCard"] ?: ""
            expiryDate = saved["expiryDate"] ?: ""
            securityCode = saved["securityCode"] ?: ""
        }
    }

    // Enable scroll to prevent overlap on smaller screens
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B071E))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🔙 Back Button + Title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Payment details",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        // 💳 Card Image (larger and visible)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp) // slightly taller
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF1E1A3C)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.card),
                contentDescription = "Card Preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(220.dp)
                    .clip(RoundedCornerShape(22.dp))
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // TextField Colors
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

        // 🧾 Card Number
        OutlinedTextField(
            value = cardNumber,
            onValueChange = { cardNumber = it },
            label = { Text("Card number") },
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // 👤 Name on Card
        OutlinedTextField(
            value = nameOnCard,
            onValueChange = { nameOnCard = it },
            label = { Text("Name on card") },
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(18.dp))

        // 🗓 Expiry + CVV
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = expiryDate,
                onValueChange = { expiryDate = it },
                label = { Text("Expiry date") },
                modifier = Modifier
                    .weight(1f)
                    .height(65.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = fieldColors
            )

            OutlinedTextField(
                value = securityCode,
                onValueChange = { securityCode = it },
                label = { Text("Security code") },
                modifier = Modifier
                    .weight(1f)
                    .height(65.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Save Button
        Button(
            onClick = {
                scope.launch {
                    dataStore.savePaymentInfo(cardNumber, nameOnCard, expiryDate, securityCode)
                    showSavedMessage = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53955))
        ) {
            Text("SAVE CHANGES", color = Color.White, fontWeight = FontWeight.Bold)
        }

        if (showSavedMessage) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(" Payment info saved locally", color = Color(0xFF4CAF50))
        }

        Spacer(modifier = Modifier.height(50.dp))
    }
}


