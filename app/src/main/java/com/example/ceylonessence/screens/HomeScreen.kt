package com.example.ceylonessence.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.ceylonessence.R
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource

@Composable
fun HomeScreen(navController: NavHostController) {
    Box(
        modifier = Modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 50.dp)
                .clip(RoundedCornerShape(16.dp)) // All four corners rounded
                .height(400.dp)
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
                        painter = painterResource(id = R.drawable.search), // Replace with your search icon drawable
                        contentDescription = "Search",
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colorResource(id = R.color.Searchbar), // soft background
                    focusedIndicatorColor = Color.Transparent, // remove underline
                    unfocusedIndicatorColor = Color.Transparent // remove underline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )


            // Carousel below the search bar
            CarouselView()

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f) // Example: takes 80% of the width
                    .height(250.dp)
            ) {

            }
        }
        Column{

        }
    }
}
