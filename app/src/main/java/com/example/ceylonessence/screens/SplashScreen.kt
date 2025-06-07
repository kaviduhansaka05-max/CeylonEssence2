
package com.example.ceylonessence.screens

import androidx.compose.runtime.Composable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.ceylonessence.AppScreen
import com.example.ceylonessence.R
import kotlin.random.Random
import com.example.ceylonessence.Data.DataSource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp


@Composable
fun SplashScreen(navController: NavHostController) {
    val splashItems = DataSource.splashItems

    var currentIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while(true) {
            kotlinx.coroutines.delay(3000)
            currentIndex = (currentIndex + 1) % splashItems.size
        }
    }

    val currentItem = splashItems[currentIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(id = R.color.Splashscreen))
    ) {
        Image(
            painter = painterResource(id = currentItem.imageResId),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Just Text - no trailing block
            Text(
                text = stringResource(id = currentItem.titleResId),
                style = MaterialTheme.typography.headlineLarge,
                color = colorResource(id = R.color.white),
                modifier = Modifier.offset(y = (-46).dp) // moves text 46.dp up
            )
            Button(
                onClick = {
                    navController.navigate(AppScreen.login.name)
                },
                modifier = Modifier
                    .padding(bottom = 32.dp) // this will move the button up from the bottom by 32.dp
                    .padding(top = 16.dp)
                    .height(50.dp)
                    .fillMaxWidth(), // This will make the button expand fully
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(id = R.color.button)

                )
            ) {
                Text(text = stringResource(R.string.Login_button))
            }

        }

    }
}
