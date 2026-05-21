package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography =
  Typography(
    // Feed post headline
    titleLarge = TextStyle(
      fontFamily = FontFamily.SansSerif,
      fontSize = 20.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = (-0.5).sp
    ),
    // Bot handle + timestamp
    labelMedium = TextStyle(
      fontFamily = FontFamily.SansSerif,
      fontSize = 13.sp,
      fontWeight = FontWeight.Medium,
      letterSpacing = 0.5.sp
    ),
    // Raw data numbers (fuel price)
    displaySmall = TextStyle(
      fontFamily = FontFamily.SansSerif,
      fontSize = 32.sp,
      fontWeight = FontWeight.ExtraBold,
      letterSpacing = (-1).sp
    ),
    // AI summary body text
    bodyMedium = TextStyle(
      fontFamily = FontFamily.SansSerif,
      fontSize = 15.sp,
      lineHeight = 22.sp,
      fontWeight = FontWeight.Normal
    ),
    bodyLarge = TextStyle(
      fontFamily = FontFamily.SansSerif,
      fontWeight = FontWeight.Normal,
      fontSize = 16.sp,
      lineHeight = 24.sp,
      letterSpacing = 0.5.sp
    )
  )
