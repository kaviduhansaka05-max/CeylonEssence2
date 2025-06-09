package com.example.ceylonessence.screens

import android.content.res.Configuration
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.ceylonessence.R
import com.example.ceylonessence.ui.theme.ShopByCategoryTextStyle
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(navController: NavHostController) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    @Composable
    fun CategoryIconItem(
        iconRes: Int,
        label: String,
        imageSize: Dp = 80.dp
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(8.dp)
                .width(110.dp)
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(imageSize)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colorResource(id = R.color.white))
                    .shadow(6.dp, RoundedCornerShape(20.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onBackground)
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

    if (isLandscape) {
        // LANDSCAPE MODE: Carousel fixed on the left, rest on the right
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(16.dp)
                    .padding(top = 65.dp)
            ) {
                CarouselView(

                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Column {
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

                    Text(
                        text = stringResource(id = R.string.Review),
                        style = ShopByCategoryTextStyle,
                        modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
                    )

                    val reviewList = listOf(
                        R.drawable.homereview1,
                        R.drawable.homecustomer2,
                        R.drawable.customerrevoew3
                    )

                    val reviewListState = rememberLazyListState()
                    val coroutineScope = rememberCoroutineScope()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    ) {
                        LazyRow(
                            state = reviewListState,
                            contentPadding = PaddingValues(horizontal = 48.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(reviewList) { review ->
                                HotSellerItem(iconRes = review)
                            }
                        }

                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    val target = maxOf(reviewListState.firstVisibleItemIndex - 1, 0)
                                    reviewListState.animateScrollToItem(target)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .background(Color.White.copy(alpha = 0.7f), shape = CircleShape)
                                .padding(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Scroll Left"
                            )
                        }

                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    val target = minOf(
                                        reviewListState.firstVisibleItemIndex + 1,
                                        reviewList.size - 1
                                    )
                                    reviewListState.animateScrollToItem(target)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .background(Color.White.copy(alpha = 0.7f), shape = CircleShape)
                                .padding(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "Scroll Right"
                            )
                        }
                    }
                }
            }
        }
    } else {
        // PORTRAIT MODE: Your original layout
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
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

                CarouselView()

                Spacer(modifier = Modifier.height(24.dp))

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

                Text(
                    text = stringResource(id = R.string.Review),
                    style = ShopByCategoryTextStyle,
                    modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
                )

                val reviewList = listOf(
                    R.drawable.homereview1,
                    R.drawable.homecustomer2,
                    R.drawable.customerrevoew3
                )

                val reviewListState = rememberLazyListState()
                val coroutineScope = rememberCoroutineScope()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    LazyRow(
                        state = reviewListState,
                        contentPadding = PaddingValues(horizontal = 48.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(reviewList) { review ->
                            HotSellerItem(iconRes = review)
                        }
                    }

                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                val target = maxOf(reviewListState.firstVisibleItemIndex - 1, 0)
                                reviewListState.animateScrollToItem(target)
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .background(Color.White.copy(alpha = 0.7f), shape = CircleShape)
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Scroll Left"
                        )
                    }

                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                val target = minOf(
                                    reviewListState.firstVisibleItemIndex + 1,
                                    reviewList.size - 1
                                )
                                reviewListState.animateScrollToItem(target)
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .background(Color.White.copy(alpha = 0.7f), shape = CircleShape)
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Scroll Right"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
