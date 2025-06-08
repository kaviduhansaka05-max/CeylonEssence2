package com.example.ceylonessence.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.ceylonessence.AppScreen
import com.example.ceylonessence.R
import com.example.ceylonessence.ui.theme.ShopByCategoryTextStyle
import androidx.compose.foundation.lazy.grid.items // For LazyVerticalGrid

@Composable
fun ProductItem(
    iconRes: Int,
    imageSize: Dp = 220.dp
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
@Composable
fun ProductScreen(navController: NavHostController) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
    ) {
        Text(
            text = stringResource(id = R.string.bottom_product), // You can rename this to "Products" if needed
            style = ShopByCategoryTextStyle,
            modifier = Modifier
                .padding(start = 8.dp, bottom = 16.dp)
                .padding(vertical = 10.dp)
        )

        val products = listOf(
            R.drawable.hotseller1,
            R.drawable.hotseller1,
            R.drawable.hotseller1,
            R.drawable.hotseller1,
            R.drawable.hotseller1,
            R.drawable.hotseller1
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2), // 2 columns
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(products) { product ->
                ProductItem(
                    iconRes = product,
                    imageSize = 300.dp, // Slightly smaller to fit grid nicely
                )
            }
        }
    }
}
