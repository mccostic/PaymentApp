package com.mypayment.gh.core.designsystem

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ==================== TYPOGRAPHY ====================
// Colors are intentionally omitted so text inherits LocalContentColor from its container,
// enabling automatic dark/light theme support.
object MLinkTypography {
    val Heading1 = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold)
    val Heading2 = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold)
    val Heading3 = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    val Heading4 = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    val BodyLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Normal)
    val Body = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal)
    val BodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium)
    val BodySmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal)
    val Caption = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal)
    val Button = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    val ButtonMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
}
