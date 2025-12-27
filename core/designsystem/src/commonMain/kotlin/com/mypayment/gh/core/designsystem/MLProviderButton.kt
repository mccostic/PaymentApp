package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Provider Button - White button for selecting banks/providers
 *
 * Usage:
 * MLProviderButton(
 *     text = "MTN Mobile Money",
 *     onClick = { },
 *     colorIndicator = MoneyLinkColors.Yellow500
 * )
 */
@Composable
fun MLProviderButton(
    text: String,
    onClick: () -> Unit,
    colorIndicator: Color,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MLinkColors.White,
            contentColor = MLinkColors.Gray800
        ),
        shape = MLinkShapes.Large
    ) {
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colorIndicator)
            )
            Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
            }
            Text(
                text = text,
                style = MLinkTypography.ButtonMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        }
    }
}