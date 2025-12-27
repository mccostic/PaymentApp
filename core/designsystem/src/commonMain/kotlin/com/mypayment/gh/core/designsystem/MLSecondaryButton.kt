package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Secondary Button
 * Transparent background with green border & text
 *
 * Usage:
 * MLSecondaryButton(
 *     text = "Share link",
 *     onClick = { },
 *     icon = { Icon(...) }
 * )
 */
@Composable
fun MLSecondaryButton(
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
            .height(56.dp)
            .border(
                width = 1.dp,
                color = if (enabled) MLinkColors.Green400 else MLinkColors.Green200,
                shape = MLinkShapes.Medium
            ),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = MLinkColors.Transparent,
            contentColor = MLinkColors.Green400,
            disabledContainerColor = MLinkColors.Transparent,
            disabledContentColor = MLinkColors.Green200
        ),
        shape = MLinkShapes.Medium,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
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
