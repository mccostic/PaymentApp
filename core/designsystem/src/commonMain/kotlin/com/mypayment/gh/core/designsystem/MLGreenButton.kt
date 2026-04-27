package com.mypayment.gh.core.designsystem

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
import androidx.compose.ui.unit.dp

/**
 * Green Button - Green background with white text
 * Used for main actions on white backgrounds
 *
 * Usage:
 * MLGreenButton(
 *     text = "Create request",
 *     onClick = { }
 * )
 */
@Composable
fun MLGreenButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = MLinkColors.Green500,
            contentColor = MLinkColors.White,
            disabledContainerColor = MLinkColors.Green500.copy(alpha = 0.5f),
            disabledContentColor = MLinkColors.White.copy(alpha = 0.5f)
        ),
        shape = MLinkShapes.Small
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
                style = MLinkTypography.Button
            )
        }
    }
}