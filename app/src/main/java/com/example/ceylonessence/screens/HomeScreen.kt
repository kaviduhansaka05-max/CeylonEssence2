package com.example.ceylonessence.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.ceylonessence.R
import com.example.ceylonessence.ui.theme.ShopByCategoryTextStyle

@Composable
fun HomeScreen(navController: NavHostController) {

    @Composable
    fun CategoryIconItem(
        iconRes: Int,
        label: String,
        imageSize: Dp = 80.dp // Increased size (was 60.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(8.dp)
                .width(110.dp) // Increased width (was 100.dp)
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(imageSize)
                    .clip(RoundedCornerShape(20.dp)) // Slightly more rounded
                    .background(colorResource(id = R.color.white))
                    .shadow(6.dp, RoundedCornerShape(20.dp)) // Slightly deeper shadow
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Black
            )
        }
    }

    @Composable
    fun HotSellerItem(
        iconRes: Int,
        modifier: Modifier = Modifier
    ) {
        val cornerRadius = 20.dp

        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = Color.White,
            tonalElevation = 4.dp,
            shadowElevation = 4.dp,
            modifier = modifier
                .height(250.dp)
                .width(160.dp)
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Search bar
            var searchQuery by remember { mutableStateOf("") }

            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.searchbar),
                        color = Color.Gray
                    )
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.search),
                        contentDescription = "Search",
                        tint = Color.Gray
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colorResource(id = R.color.Searchbar),
                    unfocusedContainerColor = colorResource(id = R.color.Searchbar),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Carousel placeholder
            CarouselView()

            Spacer(modifier = Modifier.height(24.dp))

            // Shop by Category
            Text(
                text = stringResource(id = R.string.shop_by_catogary),
                style = ShopByCategoryTextStyle,
                modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
            )

            val categories = listOf(
                R.drawable.catogary2 to R.string.catogary1,
                R.drawable.catogary1 to R.string.catogary2,
                R.drawable.catogary3 to R.string.catogary3,
                R.drawable.catogary4 to R.string.catogary4,
                R.drawable.catogary5 to R.string.catogary5,
                R.drawable.cosmetics6 to R.string.catogary6
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    CategoryIconItem(
                        iconRes = category.first,
                        label = stringResource(id = category.second)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Hot Sellers
            Text(
                text = stringResource(id = R.string.HottsellerTitle),
                style = ShopByCategoryTextStyle,
                modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
            )

            val hotSellers = listOf(
                R.drawable.hotseller1,
                R.drawable.hotseller1,
                R.drawable.hotseller1,
                R.drawable.hotseller1,
                R.drawable.hotseller1
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(hotSellers) { hotSeller ->
                    HotSellerItem(iconRes = hotSeller)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
