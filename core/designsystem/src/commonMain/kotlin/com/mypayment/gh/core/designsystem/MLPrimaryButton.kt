package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Primary Button - White background with green text (on gradient screens)
 * Used for main actions on gradient backgrounds
 *
 * Usage:
 * MLPrimaryButton(
 *     text = "Send verification code",
 *     onClick = { }
 * )
 */
@Composable
fun MLPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    elevation: ButtonElevation = ButtonDefaults.buttonElevation(
        defaultElevation = 0.5.dp,
        pressedElevation = 1.dp
    ),
    icon: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = MLinkColors.White,
            contentColor = MLinkColors.Green400,
            disabledContainerColor = MLinkColors.White.copy(alpha = 0.5f),
            disabledContentColor = MLinkColors.Green600.copy(alpha = 0.7f)
        ),
        shape = MLinkShapes.Medium,
        elevation = elevation
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(MLinkSpacing.Small))
            }
            Text(
                text = text,
                style = MLinkTypography.Button.copy(color = MLinkColors.Green500)
            )
        }
    }
}