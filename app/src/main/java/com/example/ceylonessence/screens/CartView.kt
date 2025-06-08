package com.example.ceylonessence.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ceylonessence.R
import androidx.compose.ui.res.colorResource
@Composable
fun CartView(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(id = R.color.background))
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(id = R.string.shopping_cart_title),
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = colorResource(id = R.color.text_primary)
        )

        Spacer(modifier = Modifier.height(16.dp))

        repeat(3) {
            CartItem()
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        CartSummary(navController)
    }
}

@Composable
fun CartItem() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .background(colorResource(id = R.color.item_background), shape = RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.catogary1),
            contentDescription = stringResource(id = R.string.product_image_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp))
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.product_name),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colorResource(id = R.color.text_primary)
            )
            Text(
                text = stringResource(id = R.string.product_description),
                fontSize = 12.sp,
                color = colorResource(id = R.color.text_secondary)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(
                    colorResource(id = R.color.quantity_background),
                    RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text("2", color = colorResource(id = R.color.text_primary))
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "$44",
            fontWeight = FontWeight.Bold,
            color = colorResource(id = R.color.text_primary)
        )
    }
}

@Composable
fun CartSummary(navController: NavHostController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.cart_backgroun),
            contentDescription = stringResource(id = R.string.summary_background_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    colorResource(id = R.color.overlay),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.summary_title),
                color = colorResource(id = R.color.text_on_overlay),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            SummaryRow(stringResource(id = R.string.summary_items), "5")
            SummaryRow(stringResource(id = R.string.summary_subtotal), "$110")
            SummaryRow(stringResource(id = R.string.summary_shipping), stringResource(id = R.string.summary_shipping_free))
            SummaryRow(stringResource(id = R.string.summary_total), "$110", bold = true)

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { /* handle checkout */ },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(id = R.color.button)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(id = R.string.checkout_button),
                    color = colorResource(id = R.color.button_text)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(id = R.string.back_to_shop),
                color = colorResource(id = R.color.text_on_overlay),
                modifier = Modifier.clickable {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = colorResource(id = R.color.text_on_overlay),
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            color = colorResource(id = R.color.text_on_overlay),
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
    }
}
