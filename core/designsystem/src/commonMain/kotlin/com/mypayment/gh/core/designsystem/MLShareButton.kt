package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Share Button - Special button for share options
 *
 * Usage:
 * MLShareButton(
 *     text = "Share as link",
 *     onClick = { },
 *     icon = { Icon(...) }
 * )
 */
@Composable
fun MLShareButton(
    text: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MLinkColors.Green100.copy(alpha = 0.5f),
    borderColor: Color = MLinkColors.Green500.copy(alpha = 0.3f),
    contentColor: Color = MLinkColors.Green600
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        shape = MLinkShapes.Large,
        border = BorderStroke(2.dp, borderColor)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Spacer(modifier = Modifier.width(MLinkSpacing.Medium))
            Text(
                text = text,
                style = MLinkTypography.ButtonMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        }
    }
}