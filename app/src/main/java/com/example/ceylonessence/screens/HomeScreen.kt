package com.example.ceylonessence.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
        imageSize: Dp = 60.dp // default size is 60.dp if not specified
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.width(120.dp)
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(imageSize)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Black
            )
        }
    }

    // New composable for Hot Sellers - image only
    @Composable
    fun HotSellerItem(
        iconRes: Int,
        imageSize: Dp = 200.dp ,
        modifier: Modifier = Modifier
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(imageSize)
                .clip(RoundedCornerShape(12.dp))
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 50.dp)
        ) {

            // Search bar
            var searchQuery by remember { mutableStateOf("") }

            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.searchbar),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.search),
                        contentDescription = "Search",
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colorResource(id = R.color.Searchbar),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )

            // Carousel placeholder
            CarouselView()

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(id = R.string.shop_by_catogary),
                    style = ShopByCategoryTextStyle,
                    modifier = Modifier
                        .padding(start = 8.dp, bottom = 12.dp)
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
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    items(categories) { category ->
                        CategoryIconItem(
                            iconRes = category.first,
                            label = stringResource(id = category.second)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)

                ) {
                    Text(
                        text = stringResource(id = R.string.HottsellerTitle),
                        style = ShopByCategoryTextStyle,
                        modifier = Modifier
                            .padding(start = 8.dp, bottom = 16.dp)
                            .padding(vertical = 10.dp)
                    )

                    val hotSellers = listOf(
                        R.drawable.hotseller1,
                        R.drawable.hotseller1,
                        R.drawable.hotseller1,
                        R.drawable.hotseller1,
                        R.drawable.hotseller1,
                        R.drawable.hotseller1
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    ) {
                        items(hotSellers) { hotSeller ->
                            HotSellerItem(
                                iconRes = hotSeller,
                                imageSize = 220.dp,
                            )
                        }
                    }


                }
            }
        }
    }
}
