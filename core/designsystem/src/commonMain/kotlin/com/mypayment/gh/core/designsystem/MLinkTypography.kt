package com.mypayment.gh.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ==================== TYPOGRAPHY ====================
object MLinkTypography {
    val Heading1 = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        color = MLinkColors.Gray900
    )

    val Heading2 = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = MLinkColors.Gray900
    )

    val Heading3 = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = MLinkColors.Gray900
    )

    val Heading4 = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = MLinkColors.Gray900
    )

    val BodyLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Normal,
        color = MLinkColors.Gray900
    )

    val Body = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        color = MLinkColors.Gray900
    )

    val BodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = MLinkColors.Gray900
    )

    val BodySmall = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        color = MLinkColors.Gray600
    )

    val Caption = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        color = MLinkColors.Gray500
    )

    val Button = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color.White
    )

    val ButtonMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color.White
    )
}