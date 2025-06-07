// File: ui/theme/Type.kt
package com.example.ceylonessence.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Default Typography used across the app
val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        lineHeight = 54.sp,
        letterSpacing = 0.2.sp
    ),
    // ... other standard text styles
)

// Define custom styles separately
val ShopByCategoryTextStyle = TextStyle(
    fontFamily = FontFamily.Default,
    fontSize = 20.sp,
    lineHeight = 54.sp,
    letterSpacing = 0.2.sp
)