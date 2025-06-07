package com.example.ceylonessence.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ceylonessence.AppScreen
import com.example.ceylonessence.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


@Composable
fun LoginScreen(navController: NavHostController) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top, // Align content to the top
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Login Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp) // Increase the height to show more of the image
                    .offset(y = 12.dp), // Adjust the offset if needed
                contentScale = ContentScale.Fit // Or use ContentScale.FillWidth
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = 50.dp)  // moves the whole container down by 50dp
            ) {
                Text(
                    text = stringResource(R.string.login_header),
                    color = colorResource(R.color.black),
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        lineHeight = 54.sp,
                        letterSpacing = 0.2.sp
                    ),
                    modifier = Modifier.offset(y = 22.dp)  // optional fine tuning inside container
                )

                Text(
                    text = stringResource(R.string.login_to_acc),
                    color = colorResource(R.color.black),
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 18.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.2.sp
                    ),
                    modifier = Modifier.offset(x = (-7).dp, y = 52.dp)
                )

                var textState by remember { mutableStateOf("") }
                TextField(
                    value = textState,
                    onValueChange = { newValue -> textState = newValue },
                    label = { Text(text = stringResource(R.string.fullnamelogin)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                        .offset(y = 54.dp)
                )

                var textState1 by remember { mutableStateOf("") }
                TextField(
                    value = textState1,
                    onValueChange = { newValue -> textState = newValue },
                    label = { Text(text = stringResource(R.string.passwordlogin)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                        .offset(y = 54.dp)
                )
                Button(
                    onClick = {
                        navController.navigate(AppScreen.Home.name)
                    },
                    modifier = Modifier
                        .padding(top = 56.dp)
                        .height(50.dp)
                        .fillMaxWidth(), // Fill the width
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(id = R.color.button)
                    )
                ) {

                    Text(text = stringResource(R.string.Login_button))
                }


            }
        }
    }
}

