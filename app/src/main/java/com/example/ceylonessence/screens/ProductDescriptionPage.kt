package com.example.ceylonessence.screens

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ceylonessence.R
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.ceylonessence.AppScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration

@Composable
fun ProductDescriptionPage(navController: NavHostController) {
    val pink = colorResource(id = R.color.primaryPink)
    var isExpanded by remember { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val fullDescription = stringResource(R.string.description)
    val collapsedDescription = if (fullDescription.length > 100) fullDescription.take(100) + "..." else fullDescription

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(pink)
                .padding(16.dp)
        ) {
            // Left side: product image
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(end = 8.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(modifier = Modifier.background(pink)) {
                    Column {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = { navController.navigate(AppScreen.product.name) }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                            Icon(Icons.Default.FavoriteBorder, contentDescription = "Favorite")
                        }

                        Image(
                            painter = painterResource(id = R.drawable.productdescription),
                            contentDescription = "Product Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            // Right side: description and details, scrollable
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 8.dp)
            ) {
                // Product Details Section (same as your existing code)

                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.product_name),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row {
                                Text(
                                    text = stringResource(R.string.original_price),
                                    style = TextStyle(textDecoration = TextDecoration.LineThrough),
                                    color = colorResource(id = R.color.priceRed)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.discounted_price),
                                    fontWeight = FontWeight.Bold,
                                    color = colorResource(id = R.color.priceGreen)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(text = stringResource(R.string.size))
                        Row {
                            listOf("S", "M", "L").forEach { size ->
                                Box(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .background(Color.LightGray, shape = RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(size, color = Color.Black)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(text = stringResource(R.string.about))

                        Text(
                            text = if (isExpanded) fullDescription else collapsedDescription,
                            color = Color.Gray
                        )

                        TextButton(onClick = { isExpanded = !isExpanded }) {
                            Text(
                                text = if (isExpanded) "View Less" else "View More",
                                color = colorResource(id = R.color.black),
                                fontSize = 14.sp,
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = {},
                                    colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.black))
                                ) {
                                    Text("-")
                                }
                                Text("2", modifier = Modifier.padding(horizontal = 8.dp))
                                Button(
                                    onClick = {},
                                    colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.black))
                                ) {
                                    Text("+")
                                }
                            }

                            Button(
                                onClick = {},
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.button))
                            ) {
                                Text(text = stringResource(R.string.add_to_cart), color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Portrait: your original vertical layout (no changes)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(pink)
                .verticalScroll(rememberScrollState())
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(modifier = Modifier.background(pink)) {
                    Column {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = { navController.navigate(AppScreen.product.name) }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                            Icon(Icons.Default.FavoriteBorder, contentDescription = "Favorite")
                        }

                        Image(
                            painter = painterResource(id = R.drawable.productdescription),
                            contentDescription = "Product Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            // Product Details Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.product_name),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row {
                            Text(
                                text = stringResource(R.string.original_price),
                                style = TextStyle(textDecoration = TextDecoration.LineThrough),
                                color = colorResource(id = R.color.priceRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.discounted_price),
                                fontWeight = FontWeight.Bold,
                                color = colorResource(id = R.color.priceGreen)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(text = stringResource(R.string.size))
                    Row {
                        listOf("S", "M", "L").forEach { size ->
                            Box(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .background(Color.LightGray, shape = RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(size, color = Color.Black)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(text = stringResource(R.string.about))

                    Text(
                        text = if (isExpanded) fullDescription else collapsedDescription,
                        color = Color.Gray
                    )

                    TextButton(onClick = { isExpanded = !isExpanded }) {
                        Text(
                            text = if (isExpanded) "View Less" else "View More",
                            color = colorResource(id = R.color.black),
                            fontSize = 14.sp,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = {},
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.black))
                            ) {
                                Text("-")
                            }
                            Text("2", modifier = Modifier.padding(horizontal = 8.dp))
                            Button(
                                onClick = {},
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.black))
                            ) {
                                Text("+")
                            }
                        }

                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.button))
                        ) {
                            Text(text = stringResource(R.string.add_to_cart), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
