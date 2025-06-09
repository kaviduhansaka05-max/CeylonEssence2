package com.example.ceylonessence.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ceylonessence.R
import androidx.navigation.NavHostController

@Composable
fun MyaccountView(navController: NavHostController) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Profile Top Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(id = R.drawable.user_image),
                contentDescription = stringResource(id = R.string.profile_photo),
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Text(
                text = stringResource(id = R.string.profile_name),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                color = colors.onBackground,
                modifier = Modifier.padding(top = 12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Person",
                    tint = colors.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.person),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onBackground
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // For images that are black in dark mode, apply tint
                Image(
                    painter = painterResource(id = R.drawable.cart),
                    contentDescription = stringResource(id = R.string.your_favorites),
                    modifier = Modifier.size(28.dp),
                    colorFilter = ColorFilter.tint(colors.onBackground)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.your_favorites),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onBackground
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        ProfileMenuItem(
            imageResId = R.drawable.account,
            title = stringResource(id = R.string.your_favorites),
            modifier = Modifier.fillMaxWidth()
        )
        ProfileMenuItem(
            imageResId = R.drawable.payment,
            title = stringResource(id = R.string.payment),
            modifier = Modifier.fillMaxWidth()
        )
        ProfileMenuItem(
            imageResId = R.drawable.friends,
            title = stringResource(id = R.string.tell_your_friend),
            modifier = Modifier.fillMaxWidth()
        )
        ProfileMenuItem(
            imageResId = R.drawable.help,
            title = stringResource(id = R.string.promotions),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ProfileMenuItem(
    imageResId: Int,
    title: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { /* TODO: Handle click */ },
        color = colors.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = title,
                modifier = Modifier.size(28.dp),
                colorFilter = ColorFilter.tint(colors.onSurfaceVariant)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                color = colors.onSurfaceVariant
            )
        }
    }
}

